package com.school.management.student.repository;

import com.school.management.student.entity.StudentFeePayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentFeePaymentRepository extends JpaRepository<StudentFeePayment, Long> {
    List<StudentFeePayment> findByStudentIdOrderByPaymentDateDescIdDesc(Long studentId);
}