package com.school.management.student.entity;

import com.school.management.student.entity.StudentEnums.ExamStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;

@Entity
@Table(name = "student_exam_schedules")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentExamSchedule {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_class", nullable = false, length = 30)
    private String studentClass;

    @Column(name = "section", nullable = false, length = 15)
    private String section;

    @Column(name = "academic_session", nullable = false, length = 20)
    private String academicSession;

    @Column(name = "exam_term", nullable = false, length = 60)
    private String examTerm;

    @Column(name = "subject_name", nullable = false, length = 80)
    private String subjectName;

    @Column(name = "exam_date", nullable = false)
    private LocalDate examDate;

    @Column(name = "time_slot", nullable = false, length = 40)
    private String timeSlot;

    @Column(name = "room_number", length = 30)
    private String roomNumber;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private ExamStatus status = ExamStatus.UPCOMING;
}