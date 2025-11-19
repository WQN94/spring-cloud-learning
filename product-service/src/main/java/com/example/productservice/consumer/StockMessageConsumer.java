package com.example.productservice.consumer;

import com.example.common.mq.MessageTopic;
import com.example.common.mq.MessageWrapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.spring.annotation.RocketMQMessageListener;
import org.apache.rocketmq.spring.core.RocketMQListener;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 库存消息消费者
 */
@Component
@RocketMQMessageListener(
        topic = MessageTopic.ORDER_TOPIC,
        consumerGroup = "stock-consumer-group",
        nameServer = "${spring.rocketmq.name-server:localhost:9876}"
)
@Slf4j
public class StockMessageConsumer implements RocketMQListener<MessageWrapper<Map<String, Object>>> {

    @Override
    public void onMessage(MessageWrapper<Map<String, Object>> messageWrapper) {
        String tag = messageWrapper.getTag();
        Map<String, Object> data = messageWrapper.getData();

        log.info("收到库存处理消息，tag：{}, messageId：{}", tag, messageWrapper.getMessageId());

        try {
            switch (tag) {
                case MessageTopic.OrderTag.ORDER_PAID:
                    handleOrderPaidForStock(data);
                    break;
                case MessageTopic.OrderTag.ORDER_CANCELLED:
                    handleOrderCancelledForStock(data);
                    break;
                default:
                    // 其他消息不处理
                    break;
            }
        } catch (Exception e) {
            log.error("处理库存消息异常，tag：{}, error：{}", tag, e.getMessage());
        }
    }

    /**
     * 处理订单支付 - 确认扣减库存
     */
    private void handleOrderPaidForStock(Map<String, Object> data) {
        Long orderId = Long.valueOf(data.get("orderId").toString());

        log.info("订单支付确认库存扣减, orderId: {}", orderId);

        // 在实际项目中，这里应该查询订单详情，然后确认扣减库存
        // 这里简化处理，直接记录日志
        log.info("库存扣减确认完成, orderId: {}", orderId);
    }

    /**
     * 处理订单取消 - 恢复库存
     */
    private void handleOrderCancelledForStock(Map<String, Object> data) {
        Long orderId = Long.valueOf(data.get("orderId").toString());
        String orderNo = (String) data.get("orderNo");

        log.info("订单取消恢复库存, orderId: {}, orderNo: {}", orderId, orderNo);

        // 在实际项目中，这里应该查询订单详情，然后恢复库存
        // 这里简化处理，直接记录日志
        log.info("库存恢复完成, orderId: {}", orderId);
    }
}
