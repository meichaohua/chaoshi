package com.example.demo.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class TopSellingProductDto {

    private Long productId;
    private String productName;
    private Integer salesQuantity;
    private BigDecimal salesAmount;
    private Double salesPercentage;
    private String category;
    private Integer rank;
}
