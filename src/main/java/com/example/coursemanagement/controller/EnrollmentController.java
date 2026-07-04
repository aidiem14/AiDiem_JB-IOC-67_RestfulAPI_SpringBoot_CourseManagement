package com.example.coursemanagement.controller;

import com.example.coursemanagement.exception.AppException;
import com.example.coursemanagement.exception.ErrorCode;
import com.example.coursemanagement.model.dto.response.ApiResponse;
import com.example.coursemanagement.model.dto.response.EnrollmentResponse;
import com.example.coursemanagement.model.dto.response.PageData;
import com.example.coursemanagement.model.dto.resquest.EnrollmentRequest;
import com.example.coursemanagement.repository.UserRepository;
import com.example.coursemanagement.service.EnrollmentService;
import com.example.coursemanagement.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
public class EnrollmentController {

    private final EnrollmentService enrollmentService;
    private final UserRepository userRepository;

    @GetMapping
    public ResponseEntity<ApiResponse<PageData<EnrollmentResponse>>> getMyEnrollments(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        Integer currentStudentId = getCurrentUserId();
        PageData<EnrollmentResponse> data = enrollmentService.getMyEnrollments(currentStudentId, page, size);
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Lấy danh sách khóa học đã đăng ký thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<EnrollmentResponse>> enrollCourse(
            @Valid @RequestBody EnrollmentRequest request) {
        Integer currentStudentId = getCurrentUserId();
        EnrollmentResponse data = enrollmentService.enrollCourse(currentStudentId, request);
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Đăng ký khóa học thành công",
                data,
                null,
                HttpStatus.CREATED,
                LocalDateTime.now()
        ), HttpStatus.CREATED);
    }

    @GetMapping("/{enrollment_id}")
    public ResponseEntity<ApiResponse<EnrollmentResponse>> getEnrollmentDetail(
            @PathVariable("enrollment_id") Integer enrollmentId) {
        Integer currentStudentId = getCurrentUserId();
        EnrollmentResponse data = enrollmentService.getEnrollmentDetail(enrollmentId, currentStudentId);
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Lấy chi tiết tiến độ học thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    @PutMapping("/{enrollment_id}/complete_lesson/{lesson_id}")
    public ResponseEntity<ApiResponse<Void>> completeLesson(
            @PathVariable("enrollment_id") Integer enrollmentId,
            @PathVariable("lesson_id") Integer lessonId) {
        Integer currentStudentId = getCurrentUserId();
        enrollmentService.completeLesson(enrollmentId, lessonId, currentStudentId);
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Đánh dấu hoàn thành bài học thành công",
                null,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    // Hàm phụ trợ lấy ID từ Token
    private Integer getCurrentUserId() {
        String username = SecurityUtil.getCurrentUsername();
        if (username == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND))
                .getUserId();
    }
}
