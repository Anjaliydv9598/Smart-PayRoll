package com.school.management.student.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record StudentFeePaymentSubmitRequest(
        // Null or 0 means pay across all pending fee heads
        Long feeAllocationId,

        @NotNull(message = "Payment amount is required")
        @Positive(message = "Payment amount must be greater than zero")
        BigDecimal amount,

        @NotBlank(message = "Payment app / method is required")
        String paymentApp,

        @NotBlank(message = "UTR / Transaction Reference number is required")
        @Size(min = 6, max = 50, message = "UTR / Reference number must be between 6 and 50 characters")
        String transactionReference,

        @Size(max = 120, message = "Payer UPI/Account info cannot exceed 120 characters")
        String payerDetail,

        @Size(max = 300, message = "Remarks cannot exceed 300 characters")
        String remarks
) {}
