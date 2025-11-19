package com.example.common.mq;

import lombok.Data;

import java.io.Serializable;
import java.util.UUID;

/**
 * 消息包装器
 */
@Data
public class MessageWrapper<T> implements Serializable {
    private static final long serialVersionUID = 1L;

    /**
     * 消息ID
     */
    private String messageId;

    /**
     * 消息主题
     */
    private String topic;

    /**
     * 消息标签
     */
    private String tag;

    /**
     * 业务数据
     */
    private T data;

    /**
     * 消息产生时间
     */
    private Long timestamp;

    /**
     * 消息来源
     */
    private String source;

    public MessageWrapper() {
        this.messageId = UUID.randomUUID().toString();
        this.timestamp = System.currentTimeMillis();
    }

    public MessageWrapper(String topic, String tag, T data) {
        this();
        this.topic = topic;
        this.tag = tag;
        this.data = data;
    }

    public MessageWrapper(String topic, String tag, T data, String source) {
        this(topic, tag, data);
        this.source = source;
    }
}
