package com.example.demo.service.impl;

import com.example.demo.dto.PermissionDto;
import com.example.demo.entity.Permission;
import com.example.demo.repository.PermissionRepository;
import com.example.demo.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PermissionServiceImpl implements PermissionService {

    private final PermissionRepository permissionRepository;

    @Override
    @Transactional
    public Permission createPermission(PermissionDto permissionDto) {
        // 检查权限编码是否已存在
        if (permissionRepository.findByCode(permissionDto.getCode()) != null) {
            throw new RuntimeException("Permission with code " + permissionDto.getCode() + " already exists");
        }

        // 创建权限
        Permission permission = new Permission();
        permission.setName(permissionDto.getName());
        permission.setDescription(permissionDto.getDescription());
        permission.setModule(permissionDto.getModule());
        permission.setCode(permissionDto.getCode());

        return permissionRepository.save(permission);
    }

    @Override
    public Permission getPermissionById(Long id) {
        return permissionRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Permission not found with id: " + id));
    }

    @Override
    public Permission getPermissionByCode(String code) {
        return permissionRepository.findByCode(code);
    }

    @Override
    @Transactional
    public Permission updatePermission(Long id, PermissionDto permissionDto) {
        Permission permission = getPermissionById(id);

        // 更新权限信息
        permission.setName(permissionDto.getName());
        permission.setDescription(permissionDto.getDescription());
        permission.setModule(permissionDto.getModule());
        permission.setCode(permissionDto.getCode());

        return permissionRepository.save(permission);
    }

    @Override
    @Transactional
    public void deletePermission(Long id) {
        permissionRepository.deleteById(id);
    }

    @Override
    public List<Permission> getAllPermissions() {
        return permissionRepository.findAll();
    }

    @Override
    public List<Permission> getPermissionsByModule(String module) {
        return permissionRepository.findByModule(module);
    }

    @Override
    @Transactional
    public List<Permission> createPermissions(List<PermissionDto> permissionDtos) {
        return permissionDtos.stream()
                .map(this::createPermission)
                .collect(Collectors.toList());
    }
}
