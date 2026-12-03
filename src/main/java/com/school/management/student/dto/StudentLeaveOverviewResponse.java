package com.school.management.student.dto;

import java.util.List;

public record StudentLeaveOverviewResponse(
        int totalApplications,
        int approvedCount,
        int pendingCount,
        int rejectedCount,
        List<LeaveItem> applications
) {
    public record LeaveItem(
            Long id,
            String leaveType,
            String fromDate,
            String toDate,
            String reason,
            String parentContact,
            String status,
            String adminRemarks,
            String appliedDate
    ) {}
}