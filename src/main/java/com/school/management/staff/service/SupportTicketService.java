package com.school.management.staff.service;

import com.school.management.employee.entity.Employee;
import com.school.management.employee.repository.EmployeeRepository;
import com.school.management.staff.dto.SupportTicketRequest;
import com.school.management.staff.entity.SupportTicket;
import com.school.management.staff.repository.SupportTicketRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SupportTicketService {

    private final SupportTicketRepository ticketRepository;
    private final EmployeeRepository employeeRepository;

    @Transactional(readOnly = true)
    public List<SupportTicket> getMyTickets(String employeeId) {
        return ticketRepository.findByEmployeeEmpIdOrderByCreatedAtDesc(employeeId);
    }

    @Transactional
    public SupportTicket createTicket(String employeeId, SupportTicketRequest request) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new IllegalArgumentException("Employee record not found"));

        SupportTicket ticket = SupportTicket.builder()
                .employee(employee)
                .category(request.getCategory().toUpperCase())
                .subject(request.getSubject().trim())
                .description(request.getDescription().trim())
                .status("OPEN")
                .build();

        return ticketRepository.save(ticket);
    }
}