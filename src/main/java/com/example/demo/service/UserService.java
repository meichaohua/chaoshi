package com.example.demo.service;

import com.example.demo.dto.AuthRequest;
import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.UserDto;

public interface UserService {
    AuthResponse login(AuthRequest authRequest);
    UserDto getCurrentUser(Long userId);
    boolean validateToken(String token);
    void changePassword(String username, String oldPassword, String newPassword);
}