package com.example.coursemanagement.service;

import com.example.coursemanagement.model.dto.response.PageData;
import com.example.coursemanagement.model.dto.response.UserResponse;
import com.example.coursemanagement.model.dto.resquest.ChangePasswordRequest;
import com.example.coursemanagement.model.entity.Role;

public interface UserService {
    PageData<UserResponse> getAllUsers(Boolean isActive, int page, int size);
    UserResponse getUserById(Integer userId);
    UserResponse updateUserRole(Integer adminId, Integer targetUserId, Role newRole);
    UserResponse updateUserStatus(Integer userId, Boolean isActive);
    void deleteUser(Integer userId);
    UserResponse changePassword(ChangePasswordRequest request);
}
