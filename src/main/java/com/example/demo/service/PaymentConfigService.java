package com.example.demo.service;

import com.example.demo.dto.PaymentConfigDto;
import com.example.demo.entity.PaymentConfig;

import java.util.List;

/**
 * 支付配置服务接口
 */
public interface PaymentConfigService {
    /**
     * 获取所有支付配置
     */
    List<PaymentConfig> getAllPaymentConfigs();

    /**
     * 获取所有启用的支付配置
     */
    List<PaymentConfig> getEnabledPaymentConfigs();

    /**
     * 根据ID获取支付配置
     */
    PaymentConfig getPaymentConfigById(Long id);

    /**
     * 根据支付方式获取配置
     */
    PaymentConfig getPaymentConfigByMethod(String paymentMethod);

    /**
     * 保存支付配置
     */
    PaymentConfig savePaymentConfig(PaymentConfig paymentConfig);

    /**
     * 更新支付配置
     */
    PaymentConfig updatePaymentConfig(Long id, PaymentConfigDto paymentConfigDto);

    /**
     * 删除支付配置
     */
    void deletePaymentConfig(Long id);

    /**
     * 切换支付方式状态
     */
    PaymentConfig togglePaymentStatus(Long id);
}