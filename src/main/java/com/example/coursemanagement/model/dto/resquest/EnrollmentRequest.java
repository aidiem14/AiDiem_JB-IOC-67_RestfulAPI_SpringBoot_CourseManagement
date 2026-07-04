package com.example.coursemanagement.model.dto.resquest;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class EnrollmentRequest {
    @NotNull(message = "ID khóa học không được để trống")
    private Integer courseId;
}
