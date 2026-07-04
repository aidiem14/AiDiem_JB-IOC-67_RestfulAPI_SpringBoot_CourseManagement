package com.example.coursemanagement.service.impl;

import com.example.coursemanagement.model.dto.resquest.EnrollmentRequest;
import com.example.coursemanagement.model.dto.response.EnrollmentResponse;
import com.example.coursemanagement.model.dto.response.PageData;
import com.example.coursemanagement.exception.AppException;
import com.example.coursemanagement.exception.ErrorCode;
import com.example.coursemanagement.model.entity.*;
import com.example.coursemanagement.model.entity.CourseStatus;
import com.example.coursemanagement.model.entity.EnrollmentStatus;
import com.example.coursemanagement.repository.*;
import com.example.coursemanagement.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;
    private final LessonProgressRepository lessonProgressRepository;

    @Override
    public PageData<EnrollmentResponse> getMyEnrollments(Integer studentId, int page, int size) {
        Page<Enrollment> enrollmentPage = enrollmentRepository.findByStudent_UserId(studentId, PageRequest.of(page - 1, size));
        List<EnrollmentResponse> items = enrollmentPage.getContent().stream()
                .map(this::mapToEnrollmentResponse)
                .toList();

        return PageData.<EnrollmentResponse>builder()
                .items(items)
                .pagination(PageData.PaginationMeta.builder()
                        .currentPage(page)
                        .pageSize(size)
                        .totalPages(enrollmentPage.getTotalPages())
                        .totalItems(enrollmentPage.getTotalElements())
                        .build())
                .build();
    }

    @Override
    @Transactional
    public EnrollmentResponse enrollCourse(Integer studentId, EnrollmentRequest request) {
        if (enrollmentRepository.existsByStudent_UserIdAndCourse_CourseId(studentId, request.getCourseId())) {
            throw new AppException(ErrorCode.VALIDATION_ERROR);
        }

        Course course = courseRepository.findById(request.getCourseId())
                .orElseThrow(() -> new AppException(ErrorCode.COURSE_NOT_FOUND));

        if (course.getStatus() != CourseStatus.PUBLISHED) {
            throw new AppException(ErrorCode.VALIDATION_ERROR);
        }

        User student = userRepository.findById(studentId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .status(EnrollmentStatus.ENROLLED)
                .progressPercentage(BigDecimal.ZERO)
                .build();

        return mapToEnrollmentResponse(enrollmentRepository.save(enrollment));
    }

    @Override
    public EnrollmentResponse getEnrollmentDetail(Integer enrollmentId, Integer studentId) {
        Enrollment enrollment = findEnrollmentOrThrow(enrollmentId);
        verifyStudentOwnership(enrollment, studentId);
        return mapToEnrollmentResponse(enrollment);
    }

    @Override
    @Transactional
    public void completeLesson(Integer enrollmentId, Integer lessonId, Integer studentId) {
        Enrollment enrollment = findEnrollmentOrThrow(enrollmentId);
        verifyStudentOwnership(enrollment, studentId);

        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new AppException(ErrorCode.VALIDATION_ERROR));

        LessonProgress progress = lessonProgressRepository
                .findByEnrollment_EnrollmentIdAndLesson_LessonId(enrollmentId, lessonId)
                .orElseGet(() -> LessonProgress.builder()
                        .enrollment(enrollment)
                        .lesson(lesson)
                        .build());

        progress.setIsCompleted(true);
        progress.setCompletedAt(LocalDateTime.now());
        lessonProgressRepository.save(progress);

        updateCourseProgress(enrollment);
    }

    private void updateCourseProgress(Enrollment enrollment) {
        long completedLessons = lessonProgressRepository.countByEnrollment_EnrollmentIdAndIsCompletedTrue(enrollment.getEnrollmentId());
        long totalLessons = lessonRepository.findByCourse_CourseIdAndIsPublishedTrueOrderByOrderIndexAsc(enrollment.getCourse().getCourseId()).size();

        if (totalLessons > 0) {
            BigDecimal percentage = BigDecimal.valueOf((double) completedLessons / totalLessons * 100)
                    .setScale(2, RoundingMode.HALF_UP);
            enrollment.setProgressPercentage(percentage);

            if (percentage.compareTo(BigDecimal.valueOf(100)) >= 0) {
                enrollment.setStatus(EnrollmentStatus.COMPLETED);
                enrollment.setCompletionDate(LocalDateTime.now());
            }
            enrollmentRepository.save(enrollment);
        }
    }

    private Enrollment findEnrollmentOrThrow(Integer id) {
        return enrollmentRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.VALIDATION_ERROR));
    }

    private void verifyStudentOwnership(Enrollment enrollment, Integer studentId) {
        if (!enrollment.getStudent().getUserId().equals(studentId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
    }



    private EnrollmentResponse mapToEnrollmentResponse(Enrollment e) {
        return EnrollmentResponse.builder()
                .enrollmentId(e.getEnrollmentId())
                .studentId(e.getStudent().getUserId())
                .studentName(e.getStudent().getFullName())
                .courseId(e.getCourse().getCourseId())
                .courseTitle(e.getCourse().getTitle())
                .status(e.getStatus())
                .progressPercentage(e.getProgressPercentage())
                .enrollmentDate(e.getEnrollmentDate())
                .completionDate(e.getCompletionDate())
                .build();
    }
}
