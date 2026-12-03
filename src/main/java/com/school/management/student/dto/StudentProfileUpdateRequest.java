package com.school.management.student.dto;

import jakarta.validation.constraints.Size;

public record StudentProfileUpdateRequest(
        @Size(max = 25, message = "Contact number cannot exceed 25 characters")
        String contactNumber,

        @Size(max = 500, message = "Address cannot exceed 500 characters")
        String address,

        @Size(max = 25, message = "Parent contact cannot exceed 25 characters")
        String parentContact
) {}