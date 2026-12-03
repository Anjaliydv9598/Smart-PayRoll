package com.school.management.student.dto;

import java.util.List;

public record StudentDashboardResponse(
        String studentName,
        String admissionNumber,
        String studentClass,
        String section,
        String academicSession,
        int totalSubjects,
        int attendancePercentage,
        String feeStatus,
        String performanceGrade,
        long unreadNotificationCount,
        List<ActivityItem> upcomingActivities
) {
    public record ActivityItem(
            Long id,
            String title,
            String subtitle,
            String category,
            String date
    ) {}
}