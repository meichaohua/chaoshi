package com.example.demo.service.impl;

import com.example.demo.dto.ReturnRecordDto;
import com.example.demo.dto.ReturnItemDto;
import com.example.demo.entity.ReturnRecord;
import com.example.demo.entity.ReturnItem;
import com.example.demo.repository.ReturnRecordRepository;
import com.example.demo.service.ReturnService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class ReturnServiceImpl implements ReturnService {

    @Autowired
    private ReturnRecordRepository returnRecordRepository;

    @Override
    public ReturnRecordDto createReturnRecord(ReturnRecordDto returnRecordDto) {
        // 生成退货单号
        String returnNumber = generateReturnNumber();
        returnRecordDto.setReturnNumber(returnNumber);
        returnRecordDto.setStatus("待审核");
        returnRecordDto.setCreateTime(LocalDateTime.now());
        returnRecordDto.setUpdateTime(LocalDateTime.now());

        // 计算退款金额
        if (returnRecordDto.getReturnItems() != null && !returnRecordDto.getReturnItems().isEmpty()) {
            BigDecimal refundAmount = BigDecimal.ZERO;

            for (ReturnItemDto itemDto : returnRecordDto.getReturnItems()) {
                refundAmount = refundAmount.add(itemDto.getRefundAmount());
            }

            returnRecordDto.setRefundAmount(refundAmount);
        }

        // 转换为实体并保存
        ReturnRecord returnRecord = convertToEntity(returnRecordDto);
        returnRecord = returnRecordRepository.save(returnRecord);

        return convertToDto(returnRecord);
    }

    @Override
    public ReturnRecordDto getReturnRecordById(Long id) {
        ReturnRecord returnRecord = returnRecordRepository.findById(id).orElse(null);
        return returnRecord != null ? convertToDto(returnRecord) : null;
    }

    @Override
    public ReturnRecordDto getReturnRecordByReturnNumber(String returnNumber) {
        ReturnRecord returnRecord = returnRecordRepository.findByReturnNumber(returnNumber);
        return returnRecord != null ? convertToDto(returnRecord) : null;
    }

    @Override
    public ReturnRecordDto updateReturnRecord(Long id, ReturnRecordDto returnRecordDto) {
        ReturnRecord returnRecord = returnRecordRepository.findById(id).orElse(null);
        if (returnRecord == null) {
            return null;
        }

        // 更新退货记录信息
        BeanUtils.copyProperties(returnRecordDto, returnRecord, "id", "returnNumber", "createTime");
        returnRecord.setUpdateTime(LocalDateTime.now());

        // 保存更新
        returnRecord = returnRecordRepository.save(returnRecord);
        return convertToDto(returnRecord);
    }

    @Override
    public ReturnRecordDto reviewReturnRecord(Long id, String status, String reviewer, String reviewNote) {
        ReturnRecord returnRecord = returnRecordRepository.findById(id).orElse(null);
        if (returnRecord == null) {
            return null;
        }

        returnRecord.setStatus(status);
        returnRecord.setReviewer(reviewer);
        returnRecord.setReviewNote(reviewNote);
        returnRecord.setUpdateTime(LocalDateTime.now());
        returnRecord = returnRecordRepository.save(returnRecord);

        return convertToDto(returnRecord);
    }

    @Override
    public void deleteReturnRecord(Long id) {
        returnRecordRepository.deleteById(id);
    }

    @Override
    public void batchDeleteReturnRecords(List<Long> ids) {
        returnRecordRepository.deleteAllById(ids);
    }

    @Override
    public Page<ReturnRecordDto> getReturnRecords(Pageable pageable) {
        Page<ReturnRecord> returnRecords = returnRecordRepository.findAll(pageable);
        return returnRecords.map(this::convertToDto);
    }

    @Override
    public Page<ReturnRecordDto> getReturnRecordsByCriteria(String keyword, String status, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable) {
        Page<ReturnRecord> returnRecords = returnRecordRepository.findReturnRecordsByCriteria(keyword, status, startDate, endDate, pageable);
        return returnRecords.map(this::convertToDto);
    }

    @Override
    public Map<String, Long> getReturnStatusStatistics() {
        List<Object[]> results = returnRecordRepository.getReturnStatusStatistics();
        Map<String, Long> statistics = new HashMap<>();

        for (Object[] result : results) {
            String status = (String) result[0];
            Long count = (Long) result[1];
            statistics.put(status, count);
        }

        return statistics;
    }

    @Override
    public Map<String, Object> getTodayReturnStatistics() {
        LocalDateTime today = LocalDateTime.now().withHour(0).withMinute(0).withSecond(0).withNano(0);
        Long returnCount = returnRecordRepository.getTodayReturnCount(today);
        Double refundAmount = returnRecordRepository.getTodayRefundAmount(today);

        Map<String, Object> statistics = new HashMap<>();
        statistics.put("returnCount", returnCount);
        statistics.put("refundAmount", refundAmount != null ? refundAmount : 0.0);

        return statistics;
    }

    @Override
    public byte[] exportReturnRecordsToExcel(String keyword, String status, LocalDateTime startDate, LocalDateTime endDate) {
        // 这里实现Excel导出逻辑，暂时返回空数组
        // 实际项目中可以使用Apache POI库实现
        return new byte[0];
    }

    // 生成退货单号
    private String generateReturnNumber() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyyMMdd");
        String datePart = LocalDateTime.now().format(formatter);
        String randomPart = String.format("%04d", new Random().nextInt(10000));
        return "RT" + datePart + randomPart;
    }

    // 转换为实体
    private ReturnRecord convertToEntity(ReturnRecordDto returnRecordDto) {
        ReturnRecord returnRecord = new ReturnRecord();
        BeanUtils.copyProperties(returnRecordDto, returnRecord);

        if (returnRecordDto.getReturnItems() != null) {
            List<ReturnItem> returnItems = returnRecordDto.getReturnItems().stream()
                    .map(itemDto -> {
                        ReturnItem item = new ReturnItem();
                        BeanUtils.copyProperties(itemDto, item);
                        item.setReturnRecord(returnRecord);
                        return item;
                    })
                    .collect(Collectors.toList());
            returnRecord.setReturnItems(returnItems);
        }

        return returnRecord;
    }

    // 转换为DTO
    private ReturnRecordDto convertToDto(ReturnRecord returnRecord) {
        ReturnRecordDto returnRecordDto = new ReturnRecordDto();
        BeanUtils.copyProperties(returnRecord, returnRecordDto);

        if (returnRecord.getReturnItems() != null) {
            List<ReturnItemDto> returnItems = returnRecord.getReturnItems().stream()
                    .map(item -> {
                        ReturnItemDto itemDto = new ReturnItemDto();
                        BeanUtils.copyProperties(item, itemDto);
                        return itemDto;
                    })
                    .collect(Collectors.toList());
            returnRecordDto.setReturnItems(returnItems);
        }

        return returnRecordDto;
    }
}
