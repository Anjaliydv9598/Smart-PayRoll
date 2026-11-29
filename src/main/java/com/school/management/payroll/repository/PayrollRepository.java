package com.school.management.payroll.repository;

import com.school.management.payroll.entity.Payroll;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PayrollRepository extends JpaRepository<Payroll,Long> {

    List<Payroll> findByEmployee_EmpId(String empId);
}
