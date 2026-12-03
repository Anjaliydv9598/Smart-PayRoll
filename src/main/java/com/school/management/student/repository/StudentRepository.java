package com.school.management.student.repository;

import com.school.management.student.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByAdmissionNumberIgnoreCase(String admissionNumber);
    Optional<Student> findByEmailIgnoreCase(String email);
    Optional<Student> findByResetToken(String resetToken);
    boolean existsByAdmissionNumberIgnoreCase(String admissionNumber);
    boolean existsByEmailIgnoreCase(String email);
    List<Student> findByStudentClassAndSectionOrderByRollNumberAsc(String studentClass, String section);
}