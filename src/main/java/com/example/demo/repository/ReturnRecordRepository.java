package com.example.demo.repository;

import com.example.demo.entity.ReturnRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface ReturnRecordRepository extends JpaRepository<ReturnRecord, Long> {

    // 根据退货单号查询退货记录
    ReturnRecord findByReturnNumber(String returnNumber);

    // 根据原订单号查询退货记录
    List<ReturnRecord> findByOriginalOrderNumber(String originalOrderNumber);

    // 根据状态查询退货记录
    Page<ReturnRecord> findByStatus(String status, Pageable pageable);

    // 根据时间范围查询退货记录
    Page<ReturnRecord> findByCreateTimeBetween(LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    // 复杂查询：根据多个条件查询退货记录
    @Query("SELECT r FROM ReturnRecord r WHERE " +
            "(:#{#keyword} IS NULL OR r.returnNumber LIKE %:#{#keyword}% OR r.originalOrderNumber LIKE %:#{#keyword}% OR r.customerName LIKE %:#{#keyword}% OR r.customerPhone LIKE %:#{#keyword}%) AND " +
            "(:#{#status} IS NULL OR r.status = :#{#status}) AND " +
            "(:#{#startDate} IS NULL OR r.createTime >= :#{#startDate}) AND " +
            "(:#{#endDate} IS NULL OR r.createTime <= :#{#endDate})")
    Page<ReturnRecord> findReturnRecordsByCriteria(
            @Param("keyword") String keyword,
            @Param("status") String status,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            Pageable pageable);

    // 获取退货状态统计
    @Query("SELECT r.status, COUNT(r) FROM ReturnRecord r GROUP BY r.status")
    List<Object[]> getReturnStatusStatistics();

    // 获取今日退货数量
    @Query("SELECT COUNT(r) FROM ReturnRecord r WHERE r.createTime >= :today")
    Long getTodayReturnCount(@Param("today") LocalDateTime today);

    // 获取今日退款金额
    @Query("SELECT COALESCE(SUM(r.refundAmount), 0) FROM ReturnRecord r WHERE r.createTime >= :today")
    Double getTodayRefundAmount(@Param("today") LocalDateTime today);
}
