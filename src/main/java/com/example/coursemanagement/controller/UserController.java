package com.example.coursemanagement.controller;

import com.example.coursemanagement.exception.AppException;
import com.example.coursemanagement.exception.ErrorCode;
import com.example.coursemanagement.model.dto.response.ApiResponse;
import com.example.coursemanagement.model.dto.response.PageData;
import com.example.coursemanagement.model.dto.response.UserResponse;
import com.example.coursemanagement.model.dto.resquest.ChangePasswordRequest;
import com.example.coursemanagement.model.dto.resquest.CreateUserAdminRequest;
import com.example.coursemanagement.model.dto.resquest.UpdateRoleRequest;
import com.example.coursemanagement.model.dto.resquest.UpdateUserStatusRequest;
import com.example.coursemanagement.repository.UserRepository;
import com.example.coursemanagement.service.UserService;
import com.example.coursemanagement.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final UserRepository userRepository;

    //Lấy danh sách người dùng
    @GetMapping
    public ResponseEntity<ApiResponse<PageData<UserResponse>>> getAllUsers(
            @RequestParam(required = false) Boolean status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {

        PageData<UserResponse> data = userService.getAllUsers(status, page, size);

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Lấy danh sách người dùng thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    //Lấy chi tiết
    @GetMapping("/{user_id}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserById(@PathVariable("user_id") Integer userId) {
        UserResponse data = userService.getUserById(userId);

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Lấy thông tin người dùng thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    //Tạo tài khoản
    @PostMapping
    public ResponseEntity<ApiResponse<UserResponse>> createUser(@Valid @RequestBody CreateUserAdminRequest request) {
        UserResponse data = null;

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Tạo người dùng " + request.getUsername() + " thành công",
                data,
                null,
                HttpStatus.CREATED,
                LocalDateTime.now()
        ), HttpStatus.CREATED);
    }

    //Cập nhật vai trò
    @PutMapping("/{user_id}/role")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserRole(
            @PathVariable("user_id") Integer userId,
            @Valid @RequestBody UpdateRoleRequest request) {

        String username = SecurityUtil.getCurrentUsername();
        if (username == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        Integer currentAdminId = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND))
                .getUserId();

        UserResponse data = userService.updateUserRole(currentAdminId, userId, request.getRole());

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Cập nhật vai trò thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    //Cập nhật trạng thái
    @PutMapping("/{user_id}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(
            @PathVariable("user_id") Integer userId,
            @Valid @RequestBody UpdateUserStatusRequest request) {

        UserResponse data = userService.updateUserStatus(userId, request.getIsActive());

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Cập nhật trạng thái thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    //Xóa người dùng
    @DeleteMapping("/{user_id}")
    public ResponseEntity<ApiResponse<Void>> deleteUser(@PathVariable("user_id") Integer userId) {
        userService.deleteUser(userId);

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Xóa người dùng thành công",
                null,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    @PutMapping("/change-password")
    public ResponseEntity<ApiResponse<UserResponse>> changePassword(@Valid @RequestBody ChangePasswordRequest request) {
        UserResponse data = userService.changePassword(request);

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Đổi mật khẩu thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

}
