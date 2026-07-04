package com.example.coursemanagement.service;

import com.example.coursemanagement.model.dto.response.NotificationResponse;
import com.example.coursemanagement.model.dto.response.PageData;

public interface NotificationService {
    PageData<NotificationResponse> getMyNotifications(Integer userId, int page, int size);
    void markAsRead(Integer notificationId, Integer userId);
    void createNotification(Integer targetUserId, String message, String type, String targetUrl);
    void deleteNotification(Integer notificationId, Integer userId);
}
