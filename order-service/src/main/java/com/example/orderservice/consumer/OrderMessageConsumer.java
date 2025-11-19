package com.example.orderservice.consumer;

import com.example.common.mq.MessageTopic;
import com.example.common.mq.MessageWrapper;
import com.example.orderservice.service.OrderService;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;

@Component
@RocketMQMessageListener(
        topic = MessageTopic.ORDER_TOPIC,
        consumerGroup = "order-consumer-group",
        nameServer = "${spring.rocketmq.name-server:localhost:9876}"  // 显式指定nameServer
)
public class OrderMessageConsumer implements RocketMQListener<MessageWrapper<Map<String, Object>>> {

    private static final Logger logger = LoggerFactory.getLogger(OrderMessageConsumer.class);

    private OrderService orderService;

    @Override
    public void onMessage(MessageWrapper<Map<String, Object>> mapMessageWrapper) {
        String topic = mapMessageWrapper.getTopic();
        String tag = mapMessageWrapper.getTag();
        Map<String, Object> data = mapMessageWrapper.getData();

        logger.info("收到订单消息，topic：{}, tag：{}, messageId：{}", topic, tag, mapMessageWrapper.getMessageId());

        try {
            switch (tag) {
                case MessageTopic.OrderTag.ORDER_CREATED:
                    handleOrderCreated(data);
                    break;
                case MessageTopic.OrderTag.ORDER_PAID:
                    handleOrderPaid(data);
                    break;
                case MessageTopic.OrderTag.ORDER_COMPLETED:
                    handleOrderCompleted(data);
                    break;
                case MessageTopic.OrderTag.ORDER_CANCELLED:
                    handleOrderCancelled(data);
                    break;
                default:
                    logger.warn("未知的消息标签：{}", tag);
            }
        } catch (Exception e) {
            logger.error("处理订单消息异常，tag：{}, error：{}", tag, e.getMessage());
            // TODO 在实际项目中，这里应该进行重试或者记录错误日志
        }
    }

    /**
     * 处理订单创建消息
     */
    private void handleOrderCreated(Map<String, Object> data) {
        String orderNo = (String) data.get("orderNo");
        Long userId = Long.valueOf(data.get("userId").toString());

        logger.info("处理订单创建消息, orderNo: {}, userId: {}", orderNo, userId);

        // 这里可以执行一些后续业务逻辑，比如：
        // 1. 发送通知给用户
        // 2. 更新相关统计信息
        // 3. 触发其他业务流程

        // 模拟业务处理
        try {
            Thread.sleep(100);
            logger.info("订单创建后续处理完成, orderNo: {}", orderNo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 处理订单支付消息
     */
    private void handleOrderPaid(Map<String, Object> data) {
        String orderNo = (String) data.get("orderNo");
        Long userId = Long.valueOf(data.get("userId").toString());

        logger.info("处理订单支付消息, orderNo: {}, userId: {}", orderNo, userId);

        // 这里可以执行支付成功后的业务逻辑，比如：
        // 1. 更新库存
        // 2. 发送支付成功通知
        // 3. 触发发货流程

        try {
            Thread.sleep(150);
            logger.info("订单支付后续处理完成, orderNo: {}", orderNo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 处理订单完成消息
     */
    private void handleOrderCompleted(Map<String, Object> data) {
        String orderNo = (String) data.get("orderNo");
        Long userId = Long.valueOf(data.get("userId").toString());

        logger.info("处理订单完成消息, orderNo: {}, userId: {}", orderNo, userId);

        // 这里可以执行订单完成后的业务逻辑，比如：
        // 1. 更新订单统计
        // 2. 计算佣金
        // 3. 发送完成通知

        try {
            Thread.sleep(100);
            logger.info("订单完成后续处理完成, orderNo: {}", orderNo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    /**
     * 处理订单取消消息
     */
    private void handleOrderCancelled(Map<String, Object> data) {
        String orderNo = (String) data.get("orderNo");
        String cancelReason = (String) data.get("cancelReason");

        logger.info("处理订单取消消息, orderNo: {}, reason: {}", orderNo, cancelReason);

        // 这里可以执行订单取消后的业务逻辑，比如：
        // 1. 释放库存
        // 2. 发送取消通知
        // 3. 记录取消原因分析

        try {
            Thread.sleep(100);
            logger.info("订单取消后续处理完成, orderNo: {}", orderNo);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}
