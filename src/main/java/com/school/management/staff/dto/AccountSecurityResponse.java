package com.school.management.staff.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Builder
public class AccountSecurityResponse {
    private String loginStaffId;
    private String email;
    private String accountStatus;
    private boolean mustChangePassword;
    private LocalDateTime lastLoginAt;
    private LocalDateTime passwordChangedAt;
    private LocalDateTime accountCreatedAt;
    private String encryptionStandard;
}