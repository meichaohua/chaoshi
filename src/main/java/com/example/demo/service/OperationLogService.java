package com.example.demo.service;

import com.example.demo.entity.OperationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志服务接口
 */
public interface OperationLogService {
    /**
     * 记录操作日志
     */
    void logOperation(String operator, String role, String operationType, 
                     String detail, String ipAddress, String userAgent, String status);

    /**
     * 分页获取操作日志
     */
    Page<OperationLog> getOperationLogs(Pageable pageable);

    /**
     * 根据操作类型获取日志
     */
    Page<OperationLog> getOperationLogsByType(String operationType, Pageable pageable);

    /**
     * 根据操作人获取日志
     */
    Page<OperationLog> getOperationLogsByOperator(String operator, Pageable pageable);

    /**
     * 根据时间范围获取日志
     */
    Page<OperationLog> getOperationLogsByTimeRange(LocalDateTime start, LocalDateTime end, Pageable pageable);

    /**
     * 多条件查询日志
     */
    Page<OperationLog> getOperationLogsByCriteria(String operator, String operationType, 
                                                  LocalDateTime start, LocalDateTime end, Pageable pageable);

    /**
     * 获取最近的操作日志
     */
    List<OperationLog> getRecentOperationLogs(int limit);

    /**
     * 根据ID获取日志详情
     */
    OperationLog getOperationLogById(Long id);
}