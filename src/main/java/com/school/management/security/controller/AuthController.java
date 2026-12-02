package com.school.management.security.controller;

import com.school.management.security.dto.*;
import com.school.management.security.service.AuthService;
import com.school.management.security.service.CustomUserDetails;
import com.school.management.security.service.StaffRegistrationService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final StaffRegistrationService staffRegistrationService;

    public record MessageResponse(String message) {}

    @PostMapping("/login")
    public ResponseEntity<AuthUserResponse> login(
            @Valid @RequestBody LoginRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(authService.login(request, httpRequest));
    }

    @PostMapping("/register/send-otp")
    public ResponseEntity<MessageResponse> sendRegistrationOtp(
            @Valid @RequestBody StaffRegisterRequest request) {
        staffRegistrationService.initiateRegistration(request);
        return ResponseEntity.ok(new MessageResponse("OTP sent to your email. Valid for 5 minutes."));
    }

    @PostMapping("/register/resend-otp")
    public ResponseEntity<MessageResponse> resendRegistrationOtp(
            @RequestBody Map<String, String> payload) {
        staffRegistrationService.resendOtp(payload.get("email"));
        return ResponseEntity.ok(new MessageResponse("A new OTP has been sent to your email."));
    }

    @PostMapping("/register/verify-otp")
    public ResponseEntity<AuthUserResponse> verifyRegistrationOtp(
            @Valid @RequestBody VerifyOtpRequest request,
            HttpServletRequest httpRequest) {
        return ResponseEntity.ok(staffRegistrationService.verifyOtpAndLogin(request, httpRequest));
    }

    @GetMapping("/me")
    public ResponseEntity<AuthUserResponse> me(@AuthenticationPrincipal CustomUserDetails userDetails) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }
        return ResponseEntity.ok(authService.getCurrentUser(userDetails));
    }

    @PostMapping("/change-password")
    public ResponseEntity<MessageResponse> changePassword(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody ChangePasswordRequest request) {
        if (userDetails == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Not authenticated");
        }
        authService.changePassword(userDetails, request);
        return ResponseEntity.ok(new MessageResponse("Password updated successfully"));
    }

    @PostMapping("/logout")
    public ResponseEntity<MessageResponse> logout(
            HttpServletRequest request,
            HttpServletResponse response) {
        HttpSession session = request.getSession(false);
        if (session != null) {
            session.invalidate();
        }
        SecurityContextHolder.clearContext();

        Cookie cookie = new Cookie("JSESSIONID", null);
        cookie.setPath("/");
        cookie.setHttpOnly(true);
        cookie.setMaxAge(0);
        response.addCookie(cookie);

        return ResponseEntity.ok(new MessageResponse("Logged out successfully"));
    }
}
