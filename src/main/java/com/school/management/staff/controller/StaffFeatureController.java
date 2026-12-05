package com.school.management.staff.controller;

import com.school.management.staff.dto.StaffModuleDtos.*;
import com.school.management.staff.service.StaffPasswordOtpService;
import com.school.management.staff.service.StaffPortalFeatureService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
public class StaffFeatureController {

    private final StaffPortalFeatureService featureService;
    private final StaffPasswordOtpService passwordOtpService;

    // 1. Attendance: Daily Punch-In & Punch-Out
    @GetMapping("/api/staff/attendance/today")
    public PunchStatusResponse getTodayPunch() {
        return featureService.getTodayPunchStatus();
    }

    @PostMapping("/api/staff/attendance/punch-in")
    public PunchStatusResponse punchIn() {
        return featureService.punchIn();
    }

    @PostMapping("/api/staff/attendance/punch-out")
    public PunchStatusResponse punchOut() {
        return featureService.punchOut();
    }

    // 2. My Documents: Delete Document
    @DeleteMapping("/api/staff/documents/{documentId}")
    public Map<String, String> deleteDocument(@PathVariable Long documentId) {
        return featureService.deleteDocument(documentId);
    }

    // 3. Salary & Downloadable Payslip Receipt
    @GetMapping("/api/staff/salary/payslip/{payslipId}/receipt")
    public PayslipReceiptResponse getPayslipReceipt(@PathVariable Long payslipId) {
        return featureService.getPayslipReceipt(payslipId);
    }

    // 4. Admin Help & Support Ticket Management
    @GetMapping("/api/admin/support")
    public List<SupportTicketResponse> getAllSupportTicketsForAdmin() {
        return featureService.getAllTicketsForAdmin();
    }

    @PatchMapping("/api/admin/support/{ticketId}/reply")
    public SupportTicketResponse replySupportTicketAsAdmin(
            @PathVariable Long ticketId,
            @Valid @RequestBody AdminTicketReplyRequest request) {
        return featureService.replyToTicketAsAdmin(ticketId, request);
    }

    // 5. Forgot Password with OTP (Email or Phone) & Verification
    @PostMapping("/api/staff/auth/forgot-password")
    public Map<String, Object> sendForgotPasswordOtp(@Valid @RequestBody ForgotPasswordOtpRequest request) {
        return passwordOtpService.sendOtp(request);
    }

    @PostMapping("/api/staff/auth/verify-otp")
    public Map<String, Object> verifyForgotPasswordOtp(@Valid @RequestBody VerifyOtpRequest request) {
        return passwordOtpService.verifyOtp(request);
    }

    @PostMapping("/api/staff/auth/reset-password")
    public Map<String, String> resetPasswordWithOtp(@Valid @RequestBody ResetPasswordWithOtpRequest request) {
        return passwordOtpService.resetPasswordWithOtp(request);
    }
}
