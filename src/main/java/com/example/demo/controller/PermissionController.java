package com.example.demo.controller;

import com.example.demo.dto.PermissionDto;
import com.example.demo.entity.Permission;
import com.example.demo.service.PermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/permissions")
@RequiredArgsConstructor
public class PermissionController {

    private final PermissionService permissionService;

    // 创建权限
    @PostMapping
    public ResponseEntity<Permission> createPermission(@RequestBody PermissionDto permissionDto) {
        Permission permission = permissionService.createPermission(permissionDto);
        return new ResponseEntity<>(permission, HttpStatus.CREATED);
    }

    // 批量创建权限
    @PostMapping("/batch")
    public ResponseEntity<List<Permission>> createPermissions(@RequestBody List<PermissionDto> permissionDtos) {
        List<Permission> permissions = permissionService.createPermissions(permissionDtos);
        return new ResponseEntity<>(permissions, HttpStatus.CREATED);
    }

    // 获取权限详情
    @GetMapping("/{id}")
    public ResponseEntity<Permission> getPermissionById(@PathVariable Long id) {
        Permission permission = permissionService.getPermissionById(id);
        return new ResponseEntity<>(permission, HttpStatus.OK);
    }

    // 更新权限
    @PutMapping("/{id}")
    public ResponseEntity<Permission> updatePermission(@PathVariable Long id, @RequestBody PermissionDto permissionDto) {
        Permission permission = permissionService.updatePermission(id, permissionDto);
        return new ResponseEntity<>(permission, HttpStatus.OK);
    }

    // 删除权限
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deletePermission(@PathVariable Long id) {
        permissionService.deletePermission(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // 获取所有权限
    @GetMapping
    public ResponseEntity<List<Permission>> getAllPermissions() {
        List<Permission> permissions = permissionService.getAllPermissions();
        return new ResponseEntity<>(permissions, HttpStatus.OK);
    }

    // 根据模块获取权限
    @GetMapping("/module/{module}")
    public ResponseEntity<List<Permission>> getPermissionsByModule(@PathVariable String module) {
        List<Permission> permissions = permissionService.getPermissionsByModule(module);
        return new ResponseEntity<>(permissions, HttpStatus.OK);
    }
}
