package com.example.coursemanagement.service;

import com.example.coursemanagement.model.dto.response.EnrollmentResponse;
import com.example.coursemanagement.model.dto.response.PageData;
import com.example.coursemanagement.model.dto.resquest.EnrollmentRequest;

public interface EnrollmentService {
    PageData<EnrollmentResponse> getMyEnrollments(Integer studentId, int page, int size);
    EnrollmentResponse enrollCourse(Integer studentId, EnrollmentRequest request);
    EnrollmentResponse getEnrollmentDetail(Integer enrollmentId, Integer studentId);
    void completeLesson(Integer enrollmentId, Integer lessonId, Integer studentId);
}
