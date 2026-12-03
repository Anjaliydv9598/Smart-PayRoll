package com.school.management.student.controller;

import com.school.management.student.dto.StudentAuthResponse;
import com.school.management.student.dto.StudentChangePasswordRequest;
import com.school.management.student.dto.StudentForgotPasswordRequest;
import com.school.management.student.dto.StudentLoginRequest;
import com.school.management.student.dto.StudentResetPasswordRequest;
import com.school.management.student.service.StudentAuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/student/auth")
@RequiredArgsConstructor
public class StudentAuthController {

    private final StudentAuthService studentAuthService;

    @PostMapping("/login")
    public ResponseEntity<StudentAuthResponse> login(
            @Valid @RequestBody StudentLoginRequest request,
            HttpServletRequest httpRequest,
            HttpServletResponse httpResponse) {
        return ResponseEntity.ok(studentAuthService.login(request, httpRequest, httpResponse));
    }

    @PostMapping("/logout")
    public ResponseEntity<Object> logout(HttpServletRequest request) {
        studentAuthService.logout(request);
        return ResponseEntity.ok(Map.of("message", "Logged out successfully."));
    }

    @GetMapping("/me")
    public ResponseEntity<StudentAuthResponse> currentSession() {
        return ResponseEntity.ok(studentAuthService.getCurrentSessionStudent());
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Object> forgotPassword(
            @Valid @RequestBody StudentForgotPasswordRequest request) {
        return ResponseEntity.ok(studentAuthService.initiateForgotPassword(request));
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Object> resetPassword(
            @Valid @RequestBody StudentResetPasswordRequest request) {
        return ResponseEntity.ok(studentAuthService.resetPassword(request));
    }

    @PostMapping("/change-password")
    public ResponseEntity<Object> changePassword(
            @Valid @RequestBody StudentChangePasswordRequest request) {
        return ResponseEntity.ok(studentAuthService.changePassword(request));
    }
}