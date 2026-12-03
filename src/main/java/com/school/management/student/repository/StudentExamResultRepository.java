package com.school.management.student.repository;

import com.school.management.student.entity.StudentExamResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentExamResultRepository extends JpaRepository<StudentExamResult, Long> {
    List<StudentExamResult> findByStudentIdAndAcademicSessionOrderByExamTermAscSubjectNameAsc(
            Long studentId, String academicSession);
}