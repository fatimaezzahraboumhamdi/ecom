package com.example.outilandecommerce.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class OrderDto {
    private Long id;
    private String userEmail;
    private BigDecimal total;
    private String status;
    private LocalDateTime createdAt;
    private List<OrderItemDto> items;

    @Data
    public static class OrderItemDto {
        private String productName;
        private Integer quantity;
        private BigDecimal unitPrice;
    }
}