package com.example.coursemanagement.controller;

import com.example.coursemanagement.model.dto.response.ApiResponse;
import com.example.coursemanagement.model.dto.response.PageData;
import com.example.coursemanagement.model.dto.response.ReviewResponse;
import com.example.coursemanagement.model.dto.resquest.ReviewRequest;
import com.example.coursemanagement.model.entity.Role;
import com.example.coursemanagement.service.ReviewService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;

    //Danh sách review
    @GetMapping("/courses/{course_id}/reviews")
    public ResponseEntity<ApiResponse<PageData<ReviewResponse>>> getCourseReviews(
            @PathVariable("course_id") Integer courseId,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        PageData<ReviewResponse> data = reviewService.getCourseReviews(courseId, page, size);

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Lấy danh sách đánh giá thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    //Viết review
    @PostMapping("/courses/{course_id}/reviews")
    public ResponseEntity<ApiResponse<ReviewResponse>> createReview(
            @PathVariable("course_id") Integer courseId,
            @Valid @RequestBody ReviewRequest request) {
        Integer currentStudentId = 1;
        ReviewResponse data = reviewService.createReview(currentStudentId, courseId, request);

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Gửi đánh giá thành công",
                data,
                null,
                HttpStatus.CREATED,
                LocalDateTime.now()
        ), HttpStatus.CREATED);
    }

    //Cập nhật
    @PutMapping("/reviews/{review_id}")
    public ResponseEntity<ApiResponse<ReviewResponse>> updateReview(
            @PathVariable("review_id") Integer reviewId,
            @Valid @RequestBody ReviewRequest request) {
        Integer currentUserId = 1;
        Role currentUserRole = Role.STUDENT;
        ReviewResponse data = reviewService.updateReview(reviewId, currentUserId, request, currentUserRole);

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Cập nhật đánh giá thành công",
                data,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }

    //Xóa review
    @DeleteMapping("/reviews/{review_id}")
    public ResponseEntity<ApiResponse<Void>> deleteReview(@PathVariable("review_id") Integer reviewId) {
        Integer currentUserId = 1;
        Role currentUserRole = Role.STUDENT;
        reviewService.deleteReview(reviewId, currentUserId, currentUserRole);

        return new ResponseEntity<>(new ApiResponse<>(
                true,
                "Xóa đánh giá thành công",
                null,
                null,
                HttpStatus.OK,
                LocalDateTime.now()
        ), HttpStatus.OK);
    }
}
