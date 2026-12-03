package com.school.management.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record StudentSupportCreateRequest(
        @NotBlank(message = "Query category is required")
        String category,

        @NotBlank(message = "Contact number is required")
        @Size(max = 25, message = "Contact number cannot exceed 25 characters")
        String contactNumber,

        @NotBlank(message = "Problem description is required")
        @Size(max = 2000, message = "Description cannot exceed 2000 characters")
        String description
) {}