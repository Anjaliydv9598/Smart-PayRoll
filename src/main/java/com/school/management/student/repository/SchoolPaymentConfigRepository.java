package com.school.management.student.repository;

import com.school.management.student.entity.SchoolPaymentConfig;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface SchoolPaymentConfigRepository extends JpaRepository<SchoolPaymentConfig, Long> {
    Optional<SchoolPaymentConfig> findTopByOrderByIdAsc();
}