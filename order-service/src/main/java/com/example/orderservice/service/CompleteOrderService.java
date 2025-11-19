package com.example.orderservice.service;

import com.example.common.constants.BusinessConstants;
import com.example.common.dto.CreateOrderDTO;
import com.example.common.dto.OrderResultDTO;
import com.example.common.feign.UserFeignClient;
import com.example.common.lock.DistributedLock;
import com.example.common.model.Result;
import com.example.common.mq.MQMessageService;
import com.example.common.mq.MessageTopic;
import com.example.common.utils.RedisUtil;
import com.example.orderservice.entity.Order;
import com.example.orderservice.entity.OrderItem;
import com.example.orderservice.mapper.OrderItemMapper;
import com.example.orderservice.mapper.OrderMapper;
import com.example.productservice.service.ProductStockService;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.TimeUnit;

/**
 * 完整订单服务
 */
@Service
public class CompleteOrderService {

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderItemMapper orderItemMapper;

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private DistributedLock distributedLock;

    @Autowired
    private MQMessageService mqMessageService;

    @Autowired
    private ProductStockService productStockService;

    /*************************************创建订单完整流程**************************************/

    /**
     * 创建完整订单 - 整合所有组件
     * @param createOrderDTO
     * @return
     */
    public OrderResultDTO createCompleteOrder(CreateOrderDTO createOrderDTO) {
        Long userId = createOrderDTO.getUserId();
        String lockKey = BusinessConstants.LockKey.CREATE_ORDER + userId;

        RLock lock = null;
        try {
            // 1. 获取分布式锁，防止重复下单
            lock = distributedLock.lock(lockKey, 10);

            // 2. 验证用户是否存在（TODO Feign 调用）
            if (!validateUser(userId)) {
                throw new RuntimeException("用户不存在");
            }

            // 3. 验证并锁定库存
            if (!validateAndLockStock(createOrderDTO.getItems())) {
                throw new RuntimeException("库存不足");
            }

            // 4. 生成订单号
            String orderNo = generateOrderNo();

            // 5. 计算总金额
            BigDecimal totalAmount = calculateTotalAmount(createOrderDTO.getItems());

            // 6. 创建订单主表
            Order order = createOrderMain(createOrderDTO, orderNo, totalAmount);

            // 7. 创建订单明细
            List<OrderItem> orderItems = createOrderItems(order.getId(), createOrderDTO.getItems());

            // 8. 发送订单创建消息（TODO RocketMQ）
            sendOrderCreatedMessage(order, orderItems);

            // 9. 更新用户订单计数（TODO Redis缓存）
            updateUserOrderCount(userId);

            // 10. 返回订单结果
            return buildOrderResult(order, orderItems);

        } finally {
            if (lock != null) {
                distributedLock.unLock(lock);
            }
        }
    }

    /**
     * 验证用户是否存在
     */
    private boolean validateUser(Long userId) {
        try {
            var userResult = userFeignClient.getUser(userId);
            return userResult != null && userResult.isSuccess();
        } catch (Exception e) {
            throw new RuntimeException("用户服务调用失败: " + e.getMessage());
        }
    }

    /**
     * 验证并锁定库存
     */
    private boolean validateAndLockStock(List<CreateOrderDTO.OrderItemDTO> items) {
        for (CreateOrderDTO.OrderItemDTO item : items) {
            // TODO 这里应该调用商品服务的Feign客户端来锁定库存
            // 简化处理，直接使用本地方法
            boolean success = productStockService.lockStock(item.getProductId(), item.getQuantity());
            if (!success) {
                // 如果有一个商品库存不足，需要解锁之前已经锁定的库存
                unlockStockForItems(items.subList(0, items.indexOf(item)));
                return false;
            }
        }
        return true;
    }

    /**
     * 解锁库存（回滚用）
     */
    private void unlockStockForItems(List<CreateOrderDTO.OrderItemDTO> items) {
        for (CreateOrderDTO.OrderItemDTO item : items) {
            try {
                productStockService.unlockStock(item.getProductId(), item.getQuantity());
            } catch (Exception e) {
                // 记录日志，但不抛出异常
                System.err.println("解锁库存失败: " + e.getMessage());
            }
        }
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "SO" + System.currentTimeMillis() + new Random().nextInt(1000);
    }

