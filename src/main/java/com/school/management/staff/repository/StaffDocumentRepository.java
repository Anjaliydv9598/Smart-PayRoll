package com.school.management.staff.repository;

import com.school.management.staff.entity.StaffDocument;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StaffDocumentRepository extends JpaRepository<StaffDocument, Long> {
    List<StaffDocument> findByEmployeeEmpIdOrderByUploadedAtDesc(String employeeId);
    Optional<StaffDocument> findByIdAndEmployeeEmpId(Long id, String employeeId);
}