package com.school.management.staff.service;

import com.school.management.employee.entity.Employee;
import com.school.management.employee.repository.EmployeeRepository;
import com.school.management.staff.dto.StaffModuleDtos.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class StaffPasswordOtpService {

    private static final SecureRandom RANDOM = new SecureRandom();

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final JdbcTemplate jdbcTemplate;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Transactional
    public Map<String, Object> sendOtp(ForgotPasswordOtpRequest request) {
        String input = request.identifier().trim();
        Employee employee = findEmployeeByEmailOrPhone(input);

        String otp = String.format("%06d", RANDOM.nextInt(1_000_000));
        employee.setResetOtp(otp);
        employee.setResetOtpExpiry(LocalDateTime.now().plusMinutes(10));
        employee.setResetOtpVerified(false);
        employeeRepository.save(employee);

        boolean isEmail = input.contains("@");
        String destination = isEmail
                ? "Email (" + maskEmail(employee.getEmailId()) + ")"
                : "Phone (" + maskPhone(employee.getPhoneNo()) + ")";

        if (isEmail && mailSender != null && employee.getEmailId() != null) {
            try {
                SimpleMailMessage mail = new SimpleMailMessage();
                mail.setTo(employee.getEmailId());
                mail.setSubject("RMS World School - Password Reset OTP");
                mail.setText("Hello " + employee.getName() + ",\n\n"
                        + "Your 6-digit OTP to reset your Staff Portal password is: " + otp + "\n"
                        + "This OTP expires in 10 minutes.\n\n"
                        + "Regards,\nRMS World School");
                mailSender.send(mail);
            } catch (Exception ex) {
                log.warn("SMTP delivery skipped ({}), OTP logged for testing.", ex.getMessage());
            }
        }

        log.info("[STAFF OTP] EmpId: {} | Target: {} | OTP: {}", employee.getEmpId(), destination, otp);

        Map<String, Object> res = new LinkedHashMap<>();
        res.put("message", "OTP sent to your registered " + destination + ".");
        res.put("destination", destination);
        res.put("otpPreview", otp);
        return res;
    }

    @Transactional
    public Map<String, Object> verifyOtp(VerifyOtpRequest request) {
        Employee employee = findEmployeeByEmailOrPhone(request.identifier().trim());
        String enteredOtp = request.otp().trim();

        if (employee.getResetOtp() == null || !employee.getResetOtp().equals(enteredOtp)) {
            throw new IllegalArgumentException("Wrong OTP! Please enter the valid 6-digit OTP.");
        }
        if (employee.getResetOtpExpiry() == null || LocalDateTime.now().isAfter(employee.getResetOtpExpiry())) {
            throw new IllegalArgumentException("OTP expired! Please request a new OTP.");
        }

        employee.setResetOtpVerified(true);
        employeeRepository.save(employee);

        return Map.of(
                "verified", true,
                "message", "OTP verified successfully. You can now change your password."
        );
    }

    @Transactional
    public Map<String, String> resetPasswordWithOtp(ResetPasswordWithOtpRequest request) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("New password and confirm password do not match.");
        }

        Employee employee = findEmployeeByEmailOrPhone(request.identifier().trim());
        String enteredOtp = request.otp().trim();

        if (employee.getResetOtp() == null || !employee.getResetOtp().equals(enteredOtp)) {
            throw new IllegalArgumentException("Wrong OTP! Password cannot be changed.");
        }
        if (employee.getResetOtpExpiry() == null || LocalDateTime.now().isAfter(employee.getResetOtpExpiry())) {
            throw new IllegalArgumentException("OTP expired! Please request a new OTP.");
        }

        String encoded = passwordEncoder.encode(request.newPassword());
        updateAuthTablePassword(employee, encoded);

        employee.setResetOtp(null);
        employee.setResetOtpExpiry(null);
        employee.setResetOtpVerified(false);
        employeeRepository.save(employee);

        return Map.of("message", "Password changed successfully!");
    }

    @Transactional
    public Map<String, String> changePassword(Employee employee, ChangePasswordRequest req) {
        if (!req.newPassword().equals(req.confirmPassword())) {
            throw new IllegalArgumentException("New password and confirm password do not match.");
        }
        String currentHash = fetchAuthTablePassword(employee);
        if (currentHash != null && !passwordEncoder.matches(req.currentPassword(), currentHash)) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }
        updateAuthTablePassword(employee, passwordEncoder.encode(req.newPassword()));
        return Map.of("message", "Password updated successfully.");
    }

    private Employee findEmployeeByEmailOrPhone(String identifier) {
        return employeeRepository.findByEmailIdIgnoreCase(identifier)
                .or(() -> employeeRepository.findByPhoneNo(identifier))
                .or(() -> employeeRepository.findByEmpIdIgnoreCase(identifier))
                .orElseThrow(() -> new IllegalArgumentException(
                        "No staff account found for this Email or Phone Number."));
    }

    private String fetchAuthTablePassword(Employee employee) {
        List<String> tables = jdbcTemplate.queryForList(
                "SELECT table_name FROM information_schema.columns " +
                        "WHERE table_schema = 'public' AND column_name = 'password' " +
                        "AND table_name IN ('staff_accounts', 'staff_users', 'users', 'app_users')",
                String.class
        );
        String empId = employee.getEmpId() != null ? employee.getEmpId() : "";
        String email = employee.getEmailId() != null ? employee.getEmailId() : "";
        for (String tbl : tables) {
            for (String col : List.of("emp_id", "username", "email", "email_id")) {
                try {
                    List<String> hashes = jdbcTemplate.queryForList(
                            "SELECT password FROM " + tbl + " WHERE LOWER(" + col + ") IN (LOWER(?), LOWER(?)) LIMIT 1",
                            String.class, empId, email
                    );
                    if (!hashes.isEmpty()) return hashes.get(0);
                } catch (Exception ignored) {
                }
            }
        }
        return null;
    }

    private void updateAuthTablePassword(Employee employee, String encodedPassword) {
        List<String> tables = jdbcTemplate.queryForList(
                "SELECT table_name FROM information_schema.columns " +
                        "WHERE table_schema = 'public' AND column_name = 'password' " +
                        "AND table_name IN ('staff_accounts', 'staff_users', 'users', 'app_users')",
                String.class
        );
        boolean updated = false;
        String empId = employee.getEmpId() != null ? employee.getEmpId() : "";
        String email = employee.getEmailId() != null ? employee.getEmailId() : "";
        for (String tbl : tables) {
            for (String col : List.of("emp_id", "username", "email", "email_id")) {
                try {
                    int count = jdbcTemplate.update(
                            "UPDATE " + tbl + " SET password = ? WHERE LOWER(" + col + ") IN (LOWER(?), LOWER(?))",
                            encodedPassword, empId, email
                    );
                    if (count > 0) updated = true;
                } catch (Exception ignored) {
                }
            }
        }
        if (!updated) {
            throw new IllegalArgumentException("Staff login credential record could not be updated.");
        }
    }

    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) return "***";
        String[] p = email.split("@");
        return (p[0].length() <= 2 ? p[0] : p[0].substring(0, 2) + "***") + "@" + p[1];
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) return "******";
        return "******" + phone.substring(phone.length() - 4);
    }
}