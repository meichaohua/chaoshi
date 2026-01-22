package com.example.demo.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 门店信息DTO
 */
@Data
public class StoreDto {
    private Long id;
    private String storeName;
    private String storeAddress;
    private String contactPhone;
    private String businessHours;
    private String managerName;
    private String managerPhone;
    private String managerEmail;
    private String storeLogo;
    private String storeDescription;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}