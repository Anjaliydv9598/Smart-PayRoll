package com.school.management.student.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.LocalDate;

public record AdminStudentExamRequest(
        @NotBlank(message = "Exam term is required")
        String examTerm,

        @NotBlank(message = "Subject name is required")
        String subjectName,

        // Used when scheduling an exam
        String studentClass,
        String section,
        String academicSession,
        LocalDate examDate,
        String timeSlot,
        String roomNumber,

        // Used when publishing student marks
        Double maxMarks,
        Double marksObtained,
        String grade,
        String remarks
) {}