package com.example.common.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * 创建订单 DTO
 */
@Data
public class CreateOrderDTO {

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    @NotNull(message = "订单项不能为空")
    private List<OrderItemDTO> items;

    private String remark;

    @Data
    public static class OrderItemDTO {
        @NotNull(message = "商品ID不能为空")
        private Long productId;

        @NotNull(message = "商品名称不能为空")
        private String productName;

        @NotNull(message = "商品价格不能为空")
        private BigDecimal productPrice;

        @NotNull(message = "购买数量不能为空")
        private Integer quantity;
    }
}
