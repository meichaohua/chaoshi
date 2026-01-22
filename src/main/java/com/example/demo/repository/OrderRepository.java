package com.example.demo.repository;

import com.example.demo.entity.Order;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface OrderRepository extends JpaRepository<Order, Long> {

    // 根据订单号查询订单
    Order findByOrderNumber(String orderNumber);

    // 根据状态查询订单
    Page<Order> findByStatus(String status, Pageable pageable);

    // 根据时间范围查询订单
    Page<Order> findByCreateTimeBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    // 根据门店ID查询订单
    Page<Order> findByStoreId(Long storeId, Pageable pageable);

    // 复杂查询：根据多个条件查询订单
    @Query("SELECT o FROM Order o WHERE " +
            "(:#{#keyword} IS NULL OR o.orderNumber LIKE %:#{#keyword}% OR o.customerName LIKE %:#{#keyword}% OR o.customerPhone LIKE %:#{#keyword}%) AND " +
            "(:#{#status} IS NULL OR o.status = :#{#status}) AND " +
            "(:#{#storeId} IS NULL OR o.storeId = :#{#storeId}) AND " +
            "(:#{#startDate} IS NULL OR o.createTime >= :#{#startDate}) AND " +
            "(:#{#endDate} IS NULL OR o.createTime <= :#{#endDate})")
    Page<Order> findOrdersByCriteria(
            @Param("keyword") String keyword,
            @Param("status") String status,
            @Param("storeId") Long storeId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    // 获取订单状态统计
    @Query("SELECT o.status, COUNT(o) FROM Order o GROUP BY o.status")
    List<Object[]> getOrderStatusStatistics();

    // 获取今日订单数量
    @Query("SELECT COUNT(o) FROM Order o WHERE o.createTime >= :today")
    Long getTodayOrderCount(@Param("today") LocalDateTime today);

    // 获取今日销售额
    @Query("SELECT COALESCE(SUM(o.totalAmount), 0) FROM Order o WHERE o.createTime >= :today")
    Double getTodaySalesAmount(@Param("today") LocalDateTime today);

    // 获取指定日期的总销售额
    @Query(value = "SELECT COALESCE(SUM(total_amount), 0) FROM orders WHERE DATE(create_time) = :date AND (:storeId IS NULL OR store_id = :storeId)",
            nativeQuery = true)
    BigDecimal getTotalSalesByDate(@Param("date") LocalDate date, @Param("storeId") String storeId);

    // 获取指定日期的订单数量
    @Query(value = "SELECT COUNT(*) FROM orders WHERE DATE(create_time) = :date AND (:storeId IS NULL OR store_id = :storeId)",
            nativeQuery = true)
    Integer getOrderCountByDate(@Param("date") LocalDate date, @Param("storeId") String storeId);

    // 获取指定日期的超时订单数量
    @Query(value = "SELECT COUNT(*) FROM orders WHERE DATE(create_time) = :date AND status = 'timeout' AND (:storeId IS NULL OR store_id = :storeId)",
            nativeQuery = true)
    Integer getTimeoutOrderCountByDate(@Param("date") LocalDate date, @Param("storeId") String storeId);
}
