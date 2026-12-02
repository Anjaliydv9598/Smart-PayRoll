package com.school.management.security.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AuthUserResponse {
    private Long accountId;
    private String employeeId;
    private String staffId;
    private String name;
    private String email;
    private String employeeRole;
    private String authRole;
    private boolean active;
    private boolean mustChangePassword;
}