    /**
     * 计算总金额
     */
    private BigDecimal calculateTotalAmount(List<CreateOrderDTO.OrderItemDTO> items) {
        return items.stream()
                .map(item -> item.getProductPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * 创建订单主表
     */
    private Order createOrderMain(CreateOrderDTO createOrderDTO, String orderNo, BigDecimal totalAmount) {
        Order order = new Order();
        order.setOrderNo(orderNo);
        order.setUserId(createOrderDTO.getUserId());
        order.setProductId(createOrderDTO.getItems().get(0).getProductId()); // 简化处理，取第一个商品
        order.setProductName(createOrderDTO.getItems().get(0).getProductName());
        order.setQuantity(createOrderDTO.getItems().stream().mapToInt(CreateOrderDTO.OrderItemDTO::getQuantity).sum());
        order.setAmount(totalAmount);
        order.setStatus(BusinessConstants.OrderStatus.PENDING_PAYMENT);

        int result = orderMapper.insert(order);
        if (result <= 0) {
            throw new RuntimeException("创建订单失败");
        }

        return order;
    }

    /**
     * 创建订单明细
     */
    private List<OrderItem> createOrderItems(Long orderId, List<CreateOrderDTO.OrderItemDTO> itemDTOs) {
        List<OrderItem> orderItems = new ArrayList<>();

        for (CreateOrderDTO.OrderItemDTO itemDTO : itemDTOs) {
            OrderItem orderItem = new OrderItem();
            orderItem.setOrderId(orderId);
            orderItem.setProductId(itemDTO.getProductId());
            orderItem.setProductName(itemDTO.getProductName());
            orderItem.setProductPrice(itemDTO.getProductPrice());
            orderItem.setQuantity(itemDTO.getQuantity());
            orderItem.setTotalAmount(itemDTO.getProductPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())));

            int result = orderItemMapper.insert(orderItem);
            if (result <= 0) {
                throw new RuntimeException("创建订单明细失败");
            }

            orderItems.add(orderItem);
        }

        return orderItems;
    }

    /**
     * 发送订单创建消息
     */
    private void sendOrderCreatedMessage(Order order, List<OrderItem> orderItems) {
        try {
            // 构建消息数据
            Map<String, Object> messageData = new HashMap<>();
            messageData.put("orderId", order.getId());
            messageData.put("orderNo", order.getOrderNo());
            messageData.put("userId", order.getUserId());
            messageData.put("totalAmount", order.getAmount());
            messageData.put("items", orderItems);

            // 发送同步消息
            mqMessageService.sendSync(
                    MessageTopic.ORDER_TOPIC,
                    MessageTopic.OrderTag.ORDER_CREATED,
                    messageData
            );
        } catch (Exception e) {
            // 消息发送失败不影响主流程，但需要记录日志
            System.err.println("订单创建消息发送失败: " + e.getMessage());
        }
    }

    /**
     * 更新用户订单计数
     */
    private void updateUserOrderCount(Long userId) {
        String cacheKey = BusinessConstants.CacheKey.USER_ORDER_COUNT + userId;
        try {
            Object countObj = redisUtil.get(cacheKey);
            int count = (countObj != null) ? (Integer) countObj : 0;
            redisUtil.set(cacheKey, count + 1, 3600, TimeUnit.SECONDS); // 1小时过期
        } catch (Exception e) {
            // Redis操作失败不影响主流程
            System.err.println("更新用户订单计数失败: " + e.getMessage());
        }
    }

    /**
     * 构建订单结果
     */
    private OrderResultDTO buildOrderResult(Order order, List<OrderItem> orderItems) {
        OrderResultDTO result = new OrderResultDTO();
        result.setOrderId(order.getId());
        result.setOrderNo(order.getOrderNo());
        result.setUserId(order.getUserId());
        result.setStatus(order.getStatus());
        result.setTotalAmount(order.getAmount());
        result.setCreateTime(order.getCreateTime());

        List<OrderResultDTO.OrderItemResultDTO> itemResults = new ArrayList<>();
        for (OrderItem orderItem : orderItems) {
            OrderResultDTO.OrderItemResultDTO itemResult = new OrderResultDTO.OrderItemResultDTO();
            itemResult.setProductId(orderItem.getProductId());
            itemResult.setProductName(orderItem.getProductName());
            itemResult.setProductPrice(orderItem.getProductPrice());
            itemResult.setQuantity(orderItem.getQuantity());
            itemResult.setTotalAmount(orderItem.getTotalAmount());
            itemResults.add(itemResult);
        }
        result.setItems(itemResults);

        return result;
    }

