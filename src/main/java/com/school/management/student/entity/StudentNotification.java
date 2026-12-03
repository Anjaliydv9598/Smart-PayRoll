package com.school.management.student.entity;

import com.school.management.student.entity.StudentEnums.NotificationCategory;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "student_notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentNotification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nullable: when null, notice applies to targetClass or all students
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id")
    private Student student;

    @Column(name = "target_class", length = 30)
    private String targetClass;

    @Column(name = "title", nullable = false, length = 150)
    private String title;

    @Column(name = "message", nullable = false, length = 1000)
    private String message;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 25)
    private NotificationCategory category = NotificationCategory.ANNOUNCEMENT;

    @Builder.Default
    @Column(name = "is_read", nullable = false)
    private boolean readStatus = false;

    @Builder.Default
    @Column(name = "is_activity", nullable = false)
    private boolean activity = false;

    @Column(name = "event_date")
    private LocalDate eventDate;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
    }
}