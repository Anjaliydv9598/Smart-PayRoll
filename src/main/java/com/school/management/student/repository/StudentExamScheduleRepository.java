package com.school.management.student.repository;

import com.school.management.student.entity.StudentExamSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentExamScheduleRepository extends JpaRepository<StudentExamSchedule, Long> {
    List<StudentExamSchedule> findByStudentClassAndSectionAndAcademicSessionOrderByExamDateAsc(
            String studentClass, String section, String academicSession);
}