package com.school.management.student.dto;

import jakarta.validation.constraints.NotBlank;

public record StudentForgotPasswordRequest(
        @NotBlank(message = "Admission Number or registered Email is required")
        String identifier
) {}