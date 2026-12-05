package com.school.management.student.entity;

public final class StudentEnums {

    private StudentEnums() {
    }

    public enum PaymentTransactionStatus {
        SUCCESS,
        PENDING_VERIFICATION,
        REJECTED,
        FAILED
    }

    public enum StudentStatus {
        ACTIVE,
        INACTIVE,
        SUSPENDED,
        GRADUATED
    }

    public enum StudentAttendanceStatus {
        PRESENT,
        ABSENT,
        LATE,
        HALF_DAY
    }

    public enum FeeStatus {
        PAID,
        PARTIAL,
        UNPAID
    }

    public enum ExamStatus {
        UPCOMING,
        ONGOING,
        COMPLETED
    }

    public enum StudentLeaveStatus {
        PENDING,
        APPROVED,
        REJECTED
    }

    public enum NotificationCategory {
        ANNOUNCEMENT,
        FEE,
        EXAM,
        ATTENDANCE,
        LEAVE,
        TIMETABLE,
        RESULT,
        EVENT
    }

    public enum SupportQueryStatus {
        OPEN,
        IN_PROGRESS,
        RESOLVED
    }
}