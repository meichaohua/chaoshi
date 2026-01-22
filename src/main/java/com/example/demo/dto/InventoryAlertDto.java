package com.example.demo.dto;

import lombok.Data;

@Data
public class InventoryAlertDto {

    private Long productId;
    private String productName;
    private Integer currentStock;
    private Integer safeStock;
    private Integer recommendedReplenish;
    private String status; // critical, warning, normal
}
