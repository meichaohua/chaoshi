package com.example.demo.service.impl;

import com.example.demo.dto.*;
import com.example.demo.entity.*;
import com.example.demo.repository.*;
import com.example.demo.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AnalyticsServiceImpl implements AnalyticsService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;

    // 销售日报相关方法
    @Override
    @Transactional(readOnly = true)
    public SalesDailyReportDto getSalesDailyReport(LocalDate date, String storeId) {
        SalesDailyReportDto report = new SalesDailyReportDto();
        
        // 计算今日销售额
        BigDecimal todaySales = orderRepository.getTotalSalesByDate(date, storeId);
        report.setTodaySales(todaySales);
        
        // 计算订单总数
        Integer todayOrders = orderRepository.getOrderCountByDate(date, storeId);
        report.setTodayOrders(todayOrders);
        
        // 计算客单价
        if (todayOrders > 0) {
            BigDecimal avgOrderValue = todaySales.divide(BigDecimal.valueOf(todayOrders), 2, BigDecimal.ROUND_HALF_UP);
            report.setAvgOrderValue(avgOrderValue);
        } else {
            report.setAvgOrderValue(BigDecimal.ZERO);
        }
        
        // 计算超时订单数
        Integer timeoutOrders = orderRepository.getTimeoutOrderCountByDate(date, storeId);
        report.setTimeoutOrders(timeoutOrders);
        
        // 计算同比增长
        LocalDate yesterday = date.minusDays(1);
        BigDecimal yesterdaySales = orderRepository.getTotalSalesByDate(yesterday, storeId);
        if (yesterdaySales.compareTo(BigDecimal.ZERO) > 0) {
            double growthRate = todaySales.subtract(yesterdaySales).divide(yesterdaySales, 4, BigDecimal.ROUND_HALF_UP).doubleValue() * 100;
            report.setSalesGrowthRate(growthRate);
        } else {
            report.setSalesGrowthRate(0.0);
        }
        
        // 计算客单价增长
        Integer yesterdayOrders = orderRepository.getOrderCountByDate(yesterday, storeId);
        if (yesterdayOrders > 0) {
            BigDecimal yesterdayAvgOrderValue = yesterdaySales.divide(BigDecimal.valueOf(yesterdayOrders), 2, BigDecimal.ROUND_HALF_UP);
            if (yesterdayAvgOrderValue.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal todayAvg = report.getAvgOrderValue();
                double avgGrowthRate = todayAvg.subtract(yesterdayAvgOrderValue).divide(yesterdayAvgOrderValue, 4, BigDecimal.ROUND_HALF_UP).doubleValue() * 100;
                report.setAvgOrderValueGrowthRate(avgGrowthRate);
            } else {
                report.setAvgOrderValueGrowthRate(0.0);
            }
        } else {
            report.setAvgOrderValueGrowthRate(0.0);
        }
        
        // 计算支付方式分布
        PaymentMethodDto paymentMethods = getPaymentMethodDistribution(date, storeId);
        report.setPaymentMethods(paymentMethods);
        
        return report;
    }

    @Override
    @Transactional(readOnly = true)
    public List<SalesTrendDto> getSalesTrend(LocalDate startDate, LocalDate endDate, String storeId) {
        List<SalesTrendDto> trendList = new ArrayList<>();
        
        LocalDate currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            SalesTrendDto trend = new SalesTrendDto();
            trend.setDate(currentDate);
            trend.setDayOfWeek(currentDate.getDayOfWeek().getDisplayName(java.time.format.TextStyle.SHORT, Locale.CHINA));
            trend.setSales(orderRepository.getTotalSalesByDate(currentDate, storeId));
            trend.setOrders(orderRepository.getOrderCountByDate(currentDate, storeId));
            trend.setToday(currentDate.equals(LocalDate.now()));
            trendList.add(trend);
            currentDate = currentDate.plusDays(1);
        }
        
        return trendList;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<Object[]> getSalesDetails(LocalDate date, String storeId, Pageable pageable) {
        return orderItemRepository.getTopSellingProductsByDate(date, storeId, pageable);
    }

    // 热销排行相关方法
    @Override
    @Transactional(readOnly = true)
    public Page<TopSellingProductDto> getTopSellingProducts(String timeRange, String category, Pageable pageable) {
        LocalDate startDate = getStartDateByTimeRange(timeRange);
        LocalDate endDate = LocalDate.now();
        
        Page<Object[]> results = orderItemRepository.getTopSellingProducts(startDate, endDate, category, pageable);
        
        return results.map(result -> {
            TopSellingProductDto product = new TopSellingProductDto();
            product.setProductId((Long) result[0]);
            product.setProductName((String) result[1]);
            product.setSalesQuantity((Integer) result[2]);
            product.setSalesAmount((BigDecimal) result[3]);
            product.setSalesPercentage((Double) result[4]);
            product.setCategory((String) result[5]);
            return product;
        });
    }

    // 库存分析相关方法
    @Override
    @Transactional(readOnly = true)
    public List<InventoryDistributionDto> getInventoryDistribution(String category) {
        List<Object[]> results = inventoryRepository.getInventoryDistribution(category);
        
        int totalInventory = results.stream()
                .mapToInt(result -> ((Number) result[1]).intValue())
                .sum();
        
        List<InventoryDistributionDto> distributionList = results.stream()
                .map(result -> {
                    InventoryDistributionDto item = new InventoryDistributionDto();
                    item.setCategory((String) result[0]);
                    item.setQuantity(((Number) result[1]).intValue());
                    if (totalInventory > 0) {
                        item.setPercentage(((Number) result[1]).doubleValue() / totalInventory * 100);
                    } else {
                        item.setPercentage(0.0);
                    }
                    item.setColor(getCategoryColor((String) result[0]));
                    return item;
                })
                .collect(Collectors.toList());
        
        return distributionList;
    }

    @Override
    @Transactional(readOnly = true)
    public List<InventoryAlertDto> getInventoryAlerts(Integer threshold) {
        if (threshold == null) {
            threshold = 30; // 默认阈值30%
        }
        
        List<Object[]> results = inventoryRepository.getInventoryAlerts(threshold);
        
        return results.stream()
                .map(result -> {
                    InventoryAlertDto alert = new InventoryAlertDto();
                    alert.setProductId((Long) result[0]);
                    alert.setProductName((String) result[1]);
                    alert.setCurrentStock(((Number) result[2]).intValue());
                    alert.setSafeStock(((Number) result[3]).intValue());
                    
                    // 计算建议补货量
                    int recommended = ((Number) result[3]).intValue() - ((Number) result[2]).intValue();
                    alert.setRecommendedReplenish(Math.max(recommended, 0));
                    
                    // 计算状态
                    double ratio = ((Number) result[2]).doubleValue() / ((Number) result[3]).doubleValue() * 100;
                    if (ratio < 20) {
                        alert.setStatus("critical");
                    } else if (ratio < 50) {
                        alert.setStatus("warning");
                    } else {
                        alert.setStatus("normal");
                    }
                    
                    return alert;
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void setSafeInventoryThreshold(String productId, Integer threshold) {
        // 实现设置安全库存阈值的逻辑
        // 这里需要根据实际的库存管理逻辑来实现
    }

    // 导出相关方法
    @Override
    public byte[] exportSalesReport(LocalDate startDate, LocalDate endDate, String format) {
        // 实现导出销售报表的逻辑
        // 这里需要根据实际的导出逻辑来实现
        return new byte[0];
    }

    @Override
    public byte[] exportInventoryReport(String category, String format) {
        // 实现导出库存报表的逻辑
        // 这里需要根据实际的导出逻辑来实现
        return new byte[0];
    }

    // 辅助方法
    private PaymentMethodDto getPaymentMethodDistribution(LocalDate date, String storeId) {
        PaymentMethodDto paymentMethods = new PaymentMethodDto();
        
        // 这里需要实现查询支付方式分布的逻辑
        // 暂时返回模拟数据
        paymentMethods.setAlipayPercentage(60.0);
        paymentMethods.setWechatPercentage(35.0);
        paymentMethods.setCashPercentage(5.0);
        paymentMethods.setOtherPercentage(0.0);
        
        return paymentMethods;
    }

    private LocalDate getStartDateByTimeRange(String timeRange) {
        LocalDate now = LocalDate.now();
        switch (timeRange) {
            case "today":
                return now;
            case "week":
                return now.minusWeeks(1);
            case "month":
                return now.minusMonths(1);
            case "quarter":
                return now.minusMonths(3);
            default:
                return now.minusDays(7);
        }
    }

    private String getCategoryColor(String category) {
        Map<String, String> colorMap = new HashMap<>();
        colorMap.put("food", "#3B82F6"); // 蓝色
        colorMap.put("drink", "#10B981"); // 绿色
        colorMap.put("fresh", "#F59E0B"); // 橙色
        colorMap.put("daily", "#EF4444"); // 红色
        colorMap.put("other", "#8B5CF6"); // 紫色
        
        return colorMap.getOrDefault(category, "#6B7280"); // 默认灰色
    }
}
