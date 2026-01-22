package com.example.demo.service;

import com.example.demo.dto.SalesDailyReportDto;
import com.example.demo.dto.SalesTrendDto;
import com.example.demo.dto.TopSellingProductDto;
import com.example.demo.dto.InventoryDistributionDto;
import com.example.demo.dto.InventoryAlertDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface AnalyticsService {

    // 销售日报相关方法
    SalesDailyReportDto getSalesDailyReport(LocalDate date, String storeId);
    List<SalesTrendDto> getSalesTrend(LocalDate startDate, LocalDate endDate, String storeId);
    Page<Object[]> getSalesDetails(LocalDate date, String storeId, Pageable pageable);

    // 热销排行相关方法
    Page<TopSellingProductDto> getTopSellingProducts(String timeRange, String category, Pageable pageable);

    // 库存分析相关方法
    List<InventoryDistributionDto> getInventoryDistribution(String category);
    List<InventoryAlertDto> getInventoryAlerts(Integer threshold);
    void setSafeInventoryThreshold(String productId, Integer threshold);

    // 导出相关方法
    byte[] exportSalesReport(LocalDate startDate, LocalDate endDate, String format);
    byte[] exportInventoryReport(String category, String format);
}
