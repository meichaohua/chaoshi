package com.example.demo.service;

import com.example.demo.dto.ReturnRecordDto;
import com.example.demo.entity.ReturnRecord;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public interface ReturnService {

    // 创建退货记录
    ReturnRecordDto createReturnRecord(ReturnRecordDto returnRecordDto);

    // 根据ID获取退货记录
    ReturnRecordDto getReturnRecordById(Long id);

    // 根据退货单号获取退货记录
    ReturnRecordDto getReturnRecordByReturnNumber(String returnNumber);

    // 更新退货记录
    ReturnRecordDto updateReturnRecord(Long id, ReturnRecordDto returnRecordDto);

    // 审核退货申请
    ReturnRecordDto reviewReturnRecord(Long id, String status, String reviewer, String reviewNote);

    // 删除退货记录
    void deleteReturnRecord(Long id);

    // 批量删除退货记录
    void batchDeleteReturnRecords(List<Long> ids);

    // 分页查询退货记录
    Page<ReturnRecordDto> getReturnRecords(Pageable pageable);

    // 根据条件查询退货记录
    Page<ReturnRecordDto> getReturnRecordsByCriteria(
            String keyword,
            String status,
            LocalDateTime startDate,
            LocalDateTime endDate,
            Pageable pageable);

    // 获取退货状态统计
    Map<String, Long> getReturnStatusStatistics();

    // 获取今日退货统计
    Map<String, Object> getTodayReturnStatistics();

    // 导出退货数据
    byte[] exportReturnRecordsToExcel(
            String keyword,
            String status,
            LocalDateTime startDate,
            LocalDateTime endDate);
}
