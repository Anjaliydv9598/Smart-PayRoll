package com.school.management.security.service;

import com.school.management.employee.entity.Employee;
import com.school.management.employee.entity.Role;
import com.school.management.employee.repository.EmployeeRepository;
import com.school.management.security.dto.AuthUserResponse;
import com.school.management.security.dto.StaffRegisterRequest;
import com.school.management.security.dto.VerifyOtpRequest;
import com.school.management.security.entity.AuthRole;
import com.school.management.security.entity.StaffAccount;
import com.school.management.security.repository.StaffAccountRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
@RequiredArgsConstructor
public class StaffRegistrationService {

    private final StaffAccountRepository staffAccountRepository;
    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String mailFrom;

    private static final long OTP_VALIDITY_MINUTES = 5;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    private record PendingRegistration(
            String fullName,
            String email,
            String phone,
            String encodedPassword,
            String otp,
            LocalDateTime expiresAt
    ) {}

    private final Map<String, PendingRegistration> pendingStore = new ConcurrentHashMap<>();

    public void initiateRegistration(StaffRegisterRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        String phone = req.getPhone().trim();

        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password and Confirm Password do not match.");
        }

        if (staffAccountRepository.findByStaffIdOrEmail(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists. Please sign in.");
        }

        String fullName = (req.getFullName() != null && !req.getFullName().isBlank())
                ? req.getFullName().trim()
                : email.substring(0, email.indexOf('@')).replace('.', ' ');

        String otp = generateOtp();
        PendingRegistration pending = new PendingRegistration(
                fullName,
                email,
                phone,
                passwordEncoder.encode(req.getPassword()),
                otp,
                LocalDateTime.now().plusMinutes(OTP_VALIDITY_MINUTES)
        );
        pendingStore.put(email, pending);
        sendOtpEmail(email, fullName, otp);
    }

    public void resendOtp(String rawEmail) {
        if (rawEmail == null || rawEmail.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required to resend OTP.");
        }
        String email = rawEmail.trim().toLowerCase();
        PendingRegistration existing = pendingStore.get(email);
        if (existing == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No pending registration found. Please register again.");
        }

        String newOtp = generateOtp();
        PendingRegistration updated = new PendingRegistration(
                existing.fullName(),
                existing.email(),
                existing.phone(),
                existing.encodedPassword(),
                newOtp,
                LocalDateTime.now().plusMinutes(OTP_VALIDITY_MINUTES)
        );
        pendingStore.put(email, updated);
        sendOtpEmail(email, existing.fullName(), newOtp);
    }

    @Transactional
    public AuthUserResponse verifyOtpAndLogin(VerifyOtpRequest req, HttpServletRequest httpRequest) {
        String email = req.getEmail().trim().toLowerCase();
        PendingRegistration pending = pendingStore.get(email);

        if (pending == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OTP is wrong or session expired. Please register again.");
        }

        if (LocalDateTime.now().isAfter(pending.expiresAt())) {
            pendingStore.remove(email);
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OTP has expired (valid for 5 minutes only). Click Resend OTP.");
        }

        if (!pending.otp().equals(req.getOtp().trim())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "OTP is wrong. Please check your email and try again.");
        }

        pendingStore.remove(email);

        if (staffAccountRepository.findByStaffIdOrEmail(email).isPresent()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This email is already registered. Please sign in.");
        }

        String generatedStaffId = generateUniqueStaffId();

        Employee employee = new Employee();
        employee.setEmpId(generatedStaffId);
        employee.setName(pending.fullName());
        employee.setRole(Role.TEACHER);
        employee.setEmailId(email);
        employee.setPhoneNo(pending.phone());
        employee.setAadhaarNo("PENDING-UPDATE");
        employee.setPanNo("PENDING-UPD");
        employee.setBasic(new BigDecimal("35000.00"));
        employee.setHra(new BigDecimal("14000.00"));
        employee.setTotal(new BigDecimal("49000.00"));
        employee.setJoiningDate(LocalDate.now());
        Employee savedEmployee = employeeRepository.save(employee);

        StaffAccount account = StaffAccount.builder()
                .employee(savedEmployee)
                .loginStaffId(generatedStaffId)
                .email(email)
                .passwordHash(pending.encodedPassword())
                .authRole(AuthRole.STAFF)
                .active(true)
                .mustChangePassword(false)
                .lastLoginAt(LocalDateTime.now())
                .build();
        StaffAccount savedAccount = staffAccountRepository.save(account);

        // Auto-authenticate session so staff lands directly in StaffPortal
        CustomUserDetails userDetails = new CustomUserDetails(savedAccount);
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                userDetails,
                null,
                userDetails.getAuthorities()
        );
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authToken);
        SecurityContextHolder.setContext(context);

        HttpSession session = httpRequest.getSession(true);
        session.setAttribute(HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);

        return AuthUserResponse.builder()
                .accountId(savedAccount.getId())
                .employeeId(savedEmployee.getEmpId())
                .staffId(savedAccount.getLoginStaffId())
                .name(savedEmployee.getName())
                .email(savedAccount.getEmail())
                .employeeRole(savedEmployee.getRole().name())
                .authRole(savedAccount.getAuthRole().name())
                .active(savedAccount.isActive())
                .mustChangePassword(savedAccount.isMustChangePassword())
                .build();
    }

    private String generateOtp() {
        int number = 100000 + SECURE_RANDOM.nextInt(900000);
        return String.valueOf(number);
    }

    private String generateUniqueStaffId() {
        String candidate;
        do {
            candidate = "TCH-" + (1002 + SECURE_RANDOM.nextInt(8998));
        } while (employeeRepository.existsById(candidate) || staffAccountRepository.findByStaffIdOrEmail(candidate).isPresent());
        return candidate;
    }

    private void sendOtpEmail(String toEmail, String name, String otp) {
        log.info("==========================================================");
        log.info("STAFF REGISTRATION OTP for {} : {} (Valid for 5 minutes)", toEmail, otp);
        log.info("==========================================================");

        if (mailSender != null && mailFrom != null && !mailFrom.isBlank()) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                message.setFrom(mailFrom);
                message.setTo(toEmail);
                message.setSubject("Smart-PayRoll Staff Registration OTP");
                message.setText(
                        "Hello " + name + ",\n\n" +
                        "Your One-Time Password (OTP) for Smart-PayRoll Staff Registration is: " + otp + "\n\n" +
                        "This OTP is valid for 5 minutes only. Do not share it with anyone.\n\n" +
                        "Regards,\nRMS World School • Smart-PayRoll"
                );
                mailSender.send(message);
                log.info("OTP email dispatched via SMTP to {}", toEmail);
            } catch (Exception ex) {
                log.warn("SMTP email send failed (check MAIL_USERNAME/MAIL_PASSWORD). OTP logged above. Reason: {}", ex.getMessage());
            }
        }
    }
}
