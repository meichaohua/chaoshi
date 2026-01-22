package com.example.demo.repository;

import com.example.demo.entity.PaymentConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 支付配置Repository
 */
@Repository
public interface PaymentConfigRepository extends JpaRepository<PaymentConfig, Long> {
    /**
     * 查询所有启用的支付方式
     */
    List<PaymentConfig> findByIsEnabledTrueOrderBySortOrderAsc();

    /**
     * 根据支付方式类型查询
     */
    PaymentConfig findByPaymentMethod(String paymentMethod);

    /**
     * 查询所有支付方式，按排序字段排序
     */
    List<PaymentConfig> findAllByOrderBySortOrderAsc();
}