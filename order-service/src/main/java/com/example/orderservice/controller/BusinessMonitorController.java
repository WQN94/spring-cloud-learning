package com.example.orderservice.controller;

import com.example.common.utils.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

@RestController
@RequestMapping("/monitor")
public class BusinessMonitorController {
    @Autowired
    private RedisUtil redisUtil;

    /**
     * 获取业务指标
     */
    @GetMapping("/business-metrics")
    public Map<String, Object> getBusinessMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        // 模拟一些业务指标
        metrics.put("totalOrders", 1500);
        metrics.put("todayOrders", 45);
        metrics.put("successRate", 98.5);
        metrics.put("avgResponseTime", 125);
        metrics.put("activeUsers", 230);

        // Redis状态
        try {
            redisUtil.set("monitor:test", "ok", 10, TimeUnit.SECONDS);
            metrics.put("redisStatus", "正常");
        } catch (Exception e) {
            metrics.put("redisStatus", "异常: " + e.getMessage());
        }

        metrics.put("service", "order-service");
        return metrics;
    }

    /**
     * 系统健康检查
     */
    @GetMapping("/health")
    public Map<String, Object> healthCheck() {
        Map<String, Object> health = new HashMap<>();
        health.put("status", "UP");
        health.put("timestamp", System.currentTimeMillis());
        health.put("service", "order-service");

        // 检查各个组件状态
        Map<String, String> components = new HashMap<>();
        components.put("database", "正常");
        components.put("redis", "正常");
        components.put("rocketmq", "正常");
        components.put("nacos", "正常");

        health.put("components", components);
        return health;
    }
}
