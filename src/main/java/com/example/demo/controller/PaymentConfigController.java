package com.example.demo.controller;

import com.example.demo.dto.PaymentConfigDto;
import com.example.demo.entity.PaymentConfig;
import com.example.demo.service.PaymentConfigService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 支付配置Controller
 */
@RestController
@RequestMapping("/api/settings/payments")
@RequiredArgsConstructor
public class PaymentConfigController {

    private final PaymentConfigService paymentConfigService;

    /**
     * 获取所有支付配置
     */
    @GetMapping
    public ResponseEntity<List<PaymentConfig>> getAllPaymentConfigs() {
        return ResponseEntity.ok(paymentConfigService.getAllPaymentConfigs());
    }

    /**
     * 获取启用的支付配置
     */
    @GetMapping("/enabled")
    public ResponseEntity<List<PaymentConfig>> getEnabledPaymentConfigs() {
        return ResponseEntity.ok(paymentConfigService.getEnabledPaymentConfigs());
    }

    /**
     * 根据ID获取支付配置
     */
    @GetMapping("/{id}")
    public ResponseEntity<PaymentConfig> getPaymentConfigById(@PathVariable Long id) {
        return ResponseEntity.ok(paymentConfigService.getPaymentConfigById(id));
    }

    /**
     * 根据支付方式获取配置
     */
    @GetMapping("/method/{method}")
    public ResponseEntity<PaymentConfig> getPaymentConfigByMethod(@PathVariable String method) {
        PaymentConfig config = paymentConfigService.getPaymentConfigByMethod(method);
        return config != null ? ResponseEntity.ok(config) : ResponseEntity.notFound().build();
    }

    /**
     * 创建支付配置
     */
    @PostMapping
    public ResponseEntity<PaymentConfig> createPaymentConfig(@RequestBody PaymentConfig paymentConfig) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentConfigService.savePaymentConfig(paymentConfig));
    }

    /**
     * 更新支付配置
     */
    @PutMapping("/{id}")
    public ResponseEntity<PaymentConfig> updatePaymentConfig(@PathVariable Long id, @RequestBody PaymentConfigDto paymentConfigDto) {
        return ResponseEntity.ok(paymentConfigService.updatePaymentConfig(id, paymentConfigDto));
    }

    /**
     * 删除支付配置
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePaymentConfig(@PathVariable Long id) {
        paymentConfigService.deletePaymentConfig(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * 切换支付方式状态
     */
    @PatchMapping("/{id}/toggle")
    public ResponseEntity<PaymentConfig> togglePaymentStatus(@PathVariable Long id) {
        return ResponseEntity.ok(paymentConfigService.togglePaymentStatus(id));
    }
}