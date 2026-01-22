package com.example.demo.controller;

import com.example.demo.dto.OrderDto;
import com.example.demo.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;

    // 创建订单
    @PostMapping
    public ResponseEntity<OrderDto> createOrder(@RequestBody OrderDto orderDto) {
        OrderDto createdOrder = orderService.createOrder(orderDto);
        return new ResponseEntity<>(createdOrder, HttpStatus.CREATED);
    }

    // 根据ID获取订单
    @GetMapping("/{id}")
    public ResponseEntity<OrderDto> getOrderById(@PathVariable Long id) {
        OrderDto orderDto = orderService.getOrderById(id);
        return orderDto != null ?
                new ResponseEntity<>(orderDto, HttpStatus.OK) :
                new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // 根据订单号获取订单
    @GetMapping("/by-number/{orderNumber}")
    public ResponseEntity<OrderDto> getOrderByOrderNumber(@PathVariable String orderNumber) {
        OrderDto orderDto = orderService.getOrderByOrderNumber(orderNumber);
        return orderDto != null ?
                new ResponseEntity<>(orderDto, HttpStatus.OK) :
                new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // 更新订单
    @PutMapping("/{id}")
    public ResponseEntity<OrderDto> updateOrder(@PathVariable Long id, @RequestBody OrderDto orderDto) {
        OrderDto updatedOrder = orderService.updateOrder(id, orderDto);
        return updatedOrder != null ?
                new ResponseEntity<>(updatedOrder, HttpStatus.OK) :
                new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // 更新订单状态
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderDto> updateOrderStatus(@PathVariable Long id, @RequestParam String status) {
        OrderDto updatedOrder = orderService.updateOrderStatus(id, status);
        return updatedOrder != null ?
                new ResponseEntity<>(updatedOrder, HttpStatus.OK) :
                new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // 删除订单
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // 批量删除订单
    @DeleteMapping("/batch")
    public ResponseEntity<Void> batchDeleteOrders(@RequestBody List<Long> ids) {
        orderService.batchDeleteOrders(ids);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // 分页查询订单
    @GetMapping
    public ResponseEntity<Page<OrderDto>> getOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createTime") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<OrderDto> orders = orderService.getOrders(pageable);
        return new ResponseEntity<>(orders, HttpStatus.OK);
    }

    // 根据条件查询订单
    @GetMapping("/search")
    public ResponseEntity<Page<OrderDto>> getOrdersByCriteria(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createTime") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<OrderDto> orders = orderService.getOrdersByCriteria(
                keyword, status, storeId, startDate, endDate, pageable);
        return new ResponseEntity<>(orders, HttpStatus.OK);
    }

    // 获取订单状态统计
    @GetMapping("/statistics/status")
    public ResponseEntity<Map<String, Long>> getOrderStatusStatistics() {
        Map<String, Long> statistics = orderService.getOrderStatusStatistics();
        return new ResponseEntity<>(statistics, HttpStatus.OK);
    }

    // 获取今日订单统计
    @GetMapping("/statistics/today")
    public ResponseEntity<Map<String, Object>> getTodayOrderStatistics() {
        Map<String, Object> statistics = orderService.getTodayOrderStatistics();
        return new ResponseEntity<>(statistics, HttpStatus.OK);
    }

    // 导出订单数据
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportOrders(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long storeId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        byte[] excelData = orderService.exportOrdersToExcel(
                keyword, status, storeId, startDate, endDate);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDispositionFormData("attachment", "orders_" + LocalDateTime.now() + ".xlsx");
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

        return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
    }
}
