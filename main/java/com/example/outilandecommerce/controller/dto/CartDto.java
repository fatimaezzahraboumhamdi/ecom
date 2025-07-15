package com.example.outilandecommerce.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class CartDto {
    private Long productId;
    private String productName;
    private BigDecimal price;
    private Integer quantity;
    private String imageUrl;
    private BigDecimal total;
}