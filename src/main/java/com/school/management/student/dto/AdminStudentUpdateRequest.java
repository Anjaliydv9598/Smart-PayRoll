package com.school.management.student.dto;

import java.time.LocalDate;

public record AdminStudentUpdateRequest(
        String fullName,
        LocalDate dateOfBirth,
        String gender,
        String bloodGroup,
        String contactNumber,
        String email,
        String address,
        String fatherName,
        String motherName,
        String parentContact,
        String studentClass,
        String section,
        String rollNumber,
        String academicSession,
        Integer totalSubjects,
        String performanceGrade,
        String status
) {}