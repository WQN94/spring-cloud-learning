package com.example.orderservice.controller;

import com.example.orderservice.entity.Order;
import com.example.orderservice.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/order")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // 模拟订单数据
    private Map<Long, Map<String, Object>> orderMap = new HashMap<>();

    public void OrderController() {
        // 初始化测试数据
        orderMap.put(1001L, Map.of("id", 1001, "userId", 1, "product", "iPhone 14", "amount", 5999.00));
        orderMap.put(1002L, Map.of("id", 1002, "userId", 2, "product", "MacBook Pro", "amount", 12999.00));
    }

    @GetMapping("/{id}")
    public Map<String, Object> getOrder(@PathVariable Long id) {
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", orderMap.get(id));
        result.put("service", "order-service");
        return result;
    }

    @GetMapping("/user/{userId}")
    public Map<String, Object> getOrdersByUser(@PathVariable Long userId) {
        List<Map<String, Object>> userOrders = new ArrayList<>();
        for (Map<String, Object> order : orderMap.values()) {
            if (userId.equals(order.get("userId"))) {
                userOrders.add(order);
            }
        }

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", userOrders);
        result.put("service", "order-service");
        return result;
    }

    /**
     * 测试 网关路由
     * 创建订单
     * TODO create-1 最初版本，模拟数据库数据
     */
    /*@PostMapping("/create")
    public Map<String, Object> createOrder(@RequestBody Map<String, Object> order) {
        Long id = System.currentTimeMillis();
        order.put("id", id);
        orderMap.put(id, order);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "订单创建成功");
        result.put("data", order);
        result.put("service", "order-service");
        return result;
    }*/

    /**
     * 创建订单 - 验证用户存在
     * TODO create-2 测试 feign 远程调用
     */
    /*@PostMapping("/create")
    public Map<String, Object> createOrder(@RequestBody Map<String, Object> orderInfo) {
        Map<String, Object> createResult = orderService.createOrder(orderInfo);

        Map<String, Object> result = new HashMap<>();
        result.putAll(createResult);
        result.put("service", "order-service");
        return result;
    }*/

    /**
     * 创建订单 - 演示消息发送
     * TODO create-3 RocketMQ
     */
    @PostMapping("/create")
    public Map<String, Object> createOrder(@RequestBody Order order) {
        Map<String, Object> createResult = orderService.createOrder(order);

        Map<String, Object> result = new HashMap<>();
        result.putAll(createResult);
        result.put("service", "order-service");
        return result;
    }

    /**
     * 测试 feign 远程调用
     * 获取订单详情 - 包含用户信息（演示Feign调用）
     */
    @GetMapping("/detail/{id}")
    public Map<String, Object> getOrderDetail(@PathVariable Long id) {
        Map<String, Object> orderDetail = orderService.getOrderDetail(id);

        Map<String, Object> result = new HashMap<>();
        if (orderDetail != null) {
            result.put("code", 200);
            result.put("message", "success");
            result.put("data", orderDetail);
        } else {
            result.put("code", 404);
            result.put("message", "订单不存在");
        }
        result.put("service", "order-service");
        return result;
    }

    /**
     * 测试 feign 远程调用
     * 获取用户订单详情 - 包含用户信息
     */
    @GetMapping("/user-detail/{userId}")
    public Map<String, Object> getUserOrdersWithDetail(@PathVariable Long userId) {
        Map<String, Object> ordersWithDetail = orderService.getUserOrdersWithDetail(userId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", ordersWithDetail);
        result.put("service", "order-service");
        return result;
    }

    /* --------------------------------RocketMQ---------------------------------- */

    /**
     * 支付订单 - 演示支付消息
     */
    @PostMapping("/pay/{orderId}")
    public Map<String, Object> payOrder(@PathVariable Long orderId) {
        boolean success = orderService.payOrder(orderId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 400);
        result.put("message", success ? "支付成功" : "支付失败");
        result.put("service", "order-service");
        return result;
    }

    /**
     * 完成订单
     */
    @PostMapping("/complete/{orderId}")
    public Map<String, Object> completeOrder(@PathVariable Long orderId) {
        boolean success = orderService.completeOrder(orderId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 400);
        result.put("message", success ? "订单完成" : "订单完成失败");
        result.put("service", "order-service");
        return result;
    }

    /**
     * 取消订单 - 演示取消消息
     */
    @PostMapping("/cancel/{orderId}")
    public Map<String, Object> cancelOrder(@PathVariable Long orderId,
                                           @RequestParam String reason) {
        boolean success = orderService.cancelOrder(orderId, reason);

        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 400);
        result.put("message", success ? "订单取消成功" : "订单取消失败");
        result.put("service", "order-service");
        return result;
    }

    /**
     * 批量创建测试订单 - 演示批量消息
     */
    @PostMapping("/batch-create")
    public Map<String, Object> batchCreateOrders(@RequestParam(defaultValue = "5") Integer count) {
        boolean success = orderService.batchCreateTestOrders(count);

        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 400);
        result.put("message", success ? "批量创建订单成功" : "批量创建订单失败");
        result.put("count", count);
        result.put("service", "order-service");
        return result;
    }

    /**
     * 快速创建测试订单
     */
    @PostMapping("/quick-create")
    public Map<String, Object> quickCreateOrder(@RequestParam Long userId,
                                                @RequestParam Long productId) {
        Order order = new Order();
        order.setUserId(userId);
        order.setProductId(productId);
        order.setProductName("测试商品" + productId);
        order.setQuantity(1);
        order.setAmount(new BigDecimal("199.99"));

        Map<String, Object> createResult = orderService.createOrder(order);

        Map<String, Object> result = new HashMap<>();
        result.putAll(createResult);
        result.put("service", "order-service");
        return result;
    }

    @GetMapping("/health")
    public String health() {
        return "order-service is healthy!";
    }
}
