package com.school.management.student.controller;

import com.school.management.student.dto.AdminReviewActionRequest;
import com.school.management.student.dto.AdminStudentAttendanceRequest;
import com.school.management.student.dto.AdminStudentCreateRequest;
import com.school.management.student.dto.AdminStudentExamRequest;
import com.school.management.student.dto.AdminStudentFeeRequest;
import com.school.management.student.dto.AdminStudentTimetableRequest;
import com.school.management.student.dto.AdminStudentUpdateRequest;
import com.school.management.student.dto.StudentProfileResponse;
import com.school.management.student.service.AdminStudentService;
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
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/students")
@RequiredArgsConstructor
public class AdminStudentController {

    private final AdminStudentService adminStudentService;

    @PostMapping
    public ResponseEntity<StudentProfileResponse> createStudent(
            @Valid @RequestBody AdminStudentCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminStudentService.createStudent(request));
    }

    @GetMapping
    public ResponseEntity<Object> getAllStudents() {
        return ResponseEntity.ok(adminStudentService.getAllStudents());
    }

    @GetMapping("/{id}")
    public ResponseEntity<StudentProfileResponse> getStudent(@PathVariable Long id) {
        return ResponseEntity.ok(adminStudentService.getStudentById(id));
    }

    @PutMapping("/{id}")
    public ResponseEntity<StudentProfileResponse> updateStudent(
            @PathVariable Long id,
            @RequestBody AdminStudentUpdateRequest request) {
        return ResponseEntity.ok(adminStudentService.updateStudent(id, request));
    }

    @PostMapping("/{id}/reset-password")
    public ResponseEntity<Object> resetPassword(
            @PathVariable Long id,
            @RequestBody Map<String, String> payload) {
        adminStudentService.resetStudentPassword(id, payload.get("newPassword"));
        return ResponseEntity.ok(Map.of("message", "Student password reset successfully."));
    }

    @PostMapping("/{id}/attendance")
    public ResponseEntity<Object> markAttendance(
            @PathVariable Long id,
            @Valid @RequestBody AdminStudentAttendanceRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminStudentService.markAttendance(id, request));
    }

    @PostMapping("/{id}/fees/allocate")
    public ResponseEntity<Object> allocateFee(
            @PathVariable Long id,
            @Valid @RequestBody AdminStudentFeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminStudentService.allocateFee(id, request));
    }

    @PostMapping("/{id}/fees/pay")
    public ResponseEntity<Object> recordFeePayment(
            @PathVariable Long id,
            @Valid @RequestBody AdminStudentFeeRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminStudentService.recordFeePayment(id, request));
    }

    @PostMapping("/timetable")
    public ResponseEntity<Object> addTimetableEntry(
            @Valid @RequestBody AdminStudentTimetableRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminStudentService.addTimetableEntry(request));
    }

    @PostMapping("/examinations/schedule")
    public ResponseEntity<Object> addExamSchedule(
            @Valid @RequestBody AdminStudentExamRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminStudentService.addExamSchedule(request));
    }

    @PostMapping("/{id}/examinations/result")
    public ResponseEntity<Object> addExamResult(
            @PathVariable Long id,
            @Valid @RequestBody AdminStudentExamRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminStudentService.addExamResult(id, request));
    }

    @PostMapping("/notifications")
    public ResponseEntity<Object> publishNotification(@RequestBody Map<String, Object> payload) {
        Long studentId = payload.get("studentId") != null
                ? Long.valueOf(payload.get("studentId").toString())
                : null;
        String targetClass = (String) payload.get("targetClass");
        String title = (String) payload.get("title");
        String message = (String) payload.get("message");
        String category = (String) payload.get("category");

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(adminStudentService.publishNotification(studentId, targetClass, title, message, category));
    }

    @PatchMapping("/leaves/{leaveId}")
    public ResponseEntity<Object> reviewLeave(
            @PathVariable Long leaveId,
            @Valid @RequestBody AdminReviewActionRequest request) {
        adminStudentService.reviewLeaveApplication(leaveId, request);
        return ResponseEntity.ok(Map.of("message", "Student leave application updated."));
    }

    @PatchMapping("/support/{queryId}")
    public ResponseEntity<Object> resolveSupport(
            @PathVariable Long queryId,
            @Valid @RequestBody AdminReviewActionRequest request) {
        adminStudentService.resolveSupportQuery(queryId, request);
        return ResponseEntity.ok(Map.of("message", "Student support query updated."));
    }
}