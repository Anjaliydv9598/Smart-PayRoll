package com.school.management.security.repository;

import com.school.management.security.entity.StaffAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface StaffAccountRepository extends JpaRepository<StaffAccount, Long> {

    @Query("SELECT sa FROM StaffAccount sa JOIN FETCH sa.employee " +
            "WHERE LOWER(sa.loginStaffId) = LOWER(:identifier) OR LOWER(sa.email) = LOWER(:identifier)")
    Optional<StaffAccount> findByStaffIdOrEmail(@Param("identifier") String identifier);

    Optional<StaffAccount> findByEmployee_EmpId(String empId);

    boolean existsByEmployee_EmpId(String empId);
}
