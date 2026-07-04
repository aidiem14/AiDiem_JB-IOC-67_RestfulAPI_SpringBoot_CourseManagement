package com.example.coursemanagement.model.dto.resquest;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateLessonPublishRequest {
    @NotNull(message = "Trạng thái hiển thị bài học không được để trống")
    private Boolean isPublished;
}
