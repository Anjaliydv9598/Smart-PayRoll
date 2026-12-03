package com.school.management.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record AdminStudentTimetableRequest(
        @NotBlank(message = "Class is required")
        String studentClass,

        @NotBlank(message = "Section is required")
        String section,

        @NotBlank(message = "Academic session is required")
        String academicSession,

        @NotBlank(message = "Day of week is required (MONDAY..SATURDAY)")
        String dayOfWeek,

        @NotNull(message = "Period order is required")
        Integer periodOrder,

        @NotBlank(message = "Time slot is required")
        String timeSlot,

        @NotBlank(message = "Subject name is required")
        String subjectName,

        String teacherName,
        boolean breakSlot
) {}