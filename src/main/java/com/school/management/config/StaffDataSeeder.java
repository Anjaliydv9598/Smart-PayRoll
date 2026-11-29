package com.school.management.config;

import com.school.management.employee.entity.Employee;
import com.school.management.employee.entity.Role;
import com.school.management.employee.repository.EmployeeRepository;
import com.school.management.security.entity.AuthRole;
import com.school.management.security.entity.StaffAccount;
import com.school.management.security.repository.StaffAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class StaffDataSeeder implements CommandLineRunner {

    private final EmployeeRepository employeeRepository;
    private final StaffAccountRepository staffAccountRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        String defaultStaffId = "TCH-1001";
        String defaultEmail = "anjali.yadav@school.edu";

        if (staffAccountRepository.findByStaffIdOrEmail(defaultStaffId).isPresent()) {
            return;
        }

        Employee employee = employeeRepository.findById(defaultStaffId).orElseGet(() -> {
            Employee emp = new Employee();
            emp.setEmpId(defaultStaffId);
            emp.setName("Anjali Yadav");
            emp.setRole(Role.TEACHER);
            emp.setEmailId(defaultEmail);
            emp.setPhoneNo("+91 98112 34510");
            emp.setAadhaarNo("4512-8890-2314");
            emp.setPanNo("ABCDE1234F");
            emp.setBasic(new BigDecimal("45000.00"));
            emp.setHra(new BigDecimal("18000.00"));
            emp.setTotal(new BigDecimal("63000.00"));
            emp.setJoiningDate(LocalDate.of(2023, 7, 1));
            return employeeRepository.save(emp);
        });

        StaffAccount account = StaffAccount.builder()
                .employee(employee)
                .loginStaffId(defaultStaffId)
                .email(defaultEmail)
                .passwordHash(passwordEncoder.encode("Staff@1234"))
                .authRole(AuthRole.STAFF)
                .active(true)
                .mustChangePassword(false)
                .build();

        staffAccountRepository.save(account);
        log.info("Seeded default Staff account: ID={} | Email={}", defaultStaffId, defaultEmail);
    }
}
