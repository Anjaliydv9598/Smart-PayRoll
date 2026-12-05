package com.school.management.student.service;

import com.school.management.student.dto.StudentAttendanceSummaryResponse;
import com.school.management.student.dto.StudentAttendanceSummaryResponse.AttendanceRecordItem;
import com.school.management.student.dto.StudentExaminationResponse;
import com.school.management.student.dto.StudentExaminationResponse.ResultSummary;
import com.school.management.student.dto.StudentExaminationResponse.SubjectResultItem;
import com.school.management.student.dto.StudentExaminationResponse.UpcomingExamItem;
import com.school.management.student.dto.StudentFeeOverviewResponse;
import com.school.management.student.dto.StudentFeeOverviewResponse.FeeDetailItem;
import com.school.management.student.dto.StudentFeeOverviewResponse.PaymentHistoryItem;
import com.school.management.student.dto.StudentTimetableResponse;
import com.school.management.student.dto.StudentTimetableResponse.DaySchedule;
import com.school.management.student.dto.StudentTimetableResponse.PeriodItem;
import com.school.management.student.entity.Student;
import com.school.management.student.entity.StudentAttendance;
import com.school.management.student.entity.StudentEnums.ExamStatus;
import com.school.management.student.entity.StudentEnums.StudentAttendanceStatus;
import com.school.management.student.entity.StudentExamResult;
import com.school.management.student.entity.StudentExamSchedule;
import com.school.management.student.entity.StudentFeeAllocation;
import com.school.management.student.entity.StudentFeePayment;
import com.school.management.student.entity.StudentTimetableEntry;
import com.school.management.student.repository.StudentAttendanceRepository;
import com.school.management.student.repository.StudentExamResultRepository;
import com.school.management.student.repository.StudentExamScheduleRepository;
import com.school.management.student.repository.StudentFeeAllocationRepository;
import com.school.management.student.repository.StudentFeePaymentRepository;
import com.school.management.student.repository.StudentTimetableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.DayOfWeek;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudentAcademicService {

    private static final DateTimeFormatter DISPLAY_DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter MONTH_LABEL_FMT = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("hh:mm a", Locale.ENGLISH);
    private static final DateTimeFormatter MONTH_SHORT_FMT = DateTimeFormatter.ofPattern("MMM", Locale.ENGLISH);

    private final StudentAuthService studentAuthService;
    private final StudentAttendanceRepository attendanceRepository;
    private final StudentFeeAllocationRepository feeAllocationRepository;
    private final StudentFeePaymentRepository feePaymentRepository;
    private final StudentTimetableRepository timetableRepository;
    private final StudentExamScheduleRepository examScheduleRepository;
    private final StudentExamResultRepository examResultRepository;

    // -------------------------------------------------------------------------
    // 1. ATTENDANCE
    // -------------------------------------------------------------------------
    @Transactional(readOnly = true)
    public StudentAttendanceSummaryResponse getAttendance(String monthParam) {
        Student student = studentAuthService.getAuthenticatedStudent();

        List<StudentAttendance> allRecords =
                attendanceRepository.findByStudentIdOrderByAttendanceDateDesc(student.getId());

        List<YearMonth> distinctMonths = allRecords.stream()
                .map(a -> YearMonth.from(a.getAttendanceDate()))
                .distinct()
                .sorted(Comparator.reverseOrder())
                .toList();

        List<String> availableMonths = distinctMonths.stream()
                .map(ym -> ym.format(MONTH_LABEL_FMT))
                .toList();

        YearMonth targetMonth = resolveTargetMonth(monthParam, distinctMonths);

        List<StudentAttendance> filtered = attendanceRepository
                .findByStudentIdAndAttendanceDateBetweenOrderByAttendanceDateAsc(
                        student.getId(),
                        targetMonth.atDay(1),
                        targetMonth.atEndOfMonth()
                );

        int totalDays = filtered.size();
        int presentDays = (int) filtered.stream()
                .filter(a -> a.getStatus() == StudentAttendanceStatus.PRESENT)
                .count();
        int absentDays = (int) filtered.stream()
                .filter(a -> a.getStatus() == StudentAttendanceStatus.ABSENT)
                .count();
        int lateDays = (int) filtered.stream()
                .filter(a -> a.getStatus() == StudentAttendanceStatus.LATE)
                .count();

        int effectivePresent = presentDays + lateDays;
        int percentage = totalDays == 0 ? 0 : (int) Math.round((effectivePresent * 100.0) / totalDays);

        List<AttendanceRecordItem> items = filtered.stream()
                .map(a -> new AttendanceRecordItem(
                        a.getId(),
                        a.getAttendanceDate().toString(),
                        a.getAttendanceDate().format(DISPLAY_DATE_FMT),
                        a.getAttendanceDate().getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                        a.getCheckInTime() != null ? a.getCheckInTime().format(TIME_FMT) : "--",
                        a.getCheckOutTime() != null ? a.getCheckOutTime().format(TIME_FMT) : "--",
                        formatEnumLabel(a.getStatus().name()),
                        a.getRemarks()
                ))
                .toList();

        return new StudentAttendanceSummaryResponse(
                targetMonth.format(MONTH_LABEL_FMT),
                availableMonths,
                totalDays,
                presentDays,
                absentDays,
                lateDays,
                percentage,
                items
        );
    }

    private YearMonth resolveTargetMonth(String monthParam, List<YearMonth> available) {
        if (monthParam != null && !monthParam.isBlank()) {
            String trimmed = monthParam.trim();
            try {
                return YearMonth.parse(trimmed);
            } catch (Exception ignored) {
            }
            try {
                return YearMonth.parse(trimmed, MONTH_LABEL_FMT);
            } catch (Exception ignored) {
            }
        }
        return available.isEmpty() ? YearMonth.now() : available.get(0);
    }

    // -------------------------------------------------------------------------
    // 2. FEE MANAGEMENT & PAYMENT HISTORY
    // -------------------------------------------------------------------------
    @Transactional(readOnly = true)
    public StudentFeeOverviewResponse getFeeOverview() {
        Student student = studentAuthService.getAuthenticatedStudent();

        List<StudentFeeAllocation> allocations =
                feeAllocationRepository.findByStudentIdAndAcademicSessionOrderByIdAsc(
                        student.getId(), student.getAcademicSession());

        BigDecimal totalFees = allocations.stream()
                .map(StudentFeeAllocation::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal paidAmount = allocations.stream()
                .map(StudentFeeAllocation::getPaidAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal pendingAmount = totalFees.subtract(paidAmount).max(BigDecimal.ZERO);

        String paymentStatus;
        if (totalFees.compareTo(BigDecimal.ZERO) == 0 || paidAmount.compareTo(totalFees) >= 0) {
            paymentStatus = "Paid";
        } else if (paidAmount.compareTo(BigDecimal.ZERO) > 0) {
            paymentStatus = "Partial";
        } else {
            paymentStatus = "Unpaid";
        }

        double paidPercentage = totalFees.compareTo(BigDecimal.ZERO) == 0
                ? 100.0
                : paidAmount.multiply(BigDecimal.valueOf(100))
                .divide(totalFees, 1, RoundingMode.HALF_UP)
                .doubleValue();

        List<FeeDetailItem> feeDetails = allocations.stream()
                .map(f -> new FeeDetailItem(
                        f.getId(),
                        f.getFeeType(),
                        f.getTotalAmount(),
                        f.getPaidAmount(),
                        f.getPendingAmount(),
                        f.getDueDate() != null ? f.getDueDate().format(DISPLAY_DATE_FMT) : "--",
                        formatEnumLabel(f.getStatus().name())
                ))
                .toList();

        List<StudentFeePayment> payments =
                feePaymentRepository.findByStudentIdOrderByPaymentDateDescIdDesc(student.getId());

        List<PaymentHistoryItem> paymentHistory = payments.stream()
                .map(p -> new PaymentHistoryItem(
                        p.getId(),
                        p.getReceiptNumber() != null
                                ? p.getReceiptNumber()
                                : String.format("RCP-2026-%05d", p.getId()),
                        p.getFeeType(),
                        p.getAmountPaid(),
                        p.getPaymentDate().format(DISPLAY_DATE_FMT),
                        p.getPaymentMode() != null ? p.getPaymentMode() : "UPI",
                        p.getPaymentApp() != null
                                ? p.getPaymentApp()
                                : (p.getPaymentMode() != null ? p.getPaymentMode() : "UPI"),
                        p.getTransactionReference(),
                        formatEnumLabel(p.getStatus().name())
                ))
                .toList();

        return new StudentFeeOverviewResponse(
                student.getAcademicSession(),
                totalFees,
                paidAmount,
                pendingAmount,
                paymentStatus,
                paidPercentage,
                feeDetails,
                paymentHistory
        );
    }

    // -------------------------------------------------------------------------
    // 3. CLASS TIME TABLE
    // -------------------------------------------------------------------------
    @Transactional(readOnly = true)
    public StudentTimetableResponse getTimetable() {
        Student student = studentAuthService.getAuthenticatedStudent();

        List<StudentTimetableEntry> entries =
                timetableRepository.findByStudentClassAndSectionAndAcademicSessionOrderByDayOfWeekAscPeriodOrderAsc(
                        student.getStudentClass(),
                        student.getSection(),
                        student.getAcademicSession()
                );

        List<String> timeSlots = entries.stream()
                .sorted(Comparator.comparingInt(StudentTimetableEntry::getPeriodOrder))
                .map(StudentTimetableEntry::getTimeSlot)
                .distinct()
                .toList();

        int subjectCount = (int) entries.stream()
                .filter(e -> !e.isBreakSlot())
                .map(StudentTimetableEntry::getSubjectName)
                .distinct()
                .count();

        List<DayOfWeek> schoolDays = List.of(
                DayOfWeek.MONDAY,
                DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY,
                DayOfWeek.FRIDAY,
                DayOfWeek.SATURDAY
        );

        Map<DayOfWeek, List<StudentTimetableEntry>> byDay = entries.stream()
                .collect(Collectors.groupingBy(StudentTimetableEntry::getDayOfWeek));

        List<DaySchedule> schedule = schoolDays.stream()
                .map(day -> {
                    List<PeriodItem> periods = byDay.getOrDefault(day, List.of()).stream()
                            .sorted(Comparator.comparingInt(StudentTimetableEntry::getPeriodOrder))
                            .map(e -> new PeriodItem(
                                    e.getId(),
                                    e.getPeriodOrder(),
                                    e.getTimeSlot(),
                                    e.getSubjectName(),
                                    e.getTeacherName(),
                                    e.isBreakSlot()
                            ))
                            .toList();
                    return new DaySchedule(
                            day.getDisplayName(TextStyle.FULL, Locale.ENGLISH),
                            periods
                    );
                })
                .toList();

        return new StudentTimetableResponse(
                student.getStudentClass(),
                student.getSection(),
                student.getAcademicSession(),
                subjectCount > 0 ? subjectCount : (student.getTotalSubjects() != null ? student.getTotalSubjects() : 6),
                "8:00 AM - 2:00 PM",
                timeSlots,
                schedule
        );
    }

    // -------------------------------------------------------------------------
    // 4. EXAMINATION SCHEDULES & RESULTS
    // -------------------------------------------------------------------------
    @Transactional(readOnly = true)
    public StudentExaminationResponse getExaminations() {
        Student student = studentAuthService.getAuthenticatedStudent();

        List<StudentExamSchedule> schedules =
                examScheduleRepository.findByStudentClassAndSectionAndAcademicSessionOrderByExamDateAsc(
                        student.getStudentClass(),
                        student.getSection(),
                        student.getAcademicSession()
                );

        List<UpcomingExamItem> upcomingExams = schedules.stream()
                .filter(s -> s.getStatus() == ExamStatus.UPCOMING)
                .map(s -> new UpcomingExamItem(
                        s.getId(),
                        s.getExamTerm(),
                        s.getSubjectName(),
                        s.getExamDate().toString(),
                        String.format("%02d", s.getExamDate().getDayOfMonth()),
                        s.getExamDate().format(MONTH_SHORT_FMT).toUpperCase(Locale.ENGLISH),
                        s.getTimeSlot(),
                        s.getRoomNumber(),
                        formatEnumLabel(s.getStatus().name())
                ))
                .toList();

        List<StudentExamResult> results =
                examResultRepository.findByStudentIdAndAcademicSessionOrderByExamTermAscSubjectNameAsc(
                        student.getId(), student.getAcademicSession());

        List<SubjectResultItem> subjectResults = results.stream()
                .map(r -> {
                    double pct = r.getMaxMarks() > 0
                            ? Math.round((r.getMarksObtained() / r.getMaxMarks()) * 1000.0) / 10.0
                            : 0.0;
                    return new SubjectResultItem(
                            r.getId(),
                            r.getExamTerm(),
                            r.getSubjectName(),
                            r.getMaxMarks(),
                            r.getMarksObtained(),
                            pct,
                            r.getGrade() != null ? r.getGrade() : computeGrade(pct),
                            r.getRemarks()
                    );
                })
                .toList();

        double totalMax = results.stream().mapToDouble(StudentExamResult::getMaxMarks).sum();
        double totalObtained = results.stream().mapToDouble(StudentExamResult::getMarksObtained).sum();
        double overallPct = totalMax > 0
                ? Math.round((totalObtained / totalMax) * 1000.0) / 10.0
                : 0.0;

        String termLabel = results.isEmpty() ? "Current Term" : results.get(0).getExamTerm();
        String overallGrade = results.isEmpty()
                ? (student.getPerformanceGrade() != null ? student.getPerformanceGrade() : "A+")
                : computeGrade(overallPct);

        ResultSummary summary = new ResultSummary(
                termLabel,
                subjectResults.size(),
                totalMax,
                totalObtained,
                overallPct,
                overallGrade,
                results.isEmpty() ? "Pending" : (overallPct >= 35.0 ? "Passed" : "Needs Improvement")
        );

        return new StudentExaminationResponse(
                student.getAcademicSession(),
                summary,
                upcomingExams,
                subjectResults
        );
    }

    private String computeGrade(double percentage) {
        if (percentage >= 90.0) return "A+";
        if (percentage >= 80.0) return "A";
        if (percentage >= 70.0) return "B+";
        if (percentage >= 60.0) return "B";
        if (percentage >= 50.0) return "C";
        if (percentage >= 35.0) return "D";
        return "F";
    }

    private String formatEnumLabel(String enumName) {
        String lower = enumName.toLowerCase(Locale.ENGLISH).replace('_', ' ');
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}