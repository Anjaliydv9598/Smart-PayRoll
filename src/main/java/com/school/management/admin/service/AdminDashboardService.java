package com.school.management.admin.service;

import com.school.management.admin.dto.AdminDashboardResponse;
import com.school.management.admin.dto.EmployeeDistributionResponse;
import com.school.management.employee.entity.Employee;
import com.school.management.employee.repository.EmployeeRepository;
import com.school.management.staff.entity.SupportTicket;
import com.school.management.staff.repository.SupportTicketRepository;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminDashboardService {

    private final EmployeeRepository employeeRepository;
    private final SupportTicketRepository supportTicketRepository;
    private final JdbcTemplate jdbcTemplate;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class AdminOverviewResponse {
        private AdminDashboardResponse summary;
        private EmployeeDistributionResponse distribution;
        private BigDecimal totalMonthlyPayroll;
        private long openTicketsCount;
        private long totalTicketsCount;
        private long pendingLeavesCount;
        private long missingPunchOutCount;
        private String schoolName;
        private String academicSession;
    }

    public AdminDashboardResponse getDashboardSummary(
            long totalEmployees,
            long presentToday,
            long onLeave,
            long absentToday) {

        double percentage = totalEmployees == 0
                ? 0.0
                : (presentToday * 100.0) / totalEmployees;

        return AdminDashboardResponse.builder()
                .totalEmployees(totalEmployees)
                .presentToday(presentToday)
                .onLeave(onLeave)
                .absentToday(absentToday)
                .attendancePercentage(Math.round(percentage * 100.0) / 100.0)
                .build();
    }

    public AdminDashboardResponse getLiveDashboardSummary() {
        long totalEmployees = employeeRepository.count();
        long presentToday = queryCountSafe(
                "SELECT COUNT(*) FROM staff_attendance WHERE attendance_date = ? AND UPPER(status) IN ('PRESENT', 'LATE', 'HALF_DAY')",
                LocalDate.now()
        );
        long onLeave = queryCountSafe(
                "SELECT COUNT(*) FROM staff_leaves WHERE UPPER(status) = 'APPROVED' AND ? BETWEEN start_date AND end_date",
                LocalDate.now()
        );
        long absentToday = Math.max(0L, totalEmployees - presentToday - onLeave);
        return getDashboardSummary(totalEmployees, presentToday, onLeave, absentToday);
    }

    public EmployeeDistributionResponse getEmployeeDistribution() {
        List<Employee> employees = employeeRepository.findAll();
        long teaching = 0;
        long admin = 0;
        long nonTeaching = 0;

        for (Employee emp : employees) {
            String roleName = emp.getRole() != null ? emp.getRole().name().toUpperCase() : "STAFF";
            if (roleName.contains("TEACH") || roleName.contains("FACULTY") || roleName.contains("PRINCIPAL") || roleName.contains("HOD")) {
                teaching++;
            } else if (roleName.contains("ADMIN") || roleName.contains("ACCOUNT") || roleName.contains("HR") || roleName.contains("CLERK") || roleName.contains("MANAGER")) {
                admin++;
            } else {
                nonTeaching++;
            }
        }

        return EmployeeDistributionResponse.builder()
                .teachingStaff(teaching)
                .nonTeachingStaff(nonTeaching)
                .administrativeStaff(admin)
                .totalEmployees(employees.size())
                .build();
    }

    public AdminOverviewResponse getFullOverview() {
        AdminDashboardResponse summary = getLiveDashboardSummary();
        EmployeeDistributionResponse distribution = getEmployeeDistribution();

        List<Employee> employees = employeeRepository.findAll();
        BigDecimal totalMonthlyPayroll = employees.stream()
                .map(e -> e.getTotal() != null ? e.getTotal() : (e.getBasic() != null ? e.getBasic() : BigDecimal.ZERO))
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<SupportTicket> allTickets = supportTicketRepository.findAllByOrderByCreatedAtDesc();
        long openTickets = allTickets.stream()
                .filter(t -> !"RESOLVED".equalsIgnoreCase(t.getStatus()) && !"CLOSED".equalsIgnoreCase(t.getStatus()))
                .count();

        long pendingLeaves = queryCountSafe("SELECT COUNT(*) FROM staff_leaves WHERE UPPER(status) = 'PENDING'");
        long missingPunchOut = queryCountSafe(
                "SELECT COUNT(*) FROM staff_attendance WHERE attendance_date = ? AND punch_in_time IS NOT NULL AND punch_out_time IS NULL",
                LocalDate.now()
        );

        return AdminOverviewResponse.builder()
                .summary(summary)
                .distribution(distribution)
                .totalMonthlyPayroll(totalMonthlyPayroll)
                .openTicketsCount(openTickets)
                .totalTicketsCount(allTickets.size())
                .pendingLeavesCount(pendingLeaves)
                .missingPunchOutCount(missingPunchOut)
                .schoolName("RMS World School")
                .academicSession("2026–2027")
                .build();
    }

    private long queryCountSafe(String sql, Object... args) {
        try {
            Long val = jdbcTemplate.queryForObject(sql, Long.class, args);
            return val != null ? val : 0L;
        } catch (Exception ex) {
            return 0L;
        }
    }
}
