package com.school.management.student.dto;

public record StudentSupportQueryResponse(
        Long id,
        String category,
        String contactNumber,
        String description,
        String status,
        String adminReply,
        String createdDate,
        String resolvedDate
) {}