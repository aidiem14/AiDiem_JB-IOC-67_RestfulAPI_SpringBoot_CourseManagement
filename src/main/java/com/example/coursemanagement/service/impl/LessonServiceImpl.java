package com.example.coursemanagement.service.impl;

import com.example.coursemanagement.model.dto.resquest.LessonRequest;
import com.example.coursemanagement.model.dto.response.LessonResponse;
import com.example.coursemanagement.exception.AppException;
import com.example.coursemanagement.exception.ErrorCode;
import com.example.coursemanagement.model.entity.Course;
import com.example.coursemanagement.model.entity.Lesson;
import com.example.coursemanagement.model.entity.Role;
import com.example.coursemanagement.repository.CourseRepository;
import com.example.coursemanagement.repository.LessonRepository;
import com.example.coursemanagement.service.LessonService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LessonServiceImpl implements LessonService {

    private final LessonRepository lessonRepository;
    private final CourseRepository courseRepository;

    @Override
    public List<LessonResponse> getLessonsByCourse(Integer courseId, Role userRole) {
        List<Lesson> lessons;
        if (userRole == Role.STUDENT) {
            lessons = lessonRepository.findByCourse_CourseIdAndIsPublishedTrueOrderByOrderIndexAsc(courseId);
        } else {
            lessons = lessonRepository.findByCourse_CourseIdOrderByOrderIndexAsc(courseId);
        }
        return lessons.stream().map(this::mapToLessonResponse).toList();
    }

    @Override
    public LessonResponse getLessonById(Integer lessonId, Role userRole) {
        Lesson lesson = findLessonOrThrow(lessonId);
        if (userRole == Role.STUDENT && !lesson.getIsPublished()) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        return mapToLessonResponse(lesson);
    }

    @Override
    @Transactional
    public LessonResponse createLesson(Integer courseId, LessonRequest request, Integer teacherId, Role role) {
        Course course = courseRepository.findById(courseId)
                .orElseThrow(() -> new AppException(ErrorCode.COURSE_NOT_FOUND));

        verifyTeacherOwnership(course, teacherId, role);

        Lesson lesson = Lesson.builder()
                .course(course)
                .title(request.getTitle())
                .contentUrl(request.getContentUrl())
                .textContent(request.getTextContent())
                .orderIndex(request.getOrderIndex())
                .isPublished(false)
                .build();

        return mapToLessonResponse(lessonRepository.save(lesson));
    }

    @Override
    @Transactional
    public LessonResponse updateLesson(Integer lessonId, LessonRequest request, Integer teacherId, Role role) {
        Lesson lesson = findLessonOrThrow(lessonId);
        verifyTeacherOwnership(lesson.getCourse(), teacherId, role);

        lesson.setTitle(request.getTitle());
        lesson.setContentUrl(request.getContentUrl());
        lesson.setTextContent(request.getTextContent());
        lesson.setOrderIndex(request.getOrderIndex());

        return mapToLessonResponse(lessonRepository.save(lesson));
    }

    @Override
    @Transactional
    public LessonResponse updateLessonStatus(Integer lessonId, Boolean isPublished, Integer teacherId, Role role) {
        Lesson lesson = findLessonOrThrow(lessonId);
        verifyTeacherOwnership(lesson.getCourse(), teacherId, role);
        lesson.setIsPublished(isPublished);
        return mapToLessonResponse(lessonRepository.save(lesson));
    }

    @Override
    @Transactional
    public void deleteLesson(Integer lessonId, Integer teacherId, Role role) {
        Lesson lesson = findLessonOrThrow(lessonId);
        verifyTeacherOwnership(lesson.getCourse(), teacherId, role);
        lessonRepository.delete(lesson);
    }

    private Lesson findLessonOrThrow(Integer lessonId) {
        return lessonRepository.findById(lessonId)
                .orElseThrow(() -> new AppException(ErrorCode.VALIDATION_ERROR));
    }

    private void verifyTeacherOwnership(Course course, Integer teacherId, Role role) {
        if (role != Role.ADMIN && !course.getTeacher().getUserId().equals(teacherId)) {
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
    }

    private LessonResponse mapToLessonResponse(Lesson lesson) {
        return LessonResponse.builder()
                .lessonId(lesson.getLessonId())
                .courseId(lesson.getCourse().getCourseId())
                .title(lesson.getTitle())
                .contentUrl(lesson.getContentUrl())
                .textContent(lesson.getTextContent())
                .orderIndex(lesson.getOrderIndex())
                .isPublished(lesson.getIsPublished())
                .createdAt(lesson.getCreatedAt())
                .updatedAt(lesson.getUpdatedAt())
                .build();
    }
}
