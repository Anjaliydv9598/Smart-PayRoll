package com.school.management.student.dto;

import jakarta.validation.constraints.NotBlank;

public record AdminPaymentGatewayConfigRequest(
        @NotBlank(message = "Payee name is required")
        String payeeName,

        @NotBlank(message = "UPI ID is required")
        String upiId,

        String bankName,
        String accountHolderName,
        String accountNumber,
        String ifscCode,
        String branchName,
        String instructions,
        Boolean autoVerifyPayments
) {}