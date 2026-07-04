package com.example.coursemanagement.service.impl;

import com.example.coursemanagement.model.dto.response.NotificationResponse;
import com.example.coursemanagement.model.dto.response.PageData;
import com.example.coursemanagement.exception.AppException;
import com.example.coursemanagement.exception.ErrorCode;
import com.example.coursemanagement.model.entity.Notification;
import com.example.coursemanagement.model.entity.User;
import com.example.coursemanagement.repository.NotificationRepository;
import com.example.coursemanagement.repository.UserRepository;
import com.example.coursemanagement.service.NotificationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    @Override
    public PageData<NotificationResponse> getMyNotifications(Integer userId, int page, int size) {
        Page<Notification> notiPage = notificationRepository.findByUser_UserIdOrderByCreatedAtDesc(userId, PageRequest.of(page - 1, size));
        List<NotificationResponse> items = notiPage.getContent().stream().map(this::mapToResponse).toList();

        return PageData.<NotificationResponse>builder()
                .items(items)
                .pagination(PageData.PaginationMeta.builder()
                        .currentPage(page)
                        .pageSize(size)
                        .totalPages(notiPage.getTotalPages())
                        .totalItems(notiPage.getTotalElements())
                        .build())
                .build();
    }

    @Override
    @Transactional
    public void markAsRead(Integer notificationId, Integer userId) {
        Notification noti = notificationRepository.findById(notificationId).orElseThrow(() -> new AppException(ErrorCode.VALIDATION_ERROR));
        if (!noti.getUser().getUserId().equals(userId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        noti.setIsRead(true);
        notificationRepository.save(noti);
    }

    @Override
    public void createNotification(Integer targetUserId, String message, String type, String targetUrl) {
        User user = userRepository.findById(targetUserId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
        Notification noti = Notification.builder()
                .user(user)
                .message(message)
                .type(type)
                .targetUrl(targetUrl)
                .isRead(false)
                .build();
        notificationRepository.save(noti);
    }

    @Override
    public void deleteNotification(Integer notificationId, Integer userId) {
        Notification noti = notificationRepository.findById(notificationId).orElseThrow(() -> new AppException(ErrorCode.VALIDATION_ERROR));
        notificationRepository.delete(noti);
    }

    private NotificationResponse mapToResponse(Notification n) {
        return NotificationResponse.builder()
                .notificationId(n.getNotificationId())
                .message(n.getMessage())
                .type(n.getType())
                .targetUrl(n.getTargetUrl())
                .isRead(n.getIsRead())
                .createdAt(n.getCreatedAt())
                .build();
    }
}
