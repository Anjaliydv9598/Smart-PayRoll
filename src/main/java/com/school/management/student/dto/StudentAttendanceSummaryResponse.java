package com.school.management.student.dto;

import java.util.List;

public record StudentAttendanceSummaryResponse(
        String selectedMonth,
        List<String> availableMonths,
        int totalWorkingDays,
        int presentDays,
        int absentDays,
        int lateDays,
        int attendancePercentage,
        List<AttendanceRecordItem> records
) {
    public record AttendanceRecordItem(
            Long id,
            String isoDate,
            String formattedDate,
            String day,
            String checkIn,
            String checkOut,
            String status,
            String remarks
    ) {}
}