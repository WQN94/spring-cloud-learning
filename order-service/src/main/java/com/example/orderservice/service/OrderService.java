package com.example.orderservice.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.common.feign.UserFeignClient;
import com.example.common.model.Result;
import com.example.orderservice.entity.Order;
import com.example.orderservice.mapper.OrderMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

@Service
public class OrderService extends ServiceImpl<OrderMapper, Order> {
    // 模拟订单数据
    private Map<Long, Map<String, Object>> orderDatabase = new HashMap<>();

    @Autowired
    private UserFeignClient userFeignClient;

    @Autowired
    private OrderMapper orderMapper;

    @Autowired
    private OrderMQService orderMQService;

    public OrderService() {
        // 初始化测试数据
        orderDatabase.put(1001L, Map.of(
                "id", 1001L,
                "userId", 1L,
                "productId", 1L,
                "productName", "iPhone 14",
                "quantity", 1,
                "amount", 5999.00,
                "status", "已完成"
        ));
        orderDatabase.put(1002L, Map.of(
                "id", 1002L,
                "userId", 2L,
                "productId", 2L,
                "productName", "MacBook Pro",
                "quantity", 1,
                "amount", 12999.00,
                "status", "已完成"
        ));
    }

    /**
     * 获取订单详情 - 包含用户信息（通过Feign调用）
     * TODO 模拟数据库数据
     */
    /*public Map<String, Object> getOrderDetail(Long orderId) {
        Map<String, Object> order = orderDatabase.get(orderId);
        if (order == null) {
            return null;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("order", order);

        try {
            // 通过Feign调用用户服务获取用户信息
            Long userId = (Long) order.get("userId");
            Result<Map<String, Object>> userResult = userFeignClient.getUserDetail(userId);
            if (userResult != null && userResult.isSuccess()) {
                result.put("user", userResult.getData());
            } else {
                result.put("user", Map.of("name", "未知用户", "error", "用户服务不可用"));
            }
        } catch (Exception e) {
            result.put("user", Map.of("name", "未知用户", "error", e.getMessage()));
        }

        return result;
    }*/

