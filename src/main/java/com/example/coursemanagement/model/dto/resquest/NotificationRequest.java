package com.example.coursemanagement.model.dto.resquest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class NotificationRequest {
    @NotNull(message = "ID người nhận không được để trống")
    private Integer targetUserId;
    @NotBlank(message = "Nội dung thông báo không được để trống")
    private String message;
    private String type;
    private String targetUrl;
}
