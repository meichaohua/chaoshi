package com.example.demo.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 支付配置DTO
 */
@Data
public class PaymentConfigDto {
    private Long id;
    private String paymentMethod;
    private String methodName;
    private String description;
    private Boolean isEnabled;
    private String configJson;
    private Integer sortOrder;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}