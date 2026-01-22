package com.example.demo.controller;

import com.example.demo.entity.User;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/init")
@CrossOrigin(origins = "*")
public class InitController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/setup-admin")
    public ResponseEntity<String> setupAdminUser() {
        // 检查是否已存在管理员用户
        if (userRepository.findByUsername("admin").isPresent()) {
            return ResponseEntity.ok("管理员用户已存在");
        }

        // 创建管理员用户
        User adminUser = new User();
        adminUser.setUsername("admin");
        adminUser.setPassword(passwordEncoder.encode("admin123")); // 初始密码
        adminUser.setRealName("系统管理员");
        adminUser.setRole("ADMIN");

        userRepository.save(adminUser);

        return ResponseEntity.ok("管理员用户创建成功");
    }
}