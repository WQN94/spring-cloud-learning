package com.example.productservice.service;

import com.example.common.constants.BusinessConstants;
import com.example.common.lock.DistributedLock;
import com.example.common.utils.RedisUtil;
import com.example.productservice.entity.ProductStock;
import com.example.productservice.mapper.ProductStockMapper;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.concurrent.TimeUnit;

@Service
public class ProductStockService {

    @Autowired
    private ProductStockMapper productStockMapper;

    @Autowired
    private RedisUtil redisUtil;

    @Autowired
    private DistributedLock distributedLock;

    /**
     * 获取商品库存（带缓存）
     */
    public Integer getProductStock(Long productId) {
        String cacheKey = BusinessConstants.CacheKey.PRODUCT_STOCK + productId;

        // 从缓存获取
        Object cachedStock = redisUtil.get(cacheKey);
        if (cachedStock != null) {
            return (Integer) cachedStock;
        }

        // 从数据库获取
        ProductStock productStock = productStockMapper.selectById(productId);
        Integer stock = (productStock != null) ? productStock.getStock() : 0;

        // 写入缓存
        redisUtil.set(cacheKey, stock, 300, TimeUnit.SECONDS); // 5分钟缓存

        return stock;
    }

    /**
     * 扣减库存
     */
    @Transactional
    public boolean deductStock(Long productId, Integer quantity) {
        String lockKey = BusinessConstants.LockKey.DEDUCT_STOCK + productId;

        RLock lock = null;
        try {
            // 获取分布式锁
            lock = distributedLock.lock(lockKey, 10);

            // 检查库存
            Integer currentStock = getProductStock(productId);
            if (currentStock < quantity) {
                return false;
            }

            // 扣减数据库库存
            int result = productStockMapper.deductStock(productId, quantity);
            if (result > 0) {
                // 更新缓存
                String cacheKey = BusinessConstants.CacheKey.PRODUCT_STOCK + productId;
                redisUtil.set(cacheKey, currentStock - quantity, 300, TimeUnit.SECONDS);
                return true;
            }
            return false;

        } finally {
            if (lock != null) {
                distributedLock.unLock(lock);
            }
        }
    }

    /**
     * 恢复库存
     */
    @Transactional
    public boolean restoreStock(Long productId, Integer quantity) {
        String lockKey = BusinessConstants.LockKey.DEDUCT_STOCK + productId;

        RLock lock = null;
        try {
            lock = distributedLock.lock(lockKey, 10);

            int result = productStockMapper.restoreStock(productId, quantity);
            if (result > 0) {
                // 更新缓存
                String cacheKey = BusinessConstants.CacheKey.PRODUCT_STOCK + productId;
                Integer currentStock = getProductStock(productId);
                redisUtil.set(cacheKey, currentStock + quantity, 300, TimeUnit.SECONDS);
                return true;
            }
            return false;

        } finally {
            if (lock != null) {
                distributedLock.unLock(lock);
            }
        }
    }

    /**
     * 锁定库存
     */
    @Transactional
    public boolean lockStock(Long productId, Integer quantity) {
        String lockKey = BusinessConstants.LockKey.DEDUCT_STOCK + productId;

        RLock lock = null;
        try {
            lock = distributedLock.lock(lockKey, 10);

            // 检查库存
            Integer currentStock = getProductStock(productId);
            if (currentStock < quantity) {
                return false;
            }

            int result = productStockMapper.lockStock(productId, quantity);
            if (result > 0) {
                // 更新缓存
                String cacheKey = BusinessConstants.CacheKey.PRODUCT_STOCK + productId;
                redisUtil.set(cacheKey, currentStock - quantity, 300, TimeUnit.SECONDS);
                return true;
            }
            return false;

        } finally {
            if (lock != null) {
                distributedLock.unLock(lock);
            }
        }
    }

    /**
     * 解锁库存
     */
    @Transactional
    public boolean unlockStock(Long productId, Integer quantity) {
        String lockKey = BusinessConstants.LockKey.DEDUCT_STOCK + productId;

        RLock lock = null;
        try {
            lock = distributedLock.lock(lockKey, 10);

            int result = productStockMapper.unlockStock(productId, quantity);
            if (result > 0) {
                // 更新缓存
                String cacheKey = BusinessConstants.CacheKey.PRODUCT_STOCK + productId;
                Integer currentStock = getProductStock(productId);
                redisUtil.set(cacheKey, currentStock + quantity, 300, TimeUnit.SECONDS);
                return true;
            }
            return false;

        } finally {
            if (lock != null) {
                distributedLock.unLock(lock);
            }
        }
    }
}
