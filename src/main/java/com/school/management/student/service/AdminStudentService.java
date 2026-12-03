package com.school.management.student.service;

import com.school.management.exception.StudentNotFoundException;
import com.school.management.student.dto.*;
import com.school.management.student.entity.*;
import com.school.management.student.entity.StudentEnums.*;
import com.school.management.student.mapper.StudentMapper;
import com.school.management.student.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class AdminStudentService {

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
    private final StudentMapper studentMapper;

    @Transactional
    public StudentProfileResponse createStudent(AdminStudentCreateRequest request) {
        String email = request.email().trim().toLowerCase(Locale.ENGLISH);
        if (studentRepository.existsByEmailIgnoreCase(email)) {
            throw new IllegalArgumentException("A student with this email already exists.");
        }

        String admissionNumber = (request.admissionNumber() != null && !request.admissionNumber().isBlank())
                ? request.admissionNumber().trim().toUpperCase(Locale.ENGLISH)
                : generateNextAdmissionNumber();

        if (studentRepository.existsByAdmissionNumberIgnoreCase(admissionNumber)) {
            throw new IllegalArgumentException("Admission Number " + admissionNumber + " is already assigned.");
        }

        Student student = Student.builder()
                .admissionNumber(admissionNumber)
                .passwordHash(passwordEncoder.encode(request.password()))
                .fullName(request.fullName().trim())
                .dateOfBirth(request.dateOfBirth())
                .gender(request.gender())
                .bloodGroup(request.bloodGroup())
                .contactNumber(request.contactNumber())
                .email(email)
                .address(request.address())
                .fatherName(request.fatherName())
                .motherName(request.motherName())
                .parentContact(request.parentContact())
                .studentClass(request.studentClass().trim())
                .section(request.section().trim().toUpperCase(Locale.ENGLISH))
                .rollNumber(request.rollNumber())
                .academicSession(request.academicSession().trim())
                .totalSubjects(request.totalSubjects() != null ? request.totalSubjects() : 6)
                .performanceGrade(request.performanceGrade() != null ? request.performanceGrade() : "A+")
                .status(StudentStatus.ACTIVE)
                .build();

        return studentMapper.toProfileResponse(studentRepository.save(student));
    }

    private String generateNextAdmissionNumber() {
        String prefix = "RMS" + Year.now().getValue();
        long nextSeq = studentRepository.count() + 1;
        String candidate = String.format("%s%03d", prefix, nextSeq);
        while (studentRepository.existsByAdmissionNumberIgnoreCase(candidate)) {
            nextSeq++;
            candidate = String.format("%s%03d", prefix, nextSeq);
        }
        return candidate;
    }

    @Transactional(readOnly = true)
    public List<StudentProfileResponse> getAllStudents() {
        return studentRepository.findAll().stream()
                .map(studentMapper::toProfileResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public StudentProfileResponse getStudentById(Long studentId) {
        return studentMapper.toProfileResponse(findStudentOrThrow(studentId));
    }

    @Transactional
    public StudentProfileResponse updateStudent(Long studentId, AdminStudentUpdateRequest request) {
        Student student = findStudentOrThrow(studentId);

        if (request.fullName() != null && !request.fullName().isBlank()) student.setFullName(request.fullName().trim());
        if (request.dateOfBirth() != null) student.setDateOfBirth(request.dateOfBirth());
        if (request.gender() != null) student.setGender(request.gender());
        if (request.bloodGroup() != null) student.setBloodGroup(request.bloodGroup());
        if (request.contactNumber() != null) student.setContactNumber(request.contactNumber());
        if (request.email() != null && !request.email().isBlank()) {
            String normalizedEmail = request.email().trim().toLowerCase(Locale.ENGLISH);
            if (!normalizedEmail.equalsIgnoreCase(student.getEmail())
                    && studentRepository.existsByEmailIgnoreCase(normalizedEmail)) {
                throw new IllegalArgumentException("Email is already in use by another student.");
            }
            student.setEmail(normalizedEmail);
        }
        if (request.address() != null) student.setAddress(request.address());
        if (request.fatherName() != null) student.setFatherName(request.fatherName());
        if (request.motherName() != null) student.setMotherName(request.motherName());
        if (request.parentContact() != null) student.setParentContact(request.parentContact());
        if (request.studentClass() != null && !request.studentClass().isBlank()) student.setStudentClass(request.studentClass().trim());
        if (request.section() != null && !request.section().isBlank()) student.setSection(request.section().trim());
        if (request.rollNumber() != null) student.setRollNumber(request.rollNumber());
        if (request.academicSession() != null && !request.academicSession().isBlank()) student.setAcademicSession(request.academicSession().trim());
        if (request.totalSubjects() != null) student.setTotalSubjects(request.totalSubjects());
        if (request.performanceGrade() != null) student.setPerformanceGrade(request.performanceGrade());
        if (request.status() != null && !request.status().isBlank()) {
            student.setStatus(StudentStatus.valueOf(request.status().trim().toUpperCase(Locale.ENGLISH)));
        }

        return studentMapper.toProfileResponse(studentRepository.save(student));
    }

    @Transactional
    public void resetStudentPassword(Long studentId, String newPassword) {
        if (newPassword == null || newPassword.trim().length() < 6) {
            throw new IllegalArgumentException("New password must be at least 6 characters.");
        }
        Student student = findStudentOrThrow(studentId);
        student.setPasswordHash(passwordEncoder.encode(newPassword.trim()));
        student.setResetToken(null);
        student.setResetTokenExpiry(null);
        studentRepository.save(student);
    }

    @Transactional
    public StudentAttendance markAttendance(Long studentId, AdminStudentAttendanceRequest request) {
        Student student = findStudentOrThrow(studentId);
        StudentAttendanceStatus status =
                StudentAttendanceStatus.valueOf(request.status().trim().toUpperCase(Locale.ENGLISH));

        StudentAttendance record = StudentAttendance.builder()
                .student(student)
                .attendanceDate(request.attendanceDate())
                .checkInTime(request.checkInTime())
                .checkOutTime(request.checkOutTime())
                .status(status)
                .remarks(request.remarks())
                .build();

        return attendanceRepository.save(record);
    }

    @Transactional
    public StudentFeeAllocation allocateFee(Long studentId, AdminStudentFeeRequest request) {
        Student student = findStudentOrThrow(studentId);
        StudentFeeAllocation allocation = StudentFeeAllocation.builder()
                .student(student)
                .academicSession(student.getAcademicSession())
                .feeType(request.feeType().trim())
                .totalAmount(request.amount())
                .paidAmount(BigDecimal.ZERO)
                .dueDate(request.dueDate())
                .status(FeeStatus.UNPAID)
                .build();

        return feeAllocationRepository.save(allocation);
    }

    @Transactional
    public StudentFeePayment recordFeePayment(Long studentId, AdminStudentFeeRequest request) {
        Student student = findStudentOrThrow(studentId);

        List<StudentFeeAllocation> allocations =
                feeAllocationRepository.findByStudentIdAndAcademicSessionOrderByIdAsc(
                        student.getId(), student.getAcademicSession());

        StudentFeeAllocation matched = allocations.stream()
                .filter(a -> a.getFeeType().equalsIgnoreCase(request.feeType().trim()))
                .findFirst()
                .orElse(null);

        if (matched != null) {
            BigDecimal updatedPaid = matched.getPaidAmount().add(request.amount());
            matched.setPaidAmount(updatedPaid);
            if (updatedPaid.compareTo(matched.getTotalAmount()) >= 0) {
                matched.setStatus(FeeStatus.PAID);
            } else if (updatedPaid.compareTo(BigDecimal.ZERO) > 0) {
                matched.setStatus(FeeStatus.PARTIAL);
            }
            feeAllocationRepository.save(matched);
        }

        StudentFeePayment payment = StudentFeePayment.builder()
                .student(student)
                .feeAllocation(matched)
                .feeType(request.feeType().trim())
                .amountPaid(request.amount())
                .paymentDate(request.paymentDate() != null ? request.paymentDate() : LocalDate.now())
                .paymentMode(request.paymentMode() != null ? request.paymentMode() : "Online")
                .transactionReference(request.transactionReference())
                .status(PaymentTransactionStatus.SUCCESS)
                .build();

        return feePaymentRepository.save(payment);
    }

    @Transactional
    public StudentTimetableEntry addTimetableEntry(AdminStudentTimetableRequest request) {
        StudentTimetableEntry entry = StudentTimetableEntry.builder()
                .studentClass(request.studentClass().trim())
                .section(request.section().trim().toUpperCase(Locale.ENGLISH))
                .academicSession(request.academicSession().trim())
                .dayOfWeek(DayOfWeek.valueOf(request.dayOfWeek().trim().toUpperCase(Locale.ENGLISH)))
                .periodOrder(request.periodOrder())
                .timeSlot(request.timeSlot().trim())
                .subjectName(request.subjectName().trim())
                .teacherName(request.teacherName())
                .breakSlot(request.breakSlot())
                .build();

        return timetableRepository.save(entry);
    }

    @Transactional
    public StudentExamSchedule addExamSchedule(AdminStudentExamRequest request) {
        StudentExamSchedule schedule = StudentExamSchedule.builder()
                .studentClass(request.studentClass().trim())
                .section(request.section().trim().toUpperCase(Locale.ENGLISH))
                .academicSession(request.academicSession().trim())
                .examTerm(request.examTerm().trim())
                .subjectName(request.subjectName().trim())
                .examDate(request.examDate())
                .timeSlot(request.timeSlot().trim())
                .roomNumber(request.roomNumber())
                .status(ExamStatus.UPCOMING)
                .build();

        return examScheduleRepository.save(schedule);
    }

    @Transactional
    public StudentExamResult addExamResult(Long studentId, AdminStudentExamRequest request) {
        Student student = findStudentOrThrow(studentId);
        StudentExamResult result = StudentExamResult.builder()
                .student(student)
                .academicSession(request.academicSession() != null ? request.academicSession() : student.getAcademicSession())
                .examTerm(request.examTerm().trim())
                .subjectName(request.subjectName().trim())
                .maxMarks(request.maxMarks() != null ? request.maxMarks() : 100.0)
                .marksObtained(request.marksObtained() != null ? request.marksObtained() : 0.0)
                .grade(request.grade())
                .remarks(request.remarks())
                .build();

        return examResultRepository.save(result);
    }

    @Transactional
    public StudentNotification publishNotification(
            Long studentId,
            String targetClass,
            String title,
            String message,
            String category) {

        Student student = studentId != null ? findStudentOrThrow(studentId) : null;
        NotificationCategory cat = (category != null && !category.isBlank())
                ? NotificationCategory.valueOf(category.trim().toUpperCase(Locale.ENGLISH))
                : NotificationCategory.ANNOUNCEMENT;

        StudentNotification notification = StudentNotification.builder()
                .student(student)
                .targetClass(targetClass)
                .title(title.trim())
                .message(message.trim())
                .category(cat)
                .readStatus(false)
                .build();

        return notificationRepository.save(notification);
    }

    @Transactional
    public void reviewLeaveApplication(Long leaveId, AdminReviewActionRequest request) {
        StudentLeaveApplication application = leaveRepository.findById(leaveId)
                .orElseThrow(() -> new IllegalArgumentException("Leave application not found."));

        StudentLeaveStatus decision =
                StudentLeaveStatus.valueOf(request.status().trim().toUpperCase(Locale.ENGLISH));
        application.setStatus(decision);
        application.setAdminRemarks(request.remarks());
        leaveRepository.save(application);
    }

    @Transactional
    public void resolveSupportQuery(Long queryId, AdminReviewActionRequest request) {
        StudentSupportQuery query = supportQueryRepository.findById(queryId)
                .orElseThrow(() -> new IllegalArgumentException("Support query not found."));

        SupportQueryStatus status =
                SupportQueryStatus.valueOf(request.status().trim().toUpperCase(Locale.ENGLISH));
        query.setStatus(status);
        query.setAdminReply(request.remarks());
        if (status == SupportQueryStatus.RESOLVED) {
            query.setResolvedAt(LocalDateTime.now());
        }
        supportQueryRepository.save(query);
    }

    private Student findStudentOrThrow(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new StudentNotFoundException("Student not found with ID: " + id));
    }
}