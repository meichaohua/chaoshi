package com.example.demo.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class SalesDailyReportDto {

    private BigDecimal todaySales;
    private Integer todayOrders;
    private BigDecimal avgOrderValue;
    private Integer timeoutOrders;
    private Double salesGrowthRate;
    private Double avgOrderValueGrowthRate;
    private PaymentMethodDto paymentMethods;
}
