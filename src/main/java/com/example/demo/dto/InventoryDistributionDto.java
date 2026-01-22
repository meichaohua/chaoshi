package com.example.demo.dto;

import lombok.Data;

@Data
public class InventoryDistributionDto {

    private String category;
    private Integer quantity;
    private Double percentage;
    private String color;
}
