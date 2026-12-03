package com.school.management.student.dto;

import java.util.List;

public record StudentNotificationOverviewResponse(
        int totalNotifications,
        int unreadCount,
        int readCount,
        List<NotificationItem> notifications
) {
    public record NotificationItem(
            Long id,
            String title,
            String message,
            String category,
            boolean read,
            String date
    ) {}
}