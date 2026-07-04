package com.example.coursemanagement.model.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class ReviewResponse {
    private Integer reviewId;
    private Integer courseId;
    private Integer studentId;
    private String studentName; // Trả về tên sinh viên để hiển thị trên UI
    private Integer rating;
    private String comment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
