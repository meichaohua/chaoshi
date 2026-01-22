package com.example.demo.dto;

import lombok.Data;

import java.util.List;

@Data
public class RoleDto {

    private String name;
    private String description;
    private List<Long> permissionIds;
}
