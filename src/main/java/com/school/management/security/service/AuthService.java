package com.school.management.security.service;

import com.school.management.security.dto.AuthUserResponse;
import com.school.management.security.dto.ChangePasswordRequest;
import com.school.management.security.dto.LoginRequest;
import com.school.management.security.entity.StaffAccount;
import com.school.management.security.repository.StaffAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final StaffAccountRepository staffAccountRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public AuthUserResponse login(LoginRequest request, HttpServletRequest httpRequest) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getIdentifier().trim(),
                        request.getPassword()
                )
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        if (!userDetails.isActive()) {
            throw new DisabledException("Your account is deactivated. Contact Administration.");
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);

        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

        StaffAccount account = staffAccountRepository.findById(userDetails.getAccountId())
                .orElseThrow(() -> new BadCredentialsException("Account not found"));
        account.setLastLoginAt(LocalDateTime.now());
        staffAccountRepository.save(account);

        return mapToResponse(account);
    }

    @Transactional(readOnly = true)
    public AuthUserResponse getCurrentUser(CustomUserDetails userDetails) {
        StaffAccount account = staffAccountRepository.findById(userDetails.getAccountId())
                .orElseThrow(() -> new BadCredentialsException("Account not found"));
        return mapToResponse(account);
    }

    @Transactional
    public void changePassword(CustomUserDetails userDetails, ChangePasswordRequest request) {
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new IllegalArgumentException("New password and confirm password do not match");
        }

        StaffAccount account = staffAccountRepository.findById(userDetails.getAccountId())
                .orElseThrow(() -> new BadCredentialsException("Account not found"));

        if (!passwordEncoder.matches(request.getCurrentPassword(), account.getPasswordHash())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }

        if (passwordEncoder.matches(request.getNewPassword(), account.getPasswordHash())) {
            throw new IllegalArgumentException("New password must be different from your current password");
        }

        account.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        account.setPasswordChangedAt(LocalDateTime.now());
        account.setMustChangePassword(false);
        staffAccountRepository.save(account);
    }

    private AuthUserResponse mapToResponse(StaffAccount account) {
        return AuthUserResponse.builder()
                .accountId(account.getId())
                .employeeId(account.getEmployee().getEmpId())
                .staffId(account.getLoginStaffId())
                .name(account.getEmployee().getName())
                .email(account.getEmail())
                .employeeRole(account.getEmployee().getRole().name())
                .authRole(account.getAuthRole().name())
                .active(account.isActive())
                .mustChangePassword(account.isMustChangePassword())
                .build();
    }
}
