package com.school.management.student.service;

import com.school.management.student.dto.StudentLeaveCreateRequest;
import com.school.management.student.dto.StudentLeaveOverviewResponse;
import com.school.management.student.dto.StudentLeaveOverviewResponse.LeaveItem;
import com.school.management.student.dto.StudentNotificationOverviewResponse;
import com.school.management.student.dto.StudentNotificationOverviewResponse.NotificationItem;
import com.school.management.student.dto.StudentSupportCreateRequest;
import com.school.management.student.dto.StudentSupportQueryResponse;
import com.school.management.student.entity.Student;
import com.school.management.student.entity.StudentEnums.StudentLeaveStatus;
import com.school.management.student.entity.StudentLeaveApplication;
import com.school.management.student.entity.StudentNotification;
import com.school.management.student.entity.StudentSupportQuery;
import com.school.management.student.repository.StudentLeaveApplicationRepository;
import com.school.management.student.repository.StudentNotificationRepository;
import com.school.management.student.repository.StudentSupportQueryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

@Service
@RequiredArgsConstructor
public class StudentInteractionService {

    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.ENGLISH);

    private final StudentAuthService studentAuthService;
    private final StudentLeaveApplicationRepository leaveRepository;
    private final StudentNotificationRepository notificationRepository;
    private final StudentSupportQueryRepository supportQueryRepository;

    // -------------------------------------------------------------------------
    // 1. LEAVE APPLICATION
    // -------------------------------------------------------------------------
    @Transactional(readOnly = true)
    public StudentLeaveOverviewResponse getLeaveOverview() {
        Student student = studentAuthService.getAuthenticatedStudent();
        List<StudentLeaveApplication> list =
                leaveRepository.findByStudentIdOrderByAppliedAtDesc(student.getId());

        int approved = (int) list.stream().filter(l -> l.getStatus() == StudentLeaveStatus.APPROVED).count();
        int pending = (int) list.stream().filter(l -> l.getStatus() == StudentLeaveStatus.PENDING).count();
        int rejected = (int) list.stream().filter(l -> l.getStatus() == StudentLeaveStatus.REJECTED).count();

        List<LeaveItem> items = list.stream()
                .map(this::toLeaveItem)
                .toList();

        return new StudentLeaveOverviewResponse(
                list.size(),
                approved,
                pending,
                rejected,
                items
        );
    }

    @Transactional
    public LeaveItem applyLeave(StudentLeaveCreateRequest request) {
        if (request.toDate().isBefore(request.fromDate())) {
            throw new IllegalArgumentException("To Date cannot be earlier than From Date.");
        }

        Student student = studentAuthService.getAuthenticatedStudent();

        StudentLeaveApplication application = StudentLeaveApplication.builder()
                .student(student)
                .leaveType(request.leaveType().trim())
                .fromDate(request.fromDate())
                .toDate(request.toDate())
                .reason(request.reason().trim())
                .parentContact(request.parentContact().trim())
                .status(StudentLeaveStatus.PENDING)
                .build();

        StudentLeaveApplication saved = leaveRepository.save(application);
        return toLeaveItem(saved);
    }

    private LeaveItem toLeaveItem(StudentLeaveApplication l) {
        return new LeaveItem(
                l.getId(),
                l.getLeaveType(),
                l.getFromDate().format(DATE_FMT),
                l.getToDate().format(DATE_FMT),
                l.getReason(),
                l.getParentContact(),
                formatEnumLabel(l.getStatus().name()),
                l.getAdminRemarks(),
                l.getAppliedAt().toLocalDate().format(DATE_FMT)
        );
    }

    // -------------------------------------------------------------------------
    // 2. NOTIFICATIONS
    // -------------------------------------------------------------------------
    @Transactional(readOnly = true)
    public StudentNotificationOverviewResponse getNotifications() {
        Student student = studentAuthService.getAuthenticatedStudent();
        List<StudentNotification> list =
                notificationRepository.findAllForStudent(student.getId(), student.getStudentClass());

        int unreadCount = (int) list.stream().filter(n -> !n.isReadStatus()).count();
        int readCount = list.size() - unreadCount;

        List<NotificationItem> items = list.stream()
                .map(n -> new NotificationItem(
                        n.getId(),
                        n.getTitle(),
                        n.getMessage(),
                        n.getCategory().name(),
                        n.isReadStatus(),
                        n.getCreatedAt().toLocalDate().format(DATE_FMT)
                ))
                .toList();

        return new StudentNotificationOverviewResponse(
                list.size(),
                unreadCount,
                readCount,
                items
        );
    }

    @Transactional
    public void markNotificationAsRead(Long notificationId) {
        Student student = studentAuthService.getAuthenticatedStudent();
        StudentNotification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found."));

        boolean belongsToStudent = notification.getStudent() != null
                && notification.getStudent().getId().equals(student.getId());
        boolean isClassOrGlobalNotice = notification.getStudent() == null
                && (notification.getTargetClass() == null
                || notification.getTargetClass().equalsIgnoreCase(student.getStudentClass()));

        if (!belongsToStudent && !isClassOrGlobalNotice) {
            throw new AccessDeniedException("You cannot modify this notification.");
        }

        notification.setReadStatus(true);
        notificationRepository.save(notification);
    }

    @Transactional
    public void markAllNotificationsAsRead() {
        Student student = studentAuthService.getAuthenticatedStudent();
        List<StudentNotification> list =
                notificationRepository.findAllForStudent(student.getId(), student.getStudentClass());

        list.stream()
                .filter(n -> !n.isReadStatus())
                .forEach(n -> n.setReadStatus(true));

        notificationRepository.saveAll(list);
    }

    // -------------------------------------------------------------------------
    // 3. HELP & SUPPORT
    // -------------------------------------------------------------------------
    @Transactional(readOnly = true)
    public List<StudentSupportQueryResponse> getMySupportQueries() {
        Student student = studentAuthService.getAuthenticatedStudent();
        return supportQueryRepository.findByStudentIdOrderByCreatedAtDesc(student.getId())
                .stream()
                .map(this::toSupportResponse)
                .toList();
    }

    @Transactional
    public StudentSupportQueryResponse submitSupportQuery(StudentSupportCreateRequest request) {
        Student student = studentAuthService.getAuthenticatedStudent();

        StudentSupportQuery query = StudentSupportQuery.builder()
                .student(student)
                .category(request.category().trim())
                .contactNumber(request.contactNumber().trim())
                .description(request.description().trim())
                .build();

        StudentSupportQuery saved = supportQueryRepository.save(query);
        return toSupportResponse(saved);
    }

    private StudentSupportQueryResponse toSupportResponse(StudentSupportQuery q) {
        return new StudentSupportQueryResponse(
                q.getId(),
                q.getCategory(),
                q.getContactNumber(),
                q.getDescription(),
                formatEnumLabel(q.getStatus().name()),
                q.getAdminReply(),
                q.getCreatedAt().toLocalDate().format(DATE_FMT),
                q.getResolvedAt() != null ? q.getResolvedAt().toLocalDate().format(DATE_FMT) : null
        );
    }

    private String formatEnumLabel(String enumName) {
        String lower = enumName.toLowerCase(Locale.ENGLISH).replace('_', ' ');
        return Character.toUpperCase(lower.charAt(0)) + lower.substring(1);
    }
}