package com.school.management.student.controller;

import com.school.management.student.dto.AdminPaymentGatewayConfigRequest;
import com.school.management.student.dto.AdminReviewActionRequest;
import com.school.management.student.dto.PaymentGatewayConfigResponse;
import com.school.management.student.dto.StudentFeePaymentSubmitRequest;
import com.school.management.student.dto.StudentFeeReceiptResponse;
import com.school.management.student.service.PaymentGatewayService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.MediaTypeFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@RequiredArgsConstructor
public class PaymentGatewayController {

    private final PaymentGatewayService paymentGatewayService;

    // -------------------------------------------------------------------------
    // STUDENT PAYMENT GATEWAY & RECEIPT ENDPOINTS (/api/student/**)
    // -------------------------------------------------------------------------
    @GetMapping("/api/student/payment-config")
    public ResponseEntity<PaymentGatewayConfigResponse> getStudentPaymentConfig() {
        return ResponseEntity.ok(paymentGatewayService.getConfigForStudent());
    }

    @GetMapping("/api/student/payment-config/qr-image")
    public ResponseEntity<Resource> getStudentQrImage() {
        return serveQrResource();
    }

    @PostMapping("/api/student/fees/pay")
    public ResponseEntity<StudentFeeReceiptResponse> submitStudentFeePayment(
            @Valid @RequestBody StudentFeePaymentSubmitRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(paymentGatewayService.submitStudentPayment(request));
    }

    @GetMapping("/api/student/fees/receipt/{paymentId}")
    public ResponseEntity<StudentFeeReceiptResponse> getFeeReceipt(@PathVariable Long paymentId) {
        return ResponseEntity.ok(paymentGatewayService.getStudentReceipt(paymentId));
    }

    // -------------------------------------------------------------------------
    // ADMIN PAYMENT GATEWAY, QR UPLOAD & VERIFICATION (/api/admin/**)
    // -------------------------------------------------------------------------
    @GetMapping("/api/admin/payment-config")
    public ResponseEntity<PaymentGatewayConfigResponse> getAdminPaymentConfig() {
        return ResponseEntity.ok(paymentGatewayService.getConfigForAdmin());
    }

    @PutMapping("/api/admin/payment-config")
    public ResponseEntity<PaymentGatewayConfigResponse> updateAdminPaymentConfig(
            @Valid @RequestBody AdminPaymentGatewayConfigRequest request) {
        return ResponseEntity.ok(paymentGatewayService.updateConfig(request));
    }

    @PostMapping(value = "/api/admin/payment-config/qr-code", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<PaymentGatewayConfigResponse> uploadQrCode(
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(paymentGatewayService.uploadQrCodeImage(file));
    }

    @GetMapping("/api/admin/payment-config/qr-image")
    public ResponseEntity<Resource> getAdminQrImage() {
        return serveQrResource();
    }

    @PatchMapping("/api/admin/students/payments/{paymentId}/review")
    public ResponseEntity<Object> reviewStudentPayment(
            @PathVariable Long paymentId,
            @Valid @RequestBody AdminReviewActionRequest request) {
        boolean approved = "APPROVED".equalsIgnoreCase(request.status())
                || "VERIFIED".equalsIgnoreCase(request.status());
        paymentGatewayService.verifyOrRejectPayment(paymentId, approved, request.remarks());
        return ResponseEntity.ok(Map.of(
                "message", approved ? "Payment verified and applied to student balance." : "Payment rejected."
        ));
    }

    private ResponseEntity<Resource> serveQrResource() {
        Resource resource = paymentGatewayService.loadQrCodeImage();
        MediaType mediaType = MediaTypeFactory.getMediaType(resource)
                .orElse(MediaType.IMAGE_PNG);
        return ResponseEntity.ok()
                .contentType(mediaType)
                .header(HttpHeaders.CACHE_CONTROL, "no-cache, no-store, must-revalidate")
                .body(resource);
    }
}