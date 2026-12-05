import  { useEffect, useRef, useState } from 'react';
import { staffApi } from '../services/staffApi';
import StaffPayslipModal from './StaffPayslipModal';
import StaffForgotPasswordModal from './StaffForgotPasswordModal';
import './StaffPortal.css';

const NAV_ITEMS = [
    { key: 'dashboard', label: 'Dashboard Overview', icon: '📊' },
    { key: 'profile', label: 'Personal Information', icon: '👤' },
    { key: 'attendance', label: 'Attendance & Punch', icon: '⏱️' },
    { key: 'leaves', label: 'Leave Management', icon: '🗓️' },
    { key: 'salary', label: 'Salary & Payslip', icon: '💳' },
    { key: 'documents', label: 'My Documents', icon: '📁' },
    { key: 'support', label: 'Help & Support', icon: '🎧' },
    { key: 'password', label: 'Change Password', icon: '🔐' },
];

function StaffPortal({ onLogout, onNavigate }) {
    const [activeTab, setActiveTab] = useState('dashboard');
    const [loading, setLoading] = useState(true);
    const [banner, setBanner] = useState({ type: '', text: '' });
    const [liveClock, setLiveClock] = useState(() => new Date().toLocaleTimeString());
    const navTimerRef = useRef(null);

    // Core Data States
    const [profile, setProfile] = useState(null);
    const [dashboard, setDashboard] = useState(null);
    const [todayPunch, setTodayPunch] = useState(null);
    const [attendanceData, setAttendanceData] = useState({ logs: [], presentDays: 0, lateDays: 0 });
    const [selectedMonth, setSelectedMonth] = useState(() => new Date().toISOString().slice(0, 7));
    const [leaves, setLeaves] = useState([]);
    const [payslips, setPayslips] = useState([]);
    const [documents, setDocuments] = useState([]);
    const [tickets, setTickets] = useState([]);

    // Action & Modal States
    const [punchBusy, setPunchBusy] = useState(false);
    const [activePayslip, setActivePayslip] = useState(null);
    const [docToDelete, setDocToDelete] = useState(null);
    const [deletingDoc, setDeletingDoc] = useState(false);
    const [showForgotModal, setShowForgotModal] = useState(false);

    // Forms
    const [profileForm, setProfileForm] = useState({
        phone: '',
        address: '',
        city: '',
        state: '',
        pincode: '',
    });
    const [leaveForm, setLeaveForm] = useState({
        leaveType: 'CASUAL_LEAVE',
        startDate: '',
        endDate: '',
        reason: '',
    });
    const [docTitle, setDocTitle] = useState('');
    const [docCategory, setDocCategory] = useState('ID_PROOF');
    const [docFile, setDocFile] = useState(null);
    const [uploadingDoc, setUploadingDoc] = useState(false);

    const [supportForm, setSupportForm] = useState({
        category: 'Payroll / Salary Issue',
        subject: '',
        contactNumber: '',
        description: '',
    });
    const [submittingTicket, setSubmittingTicket] = useState(false);

    const [passwordForm, setPasswordForm] = useState({
        currentPassword: '',
        newPassword: '',
        confirmPassword: '',
    });
    const [changingPassword, setChangingPassword] = useState(false);

    useEffect(() => {
        const timer = setInterval(() => {
            setLiveClock(new Date().toLocaleTimeString());
        }, 1000);
        return () => {
            clearInterval(timer);
            if (navTimerRef.current) clearTimeout(navTimerRef.current);
        };
    }, []);

    useEffect(() => {
        loadInitialData();
    }, []);

    const navigateToLogin = () => {
        if (typeof onLogout === 'function') {
            onLogout();
            return;
        }
        if (typeof onNavigate === 'function') {
            onNavigate('/staff/login');
            return;
        }
        window.history.pushState({}, '', '/staff/login');
        window.dispatchEvent(new PopStateEvent('popstate'));
        navTimerRef.current = setTimeout(() => {
            if (window.location.pathname === '/staff/login') {
                window.location.reload();
            }
        }, 80);
    };

    const showSuccess = (text) => setBanner({ type: 'success', text });
    const showError = (text) => setBanner({ type: 'error', text });

    const normalizeProfile = (raw) => {
        if (!raw) return null;
        return {
            empId: raw.empId || raw.employeeId || '',
            fullName: raw.fullName || raw.name || 'Staff Member',
            email: raw.email || raw.emailId || '',
            phone: raw.phone || raw.phoneNo || raw.contactNumber || '',
            department: raw.department || raw.role || 'Academics',
            designation: raw.designation || raw.role || 'Faculty',
            joiningDate: raw.joiningDate || '',
            address: raw.address || '',
            city: raw.city || '',
            state: raw.state || '',
            pincode: raw.pincode || '',
        };
    };

    const loadInitialData = async () => {
        setLoading(true);
        try {
            const [profRes, dashRes, punchRes, attRes, salRes, docRes, supRes, leaveRes] =
                await Promise.allSettled([
                    staffApi.getProfile(),
                    staffApi.getDashboard(),
                    staffApi.getTodayPunch(),
                    staffApi.getAttendance(selectedMonth),
                    staffApi.getSalary(),
                    staffApi.getDocuments(),
                    staffApi.getSupportTickets(),
                    staffApi.getLeaves(),
                ]);

            if (profRes.status === 'fulfilled' && profRes.value) {
                const norm = normalizeProfile(profRes.value);
                setProfile(norm);
                setProfileForm({
                    phone: norm.phone || '',
                    address: norm.address || '',
                    city: norm.city || '',
                    state: norm.state || '',
                    pincode: norm.pincode || '',
                });
                setSupportForm((prev) => ({
                    ...prev,
                    contactNumber: prev.contactNumber || norm.phone || '',
                }));
            } else if (profRes.status === 'rejected' && String(profRes.reason?.message).includes('401')) {
                navigateToLogin();
                return;
            }

            if (dashRes.status === 'fulfilled') setDashboard(dashRes.value);
            if (punchRes.status === 'fulfilled') setTodayPunch(punchRes.value);
            if (attRes.status === 'fulfilled') applyAttendanceResponse(attRes.value);
            if (salRes.status === 'fulfilled') setPayslips(extractList(salRes.value, 'payslips'));
            if (docRes.status === 'fulfilled') setDocuments(extractList(docRes.value, 'documents'));
            if (supRes.status === 'fulfilled') setTickets(extractList(supRes.value, 'tickets'));
            if (leaveRes.status === 'fulfilled') setLeaves(extractList(leaveRes.value, 'leaves'));
        } catch (err) {
            showError(err.message || 'Failed to load Staff Portal data.');
        } finally {
            setLoading(false);
        }
    };

    const extractList = (payload, fallbackKey) => {
        if (Array.isArray(payload)) return payload;
        if (payload && Array.isArray(payload[fallbackKey])) return payload[fallbackKey];
        if (payload && Array.isArray(payload.items)) return payload.items;
        if (payload && Array.isArray(payload.content)) return payload.content;
        return [];
    };

    const applyAttendanceResponse = (data) => {
        if (Array.isArray(data)) {
            setAttendanceData({
                logs: data,
                presentDays: data.filter((d) => String(d.status).toUpperCase() === 'PRESENT').length,
                lateDays: data.filter((d) => String(d.status).toUpperCase() === 'LATE').length,
            });
            return;
        }
        const logs = data?.logs || data?.records || data?.attendance || [];
        setAttendanceData({
            logs,
            presentDays: data?.presentDays ?? logs.filter((d) => String(d.status).toUpperCase() === 'PRESENT').length,
            lateDays: data?.lateDays ?? logs.filter((d) => String(d.status).toUpperCase() === 'LATE').length,
        });
        if (data?.todayStatus) {
            setTodayPunch(data.todayStatus);
        }
    };

    const handlePunchIn = async () => {
        setPunchBusy(true);
        setBanner({ type: '', text: '' });
        try {
            const res = await staffApi.punchIn();
            setTodayPunch(res);
            showSuccess(res.message || 'Punched In successfully!');
            const att = await staffApi.getAttendance(selectedMonth);
            applyAttendanceResponse(att);
        } catch (err) {
            showError(err.message || 'Punch In failed.');
        } finally {
            setPunchBusy(false);
        }
    };

    const handlePunchOut = async () => {
        setPunchBusy(true);
        setBanner({ type: '', text: '' });
        try {
            const res = await staffApi.punchOut();
            setTodayPunch(res);
            showSuccess(res.message || 'Punched Out successfully!');
            const att = await staffApi.getAttendance(selectedMonth);
            applyAttendanceResponse(att);
        } catch (err) {
            showError(err.message || 'Punch Out failed.');
        } finally {
            setPunchBusy(false);
        }
    };

    const handleMonthChange = async (monthVal) => {
        setSelectedMonth(monthVal);
        try {
            const att = await staffApi.getAttendance(monthVal);
            applyAttendanceResponse(att);
        } catch (err) {
            showError(err.message);
        }
    };

    const handleSaveProfileAddress = async (e) => {
        e.preventDefault();
        setBanner({ type: '', text: '' });
        try {
            const updated = await staffApi.updateProfile({
                phone: profileForm.phone,
                phoneNo: profileForm.phone,
                contactNumber: profileForm.phone,
                address: profileForm.address,
                city: profileForm.city,
                state: profileForm.state,
                pincode: profileForm.pincode,
            });
            const norm = normalizeProfile({ ...profile, ...updated, ...profileForm });
            setProfile(norm);
            showSuccess('Personal Information & Address details saved successfully!');
        } catch (err) {
            showError(err.message || 'Failed to update profile.');
        }
    };

    const handleUploadDocument = async (e) => {
        e.preventDefault();
        if (!docFile) {
            showError('Please choose a document file to upload.');
            return;
        }
        setUploadingDoc(true);
        setBanner({ type: '', text: '' });
        try {
            const formData = new FormData();
            formData.append('file', docFile);
            formData.append('documentName', docTitle || docFile.name);
            formData.append('documentType', docCategory);
            await staffApi.uploadDocument(formData);
            setDocTitle('');
            setDocFile(null);
            showSuccess('Document uploaded successfully!');
            const freshDocs = await staffApi.getDocuments();
            setDocuments(extractList(freshDocs, 'documents'));
        } catch (err) {
            showError(err.message || 'Document upload failed.');
        } finally {
            setUploadingDoc(false);
        }
    };

    const handleConfirmDeleteDocument = async () => {
        if (!docToDelete) return;
        setDeletingDoc(true);
        setBanner({ type: '', text: '' });
        try {
            const res = await staffApi.deleteDocument(docToDelete.id);
            setDocuments((prev) => prev.filter((item) => item.id !== docToDelete.id));
            setDocToDelete(null);
            showSuccess(res?.message || 'Document deleted successfully.');
        } catch (err) {
            showError(err.message || 'Failed to delete document.');
        } finally {
            setDeletingDoc(false);
        }
    };

    const handleViewPayslipReceipt = async (row) => {
        setBanner({ type: '', text: '' });
        try {
            const receipt = await staffApi.getPayslipReceipt(row.id || 1);
            setActivePayslip(receipt);
        } catch {
            setActivePayslip({
                payslipId: row.id || 1,
                receiptNumber: row.receiptNumber || `SAL-${new Date().getFullYear()}-00001`,
                schoolName: 'RMS WORLD SCHOOL',
                schoolAddress: 'Sector 37, Faridabad, Haryana, India',
                empId: profile?.empId || '',
                staffName: profile?.fullName || 'Staff Member',
                designation: profile?.designation || 'Faculty',
                department: profile?.department || 'Academics',
                payMonth: row.payMonth || row.forMonth || selectedMonth,
                paymentDate: row.paymentDate || new Date().toLocaleDateString(),
                basicSalary: row.basicSalary ?? row.basic ?? 0,
                hra: row.hra ?? 0,
                allowances: row.allowances ?? 0,
                deductions: row.deductions ?? row.taxLiability ?? 0,
                netSalary: row.netSalary ?? row.total ?? 0,
                paymentMode: 'Direct Bank Transfer (NEFT)',
                transactionRef: `NEFT${100000 + (row.id || 1)}`,
                status: row.status || 'PAID',
            });
        }
    };

    const handleSubmitSupportTicket = async (e) => {
        e.preventDefault();
        if (!supportForm.subject.trim() || !supportForm.description.trim()) {
            showError('Please fill in both Subject and Description.');
            return;
        }
        setSubmittingTicket(true);
        setBanner({ type: '', text: '' });
        try {
            const created = await staffApi.submitSupportTicket({
                category: supportForm.category,
                subject: supportForm.subject.trim(),
                description: supportForm.description.trim(),
                message: supportForm.description.trim(),
                contactNumber: supportForm.contactNumber.trim(),
            });
            setSupportForm((prev) => ({ ...prev, subject: '', description: '' }));
            showSuccess(`Support query submitted! Ticket ID: ${created?.ticketNumber || 'Created'}`);
            const list = await staffApi.getSupportTickets();
            setTickets(extractList(list, 'tickets'));
        } catch (err) {
            showError(err.message || 'Unable to submit support query.');
        } finally {
            setSubmittingTicket(false);
        }
    };

    const handleApplyLeave = async (e) => {
        e.preventDefault();
        setBanner({ type: '', text: '' });
        try {
            await staffApi.applyLeave(leaveForm);
            setLeaveForm({ leaveType: 'CASUAL_LEAVE', startDate: '', endDate: '', reason: '' });
            showSuccess('Leave application submitted successfully.');
            const fresh = await staffApi.getLeaves();
            setLeaves(extractList(fresh, 'leaves'));
        } catch (err) {
            showError(err.message || 'Failed to apply leave.');
        }
    };

    const handleChangePassword = async (e) => {
        e.preventDefault();
        setBanner({ type: '', text: '' });
        if (passwordForm.newPassword !== passwordForm.confirmPassword) {
            showError('New password and confirm password do not match.');
            return;
        }
        setChangingPassword(true);
        try {
            const res = await staffApi.changePassword(passwordForm);
            setPasswordForm({ currentPassword: '', newPassword: '', confirmPassword: '' });
            showSuccess(res?.message || 'Password updated successfully!');
        } catch (err) {
            showError(err.message || 'Failed to change password.');
        } finally {
            setChangingPassword(false);
        }
    };

    const handleLogout = async () => {
        try {
            await staffApi.logout();
        } catch {
            // ignore
        }
        navigateToLogin();
    };

    const canPunchIn =
        todayPunch?.canPunchIn !== undefined
            ? todayPunch.canPunchIn
            : !todayPunch || !todayPunch.punchInTime || todayPunch.punchInTime === '--';

    const canPunchOut =
        todayPunch?.canPunchOut !== undefined
            ? todayPunch.canPunchOut
            : Boolean(
                  todayPunch &&
                      todayPunch.punchInTime &&
                      todayPunch.punchInTime !== '--' &&
                      (!todayPunch.punchOutTime || todayPunch.punchOutTime === '--')
              );

    if (loading) {
        return <div className="staff-portal-loading">Loading Staff Portal...</div>;
    }

    return (
        <div className="staff-portal-shell">
            <aside className="staff-sidebar">
                <div className="staff-sidebar-brand">
                    <img
                        src="/images/rms-world-school-shield.png"
                        alt="RMS World School"
                        onError={(e) => {
                            e.currentTarget.style.display = 'none';
                        }}
                    />
                    <div>
                        <h1>RMS World School</h1>
                        <span>Staff Self-Service Portal</span>
                    </div>
                </div>

                <nav className="staff-nav-list">
                    {NAV_ITEMS.map((item) => (
                        <button
                            key={item.key}
                            type="button"
                            className={`staff-nav-btn ${activeTab === item.key ? 'active' : ''}`}
                            onClick={() => {
                                setActiveTab(item.key);
                                setBanner({ type: '', text: '' });
                            }}
                        >
                            <span>{item.icon}</span>
                            <span>{item.label}</span>
                        </button>
                    ))}
                </nav>

                <button type="button" className="staff-logout-btn" onClick={handleLogout}>
                    🚪 Sign Out
                </button>
            </aside>

            <main className="staff-main-content">
                <header className="staff-topbar">
                    <div>
                        <h2>{NAV_ITEMS.find((n) => n.key === activeTab)?.label}</h2>
                        <p>
                            Welcome, <strong>{profile?.fullName || 'Staff Member'}</strong> (
                            {profile?.empId || 'EMP'}) • {profile?.designation || 'Staff'}
                        </p>
                    </div>
                    <div className="staff-clock-pill">🕒 {liveClock}</div>
                </header>

                {banner.text && (
                    <div
                        className={`staff-alert ${
                            banner.type === 'error' ? 'alert-error' : 'alert-success'
                        }`}
                    >
                        {banner.text}
                    </div>
                )}

                {(activeTab === 'dashboard' || activeTab === 'attendance') && (
                    <section className="staff-card punch-banner-card">
                        <div className="punch-details">
                            <h3>Daily Attendance Punch ({todayPunch?.date || 'Today'})</h3>
                            <div className="punch-metrics">
                                <span>
                                    Punch In: <strong>{todayPunch?.punchInTime || '--'}</strong>
                                </span>
                                <span>
                                    Punch Out: <strong>{todayPunch?.punchOutTime || '--'}</strong>
                                </span>
                                <span>
                                    Working Hours: <strong>{todayPunch?.workingDuration || '--'}</strong>
                                </span>
                                <span className="staff-badge badge-info">
                                    {todayPunch?.status || 'NOT_PUNCHED_IN'}
                                </span>
                            </div>
                        </div>
                        <div className="punch-actions">
                            <button
                                type="button"
                                className="btn-staff-success"
                                disabled={punchBusy || !canPunchIn}
                                onClick={handlePunchIn}
                            >
                                🟢 Punch In
                            </button>
                            <button
                                type="button"
                                className="btn-staff-danger"
                                disabled={punchBusy || !canPunchOut}
                                onClick={handlePunchOut}
                            >
                                🔴 Punch Out
                            </button>
                        </div>
                    </section>
                )}

                {activeTab === 'dashboard' && (
                    <div className="staff-grid-3">
                        <div className="staff-card stat-box">
                            <span className="stat-label">Present Days ({selectedMonth})</span>
                            <strong className="stat-value text-success">
                                {attendanceData.presentDays}
                            </strong>
                        </div>
                        <div className="staff-card stat-box">
                            <span className="stat-label">Late Check-Ins</span>
                            <strong className="stat-value text-warning">
                                {attendanceData.lateDays}
                            </strong>
                        </div>
                        <div className="staff-card stat-box">
                            <span className="stat-label">Uploaded Documents</span>
                            <strong className="stat-value text-primary">{documents.length}</strong>
                        </div>

                        <div className="staff-card span-3">
                            <h3>Quick Profile & Address Summary</h3>
                            <div className="info-kv-grid">
                                <div>
                                    <span>Employee ID</span>
                                    <strong>{profile?.empId || '--'}</strong>
                                </div>
                                <div>
                                    <span>Email ID</span>
                                    <strong>{profile?.email || '--'}</strong>
                                </div>
                                <div>
                                    <span>Phone Number</span>
                                    <strong>{profile?.phone || '--'}</strong>
                                </div>
                                <div>
                                    <span>Residential Address</span>
                                    <strong>
                                        {[profile?.address, profile?.city, profile?.state, profile?.pincode]
                                            .filter(Boolean)
                                            .join(', ') || 'Not updated yet'}
                                    </strong>
                                </div>
                            </div>
                        </div>
                    </div>
                )}

                {activeTab === 'profile' && (
                    <div className="staff-grid-2">
                        <section className="staff-card">
                            <h3>Official & Personal Information</h3>
                            <div className="info-kv-grid">
                                <div>
                                    <span>Employee ID</span>
                                    <strong>{profile?.empId || '--'}</strong>
                                </div>
                                <div>
                                    <span>Full Name</span>
                                    <strong>{profile?.fullName || '--'}</strong>
                                </div>
                                <div>
                                    <span>Email Address</span>
                                    <strong>{profile?.email || '--'}</strong>
                                </div>
                                <div>
                                    <span>Role / Designation</span>
                                    <strong>{profile?.designation || '--'}</strong>
                                </div>
                                <div>
                                    <span>Joining Date</span>
                                    <strong>{profile?.joiningDate || '--'}</strong>
                                </div>
                                <div>
                                    <span>Phone Number</span>
                                    <strong>{profile?.phone || '--'}</strong>
                                </div>
                                <div className="span-2">
                                    <span>Current Residential Address</span>
                                    <strong>
                                        {[profile?.address, profile?.city, profile?.state, profile?.pincode]
                                            .filter(Boolean)
                                            .join(', ') || 'No address added yet'}
                                    </strong>
                                </div>
                            </div>
                        </section>

                        <section className="staff-card">
                            <h3>Update Contact & Address Details</h3>
                            <form onSubmit={handleSaveProfileAddress} className="staff-form-stack">
                                <div className="staff-field">
                                    <label>Phone Number</label>
                                    <input
                                        type="text"
                                        value={profileForm.phone}
                                        onChange={(e) =>
                                            setProfileForm({ ...profileForm, phone: e.target.value })
                                        }
                                        placeholder="Enter mobile number"
                                    />
                                </div>
                                <div className="staff-field">
                                    <label>Street / House Address</label>
                                    <textarea
                                        rows={2}
                                        value={profileForm.address}
                                        onChange={(e) =>
                                            setProfileForm({ ...profileForm, address: e.target.value })
                                        }
                                        placeholder="House No., Street, Sector / Locality"
                                    />
                                </div>
                                <div className="staff-grid-3">
                                    <div className="staff-field">
                                        <label>City</label>
                                        <input
                                            type="text"
                                            value={profileForm.city}
                                            onChange={(e) =>
                                                setProfileForm({ ...profileForm, city: e.target.value })
                                            }
                                            placeholder="Faridabad"
                                        />
                                    </div>
                                    <div className="staff-field">
                                        <label>State</label>
                                        <input
                                            type="text"
                                            value={profileForm.state}
                                            onChange={(e) =>
                                                setProfileForm({ ...profileForm, state: e.target.value })
                                            }
                                            placeholder="Haryana"
                                        />
                                    </div>
                                    <div className="staff-field">
                                        <label>Pincode</label>
                                        <input
                                            type="text"
                                            value={profileForm.pincode}
                                            onChange={(e) =>
                                                setProfileForm({ ...profileForm, pincode: e.target.value })
                                            }
                                            placeholder="121003"
                                        />
                                    </div>
                                </div>
                                <button type="submit" className="btn-staff-primary">
                                    Save Personal & Address Details
                                </button>
                            </form>
                        </section>
                    </div>
                )}

                {activeTab === 'attendance' && (
                    <section className="staff-card">
                        <div className="card-header-flex">
                            <h3>Monthly Attendance Register</h3>
                            <input
                                type="month"
                                value={selectedMonth}
                                onChange={(e) => handleMonthChange(e.target.value)}
                            />
                        </div>
                        <div className="staff-table-wrap">
                            <table className="staff-table">
                                <thead>
                                    <tr>
                                        <th>Date</th>
                                        <th>Punch In</th>
                                        <th>Punch Out</th>
                                        <th>Duration</th>
                                        <th>Status</th>
                                        <th>Remarks</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {attendanceData.logs.length === 0 ? (
                                        <tr>
                                            <td colSpan={6} className="empty-row">
                                                No attendance records found for {selectedMonth}. Use Punch In above to mark today&apos;s attendance.
                                            </td>
                                        </tr>
                                    ) : (
                                        attendanceData.logs.map((log, idx) => (
                                            <tr key={log.id || idx}>
                                                <td>{log.date || log.attendanceDate}</td>
                                                <td>{log.punchInTime || log.checkInTime || '--'}</td>
                                                <td>{log.punchOutTime || log.checkOutTime || '--'}</td>
                                                <td>{log.workingDuration || '--'}</td>
                                                <td>
                                                    <span className="staff-badge badge-info">
                                                        {log.status}
                                                    </span>
                                                </td>
                                                <td>{log.remarks || '--'}</td>
                                            </tr>
                                        ))
                                    )}
                                </tbody>
                            </table>
                        </div>
                    </section>
                )}

                {activeTab === 'leaves' && (
                    <div className="staff-grid-2">
                        <section className="staff-card">
                            <h3>Apply for Leave</h3>
                            <form onSubmit={handleApplyLeave} className="staff-form-stack">
                                <div className="staff-field">
                                    <label>Leave Type</label>
                                    <select
                                        value={leaveForm.leaveType}
                                        onChange={(e) =>
                                            setLeaveForm({ ...leaveForm, leaveType: e.target.value })
                                        }
                                    >
                                        <option value="CASUAL_LEAVE">Casual Leave</option>
                                        <option value="SICK_LEAVE">Sick Leave</option>
                                        <option value="EARNED_LEAVE">Earned Leave</option>
                                    </select>
                                </div>
                                <div className="staff-grid-2">
                                    <div className="staff-field">
                                        <label>From Date</label>
                                        <input
                                            type="date"
                                            required
                                            value={leaveForm.startDate}
                                            onChange={(e) =>
                                                setLeaveForm({ ...leaveForm, startDate: e.target.value })
                                            }
                                        />
                                    </div>
                                    <div className="staff-field">
                                        <label>To Date</label>
                                        <input
                                            type="date"
                                            required
                                            value={leaveForm.endDate}
                                            onChange={(e) =>
                                                setLeaveForm({ ...leaveForm, endDate: e.target.value })
                                            }
                                        />
                                    </div>
                                </div>
                                <div className="staff-field">
                                    <label>Reason</label>
                                    <textarea
                                        rows={3}
                                        required
                                        value={leaveForm.reason}
                                        onChange={(e) =>
                                            setLeaveForm({ ...leaveForm, reason: e.target.value })
                                        }
                                    />
                                </div>
                                <button type="submit" className="btn-staff-primary">
                                    Submit Leave Request
                                </button>
                            </form>
                        </section>

                        <section className="staff-card">
                            <h3>My Leave History</h3>
                            <div className="staff-table-wrap">
                                <table className="staff-table">
                                    <thead>
                                        <tr>
                                            <th>Type</th>
                                            <th>Dates</th>
                                            <th>Status</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {leaves.length === 0 ? (
                                            <tr>
                                                <td colSpan={3} className="empty-row">
                                                    No leave applications submitted yet.
                                                </td>
                                            </tr>
                                        ) : (
                                            leaves.map((lv, i) => (
                                                <tr key={lv.id || i}>
                                                    <td>{lv.leaveType}</td>
                                                    <td>
                                                        {lv.startDate} → {lv.endDate}
                                                    </td>
                                                    <td>
                                                        <span className="staff-badge badge-info">
                                                            {lv.status}
                                                        </span>
                                                    </td>
                                                </tr>
                                            ))
                                        )}
                                    </tbody>
                                </table>
                            </div>
                        </section>
                    </div>
                )}

                {activeTab === 'salary' && (
                    <section className="staff-card">
                        <h3>Monthly Salary & Downloadable Payslip Receipts</h3>
                        <div className="staff-table-wrap">
                            <table className="staff-table">
                                <thead>
                                    <tr>
                                        <th>Receipt No.</th>
                                        <th>Pay Month</th>
                                        <th>Basic (₹)</th>
                                        <th>Allowances (₹)</th>
                                        <th>Deductions (₹)</th>
                                        <th>Net Salary (₹)</th>
                                        <th>Status</th>
                                        <th>Action</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {payslips.length === 0 ? (
                                        <tr>
                                            <td colSpan={8} className="empty-row">
                                                No salary records available yet.
                                            </td>
                                        </tr>
                                    ) : (
                                        payslips.map((slip, idx) => (
                                            <tr key={slip.id || idx}>
                                                <td>{slip.receiptNumber || `SAL-00${idx + 1}`}</td>
                                                <td>{slip.payMonth || slip.forMonth}</td>
                                                <td>
                                                    ₹{Number(slip.basicSalary ?? slip.basic ?? 0).toLocaleString('en-IN')}
                                                </td>
                                                <td>
                                                    ₹{Number(slip.allowances ?? 0).toLocaleString('en-IN')}
                                                </td>
                                                <td>
                                                    ₹{Number(slip.deductions ?? slip.taxLiability ?? 0).toLocaleString('en-IN')}
                                                </td>
                                                <td>
                                                    <strong>
                                                        ₹{Number(slip.netSalary ?? slip.total ?? 0).toLocaleString('en-IN')}
                                                    </strong>
                                                </td>
                                                <td>
                                                    <span className="staff-badge badge-success">
                                                        {slip.status || 'PAID'}
                                                    </span>
                                                </td>
                                                <td>
                                                    <button
                                                        type="button"
                                                        className="btn-staff-primary btn-sm"
                                                        onClick={() => handleViewPayslipReceipt(slip)}
                                                    >
                                                        🧾 Download Receipt
                                                    </button>
                                                </td>
                                            </tr>
                                        ))
                                    )}
                                </tbody>
                            </table>
                        </div>
                    </section>
                )}

                {activeTab === 'documents' && (
                    <div className="staff-grid-2">
                        <section className="staff-card">
                            <h3>Upload New Document</h3>
                            <form onSubmit={handleUploadDocument} className="staff-form-stack">
                                <div className="staff-field">
                                    <label>Document Title</label>
                                    <input
                                        type="text"
                                        placeholder="e.g. Aadhaar Card / Degree Certificate"
                                        value={docTitle}
                                        onChange={(e) => setDocTitle(e.target.value)}
                                    />
                                </div>
                                <div className="staff-field">
                                    <label>Document Type</label>
                                    <select
                                        value={docCategory}
                                        onChange={(e) => setDocCategory(e.target.value)}
                                    >
                                        <option value="ID_PROOF">ID Proof (Aadhaar / PAN)</option>
                                        <option value="QUALIFICATION">Qualification Certificate</option>
                                        <option value="EXPERIENCE">Experience / Relieving Letter</option>
                                        <option value="OTHER">Other Document</option>
                                    </select>
                                </div>
                                <div className="staff-field">
                                    <label>Select File (PDF / JPG / PNG)</label>
                                    <input
                                        type="file"
                                        accept=".pdf,.jpg,.jpeg,.png"
                                        onChange={(e) => setDocFile(e.target.files?.[0] || null)}
                                    />
                                </div>
                                <button
                                    type="submit"
                                    className="btn-staff-primary"
                                    disabled={uploadingDoc}
                                >
                                    {uploadingDoc ? 'Uploading...' : 'Upload Document'}
                                </button>
                            </form>
                        </section>

                        <section className="staff-card">
                            <h3>My Uploaded Documents</h3>
                            <div className="staff-table-wrap">
                                <table className="staff-table">
                                    <thead>
                                        <tr>
                                            <th>Document Name</th>
                                            <th>Type</th>
                                            <th>Actions</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        {documents.length === 0 ? (
                                            <tr>
                                                <td colSpan={3} className="empty-row">
                                                    No documents uploaded yet.
                                                </td>
                                            </tr>
                                        ) : (
                                            documents.map((doc) => (
                                                <tr key={doc.id}>
                                                    <td>{doc.documentName || doc.fileName || 'Document'}</td>
                                                    <td>{doc.documentType || 'FILE'}</td>
                                                    <td className="action-btn-group">
                                                        <a
                                                            href={staffApi.getDocumentDownloadUrl(doc.id)}
                                                            target="_blank"
                                                            rel="noreferrer"
                                                            className="btn-staff-secondary btn-sm"
                                                        >
                                                            Download
                                                        </a>
                                                        <button
                                                            type="button"
                                                            className="btn-staff-danger btn-sm"
                                                            onClick={() => setDocToDelete(doc)}
                                                        >
                                                            🗑️ Delete
                                                        </button>
                                                    </td>
                                                </tr>
                                            ))
                                        )}
                                    </tbody>
                                </table>
                            </div>
                        </section>
                    </div>
                )}

                {activeTab === 'support' && (
                    <div className="staff-grid-2">
                        <section className="staff-card">
                            <h3>Submit Query or Complaint to Admin</h3>
                            <form onSubmit={handleSubmitSupportTicket} className="staff-form-stack">
                                <div className="staff-field">
                                    <label>Category</label>
                                    <select
                                        value={supportForm.category}
                                        onChange={(e) =>
                                            setSupportForm({ ...supportForm, category: e.target.value })
                                        }
                                    >
                                        <option value="Payroll / Salary Issue">Payroll / Salary Issue</option>
                                        <option value="Attendance / Punch Issue">Attendance / Punch Issue</option>
                                        <option value="Leave & Holiday Query">Leave & Holiday Query</option>
                                        <option value="Document Verification">Document Verification</option>
                                        <option value="Complaint / Grievance">Complaint / Grievance</option>
                                        <option value="Technical / Portal Support">Technical / Portal Support</option>
                                    </select>
                                </div>
                                <div className="staff-field">
                                    <label>Subject</label>
                                    <input
                                        type="text"
                                        required
                                        placeholder="Short summary of your query or complaint"
                                        value={supportForm.subject}
                                        onChange={(e) =>
                                            setSupportForm({ ...supportForm, subject: e.target.value })
                                        }
                                    />
                                </div>
                                <div className="staff-field">
                                    <label>Contact Number</label>
                                    <input
                                        type="text"
                                        placeholder="Phone number for callback"
                                        value={supportForm.contactNumber}
                                        onChange={(e) =>
                                            setSupportForm({
                                                ...supportForm,
                                                contactNumber: e.target.value,
                                            })
                                        }
                                    />
                                </div>
                                <div className="staff-field">
                                    <label>Detailed Description</label>
                                    <textarea
                                        rows={4}
                                        required
                                        placeholder="Describe your issue or complaint in detail for Admin..."
                                        value={supportForm.description}
                                        onChange={(e) =>
                                            setSupportForm({
                                                ...supportForm,
                                                description: e.target.value,
                                            })
                                        }
                                    />
                                </div>
                                <button
                                    type="submit"
                                    className="btn-staff-primary"
                                    disabled={submittingTicket}
                                >
                                    {submittingTicket ? 'Submitting...' : 'Submit to Admin'}
                                </button>
                            </form>
                        </section>

                        <section className="staff-card">
                            <h3>My Submitted Tickets & Admin Replies</h3>
                            <div className="ticket-list-stack">
                                {tickets.length === 0 ? (
                                    <p className="empty-row">No support tickets submitted yet.</p>
                                ) : (
                                    tickets.map((t, idx) => (
                                        <div key={t.id || idx} className="ticket-item-card">
                                            <div className="ticket-item-head">
                                                <strong>
                                                    {t.ticketNumber || `#${t.id}`} — {t.subject}
                                                </strong>
                                                <span className="staff-badge badge-info">
                                                    {t.status || 'OPEN'}
                                                </span>
                                            </div>
                                            <small className="staff-muted-text">
                                                {t.category} • {t.createdDate || ''}
                                            </small>
                                            <p>{t.description || t.message}</p>
                                            {t.adminReply && (
                                                <div className="admin-reply-box">
                                                    <strong>Admin Reply:</strong> {t.adminReply}
                                                </div>
                                            )}
                                        </div>
                                    ))
                                )}
                            </div>
                        </section>
                    </div>
                )}

                {activeTab === 'password' && (
                    <section className="staff-card narrow-card">
                        <h3>Change Portal Password</h3>
                        <form onSubmit={handleChangePassword} className="staff-form-stack">
                            <div className="staff-field">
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
                            <div className="staff-field">
                                <label>New Password</label>
                                <input
                                    type="password"
                                    required
                                    minLength={6}
                                    value={passwordForm.newPassword}
                                    onChange={(e) =>
                                        setPasswordForm({
                                            ...passwordForm,
                                            newPassword: e.target.value,
                                        })
                                    }
                                />
                            </div>
                            <div className="staff-field">
                                <label>Confirm New Password</label>
                                <input
                                    type="password"
                                    required
                                    minLength={6}
                                    value={passwordForm.confirmPassword}
                                    onChange={(e) =>
                                        setPasswordForm({
                                            ...passwordForm,
                                            confirmPassword: e.target.value,
                                        })
                                    }
                                />
                            </div>
                            <button
                                type="submit"
                                className="btn-staff-primary"
                                disabled={changingPassword}
                            >
                                {changingPassword ? 'Updating Password...' : 'Update Password'}
                            </button>
                        </form>

                        <div className="forgot-password-divider">
                            <span>Forgot your current password?</span>
                            <button
                                type="button"
                                className="btn-staff-link"
                                onClick={() => setShowForgotModal(true)}
                            >
                                Forgot Password? Reset via Email or Phone OTP →
                            </button>
                        </div>
                    </section>
                )}
            </main>

            {docToDelete && (
                <div className="staff-modal-backdrop" role="dialog" aria-modal="true">
                    <div className="staff-modal-card confirm-delete-card">
                        <div className="confirm-icon">⚠️</div>
                        <h3>Do you want to delete?</h3>
                        <p>
                            Are you sure you want to delete{' '}
                            <strong>{docToDelete.documentName || docToDelete.fileName}</strong>? This
                            document will be permanently removed.
                        </p>
                        <div className="staff-modal-actions center">
                            <button
                                type="button"
                                className="btn-staff-secondary"
                                disabled={deletingDoc}
                                onClick={() => setDocToDelete(null)}
                            >
                                Cancel
                            </button>
                            <button
                                type="button"
                                className="btn-staff-danger"
                                disabled={deletingDoc}
                                onClick={handleConfirmDeleteDocument}
                            >
                                {deletingDoc ? 'Deleting...' : 'Delete'}
                            </button>
                        </div>
                    </div>
                </div>
            )}

            {activePayslip && (
                <StaffPayslipModal
                    payslip={activePayslip}
                    onClose={() => setActivePayslip(null)}
                />
            )}

            {showForgotModal && (
                <StaffForgotPasswordModal
                    defaultIdentifier={profile?.email || profile?.phone || ''}
                    onClose={() => setShowForgotModal(false)}
                    onSuccess={(msg) => {
                        setShowForgotModal(false);
                        showSuccess(msg);
                    }}
                />
            )}
        </div>
    );
}

export default StaffPortal;
