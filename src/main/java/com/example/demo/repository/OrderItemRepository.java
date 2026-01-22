package com.example.demo.repository;

import com.example.demo.entity.OrderItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;

public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    @Query(value = "SELECT p.id, p.name, SUM(oi.quantity) as salesQuantity, SUM(oi.price * oi.quantity) as salesAmount, " +
            "(SUM(oi.price * oi.quantity) / (SELECT SUM(oi2.price * oi2.quantity) FROM order_items oi2 JOIN orders o2 ON oi2.order_id = o2.id WHERE o2.created_at BETWEEN :startDate AND :endDate)) * 100 as salesPercentage, " +
            "c.name as category " +
            "FROM order_items oi " +
            "JOIN orders o ON oi.order_id = o.id " +
            "JOIN products p ON oi.product_id = p.id " +
            "LEFT JOIN categories c ON p.category_id = c.id " +
            "WHERE o.created_at BETWEEN :startDate AND :endDate " +
            "AND (:category IS NULL OR c.name = :category) " +
            "GROUP BY p.id, p.name, c.name " +
            "ORDER BY salesAmount DESC",
            nativeQuery = true)
    Page<Object[]> getTopSellingProducts(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate,
            @Param("category") String category,
            Pageable pageable);

    @Query(value = "SELECT p.id, p.name, SUM(oi.quantity) as salesQuantity, SUM(oi.price * oi.quantity) as salesAmount, " +
            "c.name as category " +
            "FROM order_items oi " +
            "JOIN orders o ON oi.order_id = o.id " +
            "JOIN products p ON oi.product_id = p.id " +
            "LEFT JOIN categories c ON p.category_id = c.id " +
            "WHERE o.created_at BETWEEN :date AND :date " +
            "AND (:storeId IS NULL OR o.store_id = :storeId) " +
            "GROUP BY p.id, p.name, c.name " +
            "ORDER BY salesAmount DESC",
            nativeQuery = true)
    Page<Object[]> getTopSellingProductsByDate(
            @Param("date") LocalDate date,
            @Param("storeId") String storeId,
            Pageable pageable);
}