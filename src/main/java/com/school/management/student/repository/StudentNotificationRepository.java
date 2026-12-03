package com.school.management.student.repository;

import com.school.management.student.entity.StudentNotification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudentNotificationRepository extends JpaRepository<StudentNotification, Long> {

    @Query("""
        SELECT n FROM StudentNotification n
        LEFT JOIN n.student s
        WHERE s.id = :studentId
           OR (s IS NULL AND (n.targetClass IS NULL OR n.targetClass = :studentClass))
        ORDER BY n.createdAt DESC
    """)
    List<StudentNotification> findAllForStudent(
            @Param("studentId") Long studentId,
            @Param("studentClass") String studentClass);
}