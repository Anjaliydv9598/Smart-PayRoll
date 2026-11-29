package com.school.management.staff.service;

import com.school.management.employee.entity.Employee;
import com.school.management.employee.repository.EmployeeRepository;
import com.school.management.security.entity.StaffAccount;
import com.school.management.security.repository.StaffAccountRepository;
import com.school.management.staff.dto.AccountSecurityResponse;
import com.school.management.staff.dto.StaffProfileResponse;
import com.school.management.staff.dto.UpdatePersonalInfoRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StaffProfileService {

    private final StaffAccountRepository staffAccountRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public StaffProfileResponse getMyProfile(Long accountId) {
        StaffAccount account = getAccountOrThrow(accountId);
        Employee emp = account.getEmployee();

        return StaffProfileResponse.builder()
                .employeeId(emp.getId())
                .staffId(account.getLoginStaffId())
                .staffName(emp.getName())
                .role(emp.getRole().name())
                .phone(emp.getPhoneNo())
                .email(emp.getEmailId())
                .accountStatus(account.isActive() ? "ACTIVE" : "INACTIVE")
                .build();
    }

    @Transactional
    public StaffProfileResponse updatePersonalInfo(Long accountId, UpdatePersonalInfoRequest request) {
        StaffAccount account = getAccountOrThrow(accountId);
        Employee emp = account.getEmployee();

        emp.setPhoneNo(request.getPhone().trim());
        employeeRepository.save(emp);

        return getMyProfile(accountId);
    }

    @Transactional(readOnly = true)
    public AccountSecurityResponse getAccountSecurity(Long accountId) {
        StaffAccount account = getAccountOrThrow(accountId);

        return AccountSecurityResponse.builder()
                .loginStaffId(account.getLoginStaffId())
                .email(account.getEmail())
                .accountStatus(account.isActive() ? "ACTIVE" : "INACTIVE")
                .mustChangePassword(account.isMustChangePassword())
                .lastLoginAt(account.getLastLoginAt())
                .passwordChangedAt(account.getPasswordChangedAt())
                .accountCreatedAt(account.getCreatedAt())
                .encryptionStandard("BCrypt Salted Hash (Protected)")
                .build();
    }

    private StaffAccount getAccountOrThrow(Long accountId) {
        return staffAccountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Staff account not found"));
    }
}