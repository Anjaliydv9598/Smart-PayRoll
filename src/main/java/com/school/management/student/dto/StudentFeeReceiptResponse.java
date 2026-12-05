package com.school.management.student.dto;

import java.math.BigDecimal;

public record StudentFeeReceiptResponse(
        Long paymentId,
        String receiptNumber,
        String status,
        String schoolName,
        String schoolAddress,
        String studentName,
        String admissionNumber,
        String studentClass,
        String section,
        String rollNumber,
        String fatherName,
        String academicSession,
        String feeType,
        BigDecimal amountPaid,
        BigDecimal remainingFeeBalance,
        String paymentApp,
        String paymentMode,
        String transactionReference,
        String payerDetail,
        String paymentDate,
        String generatedTimestamp,
        String remarks
) {}