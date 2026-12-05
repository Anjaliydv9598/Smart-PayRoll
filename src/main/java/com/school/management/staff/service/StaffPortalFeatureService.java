package com.school.management.staff.service;

import com.school.management.employee.entity.Employee;
import com.school.management.employee.repository.EmployeeRepository;
import com.school.management.staff.dto.StaffModuleDtos.*;
import com.school.management.staff.entity.*;
import com.school.management.staff.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanWrapper;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StaffPortalFeatureService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);

    private final EmployeeRepository employeeRepository;
    private final StaffDocumentRepository staffDocumentRepository;
    private final StaffAttendanceRepository staffAttendanceRepository;
    private final StaffPayslipRepository staffPayslipRepository;
    private final SupportTicketRepository supportTicketRepository;

    @Value("${app.storage.documents-dir:./uploads/staff-documents}")
    private String documentsDir;

    public Employee getAuthenticatedEmployee() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getPrincipal())) {
            throw new IllegalArgumentException("Unauthorized: Staff session not found.");
        }
        String principal = auth.getName();
        return employeeRepository.findByEmpIdIgnoreCase(principal)
                .or(() -> employeeRepository.findByEmailIdIgnoreCase(principal))
                .orElseThrow(() -> new IllegalArgumentException("Logged-in staff profile not found: " + principal));
    }

    // -------------------------------------------------------------------------
    // 1. PERSONAL INFORMATION & ADDRESS DETAILS
    // -------------------------------------------------------------------------
    @Transactional(readOnly = true)
    public StaffProfileResponse getProfile() {
        return toProfileResponse(getAuthenticatedEmployee());
    }

    @Transactional
    public StaffProfileResponse updateProfile(StaffProfileUpdateRequest req) {
        Employee emp = getAuthenticatedEmployee();
        if (req.phone() != null && !req.phone().isBlank()) emp.setPhoneNo(req.phone().trim());
        if (req.address() != null) emp.setAddress(req.address().trim());
        if (req.city() != null) emp.setCity(req.city().trim());
        if (req.state() != null) emp.setState(req.state().trim());
        if (req.pincode() != null) emp.setPincode(req.pincode().trim());

        Employee saved = employeeRepository.save(emp);
        return toProfileResponse(saved);
    }

    private StaffProfileResponse toProfileResponse(Employee emp) {
        String roleName = emp.getRole() != null ? emp.getRole().name() : "STAFF";
        return new StaffProfileResponse(
                emp.getEmpId(),
                emp.getName(),
                emp.getEmailId() != null ? emp.getEmailId() : "",
                emp.getPhoneNo() != null ? emp.getPhoneNo() : "",
                roleName,
                roleName,
                emp.getJoiningDate() != null ? emp.getJoiningDate().toString() : "",
                emp.getAddress() != null ? emp.getAddress() : "",
                emp.getCity() != null ? emp.getCity() : "",
                emp.getState() != null ? emp.getState() : "",
                emp.getPincode() != null ? emp.getPincode() : ""
        );
    }

    // -------------------------------------------------------------------------
    // 2. ATTENDANCE: DAILY PUNCH-IN & PUNCH-OUT
    // -------------------------------------------------------------------------
    @Transactional(readOnly = true)
    public PunchStatusResponse getTodayPunchStatus() {
        Employee emp = getAuthenticatedEmployee();
        LocalDate today = LocalDate.now();
        return staffAttendanceRepository.findByEmpIdAndAttendanceDate(emp.getEmpId(), today)
                .map(att -> toPunchStatusResponse(att, "Today's attendance status loaded."))
                .orElseGet(() -> new PunchStatusResponse(
                        today.format(DATE_FMT),
                        "--",
                        "--",
                        "--",
                        "NOT_PUNCHED_IN",
                        true,
                        false,
                        "You have not punched in today."
                ));
    }

    @Transactional
    public PunchStatusResponse punchIn() {
        Employee emp = getAuthenticatedEmployee();
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        StaffAttendance existing = staffAttendanceRepository
                .findByEmpIdAndAttendanceDate(emp.getEmpId(), today)
                .orElse(null);

        if (existing != null && existing.getPunchInTime() != null) {
            throw new IllegalArgumentException(
                    "Already punched in today at " + existing.getPunchInTime().format(TIME_FMT) + ".");
        }

        boolean isLate = now.isAfter(LocalTime.of(9, 30));
        StaffAttendance record = existing != null ? existing : new StaffAttendance();
        record.setEmpId(emp.getEmpId());
        record.setAttendanceDate(today);
        record.setPunchInTime(now);
        record.setStatus(isLate ? "LATE" : "PRESENT");
        record.setRemarks(isLate ? "Late Punch-In via Staff Portal" : "On-Time Punch-In via Staff Portal");

        StaffAttendance saved = staffAttendanceRepository.save(record);
        return toPunchStatusResponse(saved, "Punched In at " + now.format(TIME_FMT) + "!");
    }

    @Transactional
    public PunchStatusResponse punchOut() {
        Employee emp = getAuthenticatedEmployee();
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        StaffAttendance record = staffAttendanceRepository
                .findByEmpIdAndAttendanceDate(emp.getEmpId(), today)
                .orElseThrow(() -> new IllegalArgumentException("You must Punch In first before Punching Out."));

        if (record.getPunchInTime() == null) {
            throw new IllegalArgumentException("You must Punch In first before Punching Out.");
        }
        if (record.getPunchOutTime() != null) {
            throw new IllegalArgumentException(
                    "Already punched out today at " + record.getPunchOutTime().format(TIME_FMT) + ".");
        }

        Duration d = Duration.between(record.getPunchInTime(), now);
        long hrs = Math.max(0, d.toHours());
        long mins = Math.max(0, d.toMinutesPart());
        String duration = String.format("%02dh %02dm", hrs, mins);

        record.setPunchOutTime(now);
        record.setWorkingDuration(duration);
        StaffAttendance saved = staffAttendanceRepository.save(record);

        return toPunchStatusResponse(saved,
                "Punched Out at " + now.format(TIME_FMT) + " (Total: " + duration + ").");
    }

    @Transactional(readOnly = true)
    public MonthlyAttendanceResponse getMonthlyAttendance(String yearMonthStr) {
        Employee emp = getAuthenticatedEmployee();
        YearMonth ym = (yearMonthStr != null && !yearMonthStr.isBlank())
                ? YearMonth.parse(yearMonthStr.trim())
                : YearMonth.now();

        List<StaffAttendance> rows = staffAttendanceRepository
                .findByEmpIdAndAttendanceDateBetweenOrderByAttendanceDateDesc(
                        emp.getEmpId(), ym.atDay(1), ym.atEndOfMonth());

        long present = rows.stream().filter(r -> "PRESENT".equalsIgnoreCase(r.getStatus())).count();
        long late = rows.stream().filter(r -> "LATE".equalsIgnoreCase(r.getStatus())).count();

        List<AttendanceLogItem> logs = rows.stream()
                .map(r -> new AttendanceLogItem(
                        r.getId(),
                        r.getAttendanceDate().format(DATE_FMT),
                        r.getPunchInTime() != null ? r.getPunchInTime().format(TIME_FMT) : "--",
                        r.getPunchOutTime() != null ? r.getPunchOutTime().format(TIME_FMT) : "--",
                        r.getWorkingDuration() != null ? r.getWorkingDuration() : "--",
                        r.getStatus(),
                        r.getRemarks() != null ? r.getRemarks() : ""
                ))
                .toList();

        return new MonthlyAttendanceResponse(
                ym.toString(),
                present,
                late,
                rows.size(),
                getTodayPunchStatus(),
                logs
        );
    }

    private PunchStatusResponse toPunchStatusResponse(StaffAttendance att, String message) {
        boolean hasIn = att.getPunchInTime() != null;
        boolean hasOut = att.getPunchOutTime() != null;
        return new PunchStatusResponse(
                att.getAttendanceDate().format(DATE_FMT),
                hasIn ? att.getPunchInTime().format(TIME_FMT) : "--",
                hasOut ? att.getPunchOutTime().format(TIME_FMT) : "--",
                att.getWorkingDuration() != null ? att.getWorkingDuration() : "--",
                att.getStatus(),
                !hasIn,
                hasIn && !hasOut,
                message
        );
    }

    // -------------------------------------------------------------------------
    // 3. MY DOCUMENTS: DELETE DOCUMENT (FILE + DATABASE)
    // -------------------------------------------------------------------------
    @Transactional
    public Map<String, String> deleteDocument(Long documentId) {
        Employee emp = getAuthenticatedEmployee();
        StaffDocument doc = staffDocumentRepository
                .findByIdAndEmployeeEmpId(documentId, emp.getEmpId())
                .orElseThrow(() -> new IllegalArgumentException("Document not found or access denied."));

        deletePhysicalDocumentFile(doc);
        staffDocumentRepository.delete(doc);
        return Map.of("message", "Document deleted successfully.");
    }

    private void deletePhysicalDocumentFile(StaffDocument doc) {
        BeanWrapper bw = new BeanWrapperImpl(doc);
        for (String prop : List.of("filePath", "storedFilename", "storagePath", "fileName")) {
            if (bw.isReadableProperty(prop)) {
                Object val = bw.getPropertyValue(prop);
                if (val instanceof String pathStr && !pathStr.isBlank()) {
                    try {
                        Path candidate = Paths.get(pathStr);
                        if (!candidate.isAbsolute()) {
                            candidate = Paths.get(documentsDir).toAbsolutePath().normalize()
                                    .resolve(pathStr).normalize();
                        }
                        if (Files.deleteIfExists(candidate)) return;
                    } catch (Exception ignored) {
                    }
                }
            }
        }
    }

    // -------------------------------------------------------------------------
    // 4. SALARY & DOWNLOADABLE PAYSLIP RECEIPT
    // -------------------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<PayslipSummaryItem> getMyPayslips() {
        Employee emp = getAuthenticatedEmployee();
        List<StaffPayslip> slips = staffPayslipRepository.findByEmpIdOrderByPaymentDateDescIdDesc(emp.getEmpId());

        if (!slips.isEmpty()) {
            return slips.stream()
                    .map(s -> new PayslipSummaryItem(
                            s.getId(),
                            String.format("SAL-%d-%05d", Year.now().getValue(), s.getId()),
                            s.getPayMonth(),
                            s.getPaymentDate().format(DATE_FMT),
                            s.getBasicSalary(),
                            s.getHra().add(s.getAllowances()),
                            s.getDeductions(),
                            s.getNetSalary(),
                            s.getStatus()
                    ))
                    .toList();
        }

        // Fallback to Employee payroll fields if monthly payslips table has no entries yet
        BigDecimal basic = nz(emp.getBasic());
        BigDecimal allowances = nz(emp.getHra()).add(nz(emp.getDailyAllowance()))
                .add(nz(emp.getTravelAllowance())).add(nz(emp.getBonus())).add(nz(emp.getIncentive()));
        BigDecimal deductions = nz(emp.getTaxLiability());
        BigDecimal net = nz(emp.getTotal()).compareTo(BigDecimal.ZERO) > 0
                ? nz(emp.getTotal())
                : basic.add(allowances).subtract(deductions);

        return List.of(new PayslipSummaryItem(
                1L,
                String.format("SAL-%d-00001", Year.now().getValue()),
                emp.getForMonth() != null && !emp.getForMonth().isBlank() ? emp.getForMonth() : YearMonth.now().toString(),
                LocalDate.now().format(DATE_FMT),
                basic,
                allowances,
                deductions,
                net,
                "PAID"
        ));
    }

    @Transactional(readOnly = true)
    public PayslipReceiptResponse getPayslipReceipt(Long payslipId) {
        Employee emp = getAuthenticatedEmployee();
        String roleName = emp.getRole() != null ? emp.getRole().name() : "Faculty Member";

        return staffPayslipRepository.findByIdAndEmpId(payslipId, emp.getEmpId())
                .map(slip -> {
                    BigDecimal net = slip.getNetSalary().compareTo(BigDecimal.ZERO) > 0
                            ? slip.getNetSalary()
                            : slip.getBasicSalary().add(slip.getHra()).add(slip.getAllowances()).subtract(slip.getDeductions());

                    return new PayslipReceiptResponse(
                            slip.getId(),
                            String.format("SAL-%d-%05d", Year.now().getValue(), slip.getId()),
                            "RMS WORLD SCHOOL",
                            "Sector 37, Faridabad, Haryana, India",
                            emp.getEmpId(),
                            emp.getName(),
                            roleName,
                            roleName,
                            slip.getPayMonth(),
                            slip.getPaymentDate().format(DATE_FMT),
                            slip.getBasicSalary(),
                            slip.getHra(),
                            slip.getAllowances(),
                            slip.getDeductions(),
                            net,
                            slip.getPaymentMode() != null ? slip.getPaymentMode() : "Direct Bank Transfer (NEFT)",
                            slip.getTransactionRef() != null ? slip.getTransactionRef() : ("NEFT" + (100000 + slip.getId())),
                            slip.getStatus()
                    );
                })
                .orElseGet(() -> {
                    BigDecimal basic = nz(emp.getBasic());
                    BigDecimal hra = nz(emp.getHra());
                    BigDecimal allowances = nz(emp.getDailyAllowance()).add(nz(emp.getTravelAllowance()))
                            .add(nz(emp.getBonus())).add(nz(emp.getIncentive()));
                    BigDecimal deductions = nz(emp.getTaxLiability());
                    BigDecimal net = nz(emp.getTotal()).compareTo(BigDecimal.ZERO) > 0
                            ? nz(emp.getTotal())
                            : basic.add(hra).add(allowances).subtract(deductions);

                    return new PayslipReceiptResponse(
                            payslipId,
                            String.format("SAL-%d-%05d", Year.now().getValue(), payslipId),
                            "RMS WORLD SCHOOL",
                            "Sector 37, Faridabad, Haryana, India",
                            emp.getEmpId(),
                            emp.getName(),
                            roleName,
                            roleName,
                            emp.getForMonth() != null && !emp.getForMonth().isBlank() ? emp.getForMonth() : YearMonth.now().toString(),
                            LocalDate.now().format(DATE_FMT),
                            basic,
                            hra,
                            allowances,
                            deductions,
                            net,
                            "Direct Bank Transfer (NEFT)",
                            "NEFT" + (100000 + payslipId),
                            "PAID"
                    );
                });
    }

    private BigDecimal nz(BigDecimal v) {
        return v != null ? v : BigDecimal.ZERO;
    }

    // -------------------------------------------------------------------------
    // 5. HELP & SUPPORT (SUBMIT QUERY/COMPLAINT TO ADMIN + ADMIN REPLY)
    // -------------------------------------------------------------------------
    @Transactional
    public SupportTicketResponse submitSupportTicket(SupportTicketRequest req) {
        Employee emp = getAuthenticatedEmployee();
        long nextSeq = supportTicketRepository.count() + 1;
        String ticketNo = String.format("TKT-%d-%04d", Year.now().getValue(), nextSeq);
        String cat = (req.category() != null && !req.category().isBlank()) ? req.category().trim() : "General Query";

        SupportTicket ticket = SupportTicket.builder()
                .ticketNumber(ticketNo)
                .empId(emp.getEmpId())
                .staffName(emp.getName())
                .category(cat)
                .subject(req.subject().trim())
                .description(req.description().trim())
                .contactNumber(req.contactNumber() != null && !req.contactNumber().isBlank()
                        ? req.contactNumber().trim()
                        : emp.getPhoneNo())
                .status("OPEN")
                .build();

        return toTicketResponse(supportTicketRepository.save(ticket));
    }

    @Transactional(readOnly = true)
    public List<SupportTicketResponse> getMySupportTickets() {
        Employee emp = getAuthenticatedEmployee();
        return supportTicketRepository.findByEmpIdOrderByCreatedAtDesc(emp.getEmpId())
                .stream()
                .map(this::toTicketResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SupportTicketResponse> getAllTicketsForAdmin() {
        return supportTicketRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::toTicketResponse)
                .toList();
    }

    @Transactional
    public SupportTicketResponse replyToTicketAsAdmin(Long ticketId, AdminTicketReplyRequest req) {
        SupportTicket ticket = supportTicketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Support ticket not found."));
        ticket.setAdminReply(req.adminReply().trim());
        ticket.setStatus(req.status() != null && !req.status().isBlank()
                ? req.status().trim().toUpperCase()
                : "RESOLVED");
        return toTicketResponse(supportTicketRepository.save(ticket));
    }

    private SupportTicketResponse toTicketResponse(SupportTicket t) {
        return new SupportTicketResponse(
                t.getId(),
                t.getTicketNumber(),
                t.getEmpId(),
                t.getStaffName(),
                t.getCategory(),
                t.getSubject(),
                t.getDescription(),
                t.getContactNumber(),
                t.getAdminReply(),
                t.getStatus(),
                t.getCreatedAt() != null ? t.getCreatedAt().format(DATE_FMT) : LocalDate.now().format(DATE_FMT)
        );
    }
}