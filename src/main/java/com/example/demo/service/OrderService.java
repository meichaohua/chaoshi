package com.example.demo.service;

import com.example.demo.dto.OrderDto;
import com.example.demo.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface OrderService {

    // 创建订单
    OrderDto createOrder(OrderDto orderDto);

    // 根据ID获取订单
    OrderDto getOrderById(Long id);

    // 根据订单号获取订单
    OrderDto getOrderByOrderNumber(String orderNumber);

    // 更新订单
    OrderDto updateOrder(Long id, OrderDto orderDto);

    // 更新订单状态
    OrderDto updateOrderStatus(Long id, String status);

    // 删除订单
    void deleteOrder(Long id);

    // 批量删除订单
    void batchDeleteOrders(List<Long> ids);

    // 分页查询订单
    Page<OrderDto> getOrders(Pageable pageable);

    // 根据条件查询订单
    Page<OrderDto> getOrdersByCriteria(
            String keyword,
            String status,
            Long storeId,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable);

    // 获取订单状态统计
    Map<String, Long> getOrderStatusStatistics();

    // 获取今日订单统计
    Map<String, Object> getTodayOrderStatistics();

    // 导出订单数据
    byte[] exportOrdersToExcel(
            String keyword,
            String status,
            Long storeId,
            LocalDateTime startDate,
            LocalDateTime endDate);
}
