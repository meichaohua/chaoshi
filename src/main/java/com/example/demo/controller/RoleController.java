package com.example.demo.controller;

import com.example.demo.dto.RoleDto;
import com.example.demo.entity.Role;
import com.example.demo.service.RoleService;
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
@RequestMapping("/api/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    // 创建角色
    @PostMapping
    public ResponseEntity<Role> createRole(@RequestBody RoleDto roleDto) {
        Role role = roleService.createRole(roleDto);
        return new ResponseEntity<>(role, HttpStatus.CREATED);
    }

    // 获取角色详情
    @GetMapping("/{id}")
    public ResponseEntity<Role> getRoleById(@PathVariable Long id) {
        Role role = roleService.getRoleById(id);
        return new ResponseEntity<>(role, HttpStatus.OK);
    }

    // 更新角色
    @PutMapping("/{id}")
    public ResponseEntity<Role> updateRole(@PathVariable Long id, @RequestBody RoleDto roleDto) {
        Role role = roleService.updateRole(id, roleDto);
        return new ResponseEntity<>(role, HttpStatus.OK);
    }

    // 删除角色
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteRole(@PathVariable Long id) {
        roleService.deleteRole(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    // 分页查询角色
    @GetMapping
    public ResponseEntity<Page<Role>> getRoles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = Sort.by(Sort.Direction.fromString(direction), sortBy);
        Pageable pageable = PageRequest.of(page, size, sort);

        Page<Role> roles = roleService.getRoles(pageable);
        return new ResponseEntity<>(roles, HttpStatus.OK);
    }

    // 获取所有角色
    @GetMapping("/all")
    public ResponseEntity<List<Role>> getAllRoles() {
        List<Role> roles = roleService.getAllRoles();
        return new ResponseEntity<>(roles, HttpStatus.OK);
    }

    // 为角色分配权限
    @PostMapping("/{id}/permissions")
    public ResponseEntity<Role> assignPermissions(@PathVariable Long id, @RequestBody List<Long> permissionIds) {
        Role role = roleService.assignPermissions(id, permissionIds);
        return new ResponseEntity<>(role, HttpStatus.OK);
    }

    // 从角色移除权限
    @DeleteMapping("/{id}/permissions")
    public ResponseEntity<Role> removePermissions(@PathVariable Long id, @RequestBody List<Long> permissionIds) {
        Role role = roleService.removePermissions(id, permissionIds);
        return new ResponseEntity<>(role, HttpStatus.OK);
    }
}
