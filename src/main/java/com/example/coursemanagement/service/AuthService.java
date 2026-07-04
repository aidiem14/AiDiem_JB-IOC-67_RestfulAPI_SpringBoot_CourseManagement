package com.example.coursemanagement.service;

import com.example.coursemanagement.model.dto.response.AuthResponse;
import com.example.coursemanagement.model.dto.response.UserResponse;
import com.example.coursemanagement.model.dto.resquest.LoginRequest;
import com.example.coursemanagement.model.dto.resquest.RegisterRequest;

public interface AuthService {
    UserResponse registerUser(RegisterRequest request);
    AuthResponse login(LoginRequest request);
}
