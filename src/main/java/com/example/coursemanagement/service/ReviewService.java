package com.example.coursemanagement.service;

import com.example.coursemanagement.model.dto.response.PageData;
import com.example.coursemanagement.model.dto.response.ReviewResponse;
import com.example.coursemanagement.model.dto.resquest.ReviewRequest;
import com.example.coursemanagement.model.entity.Role;

public interface ReviewService {
    PageData<ReviewResponse> getCourseReviews(Integer courseId, int page, int size);
    ReviewResponse createReview(Integer studentId, Integer courseId, ReviewRequest request);
    ReviewResponse updateReview(Integer reviewId, Integer userId, ReviewRequest request, Role role);
    void deleteReview(Integer reviewId, Integer userId, Role role);
}
