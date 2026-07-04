package com.example.coursemanagement.service.impl;

import com.example.coursemanagement.model.dto.resquest.ReviewRequest;
import com.example.coursemanagement.model.dto.response.PageData;
import com.example.coursemanagement.model.dto.response.ReviewResponse;
import com.example.coursemanagement.exception.AppException;
import com.example.coursemanagement.exception.ErrorCode;
import com.example.coursemanagement.model.entity.Course;
import com.example.coursemanagement.model.entity.Review;
import com.example.coursemanagement.model.entity.User;
import com.example.coursemanagement.model.entity.Role;
import com.example.coursemanagement.repository.CourseRepository;
import com.example.coursemanagement.repository.ReviewRepository;
import com.example.coursemanagement.repository.UserRepository;
import com.example.coursemanagement.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;

    @Override
    public PageData<ReviewResponse> getCourseReviews(Integer courseId, int page, int size) {
        Page<Review> reviewPage = reviewRepository.findByCourse_CourseId(courseId, PageRequest.of(page - 1, size));
        List<ReviewResponse> items = reviewPage.getContent().stream().map(this::mapToResponse).toList();

        return PageData.<ReviewResponse>builder()
                .items(items)
                .pagination(PageData.PaginationMeta.builder()
                        .currentPage(page)
                        .pageSize(size)
                        .totalPages(reviewPage.getTotalPages())
                        .totalItems(reviewPage.getTotalElements())
                        .build())
                .build();
    }

    @Override
    public ReviewResponse createReview(Integer studentId, Integer courseId, ReviewRequest request) {
        if(reviewRepository.existsByCourse_CourseIdAndStudent_UserId(courseId, studentId)) {
            throw new AppException(ErrorCode.VALIDATION_ERROR);
        }

        Course course = courseRepository.findById(courseId).orElseThrow(() -> new AppException(ErrorCode.COURSE_NOT_FOUND));
        User student = userRepository.findById(studentId).orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        Review review = Review.builder()
                .course(course)
                .student(student)
                .rating(request.getRating())
                .comment(request.getComment())
                .build();

        return mapToResponse(reviewRepository.save(review));
    }

    @Override
    public ReviewResponse updateReview(Integer reviewId, Integer userId, ReviewRequest request, Role role) {
        Review review = reviewRepository.findById(reviewId).orElseThrow(() -> new AppException(ErrorCode.VALIDATION_ERROR));
        if (role != Role.ADMIN && !review.getStudent().getUserId().equals(userId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        review.setRating(request.getRating());
        review.setComment(request.getComment());
        return mapToResponse(reviewRepository.save(review));
    }

    @Override
    public void deleteReview(Integer reviewId, Integer userId, Role role) {
        Review review = reviewRepository.findById(reviewId).orElseThrow(() -> new AppException(ErrorCode.VALIDATION_ERROR));
        if (role != Role.ADMIN && !review.getStudent().getUserId().equals(userId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        reviewRepository.delete(review);
    }

    private ReviewResponse mapToResponse(Review r) {
        return ReviewResponse.builder()
                .reviewId(r.getReviewId())
                .courseId(r.getCourse().getCourseId())
                .studentId(r.getStudent().getUserId())
                .studentName(r.getStudent().getFullName())
                .rating(r.getRating())
                .comment(r.getComment())
                .createdAt(r.getCreatedAt())
                .updatedAt(r.getUpdatedAt())
                .build();
    }
}