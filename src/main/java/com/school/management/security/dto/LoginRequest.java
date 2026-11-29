package com.school.management.security.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {
    @NotBlank(message = "Staff ID or Email is required")
    private String identifier;

    @NotBlank(message = "Password is required")
    private String password;
}