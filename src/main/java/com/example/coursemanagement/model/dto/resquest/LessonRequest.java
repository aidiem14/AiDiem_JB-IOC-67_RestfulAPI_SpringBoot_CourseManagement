package com.example.coursemanagement.model.dto.resquest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LessonRequest {
    @NotBlank(message = "Tiêu đề bài học không được để trống")
    private String title;

    private String contentUrl;

    private String textContent;

    @NotNull(message = "Thứ tự bài học không được để trống")
    private Integer orderIndex;
}
