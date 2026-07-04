package com.example.coursemanagement.model.dto.resquest;

import lombok.Builder;
import lombok.Data;

@Data
@Builder

public class TeacherCourseOverview {
    private Integer totalCourse;
    private Long totalStudentsEnrolled;
    private Long publishedCourses;
    private Long draftCourses;
}
