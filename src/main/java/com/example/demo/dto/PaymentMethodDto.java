package com.example.demo.dto;

import lombok.Data;

@Data
public class PaymentMethodDto {

    private Double alipayPercentage;
    private Double wechatPercentage;
    private Double cashPercentage;
    private Double otherPercentage;
}
