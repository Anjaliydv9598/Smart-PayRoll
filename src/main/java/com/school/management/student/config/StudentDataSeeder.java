package com.school.management.student.config;

import com.school.management.student.entity.Student;
import com.school.management.student.entity.StudentAttendance;
import com.school.management.student.entity.StudentEnums.ExamStatus;
import com.school.management.student.entity.StudentEnums.FeeStatus;
import com.school.management.student.entity.StudentEnums.NotificationCategory;
import com.school.management.student.entity.StudentEnums.PaymentTransactionStatus;
import com.school.management.student.entity.StudentEnums.StudentAttendanceStatus;
import com.school.management.student.entity.StudentEnums.StudentLeaveStatus;
import com.school.management.student.entity.StudentEnums.StudentStatus;
import com.school.management.student.entity.StudentEnums.SupportQueryStatus;
import com.school.management.student.entity.StudentExamResult;
import com.school.management.student.entity.StudentExamSchedule;
import com.school.management.student.entity.StudentFeeAllocation;
import com.school.management.student.entity.StudentFeePayment;
import com.school.management.student.entity.StudentLeaveApplication;
import com.school.management.student.entity.StudentNotification;
import com.school.management.student.entity.StudentSupportQuery;
import com.school.management.student.entity.StudentTimetableEntry;
import com.school.management.student.repository.StudentAttendanceRepository;
import com.school.management.student.repository.StudentExamResultRepository;
import com.school.management.student.repository.StudentExamScheduleRepository;
import com.school.management.student.repository.StudentFeeAllocationRepository;
import com.school.management.student.repository.StudentFeePaymentRepository;
import com.school.management.student.repository.StudentLeaveApplicationRepository;
import com.school.management.student.repository.StudentNotificationRepository;
import com.school.management.student.repository.StudentRepository;
import com.school.management.student.repository.StudentSupportQueryRepository;
import com.school.management.student.repository.StudentTimetableRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class StudentDataSeeder implements CommandLineRunner {

    private final StudentRepository studentRepository;
    private final StudentAttendanceRepository attendanceRepository;
    private final StudentFeeAllocationRepository feeAllocationRepository;
    private final StudentFeePaymentRepository feePaymentRepository;
    private final StudentTimetableRepository timetableRepository;
    private final StudentExamScheduleRepository examScheduleRepository;
    private final StudentExamResultRepository examResultRepository;
    private final StudentLeaveApplicationRepository leaveRepository;
    private final StudentNotificationRepository notificationRepository;
    private final StudentSupportQueryRepository supportQueryRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (studentRepository.count() > 0) {
            return;
        }

        // 1. Default Student Account (Admission No: RMS2026001 | Password: student123)
        Student student = studentRepository.save(Student.builder()
                .admissionNumber("RMS2026001")
                .passwordHash(passwordEncoder.encode("student123"))
                .fullName("Aarav Sharma")
                .dateOfBirth(LocalDate.of(2010, 1, 1))
                .gender("Male")
                .bloodGroup("O+")
                .contactNumber("+91 9876543210")
                .email("student@rmsworldschool.com")
                .address("Sector 37, Faridabad, Haryana, India")
                .fatherName("Rajesh Sharma")
                .motherName("Sunita Sharma")
                .parentContact("+91 9876543210")
                .studentClass("10th")
                .section("A")
                .rollNumber("25")
                .academicSession("2026-2027")
                .totalSubjects(6)
                .performanceGrade("A+")
                .status(StudentStatus.ACTIVE)
                .build());

        // 2. Attendance Records (November & October 2026)
        attendanceRepository.saveAll(List.of(
                StudentAttendance.builder().student(student).attendanceDate(LocalDate.of(2026, 11, 2))
                        .checkInTime(LocalTime.of(8, 0)).checkOutTime(LocalTime.of(14, 0))
                        .status(StudentAttendanceStatus.PRESENT).build(),
                StudentAttendance.builder().student(student).attendanceDate(LocalDate.of(2026, 11, 3))
                        .checkInTime(LocalTime.of(8, 10)).checkOutTime(LocalTime.of(14, 0))
                        .status(StudentAttendanceStatus.LATE).remarks("Traffic delay").build(),
                StudentAttendance.builder().student(student).attendanceDate(LocalDate.of(2026, 11, 4))
                        .status(StudentAttendanceStatus.ABSENT).remarks("Medical leave").build(),
                StudentAttendance.builder().student(student).attendanceDate(LocalDate.of(2026, 11, 5))
                        .checkInTime(LocalTime.of(8, 0)).checkOutTime(LocalTime.of(14, 0))
                        .status(StudentAttendanceStatus.PRESENT).build(),
                StudentAttendance.builder().student(student).attendanceDate(LocalDate.of(2026, 11, 6))
                        .checkInTime(LocalTime.of(7, 55)).checkOutTime(LocalTime.of(14, 0))
                        .status(StudentAttendanceStatus.PRESENT).build(),
                StudentAttendance.builder().student(student).attendanceDate(LocalDate.of(2026, 10, 28))
                        .checkInTime(LocalTime.of(7, 58)).checkOutTime(LocalTime.of(14, 0))
                        .status(StudentAttendanceStatus.PRESENT).build(),
                StudentAttendance.builder().student(student).attendanceDate(LocalDate.of(2026, 10, 29))
                        .checkInTime(LocalTime.of(8, 0)).checkOutTime(LocalTime.of(14, 0))
                        .status(StudentAttendanceStatus.PRESENT).build()
        ));

        // 3. Fee Allocations & Payment History
        StudentFeeAllocation tuition = feeAllocationRepository.save(StudentFeeAllocation.builder()
                .student(student).academicSession("2026-2027").feeType("Tuition Fees")
                .totalAmount(new BigDecimal("50000.00")).paidAmount(new BigDecimal("40000.00"))
                .dueDate(LocalDate.of(2026, 12, 15)).status(FeeStatus.PARTIAL).build());

        StudentFeeAllocation transport = feeAllocationRepository.save(StudentFeeAllocation.builder()
                .student(student).academicSession("2026-2027").feeType("Transport Fees")
                .totalAmount(new BigDecimal("15000.00")).paidAmount(new BigDecimal("10000.00"))
                .dueDate(LocalDate.of(2026, 12, 15)).status(FeeStatus.PARTIAL).build());

        feeAllocationRepository.save(StudentFeeAllocation.builder()
                .student(student).academicSession("2026-2027").feeType("Annual Charges")
                .totalAmount(new BigDecimal("10000.00")).paidAmount(new BigDecimal("10000.00"))
                .dueDate(LocalDate.of(2026, 7, 15)).status(FeeStatus.PAID).build());

        feeAllocationRepository.save(StudentFeeAllocation.builder()
                .student(student).academicSession("2026-2027").feeType("Examination Fees")
                .totalAmount(new BigDecimal("10000.00")).paidAmount(BigDecimal.ZERO)
                .dueDate(LocalDate.of(2026, 12, 1)).status(FeeStatus.UNPAID).build());

        feePaymentRepository.saveAll(List.of(
                StudentFeePayment.builder().student(student).feeAllocation(tuition).feeType("Tuition Fees")
                        .amountPaid(new BigDecimal("20000.00")).paymentDate(LocalDate.of(2026, 11, 15))
                        .paymentMode("UPI").transactionReference("TXN2026111501")
                        .status(PaymentTransactionStatus.SUCCESS).build(),
                StudentFeePayment.builder().student(student).feeAllocation(transport).feeType("Transport Fees")
                        .amountPaid(new BigDecimal("10000.00")).paymentDate(LocalDate.of(2026, 9, 10))
                        .paymentMode("NetBanking").transactionReference("TXN2026091002")
                        .status(PaymentTransactionStatus.SUCCESS).build(),
                StudentFeePayment.builder().student(student).feeAllocation(tuition).feeType("Tuition Fees")
                        .amountPaid(new BigDecimal("30000.00")).paymentDate(LocalDate.of(2026, 7, 5))
                        .paymentMode("Card").transactionReference("TXN2026070503")
                        .status(PaymentTransactionStatus.SUCCESS).build()
        ));

        // 4. Weekly Time Table (Class 10th - A)
        seedDaySchedule(DayOfWeek.MONDAY, new String[]{"English", "Mathematics", "Science", "Break", "Hindi", "Computer", "Games"});
        seedDaySchedule(DayOfWeek.TUESDAY, new String[]{"Mathematics", "English", "Social Science", "Break", "Science", "Hindi", "Library"});
        seedDaySchedule(DayOfWeek.WEDNESDAY, new String[]{"Science", "Mathematics", "English", "Break", "Computer", "Social Science", "Games"});
        seedDaySchedule(DayOfWeek.THURSDAY, new String[]{"Hindi", "Science", "Mathematics", "Break", "English", "Computer", "Library"});
        seedDaySchedule(DayOfWeek.FRIDAY, new String[]{"English", "Social Science", "Science", "Break", "Mathematics", "Hindi", "Games"});
        seedDaySchedule(DayOfWeek.SATURDAY, new String[]{"Mathematics", "Science", "Computer", "Break", "English", "Activity", "Library"});

        // 5. Exam Schedules & Term 1 Results
        examScheduleRepository.saveAll(List.of(
                StudentExamSchedule.builder().studentClass("10th").section("A").academicSession("2026-2027")
                        .examTerm("Final Examination").subjectName("Mathematics")
                        .examDate(LocalDate.of(2026, 12, 5)).timeSlot("09:00 AM - 12:00 PM")
                        .roomNumber("Room 104").status(ExamStatus.UPCOMING).build(),
                StudentExamSchedule.builder().studentClass("10th").section("A").academicSession("2026-2027")
                        .examTerm("Final Examination").subjectName("Science")
                        .examDate(LocalDate.of(2026, 12, 8)).timeSlot("09:00 AM - 12:00 PM")
                        .roomNumber("Room 104").status(ExamStatus.UPCOMING).build(),
                StudentExamSchedule.builder().studentClass("10th").section("A").academicSession("2026-2027")
                        .examTerm("Final Examination").subjectName("English")
                        .examDate(LocalDate.of(2026, 12, 10)).timeSlot("09:00 AM - 12:00 PM")
                        .roomNumber("Room 104").status(ExamStatus.UPCOMING).build()
        ));

        examResultRepository.saveAll(List.of(
                StudentExamResult.builder().student(student).academicSession("2026-2027").examTerm("Term 1")
                        .subjectName("Mathematics").maxMarks(100.0).marksObtained(95.0).grade("A+").remarks("Excellent").build(),
                StudentExamResult.builder().student(student).academicSession("2026-2027").examTerm("Term 1")
                        .subjectName("Science").maxMarks(100.0).marksObtained(91.0).grade("A+").remarks("Very Good").build(),
                StudentExamResult.builder().student(student).academicSession("2026-2027").examTerm("Term 1")
                        .subjectName("English").maxMarks(100.0).marksObtained(88.0).grade("A").remarks("Good").build(),
                StudentExamResult.builder().student(student).academicSession("2026-2027").examTerm("Term 1")
                        .subjectName("Hindi").maxMarks(100.0).marksObtained(86.0).grade("A").remarks("Good").build(),
                StudentExamResult.builder().student(student).academicSession("2026-2027").examTerm("Term 1")
                        .subjectName("Social Science").maxMarks(100.0).marksObtained(89.0).grade("A").remarks("Consistent").build(),
                StudentExamResult.builder().student(student).academicSession("2026-2027").examTerm("Term 1")
                        .subjectName("Computer").maxMarks(100.0).marksObtained(96.0).grade("A+").remarks("Outstanding").build()
        ));

        // 6. Leave Applications
        leaveRepository.saveAll(List.of(
                StudentLeaveApplication.builder().student(student).leaveType("Medical Leave")
                        .fromDate(LocalDate.of(2026, 11, 10)).toDate(LocalDate.of(2026, 11, 12))
                        .reason("Fever and doctor consultation").parentContact("+91 9876543210")
                        .status(StudentLeaveStatus.APPROVED).adminRemarks("Approved with medical note").build(),
                StudentLeaveApplication.builder().student(student).leaveType("Personal Leave")
                        .fromDate(LocalDate.of(2026, 12, 15)).toDate(LocalDate.of(2026, 12, 15))
                        .reason("Family passport appointment").parentContact("+91 9876543210")
                        .status(StudentLeaveStatus.PENDING).build(),
                StudentLeaveApplication.builder().student(student).leaveType("Family Function")
                        .fromDate(LocalDate.of(2026, 10, 20)).toDate(LocalDate.of(2026, 10, 21))
                        .reason("Outstation wedding").parentContact("+91 9876543210")
                        .status(StudentLeaveStatus.REJECTED).adminRemarks("Unit test scheduled on 21 Oct").build()
        ));

        // 7. Notifications
        notificationRepository.saveAll(List.of(
                StudentNotification.builder().targetClass("10th").title("School Announcement")
                        .message("School will remain closed on Sunday due to the weekly holiday.")
                        .category(NotificationCategory.ANNOUNCEMENT).readStatus(false).build(),
                StudentNotification.builder().student(student).title("Fee Payment Reminder")
                        .message("Please clear your pending school fees before the due date.")
                        .category(NotificationCategory.FEE).readStatus(false).build(),
                StudentNotification.builder().targetClass("10th").title("Examination Notice")
                        .message("Final examination schedule has been announced. Check the Examination section.")
                        .category(NotificationCategory.EXAM).readStatus(false).build(),
                StudentNotification.builder().student(student).title("Leave Application Approved")
                        .message("Your medical leave application has been approved by school administration.")
                        .category(NotificationCategory.LEAVE).readStatus(true).build()
        ));

        // 8. Support Query Sample
        supportQueryRepository.save(StudentSupportQuery.builder()
                .student(student).category("Fee Related").contactNumber("+91 9876543210")
                .description("Requesting receipt copy for July tuition installment.")
                .status(SupportQueryStatus.RESOLVED).adminReply("Receipt TXN2026070503 verified and updated.")
                .build());
    }

    private void seedDaySchedule(DayOfWeek day, String[] subjects) {
        String[] slots = {
                "8:00 - 9:00",
                "9:00 - 10:00",
                "10:00 - 11:00",
                "11:00 - 11:30",
                "11:30 - 12:30",
                "12:30 - 1:30",
                "1:30 - 2:00"
        };
        for (int i = 0; i < slots.length; i++) {
            timetableRepository.save(StudentTimetableEntry.builder()
                    .studentClass("10th")
                    .section("A")
                    .academicSession("2026-2027")
                    .dayOfWeek(day)
                    .periodOrder(i + 1)
                    .timeSlot(slots[i])
                    .subjectName(subjects[i])
                    .breakSlot("Break".equalsIgnoreCase(subjects[i]))
                    .build());
        }
    }
}