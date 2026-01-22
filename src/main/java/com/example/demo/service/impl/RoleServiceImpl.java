package com.example.demo.service.impl;

import com.example.demo.dto.RoleDto;
import com.example.demo.entity.Permission;
import com.example.demo.entity.Role;
import com.example.demo.repository.PermissionRepository;
import com.example.demo.repository.RoleRepository;
import com.example.demo.service.RoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RoleServiceImpl implements RoleService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;

    @Override
    @Transactional
    public Role createRole(RoleDto roleDto) {
        // 检查角色名称是否已存在
        if (roleRepository.findByName(roleDto.getName()) != null) {
            throw new RuntimeException("Role with name " + roleDto.getName() + " already exists");
        }

        // 创建角色
        Role role = new Role();
        role.setName(roleDto.getName());
        role.setDescription(roleDto.getDescription());

        // 分配权限
        if (roleDto.getPermissionIds() != null && !roleDto.getPermissionIds().isEmpty()) {
            List<Permission> permissions = permissionRepository.findAllById(roleDto.getPermissionIds());
            role.setPermissions(permissions);
        }

        return roleRepository.save(role);
    }

    @Override
    public Role getRoleById(Long id) {
        return roleRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Role not found with id: " + id));
    }

    @Override
    public Role getRoleByName(String name) {
        return roleRepository.findByName(name);
    }

    @Override
    @Transactional
    public Role updateRole(Long id, RoleDto roleDto) {
        Role role = getRoleById(id);

        // 更新角色信息
        role.setName(roleDto.getName());
        role.setDescription(roleDto.getDescription());

        // 更新权限
        if (roleDto.getPermissionIds() != null) {
            List<Permission> permissions = permissionRepository.findAllById(roleDto.getPermissionIds());
            role.setPermissions(permissions);
        }

        return roleRepository.save(role);
    }

    @Override
    @Transactional
    public void deleteRole(Long id) {
        roleRepository.deleteById(id);
    }

    @Override
    public Page<Role> getRoles(Pageable pageable) {
        return roleRepository.findAll(pageable);
    }

    @Override
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @Override
    @Transactional
    public Role assignPermissions(Long roleId, List<Long> permissionIds) {
        Role role = getRoleById(roleId);
        List<Permission> permissions = permissionRepository.findAllById(permissionIds);
        role.getPermissions().addAll(permissions);
        return roleRepository.save(role);
    }

    @Override
    @Transactional
    public Role removePermissions(Long roleId, List<Long> permissionIds) {
        Role role = getRoleById(roleId);
        role.getPermissions().removeIf(p -> permissionIds.contains(p.getId()));
        return roleRepository.save(role);
    }
}
