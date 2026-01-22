package com.example.demo.controller;

import com.example.demo.dto.SalesDailyReportDto;
import com.example.demo.dto.SalesTrendDto;
import com.example.demo.dto.TopSellingProductDto;
import com.example.demo.dto.InventoryDistributionDto;
import com.example.demo.dto.InventoryAlertDto;
import com.example.demo.service.AnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/analytics")
@RequiredArgsConstructor
public class AnalyticsController {

    private final AnalyticsService analyticsService;

    // 销售日报相关接口
    @GetMapping("/sales-daily")
    public ResponseEntity<SalesDailyReportDto> getSalesDailyReport(
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(value = "storeId", required = false) String storeId) {
        
        if (date == null) {
            date = LocalDate.now();
        }
        
        SalesDailyReportDto report = analyticsService.getSalesDailyReport(date, storeId);
        return new ResponseEntity<>(report, HttpStatus.OK);
    }

    @GetMapping("/sales-trend")
    public ResponseEntity<List<SalesTrendDto>> getSalesTrend(
            @RequestParam(value = "days", defaultValue = "7") int days,
            @RequestParam(value = "storeId", required = false) String storeId) {
        
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1);
        
        List<SalesTrendDto> trendList = analyticsService.getSalesTrend(startDate, endDate, storeId);
        return new ResponseEntity<>(trendList, HttpStatus.OK);
    }

    @GetMapping("/sales-details")
    public ResponseEntity<Page<Object[]>> getSalesDetails(
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(value = "storeId", required = false) String storeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        if (date == null) {
            date = LocalDate.now();
        }
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "salesAmount"));
        Page<Object[]> details = analyticsService.getSalesDetails(date, storeId, pageable);
        return new ResponseEntity<>(details, HttpStatus.OK);
    }

    // 热销排行相关接口
    @GetMapping("/top-selling")
    public ResponseEntity<Page<TopSellingProductDto>> getTopSellingProducts(
            @RequestParam(value = "timeRange", defaultValue = "week") String timeRange,
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "salesQuantity"));
        Page<TopSellingProductDto> products = analyticsService.getTopSellingProducts(timeRange, category, pageable);
        return new ResponseEntity<>(products, HttpStatus.OK);
    }

    // 库存分析相关接口
    @GetMapping("/inventory-distribution")
    public ResponseEntity<List<InventoryDistributionDto>> getInventoryDistribution(
            @RequestParam(value = "category", required = false) String category) {
        
        List<InventoryDistributionDto> distribution = analyticsService.getInventoryDistribution(category);
        return new ResponseEntity<>(distribution, HttpStatus.OK);
    }

    @GetMapping("/inventory-alerts")
    public ResponseEntity<List<InventoryAlertDto>> getInventoryAlerts(
            @RequestParam(value = "threshold", required = false) Integer threshold) {
        
        List<InventoryAlertDto> alerts = analyticsService.getInventoryAlerts(threshold);
        return new ResponseEntity<>(alerts, HttpStatus.OK);
    }

    @PutMapping("/inventory-threshold/{productId}")
    public ResponseEntity<Void> setInventoryThreshold(
            @PathVariable String productId,
            @RequestParam("threshold") Integer threshold) {
        
        analyticsService.setSafeInventoryThreshold(productId, threshold);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // 导出相关接口
    @GetMapping("/export/sales")
    public ResponseEntity<byte[]> exportSalesReport(
            @RequestParam(value = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(value = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(value = "format", defaultValue = "excel") String format) {
        
        if (startDate == null) {
            startDate = LocalDate.now().minusMonths(1);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }
        
        byte[] report = analyticsService.exportSalesReport(startDate, endDate, format);
        HttpHeaders headers = new HttpHeaders();
        
        if ("pdf".equals(format)) {
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "sales-report.pdf");
        } else {
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "sales-report.xlsx");
        }
        
        return new ResponseEntity<>(report, headers, HttpStatus.OK);
    }

    @GetMapping("/export/inventory")
    public ResponseEntity<byte[]> exportInventoryReport(
            @RequestParam(value = "category", required = false) String category,
            @RequestParam(value = "format", defaultValue = "excel") String format) {
        
        byte[] report = analyticsService.exportInventoryReport(category, format);
        HttpHeaders headers = new HttpHeaders();
        
        if ("pdf".equals(format)) {
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "inventory-report.pdf");
        } else {
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "inventory-report.xlsx");
        }
        
        return new ResponseEntity<>(report, headers, HttpStatus.OK);
    }
}
