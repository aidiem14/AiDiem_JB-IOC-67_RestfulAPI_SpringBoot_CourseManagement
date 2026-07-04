package com.example.coursemanagement.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
    USER_NOT_FOUND("Người dùng không tồn tại", HttpStatus.NOT_FOUND),
    COURSE_NOT_FOUND("Khóa học không tồn tại", HttpStatus.NOT_FOUND),
    UNAUTHORIZED("Không có quyền truy cập", HttpStatus.UNAUTHORIZED),
    INVALID_PASSWORD( "Mật khẩu không chính xác", HttpStatus.BAD_REQUEST),
    VALIDATION_ERROR("Dữ liệu đầu vào không hợp lệ", HttpStatus.BAD_REQUEST);

    private final String message;
    private final HttpStatus status;

    ErrorCode(String message, HttpStatus status) {
        this.message = message;
        this.status = status;
    }
}
