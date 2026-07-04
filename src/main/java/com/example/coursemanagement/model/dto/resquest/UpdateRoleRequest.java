package com.example.coursemanagement.model.dto.resquest;

import com.example.coursemanagement.model.entity.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class UpdateRoleRequest {
    @NotNull(message = "Vai trò mới không được để trống")
    private Role role;
}
