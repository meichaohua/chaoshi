package com.example.demo.controller;

import com.example.demo.entity.OperationLog;
import com.example.demo.service.OperationLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 操作日志Controller
 */
@RestController
@RequestMapping("/api/settings/logs")
@RequiredArgsConstructor
public class OperationLogController {

    private final OperationLogService operationLogService;

    /**
     * 分页获取操作日志
     */
    @GetMapping
    public ResponseEntity<Page<OperationLog>> getOperationLogs(Pageable pageable) {
        return ResponseEntity.ok(operationLogService.getOperationLogs(pageable));
    }

    /**
     * 根据操作类型获取日志
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<Page<OperationLog>> getOperationLogsByType(@PathVariable String type, Pageable pageable) {
        return ResponseEntity.ok(operationLogService.getOperationLogsByType(type, pageable));
    }

    /**
     * 根据操作人获取日志
     */
    @GetMapping("/operator/{operator}")
    public ResponseEntity<Page<OperationLog>> getOperationLogsByOperator(@PathVariable String operator, Pageable pageable) {
        return ResponseEntity.ok(operationLogService.getOperationLogsByOperator(operator, pageable));
    }

    /**
     * 根据时间范围获取日志
     */
    @GetMapping("/time-range")
    public ResponseEntity<Page<OperationLog>> getOperationLogsByTimeRange(
            @RequestParam LocalDateTime start,
            @RequestParam LocalDateTime end,
            Pageable pageable) {
        return ResponseEntity.ok(operationLogService.getOperationLogsByTimeRange(start, end, pageable));
    }

    /**
     * 多条件查询日志
     */
    @GetMapping("/search")
    public ResponseEntity<Page<OperationLog>> searchOperationLogs(
            @RequestParam(required = false) String operator,
            @RequestParam(required = false) String operationType,
            @RequestParam(required = false) LocalDateTime startTime,
            @RequestParam(required = false) LocalDateTime endTime,
            Pageable pageable) {
        return ResponseEntity.ok(operationLogService.getOperationLogsByCriteria(
                operator, operationType, startTime, endTime, pageable));
    }

    /**
     * 获取最近的操作日志
     */
    @GetMapping("/recent")
    public ResponseEntity<List<OperationLog>> getRecentOperationLogs(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(operationLogService.getRecentOperationLogs(limit));
    }

    /**
     * 根据ID获取日志详情
     */
    @GetMapping("/{id}")
    public ResponseEntity<OperationLog> getOperationLogById(@PathVariable Long id) {
        return ResponseEntity.ok(operationLogService.getOperationLogById(id));
    }
}