package com.school.management.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record AdminStudentAttendanceRequest(
        @NotNull(message = "Attendance date is required")
        LocalDate attendanceDate,

        LocalTime checkInTime,
        LocalTime checkOutTime,

        @NotBlank(message = "Status is required (PRESENT, ABSENT, LATE, HALF_DAY)")
        String status,

        String remarks
) {}