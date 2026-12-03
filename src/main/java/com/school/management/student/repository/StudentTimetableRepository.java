package com.school.management.student.repository;

import com.school.management.student.entity.StudentTimetableEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentTimetableRepository extends JpaRepository<StudentTimetableEntry, Long> {
    List<StudentTimetableEntry> findByStudentClassAndSectionAndAcademicSessionOrderByDayOfWeekAscPeriodOrderAsc(
            String studentClass, String section, String academicSession);
}