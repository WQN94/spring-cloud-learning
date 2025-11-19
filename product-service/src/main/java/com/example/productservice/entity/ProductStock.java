package com.example.productservice.entity;

import com.example.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class ProductStock extends BaseEntity {
    private Long productId;
    private Integer stock;
    private Integer lockedStock;
}
