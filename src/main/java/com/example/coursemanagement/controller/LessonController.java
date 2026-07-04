package com.example.coursemanagement.controller;

import com.example.coursemanagement.exception.AppException;
import com.example.coursemanagement.exception.ErrorCode;
import com.example.coursemanagement.model.dto.response.ApiResponse;
import com.example.coursemanagement.model.dto.response.LessonResponse;
import com.example.coursemanagement.model.dto.resquest.LessonRequest;
import com.example.coursemanagement.model.dto.resquest.UpdateLessonPublishRequest;
import com.example.coursemanagement.model.entity.Role;
import com.example.coursemanagement.model.entity.User;
import com.example.coursemanagement.repository.UserRepository;
import com.example.coursemanagement.service.LessonService;
import com.example.coursemanagement.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService lessonService;
    private final UserRepository userRepository; // Bổ sung UserRepository

    // 1. Danh sách bài học
    @GetMapping("/courses/{course_id}/lessons")
    public ResponseEntity<ApiResponse<List<LessonResponse>>> getLessonsByCourse(
            @PathVariable("course_id") Integer courseId) {

        Role currentUserRole = Role.STUDENT;
        String username = SecurityUtil.getCurrentUsername();

        if (username != null) {
            User user = userRepository.findByUsername(username).orElse(null);
            if (user != null) {
                currentUserRole = user.getRole();
            }
        }

        List<LessonResponse> data = lessonService.getLessonsByCourse(courseId, currentUserRole);
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Lấy danh sách bài học thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    // 2. Thêm bài học
    @PostMapping("/courses/{course_id}/lessons")
    public ResponseEntity<ApiResponse<LessonResponse>> createLesson(
            @PathVariable("course_id") Integer courseId,
            @Valid @RequestBody LessonRequest request) {

        User currentUser = getCurrentUserOrThrow();
        LessonResponse data = lessonService.createLesson(courseId, request, currentUser.getUserId(), currentUser.getRole());

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Tạo bài học thành công",
                data,
                null,
                HttpStatus.CREATED,
                LocalDateTime.now()
        ), HttpStatus.CREATED);
    }

    // 3. Chi tiết bài học
    @GetMapping("/lessons/{lesson_id}")
    public ResponseEntity<ApiResponse<LessonResponse>> getLessonById(@PathVariable("lesson_id") Integer lessonId) {
        Role currentUserRole = Role.STUDENT;
        String username = SecurityUtil.getCurrentUsername();

        if (username != null) {
            User user = userRepository.findByUsername(username).orElse(null);
            if (user != null) {
                currentUserRole = user.getRole();
            }
        }

        LessonResponse data = lessonService.getLessonById(lessonId, currentUserRole);
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Lấy chi tiết bài học thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    // 4. Cập nhật bài học
    @PutMapping("/lessons/{lesson_id}")
    public ResponseEntity<ApiResponse<LessonResponse>> updateLesson(
            @PathVariable("lesson_id") Integer lessonId,
            @Valid @RequestBody LessonRequest request) {

        User currentUser = getCurrentUserOrThrow();
        LessonResponse data = lessonService.updateLesson(lessonId, request, currentUser.getUserId(), currentUser.getRole());

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Cập nhật bài học thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    // 5. Publish bài học
    @PutMapping("/lessons/{lesson_id}/publish")
    public ResponseEntity<ApiResponse<LessonResponse>> updateLessonStatus(
            @PathVariable("lesson_id") Integer lessonId,
            @Valid @RequestBody UpdateLessonPublishRequest request) {

        User currentUser = getCurrentUserOrThrow();
        LessonResponse data = lessonService.updateLessonStatus(lessonId, request.getIsPublished(), currentUser.getUserId(), currentUser.getRole());

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Cập nhật trạng thái hiển thị thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    // 6. Xóa bài học
    @DeleteMapping("/lessons/{lesson_id}")
    public ResponseEntity<ApiResponse<Void>> deleteLesson(@PathVariable("lesson_id") Integer lessonId) {
        User currentUser = getCurrentUserOrThrow();
        lessonService.deleteLesson(lessonId, currentUser.getUserId(), currentUser.getRole());

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Xóa bài học thành công",
                null,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    private User getCurrentUserOrThrow() {
        String username = SecurityUtil.getCurrentUsername();
        if (username == null) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));
    }
}
