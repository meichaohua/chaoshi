package com.example.demo.service;

import com.example.demo.dto.EmployeeDto;
import com.example.demo.entity.Employee;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface EmployeeService {

    // 创建员工
    Employee createEmployee(EmployeeDto employeeDto);

    // 根据ID获取员工
    Employee getEmployeeById(Long id);

    // 根据员工编号获取员工
    Employee getEmployeeByEmployeeId(String employeeId);

    // 更新员工
    Employee updateEmployee(Long id, EmployeeDto employeeDto);

    // 删除员工
    void deleteEmployee(Long id);

    // 批量删除员工
    void deleteEmployees(List<Long> ids);

    // 批量设置员工状态为离职
    void batchSetResigned(List<Long> ids);

    // 分页查询员工
    Page<Employee> getEmployees(Pageable pageable);

    // 条件查询员工
    Page<Employee> getEmployeesByCriteria(String keyword, String department, String status, Pageable pageable);

    // 生成员工编号
    String generateEmployeeId();

    // 生成工号
    String generateJobNumber();
}
