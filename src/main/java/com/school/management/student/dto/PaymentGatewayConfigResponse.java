package com.school.management.student.dto;

import java.util.List;

public record PaymentGatewayConfigResponse(
        String payeeName,
        String upiId,
        boolean hasQrImage,
        String qrImageUrl,
        String bankName,
        String accountHolderName,
        String accountNumber,
        String ifscCode,
        String branchName,
        String instructions,
        boolean autoVerifyPayments,
        String lastUpdated,
        List<String> supportedApps
) {}