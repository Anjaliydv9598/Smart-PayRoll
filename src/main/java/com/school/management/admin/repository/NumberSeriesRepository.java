package com.school.management.admin.repository;

import com.school.management.admin.entity.NumberSeries;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface NumberSeriesRepository extends JpaRepository<NumberSeries, Long> {
    List<NumberSeries> findAllByOrderByIdAsc();
    Optional<NumberSeries> findFirstByDepartmentIgnoreCaseAndActiveTrue(String department);
}
