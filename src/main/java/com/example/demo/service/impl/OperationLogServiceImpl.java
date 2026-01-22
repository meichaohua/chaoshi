package com.example.demo.service.impl;

import com.example.demo.entity.OperationLog;
import com.example.demo.repository.OperationLogRepository;
import com.example.demo.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志服务实现
 */
@Service
@RequiredArgsConstructor
public class OperationLogServiceImpl implements OperationLogService {

    private final OperationLogRepository operationLogRepository;

    @Override
    @Transactional
    public void logOperation(String operator, String role, String operationType, 
                           String detail, String ipAddress, String userAgent, String status) {
        OperationLog log = new OperationLog();
        log.setOperator(operator);
        log.setRole(role);
        log.setOperationType(operationType);
        log.setDetail(detail);
        log.setIpAddress(ipAddress);
        log.setUserAgent(userAgent);
        log.setStatus(status);
        operationLogRepository.save(log);
    }

    @Override
    public Page<OperationLog> getOperationLogs(Pageable pageable) {
        return operationLogRepository.findAll(pageable);
    }

    @Override
    public Page<OperationLog> getOperationLogsByType(String operationType, Pageable pageable) {
        return operationLogRepository.findByOperationType(operationType, pageable);
    }

    @Override
    public Page<OperationLog> getOperationLogsByOperator(String operator, Pageable pageable) {
        return operationLogRepository.findByOperatorContaining(operator, pageable);
    }

    @Override
    public Page<OperationLog> getOperationLogsByTimeRange(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        return operationLogRepository.findByCreatedAtBetween(start, end, pageable);
    }

    @Override
    public Page<OperationLog> getOperationLogsByCriteria(String operator, String operationType, 
                                                       LocalDateTime start, LocalDateTime end, Pageable pageable) {
        return operationLogRepository.findLogsByCriteria(operator, operationType, start, end, pageable);
    }

    @Override
    public List<OperationLog> getRecentOperationLogs(int limit) {
        return operationLogRepository.findTop10ByOrderByCreatedAtDesc();
    }

    @Override
    public OperationLog getOperationLogById(Long id) {
        return operationLogRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("操作日志不存在"));
    }
}