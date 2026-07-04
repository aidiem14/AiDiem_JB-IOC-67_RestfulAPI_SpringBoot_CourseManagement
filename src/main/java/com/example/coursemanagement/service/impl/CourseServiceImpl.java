package com.example.coursemanagement.service.impl;

import com.example.coursemanagement.model.dto.resquest.CourseRequest;
import com.example.coursemanagement.model.dto.response.CourseResponse;
import com.example.coursemanagement.model.dto.response.PageData;
import com.example.coursemanagement.exception.AppException;
import com.example.coursemanagement.exception.ErrorCode;
import com.example.coursemanagement.model.dto.resquest.TeacherCourseOverview;
import com.example.coursemanagement.model.entity.Course;
import com.example.coursemanagement.model.entity.User;
import com.example.coursemanagement.model.entity.CourseStatus;
import com.example.coursemanagement.model.entity.Role;
import com.example.coursemanagement.repository.CourseRepository;
import com.example.coursemanagement.repository.UserRepository;
import com.example.coursemanagement.service.CourseService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.coursemanagement.model.dto.response.LessonResponse;
import com.example.coursemanagement.model.entity.Lesson;
import com.example.coursemanagement.repository.LessonRepository;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final UserRepository userRepository;
    private final LessonRepository lessonRepository;

    @Override
    public PageData<CourseResponse> getAllCourses(int page, int size, String keyword, CourseStatus status, Integer teacherId) {
        Pageable pageable = PageRequest.of(page - 1, size);
        Page<Course> coursePage;

        if (keyword != null && !keyword.trim().isEmpty()) {
            coursePage = courseRepository.searchCourses(keyword, pageable);
        } else if (status != null) {
            coursePage = courseRepository.findByStatus(status, pageable);
        } else if (teacherId != null) {
            coursePage = courseRepository.findByTeacher_UserId(teacherId, pageable);
        } else {
            coursePage = courseRepository.findAll(pageable);
        }

        List<CourseResponse> courseResponses = coursePage.getContent().stream()
                .map(this::mapToCourseResponse)
                .toList();

        return PageData.<CourseResponse>builder()
                .items(courseResponses)
                .pagination(PageData.PaginationMeta.builder()
                        .currentPage(page)
                        .pageSize(size)
                        .totalPages(coursePage.getTotalPages())
                        .totalItems(coursePage.getTotalElements())
                        .build())
                .build();
    }

    @Override
    public CourseResponse getCourseById(Integer courseId) {
        Course course = findCourseOrThrow(courseId);
        CourseResponse response = mapToCourseResponse(course);

        List<Lesson> publishedLessons = lessonRepository
                .findByCourse_CourseIdAndIsPublishedTrueOrderByOrderIndexAsc(courseId);

        List<LessonResponse> lessonResponses = publishedLessons.stream().map(lesson ->
                LessonResponse.builder()
                        .lessonId(lesson.getLessonId())
                        .courseId(lesson.getCourse().getCourseId())
                        .title(lesson.getTitle())
                        .contentUrl(lesson.getContentUrl())
                        .textContent(lesson.getTextContent())
                        .orderIndex(lesson.getOrderIndex())
                        .isPublished(lesson.getIsPublished())
                        .createdAt(lesson.getCreatedAt())
                        .updatedAt(lesson.getUpdatedAt())
                        .build()
        ).toList();

        response.setLessons(lessonResponses);

        return response;
    }

    @Override
    @Transactional
    public CourseResponse createCourse(CourseRequest request, Integer teacherId) {
        User teacher = userRepository.findById(teacherId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        Course course = Course.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .teacher(teacher)
                .price(request.getPrice())
                .durationHours(request.getDurationHours())
                .status(CourseStatus.DRAFT)
                .build();

        return mapToCourseResponse(courseRepository.save(course));
    }

    @Override
    @Transactional
    public CourseResponse updateCourse(Integer courseId, CourseRequest request, Integer currentUserId) {
        Course course = findCourseOrThrow(courseId);
        verifyTeacherOwnership(course, currentUserId);

        course.setTitle(request.getTitle());
        course.setDescription(request.getDescription());
        course.setPrice(request.getPrice());
        course.setDurationHours(request.getDurationHours());

        if(request.getStatus() != null) {
            course.setStatus(request.getStatus());
        }

        return mapToCourseResponse(courseRepository.save(course));
    }

    @Override
    @Transactional
    public void deleteCourse(Integer courseId, Integer currentUserId) {
        Course course = findCourseOrThrow(courseId);
        verifyTeacherOwnership(course, currentUserId);
        courseRepository.delete(course);
    }

    private Course findCourseOrThrow(Integer courseId) {
        return courseRepository.findById(courseId)
                .orElseThrow(() -> new AppException(ErrorCode.COURSE_NOT_FOUND));
    }

    private void verifyTeacherOwnership(Course course, Integer currentUserId) {
        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new AppException(ErrorCode.USER_NOT_FOUND));

        if (currentUser.getRole() != Role.ADMIN && !course.getTeacher().getUserId().equals(currentUserId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
    }

    @Override
    @Transactional
    public CourseResponse updateCourseStatus(Integer courseId, CourseStatus status, Integer currentUserId) {
        Course course = findCourseOrThrow(courseId);
        verifyTeacherOwnership(course, currentUserId);
        course.setStatus(status);
        return mapToCourseResponse(courseRepository.save(course));
    }

    private CourseResponse mapToCourseResponse(Course course) {
        return CourseResponse.builder()
                .courseId(course.getCourseId())
                .title(course.getTitle())
                .description(course.getDescription())
                .teacherId(course.getTeacher().getUserId())
                .teacherName(course.getTeacher().getFullName())
                .price(course.getPrice())
                .durationHours(course.getDurationHours())
                .status(course.getStatus())
                .createdAt(course.getCreatedAt())
                .updatedAt(course.getUpdatedAt())
                .build();
    }
}
