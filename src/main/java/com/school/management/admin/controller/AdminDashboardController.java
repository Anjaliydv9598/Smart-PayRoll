package com.school.management.admin.controller;

import com.school.management.admin.dto.AdminDashboardResponse;
import com.school.management.admin.dto.EmployeeDistributionResponse;
import com.school.management.admin.service.AdminDashboardService;
import com.school.management.admin.service.AdminDashboardService.AdminOverviewResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class AdminDashboardController {

    private final AdminDashboardService dashboardService;

    @GetMapping("/summary")
    public ResponseEntity<AdminDashboardResponse> getLiveSummary() {
        return ResponseEntity.ok(dashboardService.getLiveDashboardSummary());
    }

    @GetMapping("/distribution")
    public ResponseEntity<EmployeeDistributionResponse> getDistribution() {
        return ResponseEntity.ok(dashboardService.getEmployeeDistribution());
    }

    @GetMapping("/overview")
    public ResponseEntity<AdminOverviewResponse> getOverview() {
        return ResponseEntity.ok(dashboardService.getFullOverview());
    }

    @GetMapping("/calculate")
    public ResponseEntity<AdminDashboardResponse> calculate(
            @RequestParam long totalEmployees,
            @RequestParam long presentToday,
            @RequestParam long onLeave,
            @RequestParam long absentToday) {

        AdminDashboardResponse response =
                dashboardService.getDashboardSummary(
                        totalEmployees,
                        presentToday,
                        onLeave,
                        absentToday
                );

        return ResponseEntity.ok(response);
    }
}
