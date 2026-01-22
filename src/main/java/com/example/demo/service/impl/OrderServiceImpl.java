package com.example.demo.service.impl;

import com.example.demo.dto.OrderDto;
import com.example.demo.dto.OrderItemDto;
import com.example.demo.entity.Order;
import com.example.demo.entity.OrderItem;
import com.example.demo.repository.OrderRepository;
import com.example.demo.service.OrderService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Override
    public OrderDto createOrder(OrderDto orderDto) {
        // 生成订单号
        String orderNumber = generateOrderNumber();
        orderDto.setOrderNumber(orderNumber);
        orderDto.setCreateTime(LocalDateTime.now());
        orderDto.setUpdateTime(LocalDateTime.now());

        // 计算总金额和商品数量
        if (orderDto.getOrderItems() != null && !orderDto.getOrderItems().isEmpty()) {
            BigDecimal totalAmount = BigDecimal.ZERO;
            int itemCount = 0;

            for (OrderItemDto itemDto : orderDto.getOrderItems()) {
                totalAmount = totalAmount.add(itemDto.getSubtotal());
                itemCount += itemDto.getQuantity();
            }

            orderDto.setTotalAmount(totalAmount);
            orderDto.setItemCount(itemCount);
        }

        // 转换为实体并保存
        Order order = convertToEntity(orderDto);
        order = orderRepository.save(order);

        return convertToDto(order);
    }

    @Override
    public OrderDto getOrderById(Long id) {
        Order order = orderRepository.findById(id).orElse(null);
        return order != null ? convertToDto(order) : null;
    }

    @Override
    public OrderDto getOrderByOrderNumber(String orderNumber) {
        Order order = orderRepository.findByOrderNumber(orderNumber);
        return order != null ? convertToDto(order) : null;
    }

    @Override
    public OrderDto updateOrder(Long id, OrderDto orderDto) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) {
            return null;
        }

        // 更新订单信息
        BeanUtils.copyProperties(orderDto, order, "id", "orderNumber", "createTime");
        order.setUpdateTime(LocalDateTime.now());

        // 保存更新
        order = orderRepository.save(order);
        return convertToDto(order);
    }

    @Override
    public OrderDto updateOrderStatus(Long id, String status) {
        Order order = orderRepository.findById(id).orElse(null);
        if (order == null) {
            return null;
        }

        order.setStatus(status);
        order.setUpdateTime(LocalDateTime.now());
        order = orderRepository.save(order);

        return convertToDto(order);
    }

    @Override
    public void deleteOrder(Long id) {
        orderRepository.deleteById(id);
    }

    @Override
    public void batchDeleteOrders(List<Long> ids) {
        orderRepository.deleteAllById(ids);
    }

    @Override
    public Page<OrderDto> getOrders(Pageable pageable) {
        Page<Order> orders = orderRepository.findAll(pageable);
        return orders.map(this::convertToDto);
    }

    @Override
    public Page<OrderDto> getOrdersByCriteria(String keyword, String status, Long storeId, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        Page<Order> orders = orderRepository.findOrdersByCriteria(keyword, status, storeId, startDate, endDate, pageable);
        return orders.map(this::convertToDto);
    }

    @Override
    public Map<String, Long> getOrderStatusStatistics() {
        List<Object[]> results = orderRepository.getOrderStatusStatistics();
        Map<String, Long> statistics = new HashMap<>();

        for (Object[] result : results) {
            String status = (String) result[0];
            Long count = (Long) result[1];
            statistics.put(status, count);
        }

        return statistics;
    }

    @Override
    public Map<String, Object> getTodayOrderStatistics() {
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        Long orderCount = orderRepository.getTodayOrderCount(today);
        Double salesAmount = orderRepository.getTodaySalesAmount(today);

        Map<String, Object> statistics = new HashMap<>();
        statistics.put("orderCount", orderCount);
        statistics.put("salesAmount", salesAmount != null ? salesAmount : 0.0);

        return statistics;
    }

    @Override
    public byte[] exportOrdersToExcel(String keyword, String status, Long storeId, LocalDateTime startDate, LocalDateTime endDate) {
        // 这里实现Excel导出逻辑，暂时返回空数组
        // 实际项目中可以使用Apache POI库实现
        return new byte[0];
    }

    // 生成订单号
    private String generateOrderNumber() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String datePart = LocalDateTime.now().format(formatter);
        String randomPart = String.format("%04d", new Random().nextInt(10000));
        return "OD" + datePart + randomPart;
    }

    // 转换为实体
    private Order convertToEntity(OrderDto orderDto) {
        Order order = new Order();
        BeanUtils.copyProperties(orderDto, order);

        if (orderDto.getOrderItems() != null) {
            List<OrderItem> orderItems = orderDto.getOrderItems().stream()
                    .map(itemDto -> {
                        OrderItem item = new OrderItem();
                        BeanUtils.copyProperties(itemDto, item);
                        item.setOrder(order);
                        return item;
                    })
                    .collect(Collectors.toList());
            order.setOrderItems(orderItems);
        }

        return order;
    }

    // 转换为DTO
    private OrderDto convertToDto(Order order) {
        OrderDto orderDto = new OrderDto();
        BeanUtils.copyProperties(order, orderDto);

        if (order.getOrderItems() != null) {
            List<OrderItemDto> orderItems = order.getOrderItems().stream()
                    .map(item -> {
                        OrderItemDto itemDto = new OrderItemDto();
                        BeanUtils.copyProperties(item, itemDto);
                        return itemDto;
                    })
                    .collect(Collectors.toList());
            orderDto.setOrderItems(orderItems);
        }

        return orderDto;
    }
}
