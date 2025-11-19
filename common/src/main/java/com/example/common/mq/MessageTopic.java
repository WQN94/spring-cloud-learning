package com.example.common.mq;

/**
 * 消息主题常量
 */
public class MessageTopic {
    /**
     * 订单相关主题
     */
    public static final String ORDER_TOPIC = "ORDER_TOPIC";

    /**
     * 用户相关主题
     */
    public static final String USER_TOPIC = "USER_TOPIC";

    /**
     * 商品相关主题
     */
    public static final String PRODUCT_TOPIC = "PRODUCT_TOPIC";

    /**
     * 事务消息主题
     */
    public static final String TRANSACTION_TOPIC = "TRANSACTION_TOPIC";

    /**
     * 订单标签
     */
    public static class OrderTag {
        public static final String ORDER_CREATED = "ORDER_CREATED";           // 订单创建
        public static final String ORDER_PAID = "ORDER_PAID";                 // 订单支付
        public static final String ORDER_COMPLETED = "ORDER_COMPLETED";       // 订单完成
        public static final String ORDER_CANCELLED = "ORDER_CANCELLED";       // 订单取消
        public static final String ORDER_REFUND = "ORDER_REFUND";             // 订单退款
    }

    /**
     * 用户标签
     */
    public static class UserTag {
        public static final String USER_REGISTER = "USER_REGISTER";           // 用户注册
        public static final String USER_UPDATE = "USER_UPDATE";               // 用户信息更新
        public static final String USER_LOGIN = "USER_LOGIN";                 // 用户登录
    }

    /**
     * 商品标签
     */
    public static class ProductTag {
        public static final String PRODUCT_CREATED = "PRODUCT_CREATED";       // 商品创建
        public static final String PRODUCT_UPDATE = "PRODUCT_UPDATE";         // 商品更新
        public static final String PRODUCT_STOCK_CHANGE = "PRODUCT_STOCK_CHANGE"; // 库存变更
    }
}
