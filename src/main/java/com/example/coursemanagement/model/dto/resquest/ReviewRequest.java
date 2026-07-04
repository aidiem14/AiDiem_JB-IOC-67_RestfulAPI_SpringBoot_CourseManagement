package com.example.coursemanagement.model.dto.resquest;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewRequest {

    @NotNull(message = "Điểm đánh giá không được để trống")
    @Min(value = 1, message = "Điểm đánh giá thấp nhất là 1 sao")
    @Max(value = 5, message = "Điểm đánh giá cao nhất là 5 sao")
    private Integer rating;

    private String comment;
}
