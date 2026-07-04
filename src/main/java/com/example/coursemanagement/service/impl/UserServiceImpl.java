package com.example.coursemanagement.service.impl;

import com.example.coursemanagement.exception.AppException;
import com.example.coursemanagement.exception.ErrorCode;
import com.example.coursemanagement.model.dto.response.PageData;
import com.example.coursemanagement.model.dto.response.UserResponse;
import com.example.coursemanagement.model.dto.resquest.ChangePasswordRequest;
import com.example.coursemanagement.model.entity.Role;
import com.example.coursemanagement.model.entity.User;
import com.example.coursemanagement.repository.UserRepository;
import com.example.coursemanagement.service.UserService;
import com.example.coursemanagement.util.SecurityUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public PageData<UserResponse> getAllUsers(Boolean isActive, int page, int size) {
        Pageable pageable = PageRequest.of(page - 1, size); // Page trong Spring Data JPA bắt đầu từ 0
        Page<User> userPage;

        if (isActive != null) {
            userPage = userRepository.findByIsActive(isActive, pageable);
        } else {
            userPage = userRepository.findAll(pageable);
        }

        List<UserResponse> userResponses = userPage.getContent().stream()
                .map(this::mapToUserResponse)
                .toList();

        return PageData.<UserResponse>builder()
                .items(userResponses)
                .pagination(PageData.PaginationMeta.builder()
                        .currentPage(page)
                        .pageSize(size)
                        .totalPages(userPage.getTotalPages())
                        .totalItems(userPage.getTotalElements())
                        .build())
                .build();
    }

    @Override
    public UserResponse getUserById(Integer userId) {
        User user = findUserOrThrow(userId);
        return mapToUserResponse(user);
    }

    @Override
    @Transactional
    public UserResponse updateUserRole(Integer adminId, Integer targetUserId, Role newRole) {
        User targetUser = findUserOrThrow(targetUserId);

        if (targetUser.getRole() == Role.ADMIN) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        targetUser.setRole(newRole);
        return mapToUserResponse(userRepository.save(targetUser));
    }

    @Override
    @Transactional
    public UserResponse updateUserStatus(Integer userId, Boolean isActive) {
        User user = findUserOrThrow(userId);
        user.setIsActive(isActive);
        return mapToUserResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public void deleteUser(Integer userId) {
        User user = findUserOrThrow(userId);
        userRepository.delete(user);
    }

    private User findUserOrThrow(Integer userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }

    private UserResponse mapToUserResponse(User user) {
        return UserResponse.builder()
                .userId(user.getUserId())
                .username(user.getUsername())
                .email(user.getEmail())
                .fullName(user.getFullName())
                .role(user.getRole())
                .isActive(user.getIsActive())
                .createdAt(user.getCreatedAt())
                .build();
    }

    @Override
    public UserResponse changePassword(ChangePasswordRequest request) {
        String username = SecurityUtil.getCurrentUsername();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        if (!passwordEncoder.matches(request.getOldPassword(), user.getPasswordHash())) {
            throw new AppException(ErrorCode.INVALID_PASSWORD);
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);

        return mapToUserResponse(user);
    }
}
