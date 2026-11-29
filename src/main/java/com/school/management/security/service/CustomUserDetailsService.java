package com.school.management.security.service;

import com.school.management.security.entity.StaffAccount;
import com.school.management.security.repository.StaffAccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final StaffAccountRepository staffAccountRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String identifier) throws UsernameNotFoundException {
        StaffAccount account = staffAccountRepository.findByStaffIdOrEmail(identifier.trim())
                .orElseThrow(() -> new UsernameNotFoundException("Invalid Staff ID or Email"));
        return new CustomUserDetails(account);
    }
}