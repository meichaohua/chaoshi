package com.example.demo.service.impl;

import com.example.demo.dto.EmployeeDto;
import com.example.demo.entity.Employee;
import com.example.demo.repository.EmployeeRepository;
import com.example.demo.repository.RoleRepository;
import com.example.demo.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final RoleRepository roleRepository;

    @Override
    @Transactional
    public Employee createEmployee(EmployeeDto employeeDto) {
        // 生成员工编号和工号
        if (employeeDto.getEmployeeId() == null || employeeDto.getEmployeeId().isEmpty()) {
            employeeDto.setEmployeeId(generateEmployeeId());
        }
        if (employeeDto.getJobNumber() == null || employeeDto.getJobNumber().isEmpty()) {
            employeeDto.setJobNumber(generateJobNumber());
        }

        // 创建员工实体
        Employee employee = new Employee();
        employee.setEmployeeId(employeeDto.getEmployeeId());
        employee.setName(employeeDto.getName());
        employee.setJobNumber(employeeDto.getJobNumber());
        employee.setPosition(employeeDto.getPosition());
        employee.setPhone(employeeDto.getPhone());
        employee.setDepartment(employeeDto.getDepartment());
        employee.setStatus(employeeDto.getStatus());

        // 设置角色
        if (employeeDto.getRoleId() != null) {
            roleRepository.findById(employeeDto.getRoleId()).ifPresent(employee::setRole);
        }

        return employeeRepository.save(employee);
    }

    @Override
    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Employee not found with id: " + id));
    }

    @Override
    public Employee getEmployeeByEmployeeId(String employeeId) {
        return employeeRepository.findByEmployeeId(employeeId);
    }

    @Override
    @Transactional
    public Employee updateEmployee(Long id, EmployeeDto employeeDto) {
        Employee employee = getEmployeeById(id);

        // 更新员工信息
        employee.setName(employeeDto.getName());
        employee.setPosition(employeeDto.getPosition());
        employee.setPhone(employeeDto.getPhone());
        employee.setDepartment(employeeDto.getDepartment());
        employee.setStatus(employeeDto.getStatus());

        // 更新角色
        if (employeeDto.getRoleId() != null) {
            roleRepository.findById(employeeDto.getRoleId()).ifPresent(employee::setRole);
        }

        return employeeRepository.save(employee);
    }

    @Override
    @Transactional
    public void deleteEmployee(Long id) {
        employeeRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void deleteEmployees(List<Long> ids) {
        employeeRepository.deleteAllById(ids);
    }

    @Override
    @Transactional
    public void batchSetResigned(List<Long> ids) {
        List<Employee> employees = employeeRepository.findAllById(ids);
        employees.forEach(employee -> employee.setStatus("离职"));
        employeeRepository.saveAll(employees);
    }

    @Override
    public Page<Employee> getEmployees(Pageable pageable) {
        return employeeRepository.findAll(pageable);
    }

    @Override
    public Page<Employee> getEmployeesByCriteria(String keyword, String department, String status, Pageable pageable) {
        return employeeRepository.findEmployeesByCriteria(keyword, department, status, pageable);
    }

    @Override
    public String generateEmployeeId() {
        // 生成员工编号：EMP + 年月日 + 4位序号
        String datePrefix = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        String prefix = "EMP" + datePrefix;

        // 查询当天最大的员工编号
        Optional<Employee> maxEmployee = employeeRepository.findAll().stream()
                .filter(e -> e.getEmployeeId().startsWith(prefix))
                .max((e1, e2) -> {
                    String num1 = e1.getEmployeeId().substring(prefix.length());
                    String num2 = e2.getEmployeeId().substring(prefix.length());
                    return Integer.compare(Integer.parseInt(num1), Integer.parseInt(num2));
                });

        int sequence = 1;
        if (maxEmployee.isPresent()) {
            String maxId = maxEmployee.get().getEmployeeId();
            String sequenceStr = maxId.substring(prefix.length());
            sequence = Integer.parseInt(sequenceStr) + 1;
        }

        return prefix + String.format("%04d", sequence);
    }

    @Override
    public String generateJobNumber() {
        // 生成工号：6位数字，从100001开始递增
        Optional<Employee> maxEmployee = employeeRepository.findAll().stream()
                .max((e1, e2) -> {
                    try {
                        int num1 = Integer.parseInt(e1.getJobNumber());
                        int num2 = Integer.parseInt(e2.getJobNumber());
                        return Integer.compare(num1, num2);
                    } catch (NumberFormatException e) {
                        return 0;
                    }
                });

        int sequence = 100001;
        if (maxEmployee.isPresent()) {
            try {
                int maxNum = Integer.parseInt(maxEmployee.get().getJobNumber());
                sequence = maxNum + 1;
            } catch (NumberFormatException e) {
                // 忽略格式错误的工号
            }
        }

        return String.valueOf(sequence);
    }
}
