package com.school.management.staff.controller;

import com.school.management.attendance.entity.Attendance;
import com.school.management.attendance.repository.AttendanceRepository;
import com.school.management.leave.entity.Leave;
import com.school.management.leave.repository.LeaveRepository;
import com.school.management.payroll.entity.Payroll;
import com.school.management.payroll.repository.PayrollRepository;
import com.school.management.security.service.CustomUserDetails;
import com.school.management.staff.dto.*;
import com.school.management.staff.entity.StaffDocument;
import com.school.management.staff.entity.SupportTicket;
import com.school.management.staff.service.StaffDocumentService;
import com.school.management.staff.service.StaffProfileService;
import com.school.management.staff.service.SupportTicketService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/staff")
@RequiredArgsConstructor
public class StaffPortalController {

    private final StaffProfileService staffProfileService;
    private final StaffDocumentService staffDocumentService;
    private final SupportTicketService supportTicketService;
    private final AttendanceRepository attendanceRepository;
    private final LeaveRepository leaveRepository;
    private final PayrollRepository payrollRepository;

    // 1. My Account & Top Staff Profile Banner
    @GetMapping("/me")
    public ResponseEntity<StaffProfileResponse> getMyProfile(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(staffProfileService.getMyProfile(user.getAccountId()));
    }

    // 2. Personal Information (Permitted Phone Update Only)
    @PutMapping("/me/profile")
    public ResponseEntity<StaffProfileResponse> updatePersonalInfo(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody UpdatePersonalInfoRequest request) {
        return ResponseEntity.ok(staffProfileService.updatePersonalInfo(user.getAccountId(), request));
    }

    // 3. Account Security
    @GetMapping("/security-info")
    public ResponseEntity<AccountSecurityResponse> getSecurityInfo(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(staffProfileService.getAccountSecurity(user.getAccountId()));
    }

    // 4. My Attendance (Scoped to logged-in employeeId: String empId)
    @GetMapping("/attendance")
    public ResponseEntity<List<Attendance>> getMyAttendance(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(attendanceRepository.findByEmployee_EmpId(user.getEmployeeId()));
    }

    // 5. Leave Management (Scoped to logged-in employeeId: String empId)
    @GetMapping("/leaves")
    public ResponseEntity<List<Leave>> getMyLeaves(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(leaveRepository.findByEmployee_EmpId(user.getEmployeeId()));
    }

    // 6. Salary & Payslip (Scoped to logged-in employeeId: String empId)
    @GetMapping("/payroll")
    public ResponseEntity<List<Payroll>> getMyPayroll(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(payrollRepository.findByEmployee_EmpId(user.getEmployeeId()));
    }

    // 7. My Documents (List, Upload, Download - using String employeeId)
    @GetMapping("/documents")
    public ResponseEntity<List<StaffDocumentResponse>> listMyDocuments(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(staffDocumentService.getMyDocuments(user.getEmployeeId()));
    }

    @PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<StaffDocumentResponse> uploadDocument(
            @AuthenticationPrincipal CustomUserDetails user,
            @RequestParam("documentType") String documentType,
            @RequestParam("file") MultipartFile file) throws IOException {
        return ResponseEntity.ok(staffDocumentService.uploadDocument(user.getEmployeeId(), documentType, file));
    }

    @GetMapping("/documents/{documentId}/download")
    public ResponseEntity<Resource> downloadDocument(
            @AuthenticationPrincipal CustomUserDetails user,
            @PathVariable Long documentId) throws IOException {
        StaffDocument meta = staffDocumentService.getDocumentMeta(user.getEmployeeId(), documentId);
        Resource resource = staffDocumentService.loadDocumentFile(user.getEmployeeId(), documentId);

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(
                        meta.getContentType() != null ? meta.getContentType() : "application/octet-stream"))
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + meta.getFileName() + "\"")
                .body(resource);
    }

    // 8. Help & Support Tickets (using String employeeId)
    @GetMapping("/support")
    public ResponseEntity<List<SupportTicket>> getMyTickets(@AuthenticationPrincipal CustomUserDetails user) {
        return ResponseEntity.ok(supportTicketService.getMyTickets(user.getEmployeeId()));
    }

    @PostMapping("/support")
    public ResponseEntity<SupportTicket> createTicket(
            @AuthenticationPrincipal CustomUserDetails user,
            @Valid @RequestBody SupportTicketRequest request) {
        return ResponseEntity.ok(supportTicketService.createTicket(user.getEmployeeId(), request));
    }
}