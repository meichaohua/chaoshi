package com.example.demo.repository;

import com.example.demo.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PermissionRepository extends JpaRepository<Permission, Long> {

    // 根据权限编码查询
    Permission findByCode(String code);

    // 根据模块查询权限
    List<Permission> findByModule(String module);
}
