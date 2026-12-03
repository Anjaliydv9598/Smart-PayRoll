package com.school.management.student.dto;

import jakarta.validation.constraints.NotBlank;

public record AdminReviewActionRequest(
        @NotBlank(message = "Decision status is required")
        String status,

        String remarks
) {}