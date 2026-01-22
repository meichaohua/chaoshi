package com.example.demo.controller;

import com.example.demo.dto.ReturnRecordDto;
import com.example.demo.service.ReturnService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/returns")
public class ReturnController {

    @Autowired
    private ReturnService returnService;

    // 创建退货记录
    @PostMapping
    public ResponseEntity<ReturnRecordDto> createReturnRecord(@RequestBody ReturnRecordDto returnRecordDto) {
        ReturnRecordDto createdReturnRecord = returnService.createReturnRecord(returnRecordDto);
        return new ResponseEntity<>(createdReturnRecord, HttpStatus.CREATED);
    }

    // 根据ID获取退货记录
    @GetMapping("/{id}")
    public ResponseEntity<ReturnRecordDto> getReturnRecordById(@PathVariable Long id) {
        ReturnRecordDto returnRecordDto = returnService.getReturnRecordById(id);
        return returnRecordDto != null ?
                new ResponseEntity<>(returnRecordDto, HttpStatus.OK) :
                new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // 根据退货单号获取退货记录
    @GetMapping("/by-number/{returnNumber}")
    public ResponseEntity<ReturnRecordDto> getReturnRecordByReturnNumber(@PathVariable String returnNumber) {
        ReturnRecordDto returnRecordDto = returnService.getReturnRecordByReturnNumber(returnNumber);
        return returnRecordDto != null ?
                new ResponseEntity<>(returnRecordDto, HttpStatus.OK) :
                new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // 更新退货记录
    @PutMapping("/{id}")
    public ResponseEntity<ReturnRecordDto> updateReturnRecord(@PathVariable Long id, @RequestBody ReturnRecordDto returnRecordDto) {
        ReturnRecordDto updatedReturnRecord = returnService.updateReturnRecord(id, returnRecordDto);
        return updatedReturnRecord != null ?
                new ResponseEntity<>(updatedReturnRecord, HttpStatus.OK) :
                new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // 审核退货申请
    @PatchMapping("/{id}/review")
    public ResponseEntity<ReturnRecordDto> reviewReturnRecord(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String reviewer,
            @RequestParam(required = false) String reviewNote) {

        ReturnRecordDto updatedReturnRecord = returnService.reviewReturnRecord(id, status, reviewer, reviewNote);
        return updatedReturnRecord != null ?
                new ResponseEntity<>(updatedReturnRecord, HttpStatus.OK) :
                new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    // 删除退货记录
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReturnRecord(@PathVariable Long id) {
        returnService.deleteReturnRecord(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // 批量删除退货记录
    @DeleteMapping("/batch")
    public ResponseEntity<Void> batchDeleteReturnRecords(@RequestBody List<Long> ids) {
        returnService.batchDeleteReturnRecords(ids);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // 分页查询退货记录
    @GetMapping
    public ResponseEntity<Page<ReturnRecordDto>> getReturnRecords(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createTime") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<ReturnRecordDto> returnRecords = returnService.getReturnRecords(pageable);
        return new ResponseEntity<>(returnRecords, HttpStatus.OK);
    }

    // 根据条件查询退货记录
    @GetMapping("/search")
    public ResponseEntity<Page<ReturnRecordDto>> getReturnRecordsByCriteria(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "createTime") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {

        Sort sort = Sort.by(Sort.Direction.fromString(sortDir), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<ReturnRecordDto> returnRecords = returnService.getReturnRecordsByCriteria(
                keyword, status, startDate, endDate, pageable);
        return new ResponseEntity<>(returnRecords, HttpStatus.OK);
    }

    // 获取退货状态统计
    @GetMapping("/statistics/status")
    public ResponseEntity<Map<String, Long>> getReturnStatusStatistics() {
        Map<String, Long> statistics = returnService.getReturnStatusStatistics();
        return new ResponseEntity<>(statistics, HttpStatus.OK);
    }

    // 获取今日退货统计
    @GetMapping("/statistics/today")
    public ResponseEntity<Map<String, Object>> getTodayReturnStatistics() {
        Map<String, Object> statistics = returnService.getTodayReturnStatistics();
        return new ResponseEntity<>(statistics, HttpStatus.OK);
    }

    // 导出退货数据
    @GetMapping("/export")
    public ResponseEntity<byte[]> exportReturnRecords(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endDate) {

        byte[] excelData = returnService.exportReturnRecordsToExcel(
                keyword, status, startDate, endDate);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentDispositionFormData("attachment", "returns_" + LocalDateTime.now() + ".xlsx");
        headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);

        return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
    }
}
