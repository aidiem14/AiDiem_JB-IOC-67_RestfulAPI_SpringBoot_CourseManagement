package com.example.coursemanagement.model.dto.resquest;

import com.example.coursemanagement.model.entity.CourseStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateCourseStatusRequest {
    @NotNull(message = "Trạng thái khóa học không được để trống")
    private CourseStatus status;
}
