package com.school.management.student.dto;

public record StudentAuthResponse(
        Long id,
        String admissionNumber,
        String fullName,
        String email,
        String studentClass,
        String section,
        String rollNumber,
        String academicSession,
        String status,
        String authRole
) {}