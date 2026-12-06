package com.school.management.admin.controller;

import com.school.management.attendance.entity.Attendance;
import com.school.management.attendance.repository.AttendanceRepository;
import com.school.management.leave.entity.Leave;
import com.school.management.leave.repository.LeaveRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
public class AdminAttendanceController {

    private final AttendanceRepository attendanceRepository;
    private final LeaveRepository leaveRepository;

    @GetMapping("/attendance/by-date")
    public List<Attendance> getAttendanceByDate(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        LocalDate target = date != null ? date : LocalDate.now();
        return attendanceRepository.findAll().stream()
                .filter(a -> target.equals(a.getAttendanceDate()))
                .toList();
    }

    @GetMapping("/leaves")
    public List<Leave> getAllLeaves() {
        return leaveRepository.findAll();
    }
}
