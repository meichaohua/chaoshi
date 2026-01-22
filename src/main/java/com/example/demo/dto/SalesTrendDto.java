package com.example.demo.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class SalesTrendDto {

    private LocalDate date;
    private String dayOfWeek;
    private BigDecimal sales;
    private Integer orders;
    private boolean isToday;
}
