package com.school.management.student.repository;

import com.school.management.student.entity.StudentFeePayment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudentFeePaymentRepository extends JpaRepository<StudentFeePayment, Long> {
    List<StudentFeePayment> findByStudentIdOrderByPaymentDateDescIdDesc(Long studentId);
    Optional<StudentFeePayment> findByIdAndStudentId(Long id, Long studentId);
    boolean existsByTransactionReferenceIgnoreCase(String transactionReference);
}