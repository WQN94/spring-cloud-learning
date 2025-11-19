package com.example.common.mq;

import org.apache.rocketmq.spring.annotation.RocketMQTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionListener;
import org.apache.rocketmq.spring.core.RocketMQLocalTransactionState;
import org.apache.rocketmq.spring.core.RocketMQTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.concurrent.ConcurrentHashMap;

/**
 * 事务消息服务 - 仅在RocketMQTemplate存在时创建Bean
 */
@Component
//@ConditionalOnBean(RocketMQTemplate.class)
@RocketMQTransactionListener
public class TransactionMessageService implements RocketMQLocalTransactionListener {
    private static final Logger logger = LoggerFactory.getLogger(TransactionMessageService.class);
    @Autowired(required = false)
    private RocketMQTemplate rocketMQTemplate;
//    @Autowired(required = false)
//    public void setRocketMQTemplate(RocketMQTemplate rocketMQTemplate) {
//        this.rocketMQTemplate = rocketMQTemplate;
//    }

    // 存储本地事务状态 TODO（生产环境应该用数据库存储）
    private ConcurrentHashMap<String, Boolean> localTransactionStates = new ConcurrentHashMap<>();

    /**
     * 发送事务消息
     *
     * @param topic
     * @param tag
     * @param data
     * @param transactionId
     * @param <T>
     */
    public <T> void sendTransactionMessage(String topic, String tag, T data, String transactionId) {
        if (rocketMQTemplate == null) {
            logger.warn("RocketMQTemplate未配置，事务消息发送被忽略");
            return;
        }

        try {
            MessageWrapper<T> messageWrapper = new MessageWrapper<>(topic, tag, data);
            messageWrapper.setMessageId(transactionId);

            String destination = topic + ":" + tag;
            Message<MessageWrapper<T>> message = MessageBuilder.withPayload(messageWrapper).build();

            rocketMQTemplate.sendMessageInTransaction(destination, message, transactionId);
            logger.info("发送事务消息成功，topic：{}, tag {}, transactionId:{}", topic, tag, transactionId);
        } catch (Exception e) {
            logger.info("发送事务消息失败，topic：{}, tag {}, error:{}", topic, tag, e.getMessage());
            throw new RuntimeException("发送事务消息失败", e);
        }
    }

    /**
     * 执行本地事务
     *
     * @param msg
     * @param arg
     * @return
     */
    @Override
    public RocketMQLocalTransactionState executeLocalTransaction(Message msg, Object arg) {
        if (rocketMQTemplate == null) {
            return RocketMQLocalTransactionState.ROLLBACK;
        }

        String transactionId = (String) arg;
        try {
            logger.info("开始执行本地事务, transactionId：{}", transactionId);

            // 模拟本地业务逻辑
            boolean success = executeBusinessLogic(transactionId);
            if (success) {
                // 标记事务完成
                localTransactionStates.put(transactionId, true);
                logger.info("本地事务执行成功，transactionId：{}", transactionId);
                return RocketMQLocalTransactionState.COMMIT;
            } else {
                logger.warn("本地事务执行成功，transactionId：{}", transactionId);
                return RocketMQLocalTransactionState.ROLLBACK;
            }

        } catch (Exception e) {
            logger.info("本地事务执行异常, transactionId：{}, error:{}", transactionId, e.getMessage());
            return RocketMQLocalTransactionState.ROLLBACK;
        }
    }

    /**
     * 检查本地事务状态
     *
     * @param message
     * @return
     */
    @Override
    public RocketMQLocalTransactionState checkLocalTransaction(Message message) {
        if (rocketMQTemplate == null) {
            return RocketMQLocalTransactionState.ROLLBACK;
        }

        String transactionId = (String) message.getHeaders().get("transactionId");
        if (transactionId == null) {
            return RocketMQLocalTransactionState.ROLLBACK;
        }

        Boolean transactionState = localTransactionStates.get(transactionId);

        if (transactionState == null) {
            logger.warn("事务状态不存在，transactionId：{}", transactionId);
            return RocketMQLocalTransactionState.ROLLBACK;
        }

        if (transactionState) {
            logger.info("检查本地事务状态 - 提交，transactionId：{}", transactionId);
            return RocketMQLocalTransactionState.COMMIT;
        } else {
            logger.info("检查本地事务状态 - 回滚，transactionId：{}", transactionId);
            return RocketMQLocalTransactionState.ROLLBACK;
        }
    }

    /**
     * 模拟业务逻辑执行
     */
    private boolean executeBusinessLogic(String transactionId) {
        // 这里模拟业务逻辑，实际项目中应该是具体的业务操作
        // 比如：更新数据库、调用其他服务等
        try {
            // 模拟业务处理
            Thread.sleep(100);
            // 90%的成功率
            return Math.random() > 0.1;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    /**
     * 标记事务完成
     */
    public void markTransactionComplete(String transactionId) {
        localTransactionStates.put(transactionId, true);
        logger.info("标记事务完成, transactionId: {}", transactionId);
    }
}
