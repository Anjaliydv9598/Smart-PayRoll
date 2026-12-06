package com.school.management.employee.controller;

import com.school.management.admin.service.NumberSeriesService;
import com.school.management.employee.dto.EmployeeRequest;
import com.school.management.employee.dto.EmployeeSearchRequest;
import com.school.management.employee.entity.Employee;
import com.school.management.employee.entity.Role;
import com.school.management.employee.repository.EmployeeRepository;
import com.school.management.employee.service.EmployeeService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping({"/employees", "/api/employees"})
@RequiredArgsConstructor
public class EmployeeController {

    private final EmployeeService employeeService;
    private final EmployeeRepository employeeRepository;
    private final NumberSeriesService numberSeriesService;

    @Data
    public static class QuickEmployeeCreateRequest {
        private String empId;
        private String name;
        private String role;
        private String emailId;
        private String phoneNo;
        private String aadhaarNo;
        private String panNo;
        private BigDecimal basic;
        private BigDecimal hra;
        private LocalDate joiningDate;
        private String city;
        private String state;
    }

    @GetMapping
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    @GetMapping("/count")
    public Map<String, Long> getEmployeeCount() {
        return Map.of("count", employeeRepository.count());
    }

    @PostMapping
    public Employee saveEmployee(@RequestBody EmployeeRequest request) {
        return employeeService.saveEmployee(request);
    }

    @PostMapping("/quick-create")
    public Employee quickCreateEmployee(@RequestBody QuickEmployeeCreateRequest req) {
        if (req.getName() == null || req.getName().isBlank()) {
            throw new IllegalArgumentException("Employee name is required.");
        }

        Role resolvedRole = resolveRole(req.getRole());
        String empId = (req.getEmpId() != null && !req.getEmpId().isBlank())
                ? req.getEmpId().trim().toUpperCase()
                : numberSeriesService.allocateNextId(resolvedRole.name())
                        .orElseGet(() -> "EMP-" + UUID.randomUUID().toString().substring(0, 6).toUpperCase());

        if (employeeRepository.existsById(empId)) {
            throw new IllegalArgumentException("Employee ID already exists: " + empId);
        }

        BigDecimal basic = req.getBasic() != null ? req.getBasic() : BigDecimal.ZERO;
        BigDecimal hra = req.getHra() != null ? req.getHra() : BigDecimal.ZERO;

        Employee emp = new Employee();
        emp.setEmpId(empId);
        emp.setName(req.getName().trim());
        emp.setRole(resolvedRole);
        emp.setEmailId(req.getEmailId() != null ? req.getEmailId().trim() : null);
        emp.setPhoneNo(req.getPhoneNo() != null ? req.getPhoneNo().trim() : null);
        emp.setAadhaarNo(req.getAadhaarNo() != null && !req.getAadhaarNo().isBlank() ? req.getAadhaarNo().trim() : "000000000000");
        emp.setPanNo(req.getPanNo() != null && !req.getPanNo().isBlank() ? req.getPanNo().trim().toUpperCase() : "AAAAA0000A");
        emp.setBasic(basic);
        emp.setHra(hra);
        emp.setTotal(basic.add(hra));
        emp.setJoiningDate(req.getJoiningDate() != null ? req.getJoiningDate() : LocalDate.now());
        emp.setCity(req.getCity());
        emp.setState(req.getState());

        return employeeRepository.save(emp);
    }

    @GetMapping("/search")
    public List<Employee> searchEmployees(EmployeeSearchRequest request) {
        return employeeService.searchEmployees(request);
    }

    @DeleteMapping("/{empId}")
    public Map<String, String> deleteEmployee(@PathVariable String empId) {
        Employee emp = employeeRepository.findByEmpIdIgnoreCase(empId.trim())
                .orElseThrow(() -> new IllegalArgumentException("Employee not found: " + empId));
        employeeRepository.delete(emp);
        return Map.of("message", "Deleted employee " + emp.getEmpId());
    }

    private Role resolveRole(String raw) {
        Role[] all = Role.values();
        if (raw == null || raw.isBlank()) {
            return all[0];
        }
        try {
            return Role.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            return all[0];
        }
    }
}
