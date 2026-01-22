package com.example.demo.service;

import com.example.demo.dto.RoleDto;
import com.example.demo.entity.Role;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface RoleService {

    // 创建角色
    Role createRole(RoleDto roleDto);

    // 根据ID获取角色
    Role getRoleById(Long id);

    // 根据名称获取角色
    Role getRoleByName(String name);

    // 更新角色
    Role updateRole(Long id, RoleDto roleDto);

    // 删除角色
    void deleteRole(Long id);

    // 分页查询角色
    Page<Role> getRoles(Pageable pageable);

    // 获取所有角色
    List<Role> getAllRoles();

    // 为角色分配权限
    Role assignPermissions(Long roleId, List<Long> permissionIds);

    // 从角色移除权限
    Role removePermissions(Long roleId, List<Long> permissionIds);
}
