package com.school.management.admin.service;

import com.school.management.admin.dto.SchoolRequest;
import com.school.management.admin.entity.School;
import com.school.management.admin.repository.SchoolRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SchoolService {

    private final SchoolRepository schoolRepository;

    public SchoolRequest getSchool() {
        return schoolRepository.findAll().stream()
                .findFirst()
                .map(this::toDto)
                .orElseGet(this::defaultSchoolDto);
    }

    public SchoolRequest createSchool(SchoolRequest request) {
        School school = schoolRepository.findAll().stream()
                .findFirst()
                .orElseGet(School::new);
        copyFields(request, school);
        return toDto(schoolRepository.save(school));
    }

    public SchoolRequest updateSchool(SchoolRequest request) {
        School school = schoolRepository.findAll().stream()
                .findFirst()
                .orElseGet(School::new);
        copyFields(request, school);
        return toDto(schoolRepository.save(school));
    }

    private void copyFields(SchoolRequest req, School entity) {
        entity.setSchoolName(req.getSchoolName());
        entity.setSchoolType(req.getSchoolType());
        entity.setAddress(req.getAddress());
        entity.setCity(req.getCity());
        entity.setState(req.getState());
        entity.setPincode(req.getPincode());
        entity.setPhone(req.getPhone());
        entity.setEmail(req.getEmail());
        entity.setWebsite(req.getWebsite());
        entity.setAffiliationNumber(req.getAffiliationNumber());
        entity.setRegistrationNumber(req.getRegistrationNumber());
        entity.setAcademicSession(req.getAcademicSession());
        entity.setSessionStart(req.getSessionStart());
        entity.setSessionEnd(req.getSessionEnd());
        entity.setWorkingDays(req.getWorkingDays());
        entity.setWeeklyHoliday(req.getWeeklyHoliday());
        entity.setSchoolStartTime(req.getSchoolStartTime());
        entity.setSchoolEndTime(req.getSchoolEndTime());
        entity.setPrincipalName(req.getPrincipalName());
        entity.setPrincipalPhone(req.getPrincipalPhone());
        entity.setPrincipalEmail(req.getPrincipalEmail());
        entity.setAdminName(req.getAdminName());
        entity.setManagementName(req.getManagementName());
        entity.setSalaryPaymentDate(req.getSalaryPaymentDate());
        entity.setSalaryCalculation(req.getSalaryCalculation());
        entity.setMonthlyWorkingDays(req.getMonthlyWorkingDays());
        entity.setPfApplicable(req.getPfApplicable());
        entity.setTaxApplicable(req.getTaxApplicable());
        entity.setReportingTime(req.getReportingTime());
        entity.setLateAfter(req.getLateAfter());
        entity.setHalfDayAfter(req.getHalfDayAfter());
        entity.setAttendanceMethod(req.getAttendanceMethod());
        entity.setCorrectionApproval(req.getCorrectionApproval());
        entity.setRegistrationDocument(req.getRegistrationDocument());
        entity.setAffiliationDocument(req.getAffiliationDocument());
        entity.setOtherDocuments(req.getOtherDocuments());
    }

    private SchoolRequest toDto(School s) {
        SchoolRequest dto = new SchoolRequest();
        dto.setSchoolName(s.getSchoolName());
        dto.setSchoolType(s.getSchoolType());
        dto.setAddress(s.getAddress());
        dto.setCity(s.getCity());
        dto.setState(s.getState());
        dto.setPincode(s.getPincode());
        dto.setPhone(s.getPhone());
        dto.setEmail(s.getEmail());
        dto.setWebsite(s.getWebsite());
        dto.setAffiliationNumber(s.getAffiliationNumber());
        dto.setRegistrationNumber(s.getRegistrationNumber());
        dto.setAcademicSession(s.getAcademicSession());
        dto.setSessionStart(s.getSessionStart());
        dto.setSessionEnd(s.getSessionEnd());
        dto.setWorkingDays(s.getWorkingDays());
        dto.setWeeklyHoliday(s.getWeeklyHoliday());
        dto.setSchoolStartTime(s.getSchoolStartTime());
        dto.setSchoolEndTime(s.getSchoolEndTime());
        dto.setPrincipalName(s.getPrincipalName());
        dto.setPrincipalPhone(s.getPrincipalPhone());
        dto.setPrincipalEmail(s.getPrincipalEmail());
        dto.setAdminName(s.getAdminName());
        dto.setManagementName(s.getManagementName());
        dto.setSalaryPaymentDate(s.getSalaryPaymentDate());
        dto.setSalaryCalculation(s.getSalaryCalculation());
        dto.setMonthlyWorkingDays(s.getMonthlyWorkingDays());
        dto.setPfApplicable(s.getPfApplicable());
        dto.setTaxApplicable(s.getTaxApplicable());
        dto.setReportingTime(s.getReportingTime());
        dto.setLateAfter(s.getLateAfter());
        dto.setHalfDayAfter(s.getHalfDayAfter());
        dto.setAttendanceMethod(s.getAttendanceMethod());
        dto.setCorrectionApproval(s.getCorrectionApproval());
        dto.setRegistrationDocument(s.getRegistrationDocument());
        dto.setAffiliationDocument(s.getAffiliationDocument());
        dto.setOtherDocuments(s.getOtherDocuments());
        return dto;
    }

    private SchoolRequest defaultSchoolDto() {
        SchoolRequest dto = new SchoolRequest();
        dto.setSchoolName("RMS World School");
        dto.setSchoolType("Private School");
        dto.setAddress("11th Milestone, Rewari-Shanjahapur Road, Sulkha");
        dto.setCity("Rewari");
        dto.setState("Haryana");
        dto.setAcademicSession("2026-2027");
        dto.setWorkingDays("Monday to Saturday");
        dto.setWeeklyHoliday("Sunday");
        dto.setSchoolStartTime("08:00");
        dto.setSchoolEndTime("14:00");
        dto.setAdminName("Administrator");
        dto.setManagementName("School Administration");
        dto.setSalaryPaymentDate("5");
        dto.setSalaryCalculation("Monthly");
        dto.setMonthlyWorkingDays("30");
        dto.setPfApplicable("No");
        dto.setTaxApplicable("No");
        dto.setReportingTime("08:00");
        dto.setLateAfter("08:15");
        dto.setHalfDayAfter("12:00");
        dto.setAttendanceMethod("Punch In / Punch Out");
        dto.setCorrectionApproval("Admin Approval Required");
        return dto;
    }
}
