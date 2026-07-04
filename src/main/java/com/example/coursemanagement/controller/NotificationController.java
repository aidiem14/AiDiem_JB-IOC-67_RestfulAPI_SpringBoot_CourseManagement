package com.example.coursemanagement.controller;

import com.example.coursemanagement.model.dto.response.ApiResponse;
import com.example.coursemanagement.model.dto.response.NotificationResponse;
import com.example.coursemanagement.model.dto.response.PageData;
import com.example.coursemanagement.model.dto.resquest.NotificationRequest;
import com.example.coursemanagement.service.NotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {
    private final NotificationService notificationService;

    //Danh sách
    @GetMapping
    public ResponseEntity<ApiResponse<PageData<NotificationResponse>>> getMyNotifications(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Integer currentUserId = 1;
        PageData<NotificationResponse> data = notificationService.getMyNotifications(currentUserId, page, size);

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Lấy danh sách thông báo thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    //Tạo thông báo
    @PostMapping
    public ResponseEntity<ApiResponse<Void>> createNotification(@Valid @RequestBody NotificationRequest request) {
        notificationService.createNotification(request.getTargetUserId(), request.getMessage(), request.getType(), request.getTargetUrl());

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Tạo thông báo thành công",
                null,
                null,
                HttpStatus.CREATED,
                LocalDateTime.now()
        ), HttpStatus.CREATED);
    }

    //Đánh dấu đã đọc
    @PutMapping("/{notification_id}/read")
    public ResponseEntity<ApiResponse<Void>> markAsRead(@PathVariable("notification_id") Integer notificationId) {
        Integer currentUserId = 1;
        notificationService.markAsRead(notificationId, currentUserId);

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Đánh dấu đã đọc thành công",
                null,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    //Xóa
    @DeleteMapping("/{notification_id}")
    public ResponseEntity<ApiResponse<Void>> deleteNotification(@PathVariable("notification_id") Integer notificationId) {
        Integer currentUserId = 1;
        notificationService.deleteNotification(notificationId, currentUserId);

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Xóa thông báo thành công",
                null,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }
}
