package com.example.coursemanagement.service;

import com.example.coursemanagement.model.dto.response.LessonResponse;
import com.example.coursemanagement.model.dto.resquest.LessonRequest;
import com.example.coursemanagement.model.entity.Role;

import java.util.List;

public interface LessonService {
    List<LessonResponse> getLessonsByCourse(Integer courseId, Role userRole);
    LessonResponse getLessonById(Integer lessonId, Role userRole);
    LessonResponse createLesson(Integer courseId, LessonRequest request, Integer teacherId, Role role);
    LessonResponse updateLesson(Integer lessonId, LessonRequest request, Integer teacherId, Role role);
    LessonResponse updateLessonStatus(Integer lessonId, Boolean isPublished, Integer teacherId, Role role);
    void deleteLesson(Integer lessonId, Integer teacherId, Role role);
}
