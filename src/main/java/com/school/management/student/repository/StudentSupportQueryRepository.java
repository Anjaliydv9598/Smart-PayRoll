package com.school.management.student.repository;

import com.school.management.student.entity.StudentSupportQuery;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentSupportQueryRepository extends JpaRepository<StudentSupportQuery, Long> {
    List<StudentSupportQuery> findByStudentIdOrderByCreatedAtDesc(Long studentId);
}