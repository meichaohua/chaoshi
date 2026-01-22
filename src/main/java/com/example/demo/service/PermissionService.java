package com.example.demo.service;

import com.example.demo.dto.PermissionDto;
import com.example.demo.entity.Permission;

import java.util.List;

public interface PermissionService {

    // 创建权限
    Permission createPermission(PermissionDto permissionDto);

    // 根据ID获取权限
    Permission getPermissionById(Long id);

    // 根据编码获取权限
    Permission getPermissionByCode(String code);

    // 更新权限
    Permission updatePermission(Long id, PermissionDto permissionDto);

    // 删除权限
    void deletePermission(Long id);

    // 获取所有权限
    List<Permission> getAllPermissions();

    // 根据模块获取权限
    List<Permission> getPermissionsByModule(String module);

    // 批量创建权限
    List<Permission> createPermissions(List<PermissionDto> permissionDtos);
}
