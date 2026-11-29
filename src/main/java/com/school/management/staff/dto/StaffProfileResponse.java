package com.school.management.staff.dto;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;

@Data
@Builder
public class StaffProfileResponse {
    private Long employeeId;
    private String staffId;
    private String staffName;
    private String role;
    private String phone;
    private String email;
    private String department;
    private String designation;
    private String location;
    private LocalDate joiningDate;
    private String accountStatus;
}