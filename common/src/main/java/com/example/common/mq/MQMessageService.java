package com.example.common.mq;

import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Component;
import org.springframework.messaging.support.MessageBuilder;

/**
 * 消息服务 - 仅在RocketMQTemplate存在时创建Bean
 */
@Component
//@ConditionalOnBean(RocketMQTemplate.class)
public class MQMessageService {
    private static final Logger logger = LoggerFactory.getLogger(MQMessageService.class);

    @Autowired(required = false)
    private RocketMQTemplate rocketMQTemplate;

    // 使用setter注入而不是字段注入，避免Required=true的问题
//    @Autowired(required = false)
//    public void setRocketMQTemplate(RocketMQTemplate rocketMQTemplate) {
//        this.rocketMQTemplate = rocketMQTemplate;
//    }

    /**
     * 发送同步消息
     *
     * @param topic
     * @param tag
     * @param data
     * @return
     * @param <T>
     */
    public <T> SendResult sendSync(String topic, String tag, T data) {
        if (rocketMQTemplate == null) {
            logger.warn("RocketMQTemplate未配置，消息发送被忽略: topic={}, tag={}", topic, tag);
            return null;
        }

        try {
            MessageWrapper<T> messageWrapper = new MessageWrapper<>(topic, tag, data);
            String destination = topic + ":" + tag;

            SendResult sendResult = rocketMQTemplate.syncSend(destination, messageWrapper);
            logger.info("发送同步消息成功，topic：{}, tag {}, msgId:{}", topic, tag, sendResult.getMsgId());
            return sendResult;
        } catch (Exception e) {
            logger.info("发送同步消息失败，topic：{}, tag {}, error:{}", topic, tag, e.getMessage());
            throw new RuntimeException("发送同步消息失败", e);
        }
    }

    /**
     * 发送异步消息
     *
     * @param topic
     * @param tag
     * @param data
     * @param callback
     * @param <T>
     */
    public <T> void sendAsync(String topic, String tag, T data, SendCallback callback) {
        if (rocketMQTemplate == null) {
            logger.warn("RocketMQTemplate未配置，消息发送被忽略: topic={}, tag={}", topic, tag);
            return;
        }

        try {
            MessageWrapper<T> messageWrapper = new MessageWrapper<>(topic, tag, data);
            String destination = topic + ":" + tag;

            rocketMQTemplate.asyncSend(destination, messageWrapper, callback);
            logger.info("发送异步消息完成，topic：{}, tag {}", topic, tag);
        } catch (Exception e) {
            logger.info("发送异步消息失败，topic：{}, tag {}, error:{}", topic, tag, e.getMessage());
            throw new RuntimeException("发送异步消息失败", e);
        }
    }

    /**
     * 发送单向消息（不关心结果）
     * @param topic
     * @param tag
     * @param data
     * @param <T>
     */
    public <T> void sendOneWay(String topic, String tag, T data) {
        if (rocketMQTemplate == null) {
            logger.warn("RocketMQTemplate未配置，消息发送被忽略: topic={}, tag={}", topic, tag);
            return;
        }

        try {
            MessageWrapper<T> messageWrapper = new MessageWrapper<>(topic, tag, data);
            String destination = topic + ":" + tag;

            rocketMQTemplate.sendOneWay(destination, messageWrapper);
            logger.info("发送单向消息完成，topic：{}, tag {}", topic, tag);
        } catch (Exception e) {
            logger.info("发送单向消息失败，topic：{}, tag {}, error:{}", topic, tag, e.getMessage());
            throw new RuntimeException("发送单向消息失败", e);
        }
    }

    /**
     * 发送延迟消息
     *
     * @param topic
     * @param tag
     * @param data
     * @param delayLevel
     * @return
     * @param <T>
     */
    public <T> SendResult sendDelay(String topic, String tag, T data, int delayLevel) {
        if (rocketMQTemplate == null) {
            logger.warn("RocketMQTemplate未配置，消息发送被忽略: topic={}, tag={}", topic, tag);
            return null;
        }

        try {
            MessageWrapper<T> messageWrapper = new MessageWrapper<>(topic, tag, data);
            String destination = topic + ":" + tag;

            Message<MessageWrapper<T>> message = MessageBuilder.withPayload(messageWrapper).build();
            SendResult sendResult = rocketMQTemplate.syncSend(destination, message, 3000, delayLevel);
            logger.info("发送延迟消息成功，topic：{}, tag {}, delayLevel：{} msgId {}",
                    topic, tag, delayLevel, sendResult.getMsgId());
            return sendResult;
        } catch (Exception e) {
            logger.info("发送延迟消息失败，topic：{}, tag {}, error:{}", topic, tag, e.getMessage());
            throw new RuntimeException("发送延迟消息失败", e);
        }
    }

    /**
     * 发送顺序消息
     *
     * @param topic
     * @param tag
     * @param data
     * @param hashKey
     * @return
     * @param <T>
     */
    public <T> SendResult sendOrderly(String topic, String tag, T data, String hashKey) {
        if (rocketMQTemplate == null) {
            logger.warn("RocketMQTemplate未配置，消息发送被忽略: topic={}, tag={}", topic, tag);
            return null;
        }

        try {
            MessageWrapper<T> messageWrapper = new MessageWrapper<>(topic, tag, data);
            String destination = topic + ":" + tag;

            SendResult sendResult = rocketMQTemplate.syncSendOrderly(destination, messageWrapper, hashKey);
            logger.info("发送顺序消息成功，topic：{}, tag {}, hashKey：{} msgId {}",
                    topic, tag, hashKey, sendResult.getMsgId());
            return sendResult;
        } catch (Exception e) {
            logger.info("发送顺序消息失败，topic：{}, tag {}, error:{}", topic, tag, e.getMessage());
            throw new RuntimeException("发送顺序消息失败", e);
        }
    }

}
