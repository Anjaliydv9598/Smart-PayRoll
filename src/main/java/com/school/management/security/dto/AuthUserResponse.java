package com.school.management.security.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthUserResponse {
    private Long accountId;
    private Long employeeId;
    private String staffId;
    private String name;
    private String email;
    private String employeeRole; // TEACHER, PRINCIPAL, etc.
    private String authRole;     // STAFF or ADMIN
    private boolean active;
    private boolean mustChangePassword;
}