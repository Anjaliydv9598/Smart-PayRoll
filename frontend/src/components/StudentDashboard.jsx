import React, { useState, useEffect, useCallback } from "react";
import { studentApi } from "../services/studentApi";
import StudentPayFeeModal from "./StudentPayFeeModal";
import StudentFeeReceiptModal from "./StudentFeeReceiptModal";
import { PaymentBrandLogo } from "./PaymentBrandLogos";
import "./StudentDashboard.css";

function StudentDashboard({ student, onLogout }) {
    const [activePage, setActivePage] = useState("Dashboard");
    const [loading, setLoading] = useState(false);
    const [bannerError, setBannerError] = useState("");
    const [bannerSuccess, setBannerSuccess] = useState("");

    // Live Backend State
    const [dashboardData, setDashboardData] = useState(null);
    const [profileData, setProfileData] = useState(null);
    const [attendanceData, setAttendanceData] = useState(null);
    const [selectedMonth, setSelectedMonth] = useState("");
    const [feeData, setFeeData] = useState(null);
    const [timetableData, setTimetableData] = useState(null);
    const [examData, setExamData] = useState(null);
    const [leaveData, setLeaveData] = useState(null);
    const [notificationData, setNotificationData] = useState(null);
    const [supportQueries, setSupportQueries] = useState([]);

    // Payment & Receipt Modals State
    const [showPayFeeModal, setShowPayFeeModal] = useState(false);
    const [activeReceipt, setActiveReceipt] = useState(null);

    // Forms State
    const [editProfileMode, setEditProfileMode] = useState(false);
    const [profileForm, setProfileForm] = useState({
        contactNumber: "",
        address: "",
        parentContact: "",
    });
    const [passwordForm, setPasswordForm] = useState({
        currentPassword: "",
        newPassword: "",
        confirmPassword: "",
    });
    const [leaveForm, setLeaveForm] = useState({
        leaveType: "",
        fromDate: "",
        toDate: "",
        reason: "",
        parentContact: "",
    });
    const [supportForm, setSupportForm] = useState({
        category: "",
        contactNumber: "",
        description: "",
    });

    const menuItems = [
        { name: "Dashboard", icon: "🏠" },
        { name: "My Profile", icon: "👤" },
        { name: "Attendance", icon: "📅" },
        { name: "Fee Management", icon: "💰" },
        { name: "Time Table", icon: "📚" },
        { name: "Examination", icon: "🏆" },
        { name: "Leave Application", icon: "📝" },
        { name: "Notifications", icon: "🔔" },
        { name: "Help & Support", icon: "🎧" },
    ];

    const clearAlerts = () => {
        setBannerError("");
        setBannerSuccess("");
    };

    const loadTabData = useCallback(
        async (tabName, monthOverride) => {
            setLoading(true);
            setBannerError("");
            try {
                if (tabName === "Dashboard") {
                    const data = await studentApi.getDashboard();
                    setDashboardData(data);
                } else if (tabName === "My Profile") {
                    const data = await studentApi.getMyProfile();
                    setProfileData(data);
                    setProfileForm({
                        contactNumber: data.contactNumber || "",
                        address: data.address || "",
                        parentContact: data.parentContact || "",
                    });
                } else if (tabName === "Attendance") {
                    const data = await studentApi.getAttendance(monthOverride ?? selectedMonth);
                    setAttendanceData(data);
                    if (!monthOverride && !selectedMonth && data.selectedMonth) {
                        setSelectedMonth(data.selectedMonth);
                    }
                } else if (tabName === "Fee Management") {
                    const data = await studentApi.getFees();
                    setFeeData(data);
                } else if (tabName === "Time Table") {
                    const data = await studentApi.getTimetable();
                    setTimetableData(data);
                } else if (tabName === "Examination") {
                    const data = await studentApi.getExaminations();
                    setExamData(data);
                } else if (tabName === "Leave Application") {
                    const data = await studentApi.getLeaves();
                    setLeaveData(data);
                } else if (tabName === "Notifications") {
                    const data = await studentApi.getNotifications();
                    setNotificationData(data);
                } else if (tabName === "Help & Support") {
                    const data = await studentApi.getSupportQueries();
                    setSupportQueries(Array.isArray(data) ? data : []);
                }
            } catch (err) {
                setBannerError(err.message || "Failed to load data from server.");
            } finally {
                setLoading(false);
            }
        },
        [selectedMonth]
    );

    useEffect(() => {
        clearAlerts();
        loadTabData(activePage);
    }, [activePage, loadTabData]);

    const handleLogout = async () => {
        await studentApi.logout();
        if (typeof onLogout === "function") {
            onLogout();
        } else {
            window.location.reload();
        }
    };

    const handleOpenReceipt = async (paymentId) => {
        clearAlerts();
        try {
            const receipt = await studentApi.getFeeReceipt(paymentId);
            setActiveReceipt(receipt);
        } catch (err) {
            setBannerError(err.message || "Unable to load receipt.");
        }
    };

    const handleProfileSave = async (e) => {
        e.preventDefault();
        clearAlerts();
        try {
            const updated = await studentApi.updateMyProfile(profileForm);
            setProfileData(updated);
            setEditProfileMode(false);
            setBannerSuccess("Personal contact details updated successfully.");
        } catch (err) {
            setBannerError(err.message || "Failed to update profile.");
        }
    };

    const handlePasswordUpdate = async (e) => {
        e.preventDefault();
        clearAlerts();
        try {
            const res = await studentApi.changePassword(passwordForm);
            setPasswordForm({ currentPassword: "", newPassword: "", confirmPassword: "" });
            setBannerSuccess(res.message || "Password changed successfully.");
        } catch (err) {
            setBannerError(err.message || "Failed to change password.");
        }
    };

    const handleLeaveSubmit = async (e) => {
        e.preventDefault();
        clearAlerts();
        try {
            await studentApi.applyLeave(leaveForm);
            setLeaveForm({
                leaveType: "",
                fromDate: "",
                toDate: "",
                reason: "",
                parentContact: profileData?.parentContact || "",
            });
            setBannerSuccess("Leave application submitted and saved!");
            loadTabData("Leave Application");
        } catch (err) {
            setBannerError(err.message || "Failed to submit leave application.");
        }
    };

    const handleSupportSubmit = async (e) => {
        e.preventDefault();
        clearAlerts();
        try {
            await studentApi.submitSupportQuery(supportForm);
            setSupportForm({ category: "", contactNumber: "", description: "" });
            setBannerSuccess("Your support query has been submitted and saved!");
            loadTabData("Help & Support");
        } catch (err) {
            setBannerError(err.message || "Failed to submit support query.");
        }
    };

    const handleMarkNotificationRead = async (id) => {
        try {
            await studentApi.markNotificationRead(id);
            loadTabData("Notifications");
        } catch (err) {
            setBannerError(err.message);
        }
    };

    const handleMarkAllRead = async () => {
        try {
            await studentApi.markAllNotificationsRead();
            loadTabData("Notifications");
        } catch (err) {
            setBannerError(err.message);
        }
    };

    const displayName =
        dashboardData?.studentName || profileData?.fullName || student?.fullName || "Student";
    const displayAdmission =
        dashboardData?.admissionNumber ||
        profileData?.admissionNumber ||
        student?.admissionNumber ||
        "RMS2026001";
    const displayClass =
        dashboardData?.studentClass || profileData?.studentClass || student?.studentClass || "10th";
    const displaySection =
        dashboardData?.section || profileData?.section || student?.section || "A";
    const displaySession =
        dashboardData?.academicSession ||
        profileData?.academicSession ||
        student?.academicSession ||
        "2026-2027";
    const avatarInitial = displayName.charAt(0).toUpperCase();

    return (
        <div className="student-dashboard">
            {/* Sidebar */}
            <aside className="student-sidebar">
                <div className="student-brand">
                    <div className="student-brand-logo">RMS</div>
                    <div>
                        <h3>RMS WORLD SCHOOL</h3>
                        <p>Student Portal</p>
                    </div>
                </div>

                <div className="student-menu-title">MAIN MENU</div>

                <nav className="student-nav">
                    {menuItems.map((item) => (
                        <div
                            key={item.name}
                            className={`student-nav-item ${
                                activePage === item.name ? "active" : ""
                            }`}
                            onClick={() => setActivePage(item.name)}
                        >
                            <span>{item.icon}</span>
                            {item.name}
                        </div>
                    ))}
                </nav>

                <div className="student-sidebar-bottom">
                    <div className="student-nav-item" onClick={handleLogout}>
                        <span>🚪</span> Logout
                    </div>
                </div>
            </aside>

            {/* Main Content */}
            <main className="student-main">
                <header className="student-topbar">
                    <div>
                        <h2>{activePage}</h2>
                        <p>Welcome back, {displayName}</p>
                    </div>

                    <div className="student-user">
                        <span
                            className="student-notification"
                            style={{ cursor: "pointer" }}
                            onClick={() => setActivePage("Notifications")}
                        >
                            🔔
                        </span>
                        <div className="student-avatar">{avatarInitial}</div>
                        <div>
                            <strong>{displayName}</strong>
                            <p>{displayAdmission}</p>
                        </div>
                    </div>
                </header>

                <section className="student-content">
                    {bannerError && (
                        <div
                            style={{
                                background: "#fee2e2",
                                color: "#b91c1c",
                                padding: "12px 16px",
                                borderRadius: "10px",
                                marginBottom: "16px",
                                fontWeight: 500,
                            }}
                        >
                            {bannerError}
                        </div>
                    )}

                    {bannerSuccess && (
                        <div
                            style={{
                                background: "#dcfce7",
                                color: "#15803d",
                                padding: "12px 16px",
                                borderRadius: "10px",
                                marginBottom: "16px",
                                fontWeight: 500,
                            }}
                        >
                            {bannerSuccess}
                        </div>
                    )}

                    {loading && (
                        <div style={{ padding: "12px 0", color: "#475569", fontWeight: 500 }}>
                            Loading {activePage}...
                        </div>
                    )}

                    {/* 1. DASHBOARD */}
                    {activePage === "Dashboard" && (
                        <>
                            <div className="student-welcome">
                                <h1>Welcome back, {displayName}! 👋</h1>
                                <p>Here's your academic overview.</p>
                            </div>

                            <div className="student-stat-grid">
                                <div className="student-stat-card blue">
                                    <span>📚</span>
                                    <p>Total Subjects</p>
                                    <h2>{dashboardData?.totalSubjects ?? 6}</h2>
                                    <small>Current academic session</small>
                                </div>

                                <div className="student-stat-card green">
                                    <span>📅</span>
                                    <p>Attendance</p>
                                    <h2>{dashboardData?.attendancePercentage ?? 0}%</h2>
                                    <small>Overall attendance</small>
                                </div>

                                <div
                                    className="student-stat-card yellow"
                                    style={{ cursor: "pointer" }}
                                    onClick={() => setActivePage("Fee Management")}
                                >
                                    <span>💰</span>
                                    <p>Fee Status</p>
                                    <h2>{dashboardData?.feeStatus ?? "Paid"}</h2>
                                    <small>Click to pay or view receipts</small>
                                </div>

                                <div className="student-stat-card red">
                                    <span>🏆</span>
                                    <p>Performance</p>
                                    <h2>{dashboardData?.performanceGrade ?? "A+"}</h2>
                                    <small>Academic performance</small>
                                </div>
                            </div>

                            <div className="student-panel-grid">
                                <div className="student-panel">
                                    <h3>Student Information</h3>
                                    <div className="student-info-row">
                                        <span>Student Name</span>
                                        <strong>{displayName}</strong>
                                    </div>
                                    <div className="student-info-row">
                                        <span>Admission Number</span>
                                        <strong>{displayAdmission}</strong>
                                    </div>
                                    <div className="student-info-row">
                                        <span>Class</span>
                                        <strong>
                                            {displayClass} - {displaySection}
                                        </strong>
                                    </div>
                                    <div className="student-info-row">
                                        <span>Academic Session</span>
                                        <strong>{displaySession}</strong>
                                    </div>
                                </div>

                                <div className="student-panel">
                                    <h3>Upcoming Activities</h3>
                                    {(dashboardData?.upcomingActivities || []).length === 0 ? (
                                        <p style={{ color: "#64748b", marginTop: "10px" }}>
                                            No upcoming activities scheduled.
                                        </p>
                                    ) : (
                                        dashboardData.upcomingActivities.map((act, idx) => (
                                            <div key={`${act.id}-${idx}`} className="student-activity">
                                                <span>{act.category === "EXAM" ? "📘" : "📢"}</span>
                                                <div>
                                                    <strong>{act.title}</strong>
                                                    <p>
                                                        {act.subtitle} ({act.date})
                                                    </p>
                                                </div>
                                            </div>
                                        ))
                                    )}
                                </div>
                            </div>
                        </>
                    )}

                    {/* 2. TIME TABLE */}
                    {activePage === "Time Table" && (
                        <div className="student-timetable-page">
                            <div className="timetable-heading">
                                <div>
                                    <h1>Class Time Table</h1>
                                    <p>View your weekly class schedule and subjects.</p>
                                </div>
                                <span className="timetable-session">
                                    📅 Session {timetableData?.academicSession || displaySession}
                                </span>
                            </div>

                            <div className="timetable-info-grid">
                                <div className="timetable-info-card">
                                    <span>🎓</span>
                                    <div>
                                        <small>Class</small>
                                        <h3>
                                            {timetableData?.studentClass || displayClass} -{" "}
                                            {timetableData?.section || displaySection}
                                        </h3>
                                    </div>
                                </div>

                                <div className="timetable-info-card">
                                    <span>📚</span>
                                    <div>
                                        <small>Total Subjects</small>
                                        <h3>{timetableData?.totalSubjects ?? 6} Subjects</h3>
                                    </div>
                                </div>

                                <div className="timetable-info-card">
                                    <span>⏰</span>
                                    <div>
                                        <small>School Timing</small>
                                        <h3>{timetableData?.schoolTiming || "8:00 AM - 2:00 PM"}</h3>
                                    </div>
                                </div>
                            </div>

                            <div className="timetable-card">
                                <div className="timetable-card-heading">
                                    <h2>📖 Weekly Schedule</h2>
                                    <span>Monday - Saturday</span>
                                </div>

                                <div className="timetable-table-wrapper">
                                    <table className="timetable-table">
                                        <thead>
                                        <tr>
                                            <th>Day</th>
                                            {(timetableData?.timeSlots || []).map((slot) => (
                                                <th key={slot}>{slot}</th>
                                            ))}
                                        </tr>
                                        </thead>
                                        <tbody>
                                        {(timetableData?.schedule || []).map((dayRow) => (
                                            <tr key={dayRow.day}>
                                                <td>{dayRow.day}</td>
                                                {dayRow.periods.map((period) => (
                                                    <td
                                                        key={period.id}
                                                        className={
                                                            period.isBreak ? "break-cell" : ""
                                                        }
                                                    >
                                                        {period.subjectName}
                                                    </td>
                                                ))}
                                            </tr>
                                        ))}
                                        </tbody>
                                    </table>
                                </div>
                            </div>

                            <div className="timetable-note">
                                <span>💡</span>
                                <div>
                                    <h3>Important Note</h3>
                                    <p>
                                        Please arrive at school before 8:00 AM. Timetable is
                                        subject to change as per school instructions.
                                    </p>
                                </div>
                            </div>
                        </div>
                    )}

                    {/* 3. EXAMINATION */}
                    {activePage === "Examination" && (
                        <div className="student-examination-page">
                            <div className="exam-heading">
                                <div>
                                    <h1>Examination & Results</h1>
                                    <p>View upcoming exam schedules and published term results.</p>
                                </div>
                                <span className="exam-session">
                                    📅 {examData?.academicSession || displaySession}
                                </span>
                            </div>

                            {examData?.summary && (
                                <div className="student-stat-grid" style={{ marginBottom: "20px" }}>
                                    <div className="student-stat-card blue">
                                        <span>📚</span>
                                        <p>Exam Term</p>
                                        <h2>{examData.summary.examTerm}</h2>
                                        <small>{examData.summary.totalSubjects} Subjects</small>
                                    </div>
                                    <div className="student-stat-card green">
                                        <span>📊</span>
                                        <p>Marks Obtained</p>
                                        <h2>
                                            {examData.summary.totalMarksObtained} /{" "}
                                            {examData.summary.totalMaxMarks}
                                        </h2>
                                        <small>{examData.summary.overallPercentage}%</small>
                                    </div>
                                    <div className="student-stat-card yellow">
                                        <span>🏆</span>
                                        <p>Overall Grade</p>
                                        <h2>{examData.summary.overallGrade}</h2>
                                        <small>{examData.summary.resultStatus}</small>
                                    </div>
                                </div>
                            )}

                            <div className="exam-section-card">
                                <div className="exam-section-heading">
                                    <h2>📅 Upcoming Examinations</h2>
                                    <span>Exam Schedule</span>
                                </div>

                                <div className="exam-upcoming-list">
                                    {(examData?.upcomingExams || []).length === 0 ? (
                                        <p style={{ color: "#64748b" }}>
                                            No upcoming examinations scheduled.
                                        </p>
                                    ) : (
                                        examData.upcomingExams.map((exam) => (
                                            <div key={exam.id} className="exam-upcoming-item">
                                                <div className="exam-date-box">
                                                    <strong>{exam.dayOfMonth}</strong>
                                                    <span>{exam.monthShort}</span>
                                                </div>
                                                <div className="exam-subject-info">
                                                    <h3>{exam.subjectName}</h3>
                                                    <p>
                                                        {exam.timeSlot}
                                                        {exam.roomNumber
                                                            ? ` • ${exam.roomNumber}`
                                                            : ""}
                                                    </p>
                                                </div>
                                                <span className="exam-upcoming-badge">
                                                    {exam.status}
                                                </span>
                                            </div>
                                        ))
                                    )}
                                </div>
                            </div>

                            {(examData?.subjectResults || []).length > 0 && (
                                <div className="fee-table-card" style={{ marginTop: "20px" }}>
                                    <h3>📋 Subject-Wise Results</h3>
                                    <div className="fee-table-wrapper">
                                        <table className="fee-table">
                                            <thead>
                                            <tr>
                                                <th>Subject</th>
                                                <th>Max Marks</th>
                                                <th>Obtained</th>
                                                <th>Percentage</th>
                                                <th>Grade</th>
                                                <th>Remarks</th>
                                            </tr>
                                            </thead>
                                            <tbody>
                                            {examData.subjectResults.map((res) => (
                                                <tr key={res.id}>
                                                    <td>{res.subjectName}</td>
                                                    <td>{res.maxMarks}</td>
                                                    <td>{res.marksObtained}</td>
                                                    <td>{res.percentage}%</td>
                                                    <td>
                                                            <span className="fee-badge paid-badge">
                                                                {res.grade}
                                                            </span>
                                                    </td>
                                                    <td>{res.remarks || "--"}</td>
                                                </tr>
                                            ))}
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                            )}
                        </div>
                    )}

                    {/* 4. LEAVE APPLICATION */}
                    {activePage === "Leave Application" && (
                        <div className="student-leave-page">
                            <div className="leave-heading">
                                <div>
                                    <h1>Leave Application</h1>
                                    <p>Apply for leave and track your application status.</p>
                                </div>
                                <span className="leave-session">📅 Session {displaySession}</span>
                            </div>

                            <div className="leave-stats-grid">
                                <div className="leave-stat-card">
                                    <span>📝</span>
                                    <p>Total Applications</p>
                                    <h2>{String(leaveData?.totalApplications ?? 0).padStart(2, "0")}</h2>
                                </div>
                                <div className="leave-stat-card">
                                    <span>✅</span>
                                    <p>Approved</p>
                                    <h2>{String(leaveData?.approvedCount ?? 0).padStart(2, "0")}</h2>
                                </div>
                                <div className="leave-stat-card">
                                    <span>⏳</span>
                                    <p>Pending</p>
                                    <h2>{String(leaveData?.pendingCount ?? 0).padStart(2, "0")}</h2>
                                </div>
                                <div className="leave-stat-card">
                                    <span>❌</span>
                                    <p>Rejected</p>
                                    <h2>{String(leaveData?.rejectedCount ?? 0).padStart(2, "0")}</h2>
                                </div>
                            </div>

                            <div className="leave-form-card">
                                <div className="leave-form-heading">
                                    <h2>📝 Apply For Leave</h2>
                                    <p>Fill in the details below to submit your leave request.</p>
                                </div>

                                <form onSubmit={handleLeaveSubmit}>
                                    <div className="leave-form-grid">
                                        <div className="leave-input-group">
                                            <label>Student Name</label>
                                            <input type="text" value={displayName} readOnly />
                                        </div>

                                        <div className="leave-input-group">
                                            <label>Admission Number</label>
                                            <input type="text" value={displayAdmission} readOnly />
                                        </div>

                                        <div className="leave-input-group">
                                            <label>Class</label>
                                            <input
                                                type="text"
                                                value={`${displayClass} - ${displaySection}`}
                                                readOnly
                                            />
                                        </div>

                                        <div className="leave-input-group">
                                            <label>Leave Type</label>
                                            <select
                                                required
                                                value={leaveForm.leaveType}
                                                onChange={(e) =>
                                                    setLeaveForm({
                                                        ...leaveForm,
                                                        leaveType: e.target.value,
                                                    })
                                                }
                                            >
                                                <option value="" disabled>
                                                    Select Leave Type
                                                </option>
                                                <option value="Medical Leave">Medical Leave</option>
                                                <option value="Personal Leave">Personal Leave</option>
                                                <option value="Family Function">Family Function</option>
                                                <option value="Emergency Leave">Emergency Leave</option>
                                                <option value="Other">Other</option>
                                            </select>
                                        </div>

                                        <div className="leave-input-group">
                                            <label>From Date</label>
                                            <input
                                                type="date"
                                                required
                                                value={leaveForm.fromDate}
                                                onChange={(e) =>
                                                    setLeaveForm({
                                                        ...leaveForm,
                                                        fromDate: e.target.value,
                                                    })
                                                }
                                            />
                                        </div>

                                        <div className="leave-input-group">
                                            <label>To Date</label>
                                            <input
                                                type="date"
                                                required
                                                value={leaveForm.toDate}
                                                onChange={(e) =>
                                                    setLeaveForm({
                                                        ...leaveForm,
                                                        toDate: e.target.value,
                                                    })
                                                }
                                            />
                                        </div>

                                        <div className="leave-input-group full-width">
                                            <label>Reason For Leave</label>
                                            <textarea
                                                placeholder="Please explain the reason for your leave..."
                                                rows="4"
                                                required
                                                value={leaveForm.reason}
                                                onChange={(e) =>
                                                    setLeaveForm({
                                                        ...leaveForm,
                                                        reason: e.target.value,
                                                    })
                                                }
                                            ></textarea>
                                        </div>

                                        <div className="leave-input-group full-width">
                                            <label>Parent / Guardian Contact</label>
                                            <input
                                                type="tel"
                                                placeholder="Enter parent contact number"
                                                required
                                                value={leaveForm.parentContact}
                                                onChange={(e) =>
                                                    setLeaveForm({
                                                        ...leaveForm,
                                                        parentContact: e.target.value,
                                                    })
                                                }
                                            />
                                        </div>
                                    </div>

                                    <button type="submit" className="leave-submit-btn">
                                        Submit Application →
                                    </button>
                                </form>
                            </div>

                            <div className="leave-history-card">
                                <div className="leave-history-heading">
                                    <h2>📋 Leave Application History</h2>
                                    <span>Recent Applications</span>
                                </div>

                                <div className="leave-table-wrapper">
                                    <table className="leave-table">
                                        <thead>
                                        <tr>
                                            <th>Leave Type</th>
                                            <th>From Date</th>
                                            <th>To Date</th>
                                            <th>Reason</th>
                                            <th>Status</th>
                                        </tr>
                                        </thead>
                                        <tbody>
                                        {(leaveData?.applications || []).length === 0 ? (
                                            <tr>
                                                <td colSpan="5" style={{ textAlign: "center" }}>
                                                    No leave applications submitted yet.
                                                </td>
                                            </tr>
                                        ) : (
                                            leaveData.applications.map((item) => {
                                                const badgeClass =
                                                    item.status === "Approved"
                                                        ? "leave-approved"
                                                        : item.status === "Rejected"
                                                            ? "leave-rejected"
                                                            : "leave-pending";
                                                return (
                                                    <tr key={item.id}>
                                                        <td>{item.leaveType}</td>
                                                        <td>{item.fromDate}</td>
                                                        <td>{item.toDate}</td>
                                                        <td>{item.reason}</td>
                                                        <td>
                                                                <span className={badgeClass}>
                                                                    {item.status}
                                                                </span>
                                                        </td>
                                                    </tr>
                                                );
                                            })
                                        )}
                                        </tbody>
                                    </table>
                                </div>
                            </div>
                        </div>
                    )}

                    {/* 5. FEE MANAGEMENT + QR PAYMENT GATEWAY & OFFICIAL RECEIPTS */}
                    {activePage === "Fee Management" && (
                        <div className="student-fee-page">
                            <div className="fee-heading">
                                <div>
                                    <h1>Fee Management</h1>
                                    <p>
                                        Pay pending fees via QR / UPI / Bank & download official
                                        receipts.
                                    </p>
                                </div>
                                <div style={{ display: "flex", gap: "10px", alignItems: "center" }}>
                                    <span className="fee-session">
                                        Session {feeData?.academicSession || displaySession}
                                    </span>
                                    {Number(feeData?.pendingAmount ?? 0) > 0 && (
                                        <button
                                            type="button"
                                            className="leave-submit-btn"
                                            style={{ margin: 0, background: "#16a34a" }}
                                            onClick={() => setShowPayFeeModal(true)}
                                        >
                                            💳 Pay Fees Online
                                        </button>
                                    )}
                                </div>
                            </div>

                            <div className="fee-summary-grid">
                                <div className="fee-summary-card total">
                                    <span>💰</span>
                                    <p>Total Fees</p>
                                    <h2>₹{Number(feeData?.totalFees ?? 0).toLocaleString("en-IN")}</h2>
                                    <small>Annual fee amount</small>
                                </div>

                                <div className="fee-summary-card paid">
                                    <span>✅</span>
                                    <p>Paid Amount</p>
                                    <h2>₹{Number(feeData?.paidAmount ?? 0).toLocaleString("en-IN")}</h2>
                                    <small>Successfully paid</small>
                                </div>

                                <div className="fee-summary-card pending">
                                    <span>⏳</span>
                                    <p>Pending Amount</p>
                                    <h2>
                                        ₹{Number(feeData?.pendingAmount ?? 0).toLocaleString("en-IN")}
                                    </h2>
                                    <small>Remaining fees</small>
                                </div>

                                <div className="fee-summary-card status">
                                    <span>📋</span>
                                    <p>Payment Status</p>
                                    <h2>{feeData?.paymentStatus || "Paid"}</h2>
                                    <small>Current session status</small>
                                </div>
                            </div>

                            <div className="fee-progress-card">
                                <h3>Fee Payment Progress</h3>

                                <div className="fee-progress-info">
                                    <span>
                                        Paid: ₹{Number(feeData?.paidAmount ?? 0).toLocaleString("en-IN")}
                                    </span>
                                    <strong>{feeData?.paidPercentage ?? 0}%</strong>
                                </div>

                                <div className="fee-progress-bar">
                                    <div
                                        className="fee-progress-fill"
                                        style={{ width: `${feeData?.paidPercentage ?? 0}%` }}
                                    ></div>
                                </div>

                                <p>
                                    You have paid {feeData?.paidPercentage ?? 0}% of your annual
                                    fees.
                                </p>
                            </div>

                            <div className="fee-table-card">
                                <h3>Fee Details</h3>

                                <div className="fee-table-wrapper">
                                    <table className="fee-table">
                                        <thead>
                                        <tr>
                                            <th>Fee Type</th>
                                            <th>Total Amount</th>
                                            <th>Paid Amount</th>
                                            <th>Pending</th>
                                            <th>Status</th>
                                        </tr>
                                        </thead>
                                        <tbody>
                                        {(feeData?.feeDetails || []).map((row) => {
                                            const cls =
                                                row.status === "Paid"
                                                    ? "fee-badge paid-badge"
                                                    : row.status === "Partial"
                                                        ? "fee-badge partial"
                                                        : "fee-badge unpaid";
                                            return (
                                                <tr key={row.id}>
                                                    <td>{row.feeType}</td>
                                                    <td>
                                                        ₹
                                                        {Number(row.totalAmount).toLocaleString(
                                                            "en-IN"
                                                        )}
                                                    </td>
                                                    <td>
                                                        ₹
                                                        {Number(row.paidAmount).toLocaleString(
                                                            "en-IN"
                                                        )}
                                                    </td>
                                                    <td>
                                                        ₹
                                                        {Number(
                                                            row.pendingAmount
                                                        ).toLocaleString("en-IN")}
                                                    </td>
                                                    <td>
                                                        <span className={cls}>{row.status}</span>
                                                    </td>
                                                </tr>
                                            );
                                        })}
                                        </tbody>
                                    </table>
                                </div>
                            </div>

                            <div className="fee-history-card">
                                <h3>Payment History & Official Receipts</h3>

                                {(feeData?.paymentHistory || []).length === 0 ? (
                                    <p style={{ color: "#64748b" }}>No payment records found.</p>
                                ) : (
                                    feeData.paymentHistory.map((pay) => (
                                        <div key={pay.id} className="fee-history-row">
                                            <div
                                                style={{
                                                    display: "flex",
                                                    alignItems: "center",
                                                    gap: "12px",
                                                }}
                                            >
                                                <PaymentBrandLogo
                                                    method={pay.paymentApp || pay.paymentMode}
                                                    size={36}
                                                />
                                                <div>
                                                    <strong>
                                                        {pay.feeType} ({pay.receiptNumber})
                                                    </strong>
                                                    <p>
                                                        {pay.paymentDate} •{" "}
                                                        {pay.paymentApp || pay.paymentMode} • UTR:{" "}
                                                        {pay.transactionReference}
                                                    </p>
                                                </div>
                                            </div>
                                            <div
                                                style={{
                                                    display: "flex",
                                                    alignItems: "center",
                                                    gap: "12px",
                                                }}
                                            >
                                                <strong>
                                                    ₹{Number(pay.amountPaid).toLocaleString("en-IN")}
                                                </strong>
                                                <span className="fee-badge paid-badge">
                                                    {pay.status}
                                                </span>
                                                <button
                                                    type="button"
                                                    onClick={() => handleOpenReceipt(pay.id)}
                                                    style={{
                                                        border: "1px solid #1d4ed8",
                                                        background: "#eff6ff",
                                                        color: "#1d4ed8",
                                                        padding: "6px 12px",
                                                        borderRadius: "8px",
                                                        fontSize: "12px",
                                                        fontWeight: 700,
                                                        cursor: "pointer",
                                                    }}
                                                >
                                                    🧾 Receipt
                                                </button>
                                            </div>
                                        </div>
                                    ))
                                )}
                            </div>

                            {showPayFeeModal && (
                                <StudentPayFeeModal
                                    feeData={feeData}
                                    studentInfo={{
                                        fullName: displayName,
                                        admissionNumber: displayAdmission,
                                    }}
                                    onClose={() => setShowPayFeeModal(false)}
                                    onPaymentSuccess={(receipt) => {
                                        setShowPayFeeModal(false);
                                        setActiveReceipt(receipt);
                                        setBannerSuccess(
                                            `Payment recorded! Official Receipt ${receipt.receiptNumber} generated.`
                                        );
                                        loadTabData("Fee Management");
                                    }}
                                />
                            )}

                            {activeReceipt && (
                                <StudentFeeReceiptModal
                                    receipt={activeReceipt}
                                    onClose={() => setActiveReceipt(null)}
                                />
                            )}
                        </div>
                    )}

                    {/* 6. MY PROFILE + EDIT CONTACT & CHANGE PASSWORD */}
                    {activePage === "My Profile" && profileData && (
                        <div className="student-profile-page">
                            <div className="profile-heading">
                                <div>
                                    <h1>My Profile</h1>
                                    <p>View your personal and academic information.</p>
                                </div>
                                <span className="profile-status">
                                    {profileData.status} Student
                                </span>
                            </div>

                            <div className="profile-main-card">
                                <div className="profile-user-section">
                                    <div className="profile-photo">👨‍🎓</div>
                                    <h2>{profileData.fullName}</h2>
                                    <p>Admission No: {profileData.admissionNumber}</p>
                                    <span>
                                        Class {profileData.studentClass} - Section{" "}
                                        {profileData.section}
                                    </span>
                                </div>

                                <div className="profile-details">
                                    <div
                                        style={{
                                            display: "flex",
                                            justifyContent: "space-between",
                                            alignItems: "center",
                                        }}
                                    >
                                        <h3>Personal Information</h3>
                                        <button
                                            type="button"
                                            className="leave-submit-btn"
                                            style={{ padding: "8px 14px", fontSize: "13px" }}
                                            onClick={() => setEditProfileMode(!editProfileMode)}
                                        >
                                            {editProfileMode ? "Cancel Edit" : "Edit Contact Info"}
                                        </button>
                                    </div>

                                    {!editProfileMode ? (
                                        <div className="profile-details-grid">
                                            <div>
                                                <label>Full Name</label>
                                                <strong>{profileData.fullName}</strong>
                                            </div>
                                            <div>
                                                <label>Admission Number</label>
                                                <strong>{profileData.admissionNumber}</strong>
                                            </div>
                                            <div>
                                                <label>Date of Birth</label>
                                                <strong>{profileData.dateOfBirth || "--"}</strong>
                                            </div>
                                            <div>
                                                <label>Gender</label>
                                                <strong>{profileData.gender || "--"}</strong>
                                            </div>
                                            <div>
                                                <label>Blood Group</label>
                                                <strong>{profileData.bloodGroup || "--"}</strong>
                                            </div>
                                            <div>
                                                <label>Contact Number</label>
                                                <strong>{profileData.contactNumber || "--"}</strong>
                                            </div>
                                            <div>
                                                <label>Email Address</label>
                                                <strong>{profileData.email}</strong>
                                            </div>
                                            <div>
                                                <label>Address</label>
                                                <strong>{profileData.address || "--"}</strong>
                                            </div>
                                        </div>
                                    ) : (
                                        <form
                                            onSubmit={handleProfileSave}
                                            className="leave-form-grid"
                                            style={{ marginTop: "12px" }}
                                        >
                                            <div className="leave-input-group">
                                                <label>Contact Number</label>
                                                <input
                                                    type="tel"
                                                    value={profileForm.contactNumber}
                                                    onChange={(e) =>
                                                        setProfileForm({
                                                            ...profileForm,
                                                            contactNumber: e.target.value,
                                                        })
                                                    }
                                                />
                                            </div>
                                            <div className="leave-input-group">
                                                <label>Parent Contact</label>
                                                <input
                                                    type="tel"
                                                    value={profileForm.parentContact}
                                                    onChange={(e) =>
                                                        setProfileForm({
                                                            ...profileForm,
                                                            parentContact: e.target.value,
                                                        })
                                                    }
                                                />
                                            </div>
                                            <div className="leave-input-group full-width">
                                                <label>Address</label>
                                                <input
                                                    type="text"
                                                    value={profileForm.address}
                                                    onChange={(e) =>
                                                        setProfileForm({
                                                            ...profileForm,
                                                            address: e.target.value,
                                                        })
                                                    }
                                                />
                                            </div>
                                            <button type="submit" className="leave-submit-btn">
                                                Save Changes →
                                            </button>
                                        </form>
                                    )}

                                    <h3 className="profile-section-heading">Parent Information</h3>
                                    <div className="profile-details-grid">
                                        <div>
                                            <label>Father's Name</label>
                                            <strong>{profileData.fatherName || "--"}</strong>
                                        </div>
                                        <div>
                                            <label>Mother's Name</label>
                                            <strong>{profileData.motherName || "--"}</strong>
                                        </div>
                                        <div>
                                            <label>Parent Contact</label>
                                            <strong>{profileData.parentContact || "--"}</strong>
                                        </div>
                                    </div>

                                    <h3 className="profile-section-heading">
                                        Academic Information
                                    </h3>
                                    <div className="profile-details-grid">
                                        <div>
                                            <label>Class</label>
                                            <strong>{profileData.studentClass}</strong>
                                        </div>
                                        <div>
                                            <label>Section</label>
                                            <strong>{profileData.section}</strong>
                                        </div>
                                        <div>
                                            <label>Roll Number</label>
                                            <strong>{profileData.rollNumber || "--"}</strong>
                                        </div>
                                        <div>
                                            <label>Academic Session</label>
                                            <strong>{profileData.academicSession}</strong>
                                        </div>
                                    </div>

                                    <h3 className="profile-section-heading">Change Password</h3>
                                    <form
                                        onSubmit={handlePasswordUpdate}
                                        className="leave-form-grid"
                                        style={{ marginTop: "12px" }}
                                    >
                                        <div className="leave-input-group">
                                            <label>Current Password</label>
                                            <input
                                                type="password"
                                                required
                                                value={passwordForm.currentPassword}
                                                onChange={(e) =>
                                                    setPasswordForm({
                                                        ...passwordForm,
                                                        currentPassword: e.target.value,
                                                    })
                                                }
                                            />
                                        </div>
                                        <div className="leave-input-group">
                                            <label>New Password</label>
                                            <input
                                                type="password"
                                                required
                                                value={passwordForm.newPassword}
                                                onChange={(e) =>
                                                    setPasswordForm({
                                                        ...passwordForm,
                                                        newPassword: e.target.value,
                                                    })
                                                }
                                            />
                                        </div>
                                        <div className="leave-input-group">
                                            <label>Confirm New Password</label>
                                            <input
                                                type="password"
                                                required
                                                value={passwordForm.confirmPassword}
                                                onChange={(e) =>
                                                    setPasswordForm({
                                                        ...passwordForm,
                                                        confirmPassword: e.target.value,
                                                    })
                                                }
                                            />
                                        </div>
                                        <div
                                            className="leave-input-group"
                                            style={{ justifyContent: "flex-end" }}
                                        >
                                            <button type="submit" className="leave-submit-btn">
                                                Update Password →
                                            </button>
                                        </div>
                                    </form>
                                </div>
                            </div>
                        </div>
                    )}

                    {/* 7. HELP & SUPPORT */}
                    {activePage === "Help & Support" && (
                        <div className="student-help-page">
                            <div className="help-heading">
                                <div>
                                    <h1>Help & Support</h1>
                                    <p>We're here to help you with any questions or issues.</p>
                                </div>
                                <span className="help-status">24/7 Support</span>
                            </div>

                            <div className="help-contact-grid">
                                <div className="help-contact-card">
                                    <span>📞</span>
                                    <h3>Call Support</h3>
                                    <p>Talk to our school support team.</p>
                                    <strong>+91 9876543210</strong>
                                </div>

                                <div className="help-contact-card">
                                    <span>✉️</span>
                                    <h3>Email Support</h3>
                                    <p>Send us your questions anytime.</p>
                                    <strong>support@rmsworldschool.com</strong>
                                </div>

                                <div className="help-contact-card">
                                    <span>🏫</span>
                                    <h3>Visit School</h3>
                                    <p>Meet our school administration.</p>
                                    <strong>RMS World School, Haryana</strong>
                                </div>
                            </div>

                            <div className="help-form-card">
                                <h2>Raise a Query</h2>
                                <p>Fill out the form and our team will contact you.</p>

                                <form onSubmit={handleSupportSubmit}>
                                    <div className="help-form-grid">
                                        <div>
                                            <label>Student Name</label>
                                            <input type="text" value={displayName} readOnly />
                                        </div>

                                        <div>
                                            <label>Admission Number</label>
                                            <input type="text" value={displayAdmission} readOnly />
                                        </div>

                                        <div>
                                            <label>Query Category</label>
                                            <select
                                                required
                                                value={supportForm.category}
                                                onChange={(e) =>
                                                    setSupportForm({
                                                        ...supportForm,
                                                        category: e.target.value,
                                                    })
                                                }
                                            >
                                                <option value="" disabled>
                                                    Select Category
                                                </option>
                                                <option value="Attendance Issue">
                                                    Attendance Issue
                                                </option>
                                                <option value="Fee Related">Fee Related</option>
                                                <option value="Examination">Examination</option>
                                                <option value="Time Table">Time Table</option>
                                                <option value="Technical Issue">
                                                    Technical Issue
                                                </option>
                                                <option value="Other">Other</option>
                                            </select>
                                        </div>

                                        <div>
                                            <label>Contact Number</label>
                                            <input
                                                type="tel"
                                                placeholder="Enter mobile number"
                                                required
                                                value={supportForm.contactNumber}
                                                onChange={(e) =>
                                                    setSupportForm({
                                                        ...supportForm,
                                                        contactNumber: e.target.value,
                                                    })
                                                }
                                            />
                                        </div>
                                    </div>

                                    <div className="help-message">
                                        <label>Describe Your Problem</label>
                                        <textarea
                                            placeholder="Write your query here..."
                                            rows="5"
                                            required
                                            value={supportForm.description}
                                            onChange={(e) =>
                                                setSupportForm({
                                                    ...supportForm,
                                                    description: e.target.value,
                                                })
                                            }
                                        />
                                    </div>

                                    <button type="submit" className="help-submit-btn">
                                        Submit Query →
                                    </button>
                                </form>
                            </div>

                            {supportQueries.length > 0 && (
                                <div className="leave-history-card" style={{ marginTop: "20px" }}>
                                    <div className="leave-history-heading">
                                        <h2>🎫 My Support Queries</h2>
                                        <span>{supportQueries.length} Submitted</span>
                                    </div>
                                    <div className="leave-table-wrapper">
                                        <table className="leave-table">
                                            <thead>
                                            <tr>
                                                <th>Category</th>
                                                <th>Description</th>
                                                <th>Date</th>
                                                <th>Admin Reply</th>
                                                <th>Status</th>
                                            </tr>
                                            </thead>
                                            <tbody>
                                            {supportQueries.map((q) => (
                                                <tr key={q.id}>
                                                    <td>{q.category}</td>
                                                    <td>{q.description}</td>
                                                    <td>{q.createdDate}</td>
                                                    <td>{q.adminReply || "Awaiting response"}</td>
                                                    <td>
                                                            <span
                                                                className={
                                                                    q.status === "Resolved"
                                                                        ? "leave-approved"
                                                                        : "leave-pending"
                                                                }
                                                            >
                                                                {q.status}
                                                            </span>
                                                    </td>
                                                </tr>
                                            ))}
                                            </tbody>
                                        </table>
                                    </div>
                                </div>
                            )}

                            <div className="help-faq-card">
                                <h2>Frequently Asked Questions</h2>

                                <details>
                                    <summary>How can I check my attendance?</summary>
                                    <p>
                                        Open the Attendance section from your student dashboard.
                                    </p>
                                </details>

                                <details>
                                    <summary>How can I check pending fees?</summary>
                                    <p>
                                        Visit Fee Management to view your fee details and payment
                                        history.
                                    </p>
                                </details>

                                <details>
                                    <summary>How can I download my examination details?</summary>
                                    <p>
                                        Visit the Examination section for your academic information.
                                    </p>
                                </details>

                                <details>
                                    <summary>How can I contact school administration?</summary>
                                    <p>
                                        You can contact the school using the contact details above.
                                    </p>
                                </details>
                            </div>
                        </div>
                    )}

                    {/* 8. ATTENDANCE */}
                    {activePage === "Attendance" && (
                        <div className="attendance-page">
                            <div className="attendance-heading">
                                <div>
                                    <h1>My Attendance</h1>
                                    <p>Track your monthly attendance record.</p>
                                </div>

                                <select
                                    value={attendanceData?.selectedMonth || selectedMonth}
                                    onChange={(e) => {
                                        setSelectedMonth(e.target.value);
                                        loadTabData("Attendance", e.target.value);
                                    }}
                                >
                                    {(attendanceData?.availableMonths || []).map((m) => (
                                        <option key={m} value={m}>
                                            {m}
                                        </option>
                                    ))}
                                </select>
                            </div>

                            <div className="attendance-stats">
                                <div className="attendance-stat-card">
                                    <span>📅</span>
                                    <p>Total Working Days</p>
                                    <h2>{String(attendanceData?.totalWorkingDays ?? 0).padStart(2, "0")}</h2>
                                </div>

                                <div className="attendance-stat-card present">
                                    <span>✅</span>
                                    <p>Present</p>
                                    <h2>{String(attendanceData?.presentDays ?? 0).padStart(2, "0")}</h2>
                                </div>

                                <div className="attendance-stat-card absent">
                                    <span>❌</span>
                                    <p>Absent</p>
                                    <h2>{String(attendanceData?.absentDays ?? 0).padStart(2, "0")}</h2>
                                </div>

                                <div className="attendance-stat-card late">
                                    <span>⏰</span>
                                    <p>Late</p>
                                    <h2>{String(attendanceData?.lateDays ?? 0).padStart(2, "0")}</h2>
                                </div>
                            </div>

                            <div className="attendance-overview">
                                <h3>Attendance Overview</h3>

                                <div className="attendance-progress-info">
                                    <span>Overall Attendance</span>
                                    <strong>{attendanceData?.attendancePercentage ?? 0}%</strong>
                                </div>

                                <div className="attendance-progress">
                                    <div
                                        style={{
                                            width: `${attendanceData?.attendancePercentage ?? 0}%`,
                                        }}
                                    ></div>
                                </div>

                                <p>Great! Keep maintaining your attendance.</p>
                            </div>

                            <div className="attendance-table-card">
                                <h3>Daily Attendance Record</h3>

                                <table className="attendance-table">
                                    <thead>
                                    <tr>
                                        <th>Date</th>
                                        <th>Day</th>
                                        <th>Check In</th>
                                        <th>Check Out</th>
                                        <th>Status</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    {(attendanceData?.records || []).length === 0 ? (
                                        <tr>
                                            <td colSpan="5" style={{ textAlign: "center" }}>
                                                No attendance records for this month.
                                            </td>
                                        </tr>
                                    ) : (
                                        attendanceData.records.map((rec) => {
                                            const cls =
                                                rec.status === "Present"
                                                    ? "status-present"
                                                    : rec.status === "Late"
                                                        ? "status-late"
                                                        : "status-absent";
                                            return (
                                                <tr key={rec.id}>
                                                    <td>{rec.formattedDate}</td>
                                                    <td>{rec.day}</td>
                                                    <td>{rec.checkIn}</td>
                                                    <td>{rec.checkOut}</td>
                                                    <td>
                                                            <span className={cls}>
                                                                {rec.status}
                                                            </span>
                                                    </td>
                                                </tr>
                                            );
                                        })
                                    )}
                                    </tbody>
                                </table>
                            </div>
                        </div>
                    )}

                    {/* 9. NOTIFICATIONS */}
                    {activePage === "Notifications" && (
                        <div className="student-notification-page">
                            <div className="notification-heading">
                                <div>
                                    <h1>Notifications</h1>
                                    <p>Stay updated with the latest school announcements.</p>
                                </div>
                                <button
                                    type="button"
                                    className="notification-session"
                                    style={{ border: "none", cursor: "pointer" }}
                                    onClick={handleMarkAllRead}
                                >
                                    ✅ Mark All Read
                                </button>
                            </div>

                            <div className="notification-stats-grid">
                                <div className="notification-stat-card">
                                    <span>🔔</span>
                                    <p>Total Notifications</p>
                                    <h2>
                                        {String(notificationData?.totalNotifications ?? 0).padStart(
                                            2,
                                            "0"
                                        )}
                                    </h2>
                                </div>

                                <div className="notification-stat-card">
                                    <span>📩</span>
                                    <p>Unread Messages</p>
                                    <h2>
                                        {String(notificationData?.unreadCount ?? 0).padStart(2, "0")}
                                    </h2>
                                </div>

                                <div className="notification-stat-card">
                                    <span>✅</span>
                                    <p>Read Messages</p>
                                    <h2>
                                        {String(notificationData?.readCount ?? 0).padStart(2, "0")}
                                    </h2>
                                </div>
                            </div>

                            <div className="notification-list-card">
                                <div className="notification-list-heading">
                                    <div>
                                        <h2>All Notifications</h2>
                                        <p>Recent updates from your school</p>
                                    </div>
                                    <span className="notification-count">
                                        {notificationData?.totalNotifications ?? 0} Updates
                                    </span>
                                </div>

                                {(notificationData?.notifications || []).map((item) => (
                                    <div
                                        key={item.id}
                                        className={`notification-item ${
                                            !item.read ? "unread" : ""
                                        }`}
                                        style={{ cursor: !item.read ? "pointer" : "default" }}
                                        onClick={() =>
                                            !item.read && handleMarkNotificationRead(item.id)
                                        }
                                    >
                                        <div className="notification-icon blue-icon">📢</div>
                                        <div className="notification-details">
                                            <div className="notification-title-row">
                                                <h3>{item.title}</h3>
                                                {!item.read && (
                                                    <span className="notification-new">NEW</span>
                                                )}
                                            </div>
                                            <p>{item.message}</p>
                                            <small>📅 {item.date}</small>
                                        </div>
                                    </div>
                                ))}
                            </div>
                        </div>
                    )}
                </section>
            </main>
        </div>
    );
}

export default StudentDashboard;