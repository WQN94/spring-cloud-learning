package com.example.common.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单结果DTO
 */
@Data
public class OrderResultDTO {
    private Long orderId;
    private String orderNo;
    private Long userId;
    private Integer status;
    private BigDecimal totalAmount;
    private LocalDateTime createTime;
    private List<OrderItemResultDTO> items;

    @Data
    public static class OrderItemResultDTO {
        private Long productId;
        private String productName;
        private BigDecimal productPrice;
        private Integer quantity;
        private BigDecimal totalAmount;
    }
}
