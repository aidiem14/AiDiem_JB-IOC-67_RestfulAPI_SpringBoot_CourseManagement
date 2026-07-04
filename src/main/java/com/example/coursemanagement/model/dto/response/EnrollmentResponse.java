package com.example.coursemanagement.model.dto.response;

import com.example.coursemanagement.model.entity.EnrollmentStatus;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class EnrollmentResponse {
    private Integer enrollmentId;
    private Integer studentId;
    private String studentName;
    private Integer courseId;
    private String courseTitle;
    private EnrollmentStatus status;
    private BigDecimal progressPercentage;
    private LocalDateTime enrollmentDate;
    private LocalDateTime completionDate;
}
