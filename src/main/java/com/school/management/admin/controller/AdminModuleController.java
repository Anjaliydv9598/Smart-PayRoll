package com.school.management.admin.controller;

import com.school.management.employee.entity.Employee;
import com.school.management.employee.entity.Role;
import com.school.management.employee.repository.EmployeeRepository;
import com.school.management.staff.entity.SupportTicket;
import com.school.management.staff.repository.SupportTicketRepository;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminModuleController {

    private final EmployeeRepository employeeRepository;
    private final SupportTicketRepository supportTicketRepository;
    private final JdbcTemplate jdbcTemplate;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    private static class EmployeeBucket {
        final List<Employee> employees = new ArrayList<>();
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DepartmentMemberDto {
        private String empId;
        private String name;
        private String emailId;
        private String phoneNo;
        private LocalDate joiningDate;
        private BigDecimal totalSalary;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DepartmentSummaryDto {
        private String departmentName;
        private int employeeCount;
        private BigDecimal totalMonthlyPayroll;
        private BigDecimal averageSalary;
        private List<DepartmentMemberDto> members;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DepartmentOverviewDto {
        private List<DepartmentSummaryDto> departments;
        private List<String> availableRoles;
        private int totalEmployees;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AssignDepartmentRequest {
        private String empId;
        private String role;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StaffCredentialRowDto {
        private String empId;
        private String name;
        private String emailId;
        private String phoneNo;
        private String role;
        private boolean portalActive;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class StaffCredentialsListResponse {
        private List<StaffCredentialRowDto> staff;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ResetCredentialRequest {
        private String empId;
        private String newPassword;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CredentialResetResponse {
        private String message;
        private String empId;
        private String emailId;
        private String temporaryPassword;
    }

    @Data
    @AllArgsConstructor
    public static class ActionStatusResponse {
        private String message;
        private String empId;
        private String role;
    }

    // 1. DEPARTMENT & ROLE MANAGEMENT
    @GetMapping("/departments")
    public ResponseEntity<DepartmentOverviewDto> getDepartments() {
        List<Employee> employees = employeeRepository.findAll();
        Map<String, EmployeeBucket> grouped = new LinkedHashMap<>();

        for (Employee emp : employees) {
            String key = emp.getRole() != null ? emp.getRole().name() : "UNASSIGNED";
            grouped.computeIfAbsent(key, k -> new EmployeeBucket()).employees.add(emp);
        }

        List<DepartmentSummaryDto> departments = new ArrayList<>();
        for (Map.Entry<String, EmployeeBucket> entry : grouped.entrySet()) {
            List<Employee> members = entry.getValue().employees;
            BigDecimal totalPayroll = members.stream()
                    .map(e -> e.getTotal() != null ? e.getTotal() : (e.getBasic() != null ? e.getBasic() : BigDecimal.ZERO))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal avgPayroll = members.isEmpty()
                    ? BigDecimal.ZERO
                    : totalPayroll.divide(BigDecimal.valueOf(members.size()), 2, RoundingMode.HALF_UP);

            List<DepartmentMemberDto> staffList = members.stream()
                    .map(emp -> DepartmentMemberDto.builder()
                            .empId(emp.getEmpId())
                            .name(emp.getName())
                            .emailId(emp.getEmailId())
                            .phoneNo(emp.getPhoneNo())
                            .joiningDate(emp.getJoiningDate())
                            .totalSalary(emp.getTotal() != null ? emp.getTotal() : emp.getBasic())
                            .build())
                    .toList();

            departments.add(DepartmentSummaryDto.builder()
                    .departmentName(entry.getKey())
                    .employeeCount(members.size())
                    .totalMonthlyPayroll(totalPayroll)
                    .averageSalary(avgPayroll)
                    .members(staffList)
                    .build());
        }

        List<String> availableRoles = Arrays.stream(Role.values()).map(Enum::name).toList();

        return ResponseEntity.ok(DepartmentOverviewDto.builder()
                .departments(departments)
                .availableRoles(availableRoles)
                .totalEmployees(employees.size())
                .build());
    }

    @PatchMapping("/departments/assign")
    public ResponseEntity<ActionStatusResponse> assignEmployeeDepartment(@RequestBody AssignDepartmentRequest body) {
        String empId = body.getEmpId();
        String roleName = body.getRole();
        if (empId == null || empId.isBlank() || roleName == null || roleName.isBlank()) {
            return ResponseEntity.badRequest().body(new ActionStatusResponse("empId and role are required.", empId, roleName));
        }

        Employee employee = employeeRepository.findByEmpIdIgnoreCase(empId.trim())
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + empId));

        Role parsedRole = Role.valueOf(roleName.trim().toUpperCase());
        employee.setRole(parsedRole);
        employeeRepository.save(employee);

        return ResponseEntity.ok(new ActionStatusResponse(
                "Updated " + employee.getName() + " to " + parsedRole.name(),
                employee.getEmpId(),
                parsedRole.name()
        ));
    }

    // 2. STAFF ID & PASSWORD CREDENTIALS MANAGEMENT
    @GetMapping("/staff-credentials")
    public ResponseEntity<StaffCredentialsListResponse> getStaffCredentials() {
        List<Employee> employees = employeeRepository.findAll();
        Set<String> activeEmpIds = fetchActiveStaffAccountIds();

        List<StaffCredentialRowDto> list = new ArrayList<>();
        for (Employee emp : employees) {
            boolean hasPortalAccount = activeEmpIds.contains(emp.getEmpId().toUpperCase())
                    || (emp.getEmailId() != null && activeEmpIds.contains(emp.getEmailId().toLowerCase()));

            list.add(StaffCredentialRowDto.builder()
                    .empId(emp.getEmpId())
                    .name(emp.getName())
                    .emailId(emp.getEmailId() != null ? emp.getEmailId() : "")
                    .phoneNo(emp.getPhoneNo() != null ? emp.getPhoneNo() : "")
                    .role(emp.getRole() != null ? emp.getRole().name() : "STAFF")
                    .portalActive(hasPortalAccount)
                    .build());
        }
        return ResponseEntity.ok(StaffCredentialsListResponse.builder().staff(list).build());
    }

    @PostMapping("/staff-credentials/reset")
    public ResponseEntity<CredentialResetResponse> resetOrCreateStaffPassword(@RequestBody ResetCredentialRequest body) {
        String empId = body.getEmpId();
        String requestedPassword = body.getNewPassword();

        if (empId == null || empId.isBlank()) {
            return ResponseEntity.badRequest().body(CredentialResetResponse.builder()
                    .message("Employee ID is required.")
                    .build());
        }

        Employee emp = employeeRepository.findByEmpIdIgnoreCase(empId.trim())
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + empId));

        String plainPassword = (requestedPassword != null && requestedPassword.trim().length() >= 6)
                ? requestedPassword.trim()
                : generateTempPassword();

        String encoded = passwordEncoder.encode(plainPassword);
        String email = (emp.getEmailId() != null && !emp.getEmailId().isBlank())
                ? emp.getEmailId().trim().toLowerCase()
                : emp.getEmpId().toLowerCase() + "@rmsworldschool.edu.in";

        boolean synced = upsertStaffAccountCredential(emp.getEmpId(), email, emp.getName(), encoded);

        return ResponseEntity.ok(CredentialResetResponse.builder()
                .message(synced
                        ? "Staff login credentials updated for " + emp.getName()
                        : "Generated password for " + emp.getName() + " (use OTP or Staff Register to activate email login).")
                .empId(emp.getEmpId())
                .emailId(email)
                .temporaryPassword(plainPassword)
                .build());
    }

    private Set<String> fetchActiveStaffAccountIds() {
        Set<String> keys = new HashSet<>();
        try {
            var rows = jdbcTemplate.queryForList("SELECT * FROM staff_accounts");
            for (var r : rows) {
                Object eid = r.get("emp_id");
                Object mail = r.get("email");
                if (eid != null) keys.add(eid.toString().toUpperCase());
                if (mail != null) keys.add(mail.toString().toLowerCase());
            }
        } catch (Exception ignored) {
        }
        return keys;
    }

    private boolean upsertStaffAccountCredential(String empId, String email, String fullName, String encodedPassword) {
        try {
            int updated = jdbcTemplate.update(
                    "UPDATE staff_accounts SET password = ?, active = true WHERE UPPER(emp_id) = UPPER(?) OR LOWER(email) = LOWER(?)",
                    encodedPassword, empId, email
            );
            if (updated > 0) return true;

            jdbcTemplate.update(
                    "INSERT INTO staff_accounts (emp_id, email, full_name, password, active, role) VALUES (?, ?, ?, ?, true, 'STAFF')",
                    empId, email, fullName, encodedPassword
            );
            return true;
        } catch (Exception ex) {
            return false;
        }
    }

    private String generateTempPassword() {
        SecureRandom rnd = new SecureRandom();
        return "Rms@" + (100000 + rnd.nextInt(900000));
    }

    // 3. DOWNLOADABLE CSV EXPORTS
    @GetMapping("/downloads/{type}")
    public ResponseEntity<byte[]> downloadCsvReport(@PathVariable String type) {
        String filename;
        String csvContent;

        switch (type.toLowerCase()) {
            case "employees" -> {
                filename = "rms-employees-directory.csv";
                StringBuilder sb = new StringBuilder("Emp ID,Name,Role,Email,Phone,City,State,Joining Date\n");
                for (Employee e : employeeRepository.findAll()) {
                    sb.append(csv(e.getEmpId())).append(',')
                      .append(csv(e.getName())).append(',')
                      .append(csv(e.getRole() != null ? e.getRole().name() : "")).append(',')
                      .append(csv(e.getEmailId())).append(',')
                      .append(csv(e.getPhoneNo())).append(',')
                      .append(csv(e.getCity())).append(',')
                      .append(csv(e.getState())).append(',')
                      .append(csv(e.getJoiningDate() != null ? e.getJoiningDate().toString() : ""))
                      .append('\n');
                }
                csvContent = sb.toString();
            }
            case "payroll" -> {
                filename = "rms-payroll-register.csv";
                StringBuilder sb = new StringBuilder("Emp ID,Name,Role,Month,Basic,HRA,Allowances,Bonus,Tax Deductions,Net Total\n");
                for (Employee e : employeeRepository.findAll()) {
                    BigDecimal allowances = zero(e.getDailyAllowance()).add(zero(e.getTravelAllowance())).add(zero(e.getIncentive()));
                    sb.append(csv(e.getEmpId())).append(',')
                      .append(csv(e.getName())).append(',')
                      .append(csv(e.getRole() != null ? e.getRole().name() : "")).append(',')
                      .append(csv(e.getForMonth())).append(',')
                      .append(zero(e.getBasic())).append(',')
                      .append(zero(e.getHra())).append(',')
                      .append(allowances).append(',')
                      .append(zero(e.getBonus())).append(',')
                      .append(zero(e.getTaxLiability())).append(',')
                      .append(zero(e.getTotal()))
                      .append('\n');
                }
                csvContent = sb.toString();
            }
            case "support" -> {
                filename = "rms-support-tickets.csv";
                StringBuilder sb = new StringBuilder("Ticket No,Emp ID,Staff Name,Category,Subject,Status,Admin Reply,Created At\n");
                for (SupportTicket t : supportTicketRepository.findAllByOrderByCreatedAtDesc()) {
                    sb.append(csv(t.getTicketNumber())).append(',')
                      .append(csv(t.getEmpId())).append(',')
                      .append(csv(t.getStaffName())).append(',')
                      .append(csv(t.getCategory())).append(',')
                      .append(csv(t.getSubject())).append(',')
                      .append(csv(t.getStatus())).append(',')
                      .append(csv(t.getAdminReply())).append(',')
                      .append(csv(t.getCreatedAt() != null ? t.getCreatedAt().toString() : ""))
                      .append('\n');
                }
                csvContent = sb.toString();
            }
            default -> {
                filename = "rms-attendance-report.csv";
                StringBuilder sb = new StringBuilder("Date,Emp ID,Staff Name,Punch In,Punch Out,Status\n");
                try {
                    var rows = jdbcTemplate.queryForList(
                            "SELECT * FROM staff_attendance ORDER BY attendance_date DESC LIMIT 500"
                    );
                    for (var r : rows) {
                        sb.append(csv(String.valueOf(r.getOrDefault("attendance_date", "")))).append(',')
                          .append(csv(String.valueOf(r.getOrDefault("emp_id", "")))).append(',')
                          .append(csv(String.valueOf(r.getOrDefault("staff_name", "")))).append(',')
                          .append(csv(String.valueOf(r.getOrDefault("punch_in_time", "")))).append(',')
                          .append(csv(String.valueOf(r.getOrDefault("punch_out_time", "")))).append(',')
                          .append(csv(String.valueOf(r.getOrDefault("status", ""))))
                          .append('\n');
                    }
                } catch (Exception ignored) {
                }
                csvContent = sb.toString();
            }
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                .body(csvContent.getBytes(StandardCharsets.UTF_8));
    }

    private BigDecimal zero(BigDecimal val) {
        return val != null ? val : BigDecimal.ZERO;
    }

    private String csv(String value) {
        if (value == null) return "\"\"";
        return "\"" + value.replace("\"", "\"\"") + "\"";
    }
}