    /**
     * 获取订单详情 - 包含用户信息
     * TODO 真实连接数据库
     */
    public Map<String, Object> getOrderDetail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            return null;
        }

        Map<String, Object> result = new HashMap<>();
        result.put("order", order);

        try {
            // 获取用户信息
            Result<Map<String, Object>> userResult = userFeignClient.getUserDetail(order.getUserId());
            if (userResult != null && userResult.isSuccess()) {
                result.put("user", userResult.getData());
            }
        } catch (Exception e) {
            result.put("userError", e.getMessage());
        }

        return result;
    }

    /**
     * 获取用户的所有订单 - 包含用户信息
     */
    public Map<String, Object> getUserOrdersWithDetail(Long userId) {
        List<Map<String, Object>> userOrders = new ArrayList<>();
        for (Map<String, Object> order : orderDatabase.values()) {
            if (userId.equals(order.get("userId"))) {
                userOrders.add(order);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("orders", userOrders);

        try {
            // 获取用户信息
            Result<Map<String, Object>> userResult = userFeignClient.getUserDetail(userId);
            if (userResult != null && userResult.isSuccess()) {
                result.put("user", userResult.getData());
            }
        } catch (Exception e) {
            result.put("user", Map.of("name", "未知用户", "error", e.getMessage()));
        }

        return result;
    }

    /**
     * 创建订单 - 验证用户存在
     */
    public Map<String, Object> createOrder(Map<String, Object> orderInfo) {
        Long userId = Long.valueOf(orderInfo.get("userId").toString());

        // 验证用户是否存在
        try {
            Result<Map<String, Object>> userResult = userFeignClient.getUser(userId);
            if (userResult == null || !userResult.isSuccess()) {
                Map<String, Object> errorResult = new HashMap<>();
                errorResult.put("success", false);
                errorResult.put("message", "用户不存在，无法创建订单");
                return errorResult;
            }
        } catch (Exception e) {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "用户服务调用失败: " + e.getMessage());
            return errorResult;
        }

        // 创建订单
        Long orderId = System.currentTimeMillis();
        orderInfo.put("id", orderId);
        orderInfo.put("status", "待支付");
        orderDatabase.put(orderId, orderInfo);

        Map<String, Object> result = new HashMap<>();
        result.put("success", true);
        result.put("message", "订单创建成功");
        result.put("data", orderInfo);
        return result;
    }

    /**
     * 创建订单 - 发送消息
     * TODO RocketMQ
     */
    @Transactional
    public Map<String, Object> createOrder(Order order) {
        // 生成订单号
        String orderNo = "ORDER" + System.currentTimeMillis() + new Random().nextInt(1000);
        order.setOrderNo(orderNo);
        order.setStatus(0); // 待支付

        // 保存订单
        int result = orderMapper.insert(order);

        if (result > 0) {
            // 发送订单创建消息（异步）
            orderMQService.sendOrderCreatedMessageAsync(order);

            // 发送事务消息
            orderMQService.sendOrderCreateTransactionMessage(order);

            Map<String, Object> successResult = new HashMap<>();
            successResult.put("success", true);
            successResult.put("message", "订单创建成功");
            successResult.put("data", order);
            return successResult;
        } else {
            Map<String, Object> errorResult = new HashMap<>();
            errorResult.put("success", false);
            errorResult.put("message", "订单创建失败");
            return errorResult;
        }
    }

    /**
     * 支付订单 - 发送支付消息
     * TODO RocketMQ
     */
    @Transactional
    public boolean payOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getStatus() != 0) {
            return false;
        }

        // 更新订单状态
        LambdaUpdateWrapper<Order> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Order::getId, orderId)
                .set(Order::getStatus, 1) // 已支付
                .set(Order::getPayTime, new Date());

        int result = orderMapper.update(null, wrapper);

        if (result > 0) {
            // 发送支付成功消息
            orderMQService.sendOrderPaidMessage(order);

            // 发送订单完成延迟消息
            orderMQService.sendOrderCompletedMessage(order);

            return true;
        }
        return false;
    }

    /**
     * 完成订单
     * TODO MyBatis-Plus
     */
    @Transactional
    public boolean completeOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getStatus() != 1) {
            return false;
        }

        LambdaUpdateWrapper<Order> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Order::getId, orderId)
                .set(Order::getStatus, 2); // 已完成

        return orderMapper.update(null, wrapper) > 0;
    }

    /**
     * 取消订单 - 发送取消消息
     * TODO RocketMQ
     */
    @Transactional
    public boolean cancelOrder(Long orderId, String reason) {
        Order order = orderMapper.selectById(orderId);
        if (order == null || order.getStatus() != 0) {
            return false;
        }

        LambdaUpdateWrapper<Order> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Order::getId, orderId)
                .set(Order::getStatus, 3); // 已取消

        boolean result = orderMapper.update(null, wrapper) > 0;

        if (result) {
            // 发送订单取消消息
            orderMQService.sendOrderCancelledMessage(order, reason);
        }

        return result;
    }

    /**
     * 根据用户ID查询订单
     * TODO MyBatis-Plus
     */
    public List<Order> getOrdersByUserId(Long userId) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId)
                .eq(Order::getDeleted, 0)
                .orderByDesc(Order::getCreateTime);

        return orderMapper.selectList(wrapper);
    }

    /**
     * 批量创建测试订单
     * TODO Mybatis-Plus & RocketMQ
     */
    @Transactional
    public boolean batchCreateTestOrders(int count) {
        for (int i = 0; i < count; i++) {
            Order order = new Order();
            order.setOrderNo("TEST" + System.currentTimeMillis() + i);
            order.setUserId((long) (i % 3 + 1)); // 用户ID 1,2,3 循环
            order.setProductId((long) (i % 3 + 1)); // 商品ID 1,2,3 循环
            order.setProductName("测试商品" + (i % 3 + 1));
            order.setQuantity(1);
            order.setAmount(new BigDecimal("100.00"));
            order.setStatus(0);

            orderMapper.insert(order);

            // 发送订单创建消息
            orderMQService.sendOrderCreatedMessage(order);
        }
        return true;
    }

    public Map<String, Object> getOrder(Long id) {
        return orderDatabase.get(id);
    }

    public List<Map<String, Object>> getOrdersByUser(Long userId) {
        List<Map<String, Object>> userOrders = new ArrayList<>();
        for (Map<String, Object> order : orderDatabase.values()) {
            if (userId.equals(order.get("userId"))) {
                userOrders.add(order);
            }
        }
        return userOrders;
    }
}
