package com.school.management.staff.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.List;

public class StaffModuleDtos {

    // 1. Personal Information & Address Details
    public record StaffProfileResponse(
            String empId,
            String fullName,
            String email,
            String phone,
            String department,
            String designation,
            String joiningDate,
            String address,
            String city,
            String state,
            String pincode
    ) {}

    public record StaffProfileUpdateRequest(
            @JsonAlias({"phoneNo", "contactNumber", "mobile"})
            @Size(max = 25)
            String phone,

            @Size(max = 300)
            String address,

            @Size(max = 80)
            String city,

            @Size(max = 80)
            String state,

            @Size(max = 15)
            String pincode
    ) {}

    // 2. Attendance: Daily Punch-In & Punch-Out
    public record PunchStatusResponse(
            String date,
            String punchInTime,
            String punchOutTime,
            String workingDuration,
            String status,
            boolean canPunchIn,
            boolean canPunchOut,
            String message
    ) {}

    public record AttendanceLogItem(
            Long id,
            String date,
            String punchInTime,
            String punchOutTime,
            String workingDuration,
            String status,
            String remarks
    ) {}

    public record MonthlyAttendanceResponse(
            String month,
            long presentDays,
            long lateDays,
            long totalMarkedDays,
            PunchStatusResponse todayStatus,
            List<AttendanceLogItem> logs
    ) {}

    // 3. Salary & Downloadable Payslip Receipt
    public record PayslipSummaryItem(
            Long id,
            String receiptNumber,
            String payMonth,
            String paymentDate,
            BigDecimal basicSalary,
            BigDecimal allowances,
            BigDecimal deductions,
            BigDecimal netSalary,
            String status
    ) {}

    public record PayslipReceiptResponse(
            Long payslipId,
            String receiptNumber,
            String schoolName,
            String schoolAddress,
            String empId,
            String staffName,
            String designation,
            String department,
            String payMonth,
            String paymentDate,
            BigDecimal basicSalary,
            BigDecimal hra,
            BigDecimal allowances,
            BigDecimal deductions,
            BigDecimal netSalary,
            String paymentMode,
            String transactionRef,
            String status
    ) {}

    // 4. Help & Support Ticket
    public record SupportTicketRequest(
            @JsonAlias({"type", "issueType"})
            String category,

            @NotBlank(message = "Subject is required")
            @JsonAlias({"title", "issue"})
            @Size(max = 180)
            String subject,

            @NotBlank(message = "Description is required")
            @JsonAlias({"message", "query", "complaint", "details"})
            @Size(max = 1000)
            String description,

            @JsonAlias({"phone", "phoneNo"})
            @Size(max = 30)
            String contactNumber
    ) {}

    public record SupportTicketResponse(
            Long id,
            String ticketNumber,
            String empId,
            String staffName,
            String category,
            String subject,
            String description,
            String contactNumber,
            String adminReply,
            String status,
            String createdDate
    ) {}

    public record AdminTicketReplyRequest(
            @NotBlank(message = "Reply message is required")
            String adminReply,
            String status
    ) {}

    // 5. Change Password & Forgot Password with OTP
    public record ChangePasswordRequest(
            @NotBlank(message = "Current password is required")
            String currentPassword,

            @NotBlank(message = "New password is required")
            @Size(min = 6, message = "New password must be at least 6 characters")
            String newPassword,

            @NotBlank(message = "Confirm password is required")
            String confirmPassword
    ) {}

    public record ForgotPasswordOtpRequest(
            @NotBlank(message = "Registered Email or Phone Number is required")
            @JsonAlias({"email", "phone", "emailOrPhone"})
            String identifier
    ) {}

    public record VerifyOtpRequest(
            @NotBlank(message = "Email or Phone Number is required")
            @JsonAlias({"email", "phone", "emailOrPhone"})
            String identifier,

            @NotBlank(message = "6-digit OTP is required")
            String otp
    ) {}

    public record ResetPasswordWithOtpRequest(
            @NotBlank(message = "Email or Phone Number is required")
            @JsonAlias({"email", "phone", "emailOrPhone"})
            String identifier,

            @NotBlank(message = "6-digit OTP is required")
            String otp,

            @NotBlank(message = "New password is required")
            @Size(min = 6, message = "New password must be at least 6 characters")
            String newPassword,

            @NotBlank(message = "Confirm password is required")
            String confirmPassword
    ) {}
}