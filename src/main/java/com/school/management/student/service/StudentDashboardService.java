package com.school.management.student.service;

import com.school.management.student.dto.StudentDashboardResponse;
import com.school.management.student.dto.StudentDashboardResponse.ActivityItem;
import com.school.management.student.dto.StudentProfileResponse;
import com.school.management.student.dto.StudentProfileUpdateRequest;
import com.school.management.student.entity.*;
import com.school.management.student.entity.StudentEnums.ExamStatus;
import com.school.management.student.entity.StudentEnums.StudentAttendanceStatus;
import com.school.management.student.mapper.StudentMapper;
import com.school.management.student.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class StudentDashboardService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private final StudentAuthService studentAuthService;
    private final StudentRepository studentRepository;
    private final StudentAttendanceRepository attendanceRepository;
    private final StudentFeeAllocationRepository feeAllocationRepository;
    private final StudentExamScheduleRepository examScheduleRepository;
    private final StudentNotificationRepository notificationRepository;
    private final StudentMapper studentMapper;

    @Transactional(readOnly = true)
    public StudentProfileResponse getMyProfile() {
        Student student = studentAuthService.getAuthenticatedStudent();
        return studentMapper.toProfileResponse(student);
    }

    @Transactional
    public StudentProfileResponse updateMyProfile(StudentProfileUpdateRequest request) {
        Student student = studentAuthService.getAuthenticatedStudent();

        if (request.contactNumber() != null && !request.contactNumber().isBlank()) {
            student.setContactNumber(request.contactNumber().trim());
        }
        if (request.address() != null && !request.address().isBlank()) {
            student.setAddress(request.address().trim());
        }
        if (request.parentContact() != null && !request.parentContact().isBlank()) {
            student.setParentContact(request.parentContact().trim());
        }

        Student saved = studentRepository.save(student);
        return studentMapper.toProfileResponse(saved);
    }

    @Transactional(readOnly = true)
    public StudentDashboardResponse getDashboardOverview() {
        Student student = studentAuthService.getAuthenticatedStudent();

        // 1. Overall Attendance Percentage
        List<StudentAttendance> attendanceList =
                attendanceRepository.findByStudentIdOrderByAttendanceDateDesc(student.getId());
        int attendancePercentage = 0;
        if (!attendanceList.isEmpty()) {
            long attendedCount = attendanceList.stream()
                    .filter(a -> a.getStatus() == StudentAttendanceStatus.PRESENT
                            || a.getStatus() == StudentAttendanceStatus.LATE)
                    .count();
            attendancePercentage = (int) Math.round((attendedCount * 100.0) / attendanceList.size());
        }

        // 2. Overall Fee Status (Paid / Partial / Unpaid)
        List<StudentFeeAllocation> feeAllocations =
                feeAllocationRepository.findByStudentIdAndAcademicSessionOrderByIdAsc(
                        student.getId(), student.getAcademicSession());
        String feeStatus = computeOverallFeeStatus(feeAllocations);

        // 3. Notifications & Upcoming Activities
        List<StudentNotification> notifications =
                notificationRepository.findAllForStudent(student.getId(), student.getStudentClass());
        long unreadCount = notifications.stream().filter(n -> !n.isReadStatus()).count();

        List<ActivityItem> activities = new ArrayList<>();

        List<StudentExamSchedule> upcomingExams =
                examScheduleRepository.findByStudentClassAndSectionAndAcademicSessionOrderByExamDateAsc(
                        student.getStudentClass(), student.getSection(), student.getAcademicSession());
        upcomingExams.stream()
                .filter(e -> e.getStatus() == ExamStatus.UPCOMING)
                .limit(2)
                .forEach(exam -> activities.add(new ActivityItem(
                        exam.getId(),
                        exam.getSubjectName() + " Exam",
                        exam.getExamTerm() + " (" + exam.getTimeSlot() + ")",
                        "EXAM",
                        exam.getExamDate().format(DATE_FMT)
                )));

        notifications.stream()
                .limit(3)
                .forEach(n -> activities.add(new ActivityItem(
                        n.getId(),
                        n.getTitle(),
                        n.getMessage(),
                        n.getCategory().name(),
                        n.getEventDate() != null
                                ? n.getEventDate().format(DATE_FMT)
                                : n.getCreatedAt().toLocalDate().format(DATE_FMT)
                )));

        return new StudentDashboardResponse(
                student.getFullName(),
                student.getAdmissionNumber(),
                student.getStudentClass(),
                student.getSection(),
                student.getAcademicSession(),
                student.getTotalSubjects() != null ? student.getTotalSubjects() : 6,
                attendancePercentage,
                feeStatus,
                student.getPerformanceGrade() != null ? student.getPerformanceGrade() : "A+",
                unreadCount,
                activities
        );
    }

    private String computeOverallFeeStatus(List<StudentFeeAllocation> allocations) {
        if (allocations == null || allocations.isEmpty()) {
            return "Paid";
        }
        BigDecimal total = allocations.stream()
                .map(StudentFeeAllocation::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal paid = allocations.stream()
                .map(StudentFeeAllocation::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (paid.compareTo(total) >= 0) {
            return "Paid";
        }
        if (paid.compareTo(BigDecimal.ZERO) > 0) {
            return "Partial";
        }
        return "Unpaid";
    }
}