package com.school.management.student.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "school_payment_config")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SchoolPaymentConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "payee_name", nullable = false, length = 120)
    private String payeeName;

    @Column(name = "upi_id", nullable = false, length = 100)
    private String upiId;

    @Column(name = "qr_image_filename", length = 255)
    private String qrImageFilename;

    @Column(name = "bank_name", length = 120)
    private String bankName;

    @Column(name = "account_holder_name", length = 120)
    private String accountHolderName;

    @Column(name = "account_number", length = 50)
    private String accountNumber;

    @Column(name = "ifsc_code", length = 25)
    private String ifscCode;

    @Column(name = "branch_name", length = 120)
    private String branchName;

    @Column(name = "instructions", length = 500)
    private String instructions;

    @Column(name = "auto_verify_payments", nullable = false)
    @Builder.Default
    private boolean autoVerifyPayments = true;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onSave() {
        this.updatedAt = LocalDateTime.now();
    }
}