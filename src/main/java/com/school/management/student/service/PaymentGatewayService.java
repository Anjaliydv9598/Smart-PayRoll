package com.school.management.student.service;

import com.school.management.student.dto.AdminPaymentGatewayConfigRequest;
import com.school.management.student.dto.PaymentGatewayConfigResponse;
import com.school.management.student.dto.StudentFeePaymentSubmitRequest;
import com.school.management.student.dto.StudentFeeReceiptResponse;
import com.school.management.student.entity.SchoolPaymentConfig;
import com.school.management.student.entity.Student;
import com.school.management.student.entity.StudentEnums.FeeStatus;
import com.school.management.student.entity.StudentEnums.NotificationCategory;
import com.school.management.student.entity.StudentEnums.PaymentTransactionStatus;
import com.school.management.student.entity.StudentFeeAllocation;
import com.school.management.student.entity.StudentFeePayment;
import com.school.management.student.entity.StudentNotification;
import com.school.management.student.repository.SchoolPaymentConfigRepository;
import com.school.management.student.repository.StudentFeeAllocationRepository;
import com.school.management.student.repository.StudentFeePaymentRepository;
import com.school.management.student.repository.StudentNotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PaymentGatewayService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy, hh:mm a", Locale.ENGLISH);
    private static final Set<String> ALLOWED_CONTENT_TYPES = Set.of(
            "image/png", "image/jpeg", "image/jpg", "image/webp"
    );

    private final SchoolPaymentConfigRepository configRepository;
    private final StudentFeeAllocationRepository allocationRepository;
    private final StudentFeePaymentRepository paymentRepository;
    private final StudentNotificationRepository notificationRepository;
    private final StudentAuthService studentAuthService;

    @Value("${app.storage.qr-dir:./uploads/payment-qr}")
    private String qrStorageDir;

    // -------------------------------------------------------------------------
    // 1. PAYMENT GATEWAY CONFIG & QR MANAGEMENT
    // -------------------------------------------------------------------------
    @Transactional
    public SchoolPaymentConfig getOrCreateConfig() {
        return configRepository.findTopByOrderByIdAsc()
                .orElseGet(() -> configRepository.save(SchoolPaymentConfig.builder()
                        .payeeName("RMS WORLD SCHOOL")
                        .upiId("rmsworldschool@upi")
                        .bankName("State Bank of India")
                        .accountHolderName("RMS WORLD SCHOOL")
                        .accountNumber("39845120987")
                        .ifscCode("SBIN0004512")
                        .branchName("Sector 37, Faridabad")
                        .instructions("Scan the QR code using Google Pay, PhonePe, Paytm, Navi UPI, or BHIM UPI, or transfer via NEFT/IMPS. Enter the 12-digit UTR number below to generate your instant receipt.")
                        .autoVerifyPayments(true)
                        .build()));
    }

    @Transactional
    public PaymentGatewayConfigResponse getConfigForStudent() {
        return toConfigResponse(getOrCreateConfig(), "/api/student/payment-config/qr-image");
    }

    @Transactional
    public PaymentGatewayConfigResponse getConfigForAdmin() {
        return toConfigResponse(getOrCreateConfig(), "/api/admin/payment-config/qr-image");
    }

    @Transactional
    public PaymentGatewayConfigResponse updateConfig(AdminPaymentGatewayConfigRequest req) {
        SchoolPaymentConfig config = getOrCreateConfig();
        config.setPayeeName(req.payeeName().trim());
        config.setUpiId(req.upiId().trim());
        if (req.bankName() != null) config.setBankName(req.bankName().trim());
        if (req.accountHolderName() != null) config.setAccountHolderName(req.accountHolderName().trim());
        if (req.accountNumber() != null) config.setAccountNumber(req.accountNumber().trim());
        if (req.ifscCode() != null) config.setIfscCode(req.ifscCode().trim().toUpperCase(Locale.ENGLISH));
        if (req.branchName() != null) config.setBranchName(req.branchName().trim());
        if (req.instructions() != null) config.setInstructions(req.instructions().trim());
        if (req.autoVerifyPayments() != null) config.setAutoVerifyPayments(req.autoVerifyPayments());

        SchoolPaymentConfig saved = configRepository.save(config);
        return toConfigResponse(saved, "/api/admin/payment-config/qr-image");
    }

    @Transactional
    public PaymentGatewayConfigResponse uploadQrCodeImage(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a valid QR code image file.");
        }
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_CONTENT_TYPES.contains(contentType.toLowerCase(Locale.ENGLISH))) {
            throw new IllegalArgumentException("Only PNG, JPG, or WEBP QR code images are allowed.");
        }

        try {
            Path dirPath = Paths.get(qrStorageDir).toAbsolutePath().normalize();
            Files.createDirectories(dirPath);

            SchoolPaymentConfig config = getOrCreateConfig();

            // Delete previous QR file if replacing
            if (config.getQrImageFilename() != null && !config.getQrImageFilename().isBlank()) {
                Path oldFile = dirPath.resolve(config.getQrImageFilename()).normalize();
                Files.deleteIfExists(oldFile);
            }

            String ext = switch (contentType.toLowerCase(Locale.ENGLISH)) {
                case "image/png" -> ".png";
                case "image/webp" -> ".webp";
                default -> ".jpg";
            };
            String filename = "school-qr-" + UUID.randomUUID() + ext;
            Path targetPath = dirPath.resolve(filename).normalize();
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);

            config.setQrImageFilename(filename);
            SchoolPaymentConfig saved = configRepository.save(config);

            return toConfigResponse(saved, "/api/admin/payment-config/qr-image");
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to save QR code image: " + ex.getMessage());
        }
    }

    @Transactional(readOnly = true)
    public Resource loadQrCodeImage() {
        SchoolPaymentConfig config = getOrCreateConfig();
        if (config.getQrImageFilename() == null || config.getQrImageFilename().isBlank()) {
            throw new IllegalArgumentException("No custom QR code image has been uploaded yet.");
        }
        try {
            Path filePath = Paths.get(qrStorageDir)
                    .toAbsolutePath()
                    .normalize()
                    .resolve(config.getQrImageFilename())
                    .normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new IllegalArgumentException("QR code image file not found on server.");
            }
            return resource;
        } catch (Exception ex) {
            throw new IllegalArgumentException("Unable to load QR code image.");
        }
    }

    private PaymentGatewayConfigResponse toConfigResponse(SchoolPaymentConfig cfg, String basePath) {
        boolean hasImage = cfg.getQrImageFilename() != null && !cfg.getQrImageFilename().isBlank();
        long version = cfg.getUpdatedAt() != null
                ? cfg.getUpdatedAt().toEpochSecond(ZoneOffset.UTC)
                : System.currentTimeMillis() / 1000;

        return new PaymentGatewayConfigResponse(
                cfg.getPayeeName(),
                cfg.getUpiId(),
                hasImage,
                hasImage ? basePath + "?v=" + version : null,
                cfg.getBankName(),
                cfg.getAccountHolderName(),
                cfg.getAccountNumber(),
                cfg.getIfscCode(),
                cfg.getBranchName(),
                cfg.getInstructions(),
                cfg.isAutoVerifyPayments(),
                cfg.getUpdatedAt() != null ? cfg.getUpdatedAt().format(TS_FMT) : "",
                List.of("Google Pay", "PhonePe", "Paytm", "Navi UPI", "BHIM UPI", "Bank Transfer")
        );
    }

    // -------------------------------------------------------------------------
    // 2. STUDENT FEE PAYMENT & RECEIPT GENERATION
    // -------------------------------------------------------------------------
    @Transactional
    public StudentFeeReceiptResponse submitStudentPayment(StudentFeePaymentSubmitRequest request) {
        Student student = studentAuthService.getAuthenticatedStudent();
        String utr = request.transactionReference().trim().toUpperCase(Locale.ENGLISH);

        if (paymentRepository.existsByTransactionReferenceIgnoreCase(utr)) {
            throw new IllegalArgumentException("This UTR / Transaction Reference (" + utr + ") has already been submitted.");
        }

        List<StudentFeeAllocation> allocations =
                allocationRepository.findByStudentIdAndAcademicSessionOrderByIdAsc(
                        student.getId(), student.getAcademicSession());

        BigDecimal totalPending = allocations.stream()
                .map(StudentFeeAllocation::getPendingAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (totalPending.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("All fees for the current academic session are already paid.");
        }

        BigDecimal payAmount = request.amount();
        if (payAmount.compareTo(totalPending) > 0) {
            throw new IllegalArgumentException("Payment amount cannot exceed total pending balance of ₹" + totalPending + ".");
        }

        StudentFeeAllocation targetAllocation = null;
        String feeHeadLabel;

        if (request.feeAllocationId() != null && request.feeAllocationId() > 0) {
            targetAllocation = allocations.stream()
                    .filter(a -> a.getId().equals(request.feeAllocationId()))
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException("Selected fee category was not found."));

            if (payAmount.compareTo(targetAllocation.getPendingAmount()) > 0) {
                throw new IllegalArgumentException(
                        "Amount exceeds pending balance of ₹" + targetAllocation.getPendingAmount() + " for " + targetAllocation.getFeeType() + ".");
            }
            feeHeadLabel = targetAllocation.getFeeType();
        } else {
            feeHeadLabel = "Consolidated School Fees";
        }

        SchoolPaymentConfig config = getOrCreateConfig();
        boolean autoVerify = config.isAutoVerifyPayments();

        String normalizedApp = request.paymentApp().trim();
        String modeLabel = normalizedApp.toLowerCase(Locale.ENGLISH).contains("bank")
                ? "Bank Transfer (NEFT/IMPS)"
                : "UPI (" + normalizedApp + ")";

        String receiptNo = generateNextReceiptNumber();

        StudentFeePayment payment = StudentFeePayment.builder()
                .student(student)
                .feeAllocation(targetAllocation)
                .receiptNumber(receiptNo)
                .feeType(feeHeadLabel)
                .amountPaid(payAmount)
                .paymentDate(LocalDate.now())
                .paymentMode(modeLabel)
                .paymentApp(normalizedApp)
                .payerDetail(request.payerDetail() != null ? request.payerDetail().trim() : null)
                .transactionReference(utr)
                .remarks(request.remarks() != null ? request.remarks().trim() : null)
                .status(autoVerify ? PaymentTransactionStatus.SUCCESS : PaymentTransactionStatus.PENDING_VERIFICATION)
                .build();

        StudentFeePayment savedPayment = paymentRepository.save(payment);

        if (autoVerify) {
            applyAmountToAllocations(allocations, targetAllocation, payAmount);
        }

        // Create confirmation notification for the student
        notificationRepository.save(StudentNotification.builder()
                .student(student)
                .title(autoVerify ? "Fee Payment Receipt Generated" : "Fee Payment Submitted")
                .message("Payment of ₹" + payAmount + " via " + normalizedApp + " (UTR: " + utr + ") recorded under Receipt " + receiptNo + ".")
                .category(NotificationCategory.FEE)
                .readStatus(false)
                .build());

        return buildReceiptResponse(savedPayment, student);
    }

    @Transactional(readOnly = true)
    public StudentFeeReceiptResponse getStudentReceipt(Long paymentId) {
        Student student = studentAuthService.getAuthenticatedStudent();
        StudentFeePayment payment = paymentRepository.findByIdAndStudentId(paymentId, student.getId())
                .orElseThrow(() -> new IllegalArgumentException("Fee receipt not found."));
        return buildReceiptResponse(payment, student);
    }

    // -------------------------------------------------------------------------
    // 3. ADMIN VERIFICATION FOR PENDING UTR PAYMENTS
    // -------------------------------------------------------------------------
    @Transactional
    public void verifyOrRejectPayment(Long paymentId, boolean approved, String adminRemarks) {
        StudentFeePayment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Payment record not found."));

        if (payment.getStatus() == PaymentTransactionStatus.SUCCESS) {
            throw new IllegalArgumentException("This payment is already verified.");
        }

        if (approved) {
            payment.setStatus(PaymentTransactionStatus.SUCCESS);
            if (adminRemarks != null && !adminRemarks.isBlank()) {
                payment.setRemarks(adminRemarks.trim());
            }
            Student student = payment.getStudent();
            List<StudentFeeAllocation> allocations =
                    allocationRepository.findByStudentIdAndAcademicSessionOrderByIdAsc(
                            student.getId(), student.getAcademicSession());
            applyAmountToAllocations(allocations, payment.getFeeAllocation(), payment.getAmountPaid());
        } else {
            payment.setStatus(PaymentTransactionStatus.REJECTED);
            if (adminRemarks != null && !adminRemarks.isBlank()) {
                payment.setRemarks(adminRemarks.trim());
            }
        }
        paymentRepository.save(payment);
    }

    private void applyAmountToAllocations(
            List<StudentFeeAllocation> allAllocations,
            StudentFeeAllocation specificAllocation,
            BigDecimal amountToApply) {

        if (specificAllocation != null) {
            BigDecimal updatedPaid = specificAllocation.getPaidAmount().add(amountToApply);
            specificAllocation.setPaidAmount(updatedPaid);
            specificAllocation.setStatus(
                    updatedPaid.compareTo(specificAllocation.getTotalAmount()) >= 0
                            ? FeeStatus.PAID
                            : FeeStatus.PARTIAL
            );
            allocationRepository.save(specificAllocation);
            return;
        }

        // Distribute consolidated payment across unpaid/partial fee heads in order
        BigDecimal remaining = amountToApply;
        for (StudentFeeAllocation alloc : allAllocations) {
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) break;
            BigDecimal headPending = alloc.getPendingAmount();
            if (headPending.compareTo(BigDecimal.ZERO) <= 0) continue;

            BigDecimal apply = remaining.min(headPending);
            BigDecimal updatedPaid = alloc.getPaidAmount().add(apply);
            alloc.setPaidAmount(updatedPaid);
            alloc.setStatus(
                    updatedPaid.compareTo(alloc.getTotalAmount()) >= 0
                            ? FeeStatus.PAID
                            : FeeStatus.PARTIAL
            );
            allocationRepository.save(alloc);
            remaining = remaining.subtract(apply);
        }
    }

    private String generateNextReceiptNumber() {
        long nextSeq = paymentRepository.count() + 1;
        return String.format("RCP-%d-%05d", Year.now().getValue(), nextSeq);
    }

    private StudentFeeReceiptResponse buildReceiptResponse(StudentFeePayment p, Student student) {
        List<StudentFeeAllocation> allocations =
                allocationRepository.findByStudentIdAndAcademicSessionOrderByIdAsc(
                        student.getId(), student.getAcademicSession());

        BigDecimal remainingBalance = allocations.stream()
                .map(StudentFeeAllocation::getPendingAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        String receiptNo = p.getReceiptNumber() != null
                ? p.getReceiptNumber()
                : String.format("RCP-2026-%05d", p.getId());

        String statusLabel = switch (p.getStatus()) {
            case SUCCESS -> "PAID & VERIFIED";
            case PENDING_VERIFICATION -> "PENDING VERIFICATION";
            case REJECTED -> "REJECTED";
            case FAILED -> "FAILED";
        };

        return new StudentFeeReceiptResponse(
                p.getId(),
                receiptNo,
                statusLabel,
                "RMS WORLD SCHOOL",
                "Sector 37, Faridabad, Haryana, India",
                student.getFullName(),
                student.getAdmissionNumber(),
                student.getStudentClass(),
                student.getSection(),
                student.getRollNumber() != null ? student.getRollNumber() : "--",
                student.getFatherName() != null ? student.getFatherName() : "--",
                student.getAcademicSession(),
                p.getFeeType(),
                p.getAmountPaid(),
                remainingBalance,
                p.getPaymentApp() != null ? p.getPaymentApp() : "UPI",
                p.getPaymentMode() != null ? p.getPaymentMode() : "UPI",
                p.getTransactionReference(),
                p.getPayerDetail(),
                p.getPaymentDate().format(DATE_FMT),
                (p.getCreatedAt() != null ? p.getCreatedAt() : LocalDateTime.now()).format(TS_FMT),
                p.getRemarks()
        );
    }
}