package com.example.orderservice.controller;

import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

/**
 * RocketMQ 消息监控
 */
@RestController
@RequestMapping("/mq")
public class MQMonitorController {

    @Autowired(required = false)  // 添加required = false，避免没有配置时启动失败
    private RocketMQTemplate rocketMQTemplate;

    /**
     * 获取 MQ 生产者状态
     * @return
     */
    @RequestMapping("/producer-status")
    public Map<String, Object> getProducerStatus() {
        Map<String, Object> result = new HashMap<>();

        if (rocketMQTemplate != null) {
            result.put("producerGroup", "RocketMQTemplate");
            result.put("namesrvAddr", rocketMQTemplate.getProducer().getNamesrvAddr());
            result.put("sendMsgTimeout", rocketMQTemplate.getProducer().getSendMsgTimeout());
            result.put("retryTimesWhenSendFailed", rocketMQTemplate.getProducer().getRetryTimesWhenSendFailed());
            result.put("status", "正常运行");
        } else {
            result.put("status", "未配置生产者");
        }
        return result;
    }

}
