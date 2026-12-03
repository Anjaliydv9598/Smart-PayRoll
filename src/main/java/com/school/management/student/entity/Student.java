package com.school.management.student.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.school.management.student.entity.StudentEnums.StudentStatus;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "students",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_students_admission_number", columnNames = "admission_number"),
                @UniqueConstraint(name = "uk_students_email", columnNames = "email")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Student {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Login & Institutional Identifier (e.g., RMS2026001)
    @Column(name = "admission_number", nullable = false, length = 30)
    private String admissionNumber;

    @JsonIgnore
    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    // Personal Information (My Profile)
    @Column(name = "full_name", nullable = false, length = 120)
    private String fullName;

    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    @Column(name = "gender", length = 20)
    private String gender;

    @Column(name = "blood_group", length = 10)
    private String bloodGroup;

    @Column(name = "contact_number", length = 25)
    private String contactNumber;

    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Column(name = "address", length = 500)
    private String address;

    // Parent Information (My Profile)
    @Column(name = "father_name", length = 120)
    private String fatherName;

    @Column(name = "mother_name", length = 120)
    private String motherName;

    @Column(name = "parent_contact", length = 25)
    private String parentContact;

    // Academic Information (Dashboard & My Profile)
    @Column(name = "student_class", nullable = false, length = 30)
    private String studentClass;

    @Column(name = "section", nullable = false, length = 15)
    private String section;

    @Column(name = "roll_number", length = 20)
    private String rollNumber;

    @Column(name = "academic_session", nullable = false, length = 20)
    private String academicSession;

    @Builder.Default
    @Column(name = "total_subjects", nullable = false)
    private Integer totalSubjects = 6;

    @Builder.Default
    @Column(name = "performance_grade", length = 10)
    private String performanceGrade = "A+";

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    private StudentStatus status = StudentStatus.ACTIVE;

    // Forgot Password Support (StudentLogin.jsx)
    @JsonIgnore
    @Column(name = "reset_token", length = 100)
    private String resetToken;

    @JsonIgnore
    @Column(name = "reset_token_expiry")
    private LocalDateTime resetTokenExpiry;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
        if (this.status == null) {
            this.status = StudentStatus.ACTIVE;
        }
        if (this.totalSubjects == null) {
            this.totalSubjects = 6;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}