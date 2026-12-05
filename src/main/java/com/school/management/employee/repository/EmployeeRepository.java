package com.school.management.employee.repository;

import com.school.management.employee.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface EmployeeRepository extends JpaRepository<Employee, String> {

    List<Employee> findByEmpIdStartingWith(String prefix);
    List<Employee> findByEmpIdIn(List<String> empIds);
    List<Employee> findByJoiningDate(LocalDate joiningDate);
    List<Employee> findByLeavingDate(LocalDate leavingDate);
    List<Employee> findByNameContainingIgnoreCase(String name);

    Optional<Employee> findByEmpIdIgnoreCase(String empId);
    Optional<Employee> findByEmailIdIgnoreCase(String emailId);
    Optional<Employee> findByPhoneNo(String phoneNo);
}