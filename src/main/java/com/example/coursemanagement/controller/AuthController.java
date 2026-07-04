package com.example.coursemanagement.controller;

import com.example.coursemanagement.exception.AppException;
import com.example.coursemanagement.exception.ErrorCode;
import com.example.coursemanagement.model.dto.response.ApiResponse;
import com.example.coursemanagement.model.dto.response.AuthResponse;
import com.example.coursemanagement.model.dto.response.UserResponse;
import com.example.coursemanagement.model.dto.resquest.LoginRequest;
import com.example.coursemanagement.model.dto.resquest.RegisterRequest;
import com.example.coursemanagement.repository.UserRepository;
import com.example.coursemanagement.service.AuthService;
import com.example.coursemanagement.service.UserService;
import com.example.coursemanagement.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse data = authService.login(request);
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Đăng nhập thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<UserResponse>> register(@Valid @RequestBody RegisterRequest request) {
        UserResponse data = authService.registerUser(request);
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Đăng ký tài khoản " + request.getUsername() + " thành công",
                data,
                null,
                HttpStatus.CREATED,
                LocalDateTime.now()
        ), HttpStatus.CREATED);
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> getCurrentUser() {
        String username = SecurityUtil.getCurrentUsername();
        if (username == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        Integer currentUserId = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND))
                .getUserId();

        UserResponse data = userService.getUserById(currentUserId);

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Lấy thông tin cá nhân thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout() {
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Đăng xuất thành công",
                null,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }
}
