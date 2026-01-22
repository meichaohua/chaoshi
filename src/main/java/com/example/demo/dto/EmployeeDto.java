package com.example.demo.dto;

import lombok.Data;

@Data
public class EmployeeDto {

    private String employeeId;
    private String name;
    private String jobNumber;
    private String position;
    private String phone;
    private String department;
    private String status;
    private Long roleId;
}
