package com.school.management.student.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AdminStudentCreateRequest(
        // Optional: if blank, auto-generates RMS<YEAR><3-DIGIT-SEQ> (e.g., RMS2026001)
        String admissionNumber,

        @NotBlank(message = "Initial password is required")
        @Size(min = 6, max = 64, message = "Password must be between 6 and 64 characters")
        String password,

        @NotBlank(message = "Full name is required")
        String fullName,

        LocalDate dateOfBirth,
        String gender,
        String bloodGroup,
        String contactNumber,

        @NotBlank(message = "Email is required")
        @Email(message = "Valid email is required")
        String email,

        String address,
        String fatherName,
        String motherName,
        String parentContact,

        @NotBlank(message = "Class is required")
        String studentClass,

        @NotBlank(message = "Section is required")
        String section,

        String rollNumber,

        @NotBlank(message = "Academic session is required")
        String academicSession,

        Integer totalSubjects,
        String performanceGrade
) {}