package com.school.management.student.repository;

import com.school.management.student.entity.StudentLeaveApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentLeaveApplicationRepository extends JpaRepository<StudentLeaveApplication, Long> {
    List<StudentLeaveApplication> findByStudentIdOrderByAppliedAtDesc(Long studentId);
}