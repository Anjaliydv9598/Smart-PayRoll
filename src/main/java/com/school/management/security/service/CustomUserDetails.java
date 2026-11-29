package com.school.management.security.service;

import com.school.management.security.entity.StaffAccount;
import lombok.Getter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class CustomUserDetails implements UserDetails {

    private final Long accountId;
    private final String employeeId; // Long se String kiya
    private final String staffId;
    private final String email;
    private final String passwordHash;
    private final String authRole;
    private final boolean active;

    public CustomUserDetails(StaffAccount account) {
        this.accountId = account.getId();
        this.employeeId = account.getEmployee().getEmpId(); // getId() ki jagah getEmpId()
        this.staffId = account.getLoginStaffId();
        this.email = account.getEmail();
        this.passwordHash = account.getPasswordHash();
        this.authRole = account.getAuthRole().name();
        this.active = account.isActive();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + authRole));
    }

    @Override
    public String getPassword() { return passwordHash; }

    @Override
    public String getUsername() { return staffId; }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return active; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return active; }
}