package com.school.management.student.dto;

import jakarta.validation.constraints.NotBlank;

public record StudentLoginRequest(
        @NotBlank(message = "Admission Number is required")
        String admissionNumber,

        @NotBlank(message = "Password is required")
        String password
) {}