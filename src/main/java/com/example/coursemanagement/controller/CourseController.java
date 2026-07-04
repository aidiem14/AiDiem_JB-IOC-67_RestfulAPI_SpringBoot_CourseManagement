package com.example.coursemanagement.controller;

import com.example.coursemanagement.exception.AppException;
import com.example.coursemanagement.exception.ErrorCode;
import com.example.coursemanagement.model.dto.response.ApiResponse;
import com.example.coursemanagement.model.dto.response.CourseResponse;
import com.example.coursemanagement.model.dto.response.PageData;
import com.example.coursemanagement.model.dto.resquest.CourseRequest;
import com.example.coursemanagement.model.dto.resquest.UpdateCourseStatusRequest;
import com.example.coursemanagement.model.entity.CourseStatus;
import com.example.coursemanagement.repository.UserRepository;
import com.example.coursemanagement.service.CourseService;
import com.example.coursemanagement.util.SecurityUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

    private final CourseService courseService;
    private final UserRepository userRepository;

    // Lấy danh sách
    @GetMapping
    public ResponseEntity<ApiResponse<PageData<CourseResponse>>> getAllCourses(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) CourseStatus status,
            @RequestParam(name = "teacher_id", required = false) Integer teacherId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageData<CourseResponse> data = courseService.getAllCourses(page, size, search, status, teacherId);
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Lấy danh sách khóa học thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    // Lấy chi tiết
    @GetMapping("/{course_id}")
    public ResponseEntity<ApiResponse<CourseResponse>> getCourseById(@PathVariable("course_id") Integer courseId) {
        CourseResponse data = courseService.getCourseById(courseId);
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Lấy chi tiết khóa học thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    // Tạo khóa học
    @PostMapping
    public ResponseEntity<ApiResponse<CourseResponse>> createCourse(@Valid @RequestBody CourseRequest request) {
        Integer currentTeacherId = getCurrentUserId();
        CourseResponse data = courseService.createCourse(request, currentTeacherId);
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Tạo khóa học thành công",
                data,
                null,
                HttpStatus.CREATED,
                LocalDateTime.now()
        ), HttpStatus.CREATED);
    }

    // Cập nhật
    @PutMapping("/{course_id}")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourse(
            @PathVariable("course_id") Integer courseId,
            @Valid @RequestBody CourseRequest request) {
        Integer currentUserId = getCurrentUserId(); // Dùng ID thật
        CourseResponse data = courseService.updateCourse(courseId, request, currentUserId);
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Cập nhật khóa học thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    // Cập nhật trạng thái
    @PutMapping("/{course_id}/status")
    public ResponseEntity<ApiResponse<CourseResponse>> updateCourseStatus(
            @PathVariable("course_id") Integer courseId,
            @Valid @RequestBody UpdateCourseStatusRequest request) {
        Integer currentUserId = getCurrentUserId(); // Dùng ID thật
        CourseResponse data = courseService.updateCourseStatus(courseId, request.getStatus(), currentUserId);

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Cập nhật trạng thái khóa học thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    // Xóa khóa học
    @DeleteMapping("/{course_id}")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(@PathVariable("course_id") Integer courseId) {
        Integer currentUserId = getCurrentUserId(); // Dùng ID thật
        courseService.deleteCourse(courseId, currentUserId);
        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Xóa khóa học thành công",
                null,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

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
