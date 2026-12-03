package com.school.management.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record StudentLeaveCreateRequest(
        @NotBlank(message = "Leave type is required")
        String leaveType,

        @NotNull(message = "From date is required")
        LocalDate fromDate,

        @NotNull(message = "To date is required")
        LocalDate toDate,

        @NotBlank(message = "Reason for leave is required")
        @Size(max = 1000, message = "Reason cannot exceed 1000 characters")
        String reason,

        @NotBlank(message = "Parent/Guardian contact is required")
        @Size(max = 25, message = "Parent contact cannot exceed 25 characters")
        String parentContact
) {}