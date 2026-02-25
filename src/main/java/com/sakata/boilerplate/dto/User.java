package com.sakata.boilerplate.dto;

import jakarta.validation.constraints.*;
import java.util.List;
import java.util.Set;

import com.sakata.boilerplate.dto.Role.RoleResponse;

public class User {
    public record UserResponse(
            Long id, String username, String email, boolean enabled,
            List<RoleResponse> roles, List<String> permissions) {
    }

    public record AssignRolesRequest(@NotEmpty List<Long> roleIds) {}
}
