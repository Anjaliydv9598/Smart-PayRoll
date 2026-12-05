package com.school.management.staff.repository;

import com.school.management.staff.entity.StaffAttendance;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface StaffAttendanceRepository extends JpaRepository<StaffAttendance, Long> {
    Optional<StaffAttendance> findByEmpIdAndAttendanceDate(String empId, LocalDate attendanceDate);
    List<StaffAttendance> findByEmpIdAndAttendanceDateBetweenOrderByAttendanceDateDesc(
            String empId, LocalDate startDate, LocalDate endDate);
}