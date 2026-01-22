package com.example.demo.repository;

import com.example.demo.entity.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志Repository
 */
@Repository
public interface OperationLogRepository extends JpaRepository<OperationLog, Long> {
    /**
     * 分页查询操作日志
     */
    Page<OperationLog> findAll(Pageable pageable);

    /**
     * 根据操作类型查询日志
     */
    Page<OperationLog> findByOperationType(String operationType, Pageable pageable);

    /**
     * 根据操作人查询日志
     */
    Page<OperationLog> findByOperatorContaining(String operator, Pageable pageable);

    /**
     * 根据时间范围查询日志
     */
    Page<OperationLog> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end, Pageable pageable);

    /**
     * 多条件查询日志
     */
    @Query("SELECT l FROM OperationLog l WHERE " +
            "(:#{#operator} IS NULL OR l.operator LIKE %:#{#operator}%) AND " +
            "(:#{#operationType} IS NULL OR l.operationType = :#{#operationType}) AND " +
            "(:#{#startTime} IS NULL OR l.createdAt >= :#{#startTime}) AND " +
            "(:#{#endTime} IS NULL OR l.createdAt <= :#{#endTime})")
    Page<OperationLog> findLogsByCriteria(
            @Param("operator") String operator,
            @Param("operationType") String operationType,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime,
            Pageable pageable);

    /**
     * 查询最近的操作日志
     */
    List<OperationLog> findTop10ByOrderByCreatedAtDesc();
}