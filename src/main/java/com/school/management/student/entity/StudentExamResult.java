package com.school.management.student.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "student_exam_results")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StudentExamResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(name = "academic_session", nullable = false, length = 20)
    private String academicSession;

    @Column(name = "exam_term", nullable = false, length = 60)
    private String examTerm;

    @Column(name = "subject_name", nullable = false, length = 80)
    private String subjectName;

    @Column(name = "max_marks", nullable = false)
    private Double maxMarks;

    @Column(name = "marks_obtained", nullable = false)
    private Double marksObtained;

    @Column(name = "grade", length = 10)
    private String grade;

    @Column(name = "remarks", length = 255)
    private String remarks;
}