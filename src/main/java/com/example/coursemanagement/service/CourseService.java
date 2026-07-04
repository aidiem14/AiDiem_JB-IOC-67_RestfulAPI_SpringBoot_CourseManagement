package com.example.coursemanagement.service;

import com.example.coursemanagement.model.dto.response.CourseResponse;
import com.example.coursemanagement.model.dto.response.PageData;
import com.example.coursemanagement.model.dto.resquest.CourseRequest;
import com.example.coursemanagement.model.entity.Course;
import com.example.coursemanagement.model.entity.CourseStatus;

import java.util.List;

public interface CourseService {
    PageData<CourseResponse> getAllCourses(int page, int size, String keyword, CourseStatus status, Integer teacherId);
    CourseResponse getCourseById(Integer courseId);
    CourseResponse createCourse(CourseRequest request, Integer teacherId);
    CourseResponse updateCourse(Integer courseId, CourseRequest request, Integer currentUserId);
    void deleteCourse(Integer courseId, Integer currentUserId);
    CourseResponse updateCourseStatus(Integer courseId, CourseStatus status, Integer currentUserId);
}
