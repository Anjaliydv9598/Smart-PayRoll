package com.school.management.staff.repository;

import com.school.management.staff.entity.StaffPayslip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StaffPayslipRepository extends JpaRepository<StaffPayslip, Long> {
    List<StaffPayslip> findByEmpIdOrderByPaymentDateDescIdDesc(String empId);
    Optional<StaffPayslip> findByIdAndEmpId(Long id, String empId);
}