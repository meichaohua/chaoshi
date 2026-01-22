package com.example.demo.service.impl;

import com.example.demo.dto.PaymentConfigDto;
import com.example.demo.entity.PaymentConfig;
import com.example.demo.repository.PaymentConfigRepository;
import com.example.demo.service.PaymentConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 支付配置服务实现
 */
@Service
@RequiredArgsConstructor
public class PaymentConfigServiceImpl implements PaymentConfigService {

    private final PaymentConfigRepository paymentConfigRepository;

    @Override
    public List<PaymentConfig> getAllPaymentConfigs() {
        return paymentConfigRepository.findAllByOrderBySortOrderAsc();
    }

    @Override
    public List<PaymentConfig> getEnabledPaymentConfigs() {
        return paymentConfigRepository.findByIsEnabledTrueOrderBySortOrderAsc();
    }

    @Override
    public PaymentConfig getPaymentConfigById(Long id) {
        return paymentConfigRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("支付配置不存在"));
    }

    @Override
    public PaymentConfig getPaymentConfigByMethod(String paymentMethod) {
        return paymentConfigRepository.findByPaymentMethod(paymentMethod);
    }

    @Override
    @Transactional
    public PaymentConfig savePaymentConfig(PaymentConfig paymentConfig) {
        return paymentConfigRepository.save(paymentConfig);
    }

    @Override
    @Transactional
    public PaymentConfig updatePaymentConfig(Long id, PaymentConfigDto paymentConfigDto) {
        PaymentConfig paymentConfig = getPaymentConfigById(id);
        
        // 更新支付配置
        paymentConfig.setMethodName(paymentConfigDto.getMethodName());
        paymentConfig.setDescription(paymentConfigDto.getDescription());
        paymentConfig.setIsEnabled(paymentConfigDto.getIsEnabled());
        paymentConfig.setConfigJson(paymentConfigDto.getConfigJson());
        paymentConfig.setSortOrder(paymentConfigDto.getSortOrder());
        
        return paymentConfigRepository.save(paymentConfig);
    }

    @Override
    @Transactional
    public void deletePaymentConfig(Long id) {
        paymentConfigRepository.deleteById(id);
    }

    @Override
    @Transactional
    public PaymentConfig togglePaymentStatus(Long id) {
        PaymentConfig paymentConfig = getPaymentConfigById(id);
        paymentConfig.setIsEnabled(!paymentConfig.getIsEnabled());
        return paymentConfigRepository.save(paymentConfig);
    }
}