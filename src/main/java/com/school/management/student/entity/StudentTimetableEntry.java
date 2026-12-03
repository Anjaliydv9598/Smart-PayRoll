package com.school.management.student.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.DayOfWeek;

@Entity
@Table(name = "student_timetable")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentTimetableEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_class", nullable = false, length = 30)
    private String studentClass;

    @Column(name = "section", nullable = false, length = 15)
    private String section;

    @Column(name = "academic_session", nullable = false, length = 20)
    private String academicSession;

    @Enumerated(EnumType.STRING)
    @Column(name = "day_of_week", nullable = false, length = 15)
    private DayOfWeek dayOfWeek;

    @Column(name = "period_order", nullable = false)
    private Integer periodOrder;

    @Column(name = "time_slot", nullable = false, length = 40)
    private String timeSlot;

    @Column(name = "subject_name", nullable = false, length = 80)
    private String subjectName;

    @Column(name = "teacher_name", length = 100)
    private String teacherName;

    @Builder.Default
    @Column(name = "is_break", nullable = false)
    private boolean breakSlot = false;
}