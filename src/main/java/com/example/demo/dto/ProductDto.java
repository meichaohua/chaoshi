package com.example.demo.dto;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
public class ProductDto {
    private Long id;
    private String name;
    private String barcode;
    private String description;
    private BigDecimal price;
    private Integer stockQuantity;
    private Integer safeStock;
    private Long categoryId;
    private String categoryName;
    private String categoryPath;
    private String brand;
    private String status;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}