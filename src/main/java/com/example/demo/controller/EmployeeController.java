package com.example.demo.controller;

import com.example.demo.dto.EmployeeDto;
import com.example.demo.entity.Employee;
import com.example.demo.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/employees")
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;

    // 创建员工
    @PostMapping
    public ResponseEntity<Employee> createEmployee(@RequestBody EmployeeDto employeeDto) {
        Employee employee = employeeService.createEmployee(employeeDto);
        return new ResponseEntity<>(employee, HttpStatus.CREATED);
    }

    // 获取员工详情
    @GetMapping("/{id}")
    public ResponseEntity<Employee> getEmployeeById(@PathVariable Long id) {
        Employee employee = employeeService.getEmployeeById(id);
        return new ResponseEntity<>(employee, HttpStatus.OK);
    }

    // 更新员工
    @PutMapping("/{id}")
    public ResponseEntity<Employee> updateEmployee(@PathVariable Long id, @RequestBody EmployeeDto employeeDto) {
        Employee employee = employeeService.updateEmployee(id, employeeDto);
        return new ResponseEntity<>(employee, HttpStatus.OK);
    }

    // 删除员工
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEmployee(@PathVariable Long id) {
        employeeService.deleteEmployee(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // 批量删除员工
    @DeleteMapping("/batch")
    public ResponseEntity<Void> deleteEmployees(@RequestBody List<Long> ids) {
        employeeService.deleteEmployees(ids);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // 批量设置为离职
    @PatchMapping("/batch/resigned")
    public ResponseEntity<Void> batchSetResigned(@RequestBody List<Long> ids) {
        employeeService.batchSetResigned(ids);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // 分页查询员工
    @GetMapping
    public ResponseEntity<Page<Employee>> getEmployees(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String status) {

        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Employee> employees;
        if (keyword != null || department != null || status != null) {
            employees = employeeService.getEmployeesByCriteria(keyword, department, status, pageable);
        } else {
            employees = employeeService.getEmployees(pageable);
        }

        return new ResponseEntity<>(employees, HttpStatus.OK);
    }

    // 生成员工编号
    @GetMapping("/generate-id")
    public ResponseEntity<String> generateEmployeeId() {
        String employeeId = employeeService.generateEmployeeId();
        return new ResponseEntity<>(employeeId, HttpStatus.OK);
    }

    // 生成工号
    @GetMapping("/generate-job-number")
    public ResponseEntity<String> generateJobNumber() {
        String jobNumber = employeeService.generateJobNumber();
        return new ResponseEntity<>(jobNumber, HttpStatus.OK);
    }
}