    /*************************************支付订单完整流程**************************************/

    /**
     * 支付订单完整流程
     * @param orderId
     * @return
     */
    @Transactional
    public boolean payCompleteOrder(Long orderId) {
        // 1. 查询订单
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getStatus() != BusinessConstants.OrderStatus.PENDING_PAYMENT) {
            return false;
        }

        // 2. 更新订单状态
        order.setStatus(BusinessConstants.OrderStatus.PAID);
        order.setPayTime(new Date());
        int result = orderMapper.updateById(order);

        if (result > 0) {
            // 3. 发送支付成功消息
            sendOrderPaidMessage(order);

            // 4. 扣减真实库存（从锁定库存中扣减）
            deductRealStock(order);

            // 5. 发送订单完成延迟消息
            sendOrderCompletedMessage(order);

            return true;
        }

        return false;
    }

    /**
     * 发送订单支付消息
     */
    private void sendOrderPaidMessage(Order order) {
        try {
            Map<String, Object> messageData = new HashMap<>();
            messageData.put("orderId", order.getId());
            messageData.put("orderNo", order.getOrderNo());
            messageData.put("userId", order.getUserId());
            messageData.put("amount", order.getAmount());
            messageData.put("payTime", order.getPayTime());

            mqMessageService.sendSync(
                    MessageTopic.ORDER_TOPIC,
                    MessageTopic.OrderTag.ORDER_PAID,
                    messageData
            );
        } catch (Exception e) {
            System.err.println("订单支付消息发送失败: " + e.getMessage());
        }
    }

    /**
     * 扣减真实库存
     */
    private void deductRealStock(Order order) {
        // TODO 这里应该调用商品服务的Feign客户端来扣减真实库存
        // 简化处理，直接记录日志
        System.out.println("扣减真实库存完成, orderId: " + order.getId());
    }

    /**
     * 发送订单完成延迟消息
     */
    private void sendOrderCompletedMessage(Order order) {
        try {
            Map<String, Object> messageData = new HashMap<>();
            messageData.put("orderId", order.getId());
            messageData.put("orderNo", order.getOrderNo());
            messageData.put("userId", order.getUserId());

            // 延迟30秒（level 4对应30秒）
            mqMessageService.sendDelay(
                    MessageTopic.ORDER_TOPIC,
                    MessageTopic.OrderTag.ORDER_COMPLETED,
                    messageData,
                    4
            );
        } catch (Exception e) {
            System.err.println("订单完成延迟消息发送失败: " + e.getMessage());
        }
    }

    /*************************************取消订单完整流程**************************************/

    /**
     * 取消订单完整流程
     * @param orderId
     * @param reason
     * @return
     */
    public boolean cancelCompleteOrder(Long orderId, String reason) {
        // 1. 查询订单
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getStatus() != BusinessConstants.OrderStatus.PENDING_PAYMENT) {
            return false;
        }

        // 2. 更新订单状态
        order.setStatus(BusinessConstants.OrderStatus.CANCELLED);
        int result = orderMapper.updateById(order);

        if (result > 0) {
            // 3. 恢复锁定库存
            restoreLockedStock(order);

            // 4. 发送订单取消消息
            sendOrderCancelledMessage(order, reason);

            return true;
        }

        return false;
    }

    /**
     * 恢复锁定库存
     */
    private void restoreLockedStock(Order order) {
        // 这里应该调用商品服务的Feign客户端来恢复库存
        // 简化处理，直接记录日志
        System.out.println("恢复锁定库存完成, orderId: " + order.getId());
    }

    /**
     * 发送订单取消消息
     */
    private void sendOrderCancelledMessage(Order order, String reason) {
        try {
            Map<String, Object> messageData = new HashMap<>();
            messageData.put("orderId", order.getId());
            messageData.put("orderNo", order.getOrderNo());
            messageData.put("userId", order.getUserId());
            messageData.put("cancelReason", reason);
            messageData.put("cancelTime", System.currentTimeMillis());

            mqMessageService.sendSync(
                    MessageTopic.ORDER_TOPIC,
                    MessageTopic.OrderTag.ORDER_CANCELLED,
                    messageData
            );
        } catch (Exception e) {
            System.err.println("订单取消消息发送失败: " + e.getMessage());
        }
    }

}
