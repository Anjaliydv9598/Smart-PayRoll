package com.school.management.staff.repository;

import com.school.management.staff.entity.SupportTicket;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SupportTicketRepository extends JpaRepository<SupportTicket, Long> {
    List<SupportTicket> findByEmpIdOrderByCreatedAtDesc(String empId);
    List<SupportTicket> findByEmployeeEmpIdOrderByCreatedAtDesc(String empId);
    List<SupportTicket> findAllByOrderByCreatedAtDesc();
}