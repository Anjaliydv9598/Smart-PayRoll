package com.school.management.staff.entity;

import com.school.management.employee.entity.Employee;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.time.Year;

@Entity
@Table(name = "support_tickets")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SupportTicket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "ticket_number", unique = true, length = 30)
    private String ticketNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "emp_id", referencedColumnName = "emp_id", insertable = false, updatable = false)
    private Employee employee;

    @Column(name = "emp_id", length = 50)
    private String empId;

    @Column(name = "staff_name", length = 120)
    private String staffName;

    @Column(name = "category", length = 80)
    private String category;

    @Column(name = "subject", length = 180)
    private String subject;

    @Column(name = "description", length = 1000)
    private String description;

    @Column(name = "contact_number", length = 30)
    private String contactNumber;

    @Column(name = "admin_reply", length = 1000)
    private String adminReply;

    @Column(name = "status", nullable = false, length = 30)
    @Builder.Default
    private String status = "OPEN";

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.employee != null) {
            if (this.empId == null || this.empId.isBlank()) {
                this.empId = this.employee.getEmpId();
            }
            if (this.staffName == null || this.staffName.isBlank()) {
                this.staffName = this.employee.getName();
            }
        }
        if (this.ticketNumber == null || this.ticketNumber.isBlank()) {
            this.ticketNumber = "TKT-" + Year.now().getValue() + "-" + (System.currentTimeMillis() % 100000);
        }
        if (this.category == null || this.category.isBlank()) {
            this.category = "General Query";
        }
        if (this.status == null || this.status.isBlank()) {
            this.status = "OPEN";
        }
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}