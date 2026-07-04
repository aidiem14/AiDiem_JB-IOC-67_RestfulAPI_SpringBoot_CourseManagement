package com.example.coursemanagement.exception;

import com.example.coursemanagement.model.dto.response.ApiResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.TreeMap;

@RestControllerAdvice
public class GlobalExceptionHandler {
    // Lỗi Validate dữ liệu đầu vào (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Map<String, String>>> handleMethodArgumentNotValidException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new TreeMap<>();
        for (FieldError fieldError : ex.getFieldErrors()) {
            errors.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        return new ResponseEntity<>(new ApiResponse<>(
                false,
                "Tham số không hợp lệ",
                null,
                errors,
                HttpStatus.BAD_REQUEST,
                LocalDateTime.now()
        ), HttpStatus.BAD_REQUEST);
    }

    // Lỗi nghiệp vụ chủ động ném ra
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ApiResponse<Object>> handleAppException(AppException ex) {
        return new ResponseEntity<>(new ApiResponse<>(
                false,
                ex.getErrorCode().getMessage(),
                null,
                null,
                ex.getErrorCode().getStatus(),
                LocalDateTime.now()
        ), ex.getErrorCode().getStatus());
    }

    // Lỗi sai định dạng JSON
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Object>> handleHttpMessageNotReadableException(HttpMessageNotReadableException ex) {
        return new ResponseEntity<>(new ApiResponse<>(
                false,
                "Định dạng request body không hợp lệ",
                null,
                null,
                HttpStatus.BAD_REQUEST,
                LocalDateTime.now()
        ), HttpStatus.BAD_REQUEST);
    }

    // Lỗi thiếu Parameter bắt buộc trên URL
    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ApiResponse<Object>> handleMissingServletRequestParameterException(MissingServletRequestParameterException ex) {
        return new ResponseEntity<>(new ApiResponse<>(
                false,
                "Thiếu tham số bắt buộc: " + ex.getParameterName(),
                null,
                null,
                HttpStatus.BAD_REQUEST,
                LocalDateTime.now()
        ), HttpStatus.BAD_REQUEST);
    }

    // Lỗi sai HTTP Method
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ApiResponse<Object>> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException ex) {
        return new ResponseEntity<>(new ApiResponse<>(
                false,
                "Phương thức HTTP không được hỗ trợ",
                null,
                null,
                HttpStatus.METHOD_NOT_ALLOWED,
                LocalDateTime.now()
        ), HttpStatus.METHOD_NOT_ALLOWED);
    }

    // Lỗi 404 Not Found khi gọi sai đường dẫn
    @ExceptionHandler(NoHandlerFoundException.class)
    public ResponseEntity<ApiResponse<Object>> handleNoHandlerFoundException(NoHandlerFoundException ex) {
        return new ResponseEntity<>(new ApiResponse<>(
                false,
                "Không tìm thấy đường dẫn API",
                null,
                null,
                HttpStatus.NOT_FOUND,
                LocalDateTime.now()
        ), HttpStatus.NOT_FOUND);
    }

    // Lỗi cơ sở dữ liệu
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Object>> handleDataIntegrityViolationException(DataIntegrityViolationException ex) {
        return new ResponseEntity<>(new ApiResponse<>(
                false,
                "Dữ liệu đã tồn tại hoặc vi phạm ràng buộc cơ sở dữ liệu",
                null,
                null,
                HttpStatus.CONFLICT,
                LocalDateTime.now()
        ), HttpStatus.CONFLICT);
    }

    // Lỗi sai tài khoản/mật khẩu
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ApiResponse<Object>> handleBadCredentialsException(BadCredentialsException ex) {
        return new ResponseEntity<>(new ApiResponse<>(
                false,
                "Tên đăng nhập hoặc mật khẩu không chính xác",
                null,
                null,
                HttpStatus.UNAUTHORIZED,
                LocalDateTime.now()
        ), HttpStatus.UNAUTHORIZED);
    }

    // Lỗi phân quyền (Không đủ thẩm quyền)
    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Object>> handleAccessDeniedException(AccessDeniedException ex) {
        return new ResponseEntity<>(new ApiResponse<>(
                false,
                "Bạn không có quyền truy cập vào tài nguyên này",
                null,
                null,
                HttpStatus.FORBIDDEN,
                LocalDateTime.now()
        ), HttpStatus.FORBIDDEN);
    }

    // Lỗi Token JWT / Xác thực chung
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiResponse<Object>> handleAuthenticationException(AuthenticationException ex) {
        return new ResponseEntity<>(new ApiResponse<>(
                false,
                "Xác thực thất bại hoặc Token không hợp lệ",
                null,
                null,
                HttpStatus.UNAUTHORIZED,
                LocalDateTime.now()
        ), HttpStatus.UNAUTHORIZED);
    }

    // Bắt tất cả các lỗi hệ thống chưa lường trước (Lỗi 500)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<Object>> handleException(Exception ex) {
        ex.printStackTrace();

        return new ResponseEntity<>(new ApiResponse<>(
                false,
                "Đã xảy ra lỗi hệ thống",
                null,
                null,
                HttpStatus.INTERNAL_SERVER_ERROR,
                LocalDateTime.now()
        ), HttpStatus.INTERNAL_SERVER_ERROR);
    }
}
