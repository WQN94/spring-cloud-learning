package com.example.orderservice.service;

import com.example.common.mq.MQMessageService;
import com.example.common.mq.MessageTopic;
import com.example.common.mq.TransactionMessageService;
import com.example.orderservice.entity.Order;
import org.apache.rocketmq.client.producer.SendCallback;
import org.apache.rocketmq.client.producer.SendResult;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * 订单消息服务
 */
@Service
public class OrderMQService {
    private static final Logger logger = LoggerFactory.getLogger(OrderMQService.class);

    @Autowired
    private MQMessageService mqMessageService;

    @Autowired
    private TransactionMessageService transactionMessageService;

    /**
     * 发送订单创建消息（同步）
     */
    public void sendOrderCreatedMessage(Order order) {
        Map<String, Object> messageData = new HashMap<>();
        messageData.put("orderId", order.getId());
        messageData.put("orderNo", order.getOrderNo());
        messageData.put("userId", order.getUserId());
        messageData.put("productId", order.getProductId());
        messageData.put("amount", order.getAmount());
        messageData.put("createTime", order.getCreateTime());

        SendResult sendResult = mqMessageService.sendSync(
                MessageTopic.ORDER_TOPIC,
                MessageTopic.OrderTag.ORDER_CREATED,
                messageData
        );

        logger.info("订单创建消息发送成功, orderNo: {}, msgId: {}", order.getOrderNo(), sendResult.getMsgId());
    }

    /**
     * 发送订单创建消息（异步）
     */
    public void sendOrderCreatedMessageAsync(Order order) {
        Map<String, Object> messageData = new HashMap<>();
        messageData.put("orderId", order.getId());
        messageData.put("orderNo", order.getOrderNo());
        messageData.put("userId", order.getUserId());
        messageData.put("productId", order.getProductId());
        messageData.put("amount", order.getAmount());
        messageData.put("createTime", order.getCreateTime());

        mqMessageService.sendAsync(
                MessageTopic.ORDER_TOPIC,
                MessageTopic.OrderTag.ORDER_CREATED,
                messageData,
                new SendCallback() {
                    @Override
                    public void onSuccess(SendResult sendResult) {
                        logger.info("订单创建异步消息发送成功，orderNo：{}, msgId：{}",
                                order.getOrderNo(), sendResult.getMsgId());
                    }

                    @Override
                    public void onException(Throwable e) {
                        logger.error("订单创建异步消息发送失败，orderNo：{}, error：{}",
                                order.getOrderNo(), e.getMessage());
                    }
                }
        );
    }

    /**
     * 发送订单支付消息
     */
    public void sendOrderPaidMessage(Order order) {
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

        logger.info("订单支付消息发送成功, orderNo: {}", order.getOrderNo());
    }

    /**
     * 发送订单完成消息（延迟消息）
     */
    public void sendOrderCompletedMessage(Order order) {
        Map<String, Object> messageData = new HashMap<>();
        messageData.put("orderId", order.getId());
        messageData.put("orderNo", order.getOrderNo());
        messageData.put("userId", order.getUserId());
        messageData.put("completeTime", System.currentTimeMillis());

        // 延迟10秒（level 3对应10秒）
        mqMessageService.sendDelay(
                MessageTopic.ORDER_TOPIC,
                MessageTopic.OrderTag.ORDER_COMPLETED,
                messageData,
                3
        );

        logger.info("订单完成延迟消息发送成功, orderNo: {}", order.getOrderNo());
    }

    /**
     * 发送订单取消消息
     */
    public void sendOrderCancelledMessage(Order order, String reason) {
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

        logger.info("订单取消消息发送成功, orderNo: {}, reason: {}", order.getOrderNo(), reason);
    }

    /**
     * 发送事务消息 - 创建订单
     */
    public void sendOrderCreateTransactionMessage(Order order) {
        String transactionId = "ORDER_TX_" + order.getOrderNo() + "_" + System.currentTimeMillis();

        Map<String, Object> messageData = new HashMap<>();
        messageData.put("orderId", order.getId());
        messageData.put("orderNo", order.getOrderNo());
        messageData.put("userId", order.getUserId());
        messageData.put("productId", order.getProductId());
        messageData.put("amount", order.getAmount());

        transactionMessageService.sendTransactionMessage(
                MessageTopic.TRANSACTION_TOPIC,
                MessageTopic.OrderTag.ORDER_CREATED,
                messageData,
                transactionId
        );

        logger.info("订单创建事务消息发送成功, orderNo: {}, transactionId: {}", order.getOrderNo(), transactionId);
    }

    /**
     * 标记事务完成
     */
    public void markTransactionComplete(String transactionId) {
        transactionMessageService.markTransactionComplete(transactionId);
    }
}
