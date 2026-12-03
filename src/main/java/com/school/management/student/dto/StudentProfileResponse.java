package com.school.management.student.dto;

import java.time.LocalDate;

public record StudentProfileResponse(
        Long id,
        String admissionNumber,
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
        String status
) {}