package com.example.common.constants;

/**
 * 业务常量
 */
public class BusinessConstants {

    /**
     * 订单状态
     */
    public static class OrderStatus {
        public static final int PENDING_PAYMENT = 0;    //待支付
        public static final int PAID = 1;               // 已支付
        public static final int COMPLETED = 2;          // 已完成
        public static final int CANCELLED = 3;          // 已取消
        public static final int REFUNDED = 4;           // 已退款
    }

    /**
     * 库存操作类型
     */
    public static class StockOperation {
        public static final int DEDUCT = 1;             // 扣减库存
        public static final int RESTORE = 2;            // 恢复库存
        public static final int LOCK = 3;               // 锁定库存
        public static final int UNLOCK = 4;             // 解锁库存
    }

    /**
     * 缓存 key 前缀
     */
    public static class CacheKey {
        public static final String PRODUCT_STOCK = "product:stock:";           // 商品库存
        public static final String ORDER_LIMIT = "order:limit:";               // 下单限制
        public static final String USER_ORDER_COUNT = "user:order:count:";     // 用户订单计数
    }

    /**
     * 分布式锁key
     */
    public static class LockKey {
        public static final String CREATE_ORDER = "lock:create:order:";        // 创建订单锁
        public static final String DEDUCT_STOCK = "lock:deduct:stock:";        // 扣减库存锁
        public static final String PRODUCT_OPERATION = "lock:product:op:";     // 商品操作锁
    }

    /**
     * 业务错误码
     */
    public static class ErrorCode {
        public static final int SUCCESS = 200;
        public static final int PARAM_ERROR = 400;
        public static final int UNAUTHORIZED = 401;
        public static final int FORBIDDEN = 403;
        public static final int NOT_FOUND = 404;
        public static final int STOCK_NOT_ENOUGH = 1001;      // 库存不足
        public static final int ORDER_CREATE_FAILED = 1002;   // 订单创建失败
        public static final int USER_NOT_EXIST = 1003;        // 用户不存在
        public static final int PRODUCT_NOT_EXIST = 1004;     // 商品不存在
        public static final int ORDER_NOT_EXIST = 1005;       // 订单不存在
        public static final int ORDER_STATUS_ERROR = 1006;    // 订单状态错误
    }
}
