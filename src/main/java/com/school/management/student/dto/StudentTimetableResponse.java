package com.school.management.student.dto;

import java.util.List;

public record StudentTimetableResponse(
        String studentClass,
        String section,
        String academicSession,
        int totalSubjects,
        String schoolTiming,
        List<String> timeSlots,
        List<DaySchedule> schedule
) {
    public record DaySchedule(
            String day,
            List<PeriodItem> periods
    ) {}

    public record PeriodItem(
            Long id,
            int periodOrder,
            String timeSlot,
            String subjectName,
            String teacherName,
            boolean isBreak
    ) {}
}