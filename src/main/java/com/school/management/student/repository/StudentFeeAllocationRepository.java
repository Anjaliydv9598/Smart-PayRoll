package com.school.management.student.repository;

import com.school.management.student.entity.StudentFeeAllocation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentFeeAllocationRepository extends JpaRepository<StudentFeeAllocation, Long> {
    List<StudentFeeAllocation> findByStudentIdAndAcademicSessionOrderByIdAsc(Long studentId, String academicSession);
    List<StudentFeeAllocation> findByStudentIdOrderByIdAsc(Long studentId);
}