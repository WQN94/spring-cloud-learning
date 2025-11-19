package com.example.productservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.productservice.entity.ProductStock;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductStockMapper extends BaseMapper<ProductStock> {
    /**
     * 扣减库存
     */
    @Update("UPDATE product_stock SET stock = stock - #{quantity} WHERE product_id = #{productId} AND stock >= #{quantity} AND deleted = 0")
    int deductStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    /**
     * 恢复库存
     */
    @Update("UPDATE product_stock SET stock = stock + #{quantity} WHERE product_id = #{productId} AND deleted = 0")
    int restoreStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    /**
     * 锁定库存
     */
    @Update("UPDATE product_stock SET locked_stock = locked_stock + #{quantity}, stock = stock - #{quantity} WHERE product_id = #{productId} AND stock >= #{quantity} AND deleted = 0")
    int lockStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    /**
     * 解锁库存
     */
    @Update("UPDATE product_stock SET locked_stock = locked_stock - #{quantity}, stock = stock + #{quantity} WHERE product_id = #{productId} AND locked_stock >= #{quantity} AND deleted = 0")
    int unlockStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);

    /**
     * 扣减锁定库存（确认扣减）
     */
    @Update("UPDATE product_stock SET locked_stock = locked_stock - #{quantity} WHERE product_id = #{productId} AND locked_stock >= #{quantity} AND deleted = 0")
    int deductLockedStock(@Param("productId") Long productId, @Param("quantity") Integer quantity);
}
