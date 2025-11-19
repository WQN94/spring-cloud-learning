package com.example.orderservice.controller;

import com.example.common.dto.CreateOrderDTO;
import com.example.common.dto.OrderResultDTO;
import com.example.orderservice.service.CompleteOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 完整订单控制器
 */
@RestController
@RequestMapping("/complete-order")
public class CompleteOrderController {

    @Autowired
    private CompleteOrderService completeOrderService;

    /**
     * 创建完整订单（整合所有组件）
     */
    @PostMapping("/create")
    public Map<String, Object> createCompleteOrder(@Validated @RequestBody CreateOrderDTO createOrderDTO) {
        try {
            OrderResultDTO orderResult = completeOrderService.createCompleteOrder(createOrderDTO);

            Map<String, Object> result = new HashMap<>();
            result.put("code", 200);
            result.put("message", "订单创建成功");
            result.put("data", orderResult);
            result.put("service", "order-service");
            return result;

        } catch (Exception e) {
            Map<String, Object> result = new HashMap<>();
            result.put("code", 400);
            result.put("message", "订单创建失败: " + e.getMessage());
            result.put("service", "order-service");
            return result;
        }
    }

    /**
     * 支付完整订单
     */
    @PostMapping("/pay/{orderId}")
    public Map<String, Object> payCompleteOrder(@PathVariable Long orderId) {
        boolean success = completeOrderService.payCompleteOrder(orderId);

        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 400);
        result.put("message", success ? "支付成功" : "支付失败");
        result.put("service", "order-service");
        return result;
    }

    /**
     * 取消完整订单
     */
    @PostMapping("/cancel/{orderId}")
    public Map<String, Object> cancelCompleteOrder(@PathVariable Long orderId,
                                                   @RequestParam String reason) {
        boolean success = completeOrderService.cancelCompleteOrder(orderId, reason);

        Map<String, Object> result = new HashMap<>();
        result.put("code", success ? 200 : 400);
        result.put("message", success ? "取消成功" : "取消失败");
        result.put("service", "order-service");
        return result;
    }

    /**
     * 获取完整订单详情
     */
    @GetMapping("/detail/{orderId}")
    public Map<String, Object> getCompleteOrderDetail(@PathVariable Long orderId) {
        // 这里可以调用服务获取完整的订单详情
        // 简化处理，返回成功响应
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "获取订单详情成功");
        result.put("data", null);
        result.put("service", "order-service");
        return result;
    }
}
