package com.school.management.student.dto;

import java.math.BigDecimal;
import java.util.List;

public record StudentFeeOverviewResponse(
        String academicSession,
        BigDecimal totalFees,
        BigDecimal paidAmount,
        BigDecimal pendingAmount,
        String paymentStatus,
        double paidPercentage,
        List<FeeDetailItem> feeDetails,
        List<PaymentHistoryItem> paymentHistory
) {
    public record FeeDetailItem(
            Long id,
            String feeType,
            BigDecimal totalAmount,
            BigDecimal paidAmount,
            BigDecimal pendingAmount,
            String dueDate,
            String status
    ) {}

    public record PaymentHistoryItem(
            Long id,
            String receiptNumber,
            String feeType,
            BigDecimal amountPaid,
            String paymentDate,
            String paymentMode,
            String paymentApp,
            String transactionReference,
            String status
    ) {}
}