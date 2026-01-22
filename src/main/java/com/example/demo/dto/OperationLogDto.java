package com.example.demo.dto;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作日志DTO
 */
@Data
public class OperationLogDto {
    private Long id;
    private String operator;
    private String role;
    private String operationType;
    private String detail;
    private String ipAddress;
    private String userAgent;
    private String status;
    private LocalDateTime createdAt;
}