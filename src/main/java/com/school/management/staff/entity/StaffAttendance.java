package com.school.management.staff.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(
        name = "staff_attendance",
        uniqueConstraints = @UniqueConstraint(columnNames = {"emp_id", "attendance_date"})
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StaffAttendance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "emp_id", nullable = false, length = 50)
    private String empId;

    @Column(name = "attendance_date", nullable = false)
    private LocalDate attendanceDate;

    @Column(name = "punch_in_time")
    private LocalTime punchInTime;

    @Column(name = "punch_out_time")
    private LocalTime punchOutTime;

    @Column(name = "working_duration", length = 30)
    private String workingDuration;

    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private String status = "PRESENT";

    @Column(name = "remarks", length = 255)
    private String remarks;
}