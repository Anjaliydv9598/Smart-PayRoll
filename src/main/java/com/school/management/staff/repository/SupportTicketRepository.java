package com.school.management.staff.repository;

import com.school.management.staff.entity.SupportTicket;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {
    List<SupportTicket> findByEmployeeEmpIdOrderByCreatedAtDesc(String employeeId);
}