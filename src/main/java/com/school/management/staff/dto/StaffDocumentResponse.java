package com.school.management.staff.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class StaffDocumentResponse {
    private Long id;
    private String documentType;
    private String fileName;
    private String contentType;
    private Long fileSize;
    private String verificationStatus;
    private LocalDateTime uploadedAt;
}