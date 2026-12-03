package com.school.management.student.service;

import com.school.management.exception.StudentNotFoundException;
import com.school.management.student.dto.*;
import com.school.management.student.entity.Student;
import com.school.management.student.entity.StudentEnums.StudentStatus;
import com.school.management.student.mapper.StudentMapper;
import com.school.management.student.repository.StudentRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StudentAuthService {

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecurityContextRepository securityContextRepository;
    private final StudentMapper studentMapper;
    private final SecureRandom secureRandom = new SecureRandom();

    @Transactional(readOnly = true)
    public StudentAuthResponse login(
            StudentLoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {

        String identifier = request.admissionNumber().trim();

        Student student = studentRepository.findByAdmissionNumberIgnoreCase(identifier)
                .or(() -> studentRepository.findByEmailIgnoreCase(identifier))
                .orElseThrow(() -> new BadCredentialsException("Invalid Admission Number or Password."));

        if (student.getStatus() != StudentStatus.ACTIVE) {
            throw new DisabledException("Student account is " + student.getStatus() + ". Please contact school administration.");
        }

        if (!passwordEncoder.matches(request.password(), student.getPasswordHash())) {
            throw new BadCredentialsException("Invalid Admission Number or Password.");
        }

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(
                        student.getAdmissionNumber(),
                        null,
                        List.of(new SimpleGrantedAuthority("ROLE_STUDENT"))
                );

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        securityContextRepository.saveContext(context, httpRequest, httpResponse);

        return studentMapper.toAuthResponse(student);
    }

    public void logout(HttpServletRequest request) {
        SecurityContextHolder.clearContext();
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
    }

    @Transactional(readOnly = true)
    public Student getAuthenticatedStudent() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new BadCredentialsException("Student session is not authenticated.");
        }

        String admissionNumber = auth.getName();
        return studentRepository.findByAdmissionNumberIgnoreCase(admissionNumber)
                .orElseThrow(() -> new StudentNotFoundException("Authenticated student record not found."));
    }

    @Transactional(readOnly = true)
    public StudentAuthResponse getCurrentSessionStudent() {
        return studentMapper.toAuthResponse(getAuthenticatedStudent());
    }

    @Transactional
    public Map<String, String> initiateForgotPassword(StudentForgotPasswordRequest request) {
        String identifier = request.identifier().trim();
        Student student = studentRepository.findByAdmissionNumberIgnoreCase(identifier)
                .or(() -> studentRepository.findByEmailIgnoreCase(identifier))
                .orElseThrow(() -> new StudentNotFoundException("No student found with the provided Admission Number or Email."));

        if (student.getStatus() != StudentStatus.ACTIVE) {
            throw new DisabledException("Student account is inactive. Please contact school administration.");
        }

        String otpCode = String.format("%06d", secureRandom.nextInt(1_000_000));
        student.setResetToken(otpCode);
        student.setResetTokenExpiry(LocalDateTime.now().plusMinutes(15));
        studentRepository.save(student);

        return Map.of(
                "message", "Password reset verification code generated. Valid for 15 minutes.",
                "admissionNumber", student.getAdmissionNumber(),
                "resetToken", otpCode
        );
    }

    @Transactional
    public Map<String, String> resetPassword(StudentResetPasswordRequest request) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("New password and confirm password do not match.");
        }

        Student student = studentRepository.findByResetToken(request.resetToken().trim())
                .orElseThrow(() -> new IllegalArgumentException("Invalid password reset code."));

        if (student.getResetTokenExpiry() == null || student.getResetTokenExpiry().isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Password reset code has expired. Please request a new one.");
        }

        if (passwordEncoder.matches(request.newPassword(), student.getPasswordHash())) {
            throw new IllegalArgumentException("New password cannot be the same as your current password.");
        }

        student.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        student.setResetToken(null);
        student.setResetTokenExpiry(null);
        studentRepository.save(student);

        return Map.of("message", "Password has been reset successfully. You may now log in.");
    }

    @Transactional
    public Map<String, String> changePassword(StudentChangePasswordRequest request) {
        if (!request.newPassword().equals(request.confirmPassword())) {
            throw new IllegalArgumentException("New password and confirm password do not match.");
        }

        Student student = getAuthenticatedStudent();

        if (!passwordEncoder.matches(request.currentPassword(), student.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect.");
        }

        if (passwordEncoder.matches(request.newPassword(), student.getPasswordHash())) {
            throw new IllegalArgumentException("New password must be different from your current password.");
        }

        student.setPasswordHash(passwordEncoder.encode(request.newPassword()));
        studentRepository.save(student);

        return Map.of("message", "Password updated successfully.");
    }
}