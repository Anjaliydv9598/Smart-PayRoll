package com.school.management.student.controller;

import com.school.management.student.dto.StudentAttendanceSummaryResponse;
import com.school.management.student.dto.StudentDashboardResponse;
import com.school.management.student.dto.StudentExaminationResponse;
import com.school.management.student.dto.StudentFeeOverviewResponse;
import com.school.management.student.dto.StudentLeaveCreateRequest;
import com.school.management.student.dto.StudentLeaveOverviewResponse;
import com.school.management.student.dto.StudentLeaveOverviewResponse.LeaveItem;
import com.school.management.student.dto.StudentNotificationOverviewResponse;
import com.school.management.student.dto.StudentProfileResponse;
import com.school.management.student.dto.StudentProfileUpdateRequest;
import com.school.management.student.dto.StudentSupportCreateRequest;
import com.school.management.student.dto.StudentSupportQueryResponse;
import com.school.management.student.dto.StudentTimetableResponse;
import com.school.management.student.service.StudentAcademicService;
import com.school.management.student.service.StudentDashboardService;
import com.school.management.student.service.StudentInteractionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentPortalController {

    private final StudentDashboardService studentDashboardService;
    private final StudentAcademicService studentAcademicService;
    private final StudentInteractionService studentInteractionService;

    @GetMapping("/dashboard")
    public ResponseEntity<StudentDashboardResponse> getDashboard() {
        return ResponseEntity.ok(studentDashboardService.getDashboardOverview());
    }

    @GetMapping("/me")
    public ResponseEntity<StudentProfileResponse> getMyProfile() {
        return ResponseEntity.ok(studentDashboardService.getMyProfile());
    }

    @PutMapping("/me/profile")
    public ResponseEntity<StudentProfileResponse> updateMyProfile(
            @Valid @RequestBody StudentProfileUpdateRequest request) {
        return ResponseEntity.ok(studentDashboardService.updateMyProfile(request));
    }

    @GetMapping("/attendance")
    public ResponseEntity<StudentAttendanceSummaryResponse> getAttendance(
            @RequestParam(required = false) String month) {
        return ResponseEntity.ok(studentAcademicService.getAttendance(month));
    }

    @GetMapping("/fees")
    public ResponseEntity<StudentFeeOverviewResponse> getFees() {
        return ResponseEntity.ok(studentAcademicService.getFeeOverview());
    }

    @GetMapping("/timetable")
    public ResponseEntity<StudentTimetableResponse> getTimetable() {
        return ResponseEntity.ok(studentAcademicService.getTimetable());
    }

    @GetMapping("/examinations")
    public ResponseEntity<StudentExaminationResponse> getExaminations() {
        return ResponseEntity.ok(studentAcademicService.getExaminations());
    }

    @GetMapping("/leaves")
    public ResponseEntity<StudentLeaveOverviewResponse> getLeaves() {
        return ResponseEntity.ok(studentInteractionService.getLeaveOverview());
    }

    @PostMapping("/leaves")
    public ResponseEntity<LeaveItem> applyLeave(
            @Valid @RequestBody StudentLeaveCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentInteractionService.applyLeave(request));
    }

    @GetMapping("/notifications")
    public ResponseEntity<StudentNotificationOverviewResponse> getNotifications() {
        return ResponseEntity.ok(studentInteractionService.getNotifications());
    }

    @PatchMapping("/notifications/{id}/read")
    public ResponseEntity<Object> markNotificationRead(@PathVariable Long id) {
        studentInteractionService.markNotificationAsRead(id);
        return ResponseEntity.ok(Map.of("message", "Notification marked as read."));
    }

    @PatchMapping("/notifications/read-all")
    public ResponseEntity<Object> markAllNotificationsRead() {
        studentInteractionService.markAllNotificationsAsRead();
        return ResponseEntity.ok(Map.of("message", "All notifications marked as read."));
    }

    @GetMapping("/support")
    public ResponseEntity<Object> getSupportQueries() {
        return ResponseEntity.ok(studentInteractionService.getMySupportQueries());
    }

    @PostMapping("/support")
    public ResponseEntity<StudentSupportQueryResponse> submitSupportQuery(
            @Valid @RequestBody StudentSupportCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(studentInteractionService.submitSupportQuery(request));
    }
}