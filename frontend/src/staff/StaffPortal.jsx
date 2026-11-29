import React, { useEffect, useState } from 'react';
import {
    User,
    Edit3,
    KeyRound,
    Shield,
    CheckSquare,
    Briefcase,
    CreditCard,
    FolderOpen,
    MessageSquare,
    ArrowRight,
    ArrowLeft,
    LogOut,
    Lock,
    Upload,
    Download,
    Send,
    CheckCircle2,
    AlertCircle,
    Loader2,
} from 'lucide-react';
import { staffApi } from '../services/staffApi';
import './StaffPortal.css';

const ADMIN_CARDS = [
    {
        id: 'MY_ACCOUNT',
        title: 'My Account',
        desc: 'View and verify your official profile information.',
        icon: User,
    },
    {
        id: 'PERSONAL_INFO',
        title: 'Personal Information',
        desc: 'Update contact details, phone, and emergency contact.',
        icon: Edit3,
    },
    {
        id: 'CHANGE_PASSWORD',
        title: 'Change Password',
        desc: 'Securely update your login credentials.',
        icon: KeyRound,
    },
    {
        id: 'ACCOUNT_SECURITY',
        title: 'Account Security',
        desc: 'Review security status and last login details.',
        icon: Shield,
    },
    {
        id: 'ATTENDANCE',
        title: 'My Attendance',
        desc: 'View daily logs, history, and attendance status.',
        icon: CheckSquare,
    },
    {
        id: 'LEAVES',
        title: 'Leave Management',
        desc: 'View leave history and track request statuses.',
        icon: Briefcase,
    },
    {
        id: 'PAYROLL',
        title: 'Salary & Payslip',
        desc: 'View payroll history and monthly salary breakdown.',
        icon: CreditCard,
    },
    {
        id: 'DOCUMENTS',
        title: 'My Documents',
        desc: 'Access or upload personal and official documents.',
        icon: FolderOpen,
    },
    {
        id: 'SUPPORT',
        title: 'Help & Support',
        desc: 'Submit administrative queries and tickets.',
        icon: MessageSquare,
    },
];

export default function StaffPortal({ onLogout }) {
    const [profile, setProfile] = useState(null);
    const [activeSection, setActiveSection] = useState('HOME');
    const [loadingProfile, setLoadingProfile] = useState(true);
    const [sectionLoading, setSectionLoading] = useState(false);

    // Feedback banners
    const [toast, setToast] = useState('');
    const [errorMsg, setErrorMsg] = useState('');

    // Personal Info state
    const [phoneInput, setPhoneInput] = useState('');

    // Change Password state
    const [pwdForm, setPwdForm] = useState({
        currentPassword: '',
        newPassword: '',
        confirmPassword: '',
    });

    // Sub-module data states
    const [securityInfo, setSecurityInfo] = useState(null);
    const [attendanceList, setAttendanceList] = useState([]);
    const [leaveList, setLeaveList] = useState([]);
    const [payrollList, setPayrollList] = useState([]);
    const [documentsList, setDocumentsList] = useState([]);
    const [ticketsList, setTicketsList] = useState([]);

    // Document upload state
    const [docType, setDocType] = useState('ID_PROOF');
    const [selectedFile, setSelectedFile] = useState(null);

    // Support ticket state
    const [ticketForm, setTicketForm] = useState({
        category: 'PAYROLL',
        subject: '',
        description: '',
    });

    const showSuccess = (msg) => {
        setErrorMsg('');
        setToast(msg);
        setTimeout(() => setToast(''), 4000);
    };

    const showError = (err) => {
        setToast('');
        setErrorMsg(err?.message || 'Something went wrong.');
    };

    // Load Top Staff Profile Banner on mount
    useEffect(() => {
        let mounted = true;
        (async () => {
            try {
                const data = await staffApi.getMyProfile();
                if (mounted) {
                    setProfile(data);
                    setPhoneInput(data.phone || '');
                }
            } catch (err) {
                if (mounted) showError(err);
            } finally {
                if (mounted) setLoadingProfile(false);
            }
        })();
        return () => {
            mounted = false;
        };
    }, []);

    // Load specific card data when opened
    const openSection = async (sectionId) => {
        setErrorMsg('');
        setToast('');
        setActiveSection(sectionId);

        if (['HOME', 'MY_ACCOUNT', 'PERSONAL_INFO', 'CHANGE_PASSWORD'].includes(sectionId)) {
            return;
        }

        setSectionLoading(true);
        try {
            if (sectionId === 'ACCOUNT_SECURITY') {
                const sec = await staffApi.getSecurityInfo();
                setSecurityInfo(sec);
            } else if (sectionId === 'ATTENDANCE') {
                const att = await staffApi.getMyAttendance();
                setAttendanceList(Array.isArray(att) ? att : []);
            } else if (sectionId === 'LEAVES') {
                const lvs = await staffApi.getMyLeaves();
                setLeaveList(Array.isArray(lvs) ? lvs : []);
            } else if (sectionId === 'PAYROLL') {
                const pay = await staffApi.getMyPayroll();
                setPayrollList(Array.isArray(pay) ? pay : []);
            } else if (sectionId === 'DOCUMENTS') {
                const docs = await staffApi.getMyDocuments();
                setDocumentsList(Array.isArray(docs) ? docs : []);
            } else if (sectionId === 'SUPPORT') {
                const tks = await staffApi.getMyTickets();
                setTicketsList(Array.isArray(tks) ? tks : []);
            }
        } catch (err) {
            showError(err);
        } finally {
            setSectionLoading(false);
        }
    };

    // Handlers
    const handleUpdatePhone = async (e) => {
        e.preventDefault();
        try {
            const updated = await staffApi.updatePersonalInfo(phoneInput);
            setProfile(updated);
            showSuccess('Personal contact phone updated successfully.');
        } catch (err) {
            showError(err);
        }
    };

    const handleChangePassword = async (e) => {
        e.preventDefault();
        if (pwdForm.newPassword !== pwdForm.confirmPassword) {
            showError(new Error('New password and confirm password do not match.'));
            return;
        }
        try {
            const res = await staffApi.changePassword(pwdForm);
            setPwdForm({ currentPassword: '', newPassword: '', confirmPassword: '' });
            showSuccess(res.message || 'Password updated successfully.');
        } catch (err) {
            showError(err);
        }
    };

    const handleUploadDoc = async (e) => {
        e.preventDefault();
        if (!selectedFile) {
            showError(new Error('Please choose a file to upload.'));
            return;
        }
        try {
            await staffApi.uploadDocument(docType, selectedFile);
            setSelectedFile(null);
            const updatedDocs = await staffApi.getMyDocuments();
            setDocumentsList(updatedDocs);
            showSuccess('Document uploaded successfully.');
        } catch (err) {
            showError(err);
        }
    };

    const handleCreateTicket = async (e) => {
        e.preventDefault();
        try {
            await staffApi.createTicket(ticketForm);
            setTicketForm({ category: 'PAYROLL', subject: '', description: '' });
            const updatedTickets = await staffApi.getMyTickets();
            setTicketsList(updatedTickets);
            showSuccess('Support request submitted to Administration.');
        } catch (err) {
            showError(err);
        }
    };

    const handleLogoutClick = async () => {
        await staffApi.logout();
        if (onLogout) onLogout();
    };

    if (loadingProfile) {
        return (
            <div className="sp-loading-screen">
                <Loader2 size={28} className="sp-spin" />
                <p>Loading Staff Self-Service Portal...</p>
            </div>
        );
    }

    return (
        <div className="sp-shell">
            <div className="sp-container">
                {/* Top Profile Banner (Matches Mockup) */}
                <section className="sp-profile-banner">
                    <div className="sp-banner-top">
                        <div>
                            <span className="sp-kicker">My Profile</span>
                            <h1>Staff Profile</h1>
                            <p>Your profile and identification details.</p>
                        </div>
                        <div className="sp-banner-actions">
                            <button
                                type="button"
                                className="sp-outline-btn"
                                onClick={() => openSection('MY_ACCOUNT')}
                            >
                                My Profile
                            </button>
                            <button
                                type="button"
                                className="sp-logout-pill"
                                onClick={handleLogoutClick}
                                title="Sign out"
                            >
                                <LogOut size={15} />
                                <span>Logout</span>
                            </button>
                        </div>
                    </div>

                    <div className="sp-meta-grid">
                        <div className="sp-meta-box">
                            <span className="sp-meta-label">Staff ID</span>
                            <strong>{profile?.staffId || '—'}</strong>
                            <small>Generated Role-Based ID</small>
                        </div>
                        <div className="sp-meta-box">
                            <span className="sp-meta-label">Staff Name</span>
                            <strong>{profile?.staffName || '—'}</strong>
                        </div>
                        <div className="sp-meta-box">
                            <span className="sp-meta-label">Role</span>
                            <strong>{profile?.role || '—'}</strong>
                        </div>
                        <div className="sp-meta-box">
                            <span className="sp-meta-label">Phone</span>
                            <strong>{profile?.phone || '—'}</strong>
                        </div>
                        <div className="sp-meta-box">
                            <span className="sp-meta-label">Email</span>
                            <strong className="sp-truncate">{profile?.email || '—'}</strong>
                        </div>
                        <div className="sp-meta-box">
                            <span className="sp-meta-label">Account Status</span>
                            <strong className="sp-status-text">{profile?.accountStatus || 'ACTIVE'}</strong>
                        </div>
                    </div>
                </section>

                {/* Global Toast / Error Alerts */}
                {toast && (
                    <div className="sp-alert success">
                        <CheckCircle2 size={17} />
                        <span>{toast}</span>
                    </div>
                )}
                {errorMsg && (
                    <div className="sp-alert error">
                        <AlertCircle size={17} />
                        <span>{errorMsg}</span>
                    </div>
                )}

                {/* =========================================================
            MAIN 3x3 STAFF ADMINISTRATION GRID
           ========================================================= */}
                {activeSection === 'HOME' && (
                    <section className="sp-admin-section">
                        <div className="sp-section-heading">
                            <h2>Staff Administration</h2>
                            <p>Access and manage your portal, records, and requests.</p>
                        </div>

                        <div className="sp-cards-grid">
                            {ADMIN_CARDS.map((card) => {
                                const IconComponent = card.icon;
                                return (
                                    <button
                                        key={card.id}
                                        type="button"
                                        className="sp-admin-card"
                                        onClick={() => openSection(card.id)}
                                    >
                                        <div className="sp-card-body">
                                            <div className="sp-card-icon">
                                                <IconComponent size={19} />
                                            </div>
                                            <div className="sp-card-text">
                                                <h3>{card.title}</h3>
                                                <p>{card.desc}</p>
                                            </div>
                                        </div>
                                        <div className="sp-card-arrow">
                                            <ArrowRight size={16} />
                                        </div>
                                    </button>
                                );
                            })}
                        </div>
                    </section>
                )}

                {/* =========================================================
            SUB-VIEWS FOR EACH ADMINISTRATION OPTION
           ========================================================= */}
                {activeSection !== 'HOME' && (
                    <section className="sp-subview-card">
                        <div className="sp-subview-header">
                            <button
                                type="button"
                                className="sp-back-btn"
                                onClick={() => openSection('HOME')}
                            >
                                <ArrowLeft size={16} />
                                <span>Back to Staff Administration</span>
                            </button>
                        </div>

                        {sectionLoading ? (
                            <div className="sp-subview-loading">
                                <Loader2 size={24} className="sp-spin" />
                                <span>Fetching records from server...</span>
                            </div>
                        ) : (
                            <>
                                {/* 1. MY ACCOUNT */}
                                {activeSection === 'MY_ACCOUNT' && (
                                    <div>
                                        <h2>My Account</h2>
                                        <p className="sp-sub-desc">
                                            Official institutional profile linked to your Staff ID (Read-Only).
                                        </p>
                                        <div className="sp-form-grid">
                                            <div className="sp-input-group">
                                                <label><Lock size={12} /> Staff ID</label>
                                                <input type="text" value={profile?.staffId || ''} disabled />
                                            </div>
                                            <div className="sp-input-group">
                                                <label><Lock size={12} /> Full Name</label>
                                                <input type="text" value={profile?.staffName || ''} disabled />
                                            </div>
                                            <div className="sp-input-group">
                                                <label><Lock size={12} /> Institutional Role</label>
                                                <input type="text" value={profile?.role || ''} disabled />
                                            </div>
                                            <div className="sp-input-group">
                                                <label><Lock size={12} /> Official Email</label>
                                                <input type="text" value={profile?.email || ''} disabled />
                                            </div>
                                            <div className="sp-input-group">
                                                <label><Lock size={12} /> Registered Phone</label>
                                                <input type="text" value={profile?.phone || ''} disabled />
                                            </div>
                                            <div className="sp-input-group">
                                                <label><Lock size={12} /> Account Status</label>
                                                <input type="text" value={profile?.accountStatus || ''} disabled />
                                            </div>
                                        </div>
                                    </div>
                                )}

                                {/* 2. PERSONAL INFORMATION */}
                                {activeSection === 'PERSONAL_INFO' && (
                                    <div>
                                        <h2>Personal Information</h2>
                                        <p className="sp-sub-desc">
                                            Update your permitted contact phone number. Institutional fields are locked by Admin.
                                        </p>
                                        <form onSubmit={handleUpdatePhone} className="sp-form">
                                            <div className="sp-form-grid">
                                                <div className="sp-input-group">
                                                    <label>Staff ID (Locked)</label>
                                                    <input type="text" value={profile?.staffId || ''} disabled />
                                                </div>
                                                <div className="sp-input-group">
                                                    <label>Full Name (Locked)</label>
                                                    <input type="text" value={profile?.staffName || ''} disabled />
                                                </div>
                                                <div className="sp-input-group">
                                                    <label>Contact Phone Number *</label>
                                                    <input
                                                        type="text"
                                                        value={phoneInput}
                                                        onChange={(e) => setPhoneInput(e.target.value)}
                                                        placeholder="+91 98XXXXXXXX"
                                                        required
                                                    />
                                                </div>
                                                <div className="sp-input-group">
                                                    <label>Email Address (Locked)</label>
                                                    <input type="email" value={profile?.email || ''} disabled />
                                                </div>
                                            </div>
                                            <button type="submit" className="sp-primary-btn">
                                                Save Contact Details
                                            </button>
                                        </form>
                                    </div>
                                )}

                                {/* 3. CHANGE PASSWORD */}
                                {activeSection === 'CHANGE_PASSWORD' && (
                                    <div>
                                        <h2>Change Password</h2>
                                        <p className="sp-sub-desc">
                                            Choose a strong password (minimum 8 characters) different from your current password.
                                        </p>
                                        <form onSubmit={handleChangePassword} className="sp-form sp-narrow">
                                            <div className="sp-input-group">
                                                <label>Current Password *</label>
                                                <input
                                                    type="password"
                                                    value={pwdForm.currentPassword}
                                                    onChange={(e) =>
                                                        setPwdForm({ ...pwdForm, currentPassword: e.target.value })
                                                    }
                                                    required
                                                />
                                            </div>
                                            <div className="sp-input-group">
                                                <label>New Password *</label>
                                                <input
                                                    type="password"
                                                    value={pwdForm.newPassword}
                                                    onChange={(e) =>
                                                        setPwdForm({ ...pwdForm, newPassword: e.target.value })
                                                    }
                                                    minLength={8}
                                                    required
                                                />
                                            </div>
                                            <div className="sp-input-group">
                                                <label>Confirm New Password *</label>
                                                <input
                                                    type="password"
                                                    value={pwdForm.confirmPassword}
                                                    onChange={(e) =>
                                                        setPwdForm({ ...pwdForm, confirmPassword: e.target.value })
                                                    }
                                                    minLength={8}
                                                    required
                                                />
                                            </div>
                                            <button type="submit" className="sp-primary-btn">
                                                Update Password
                                            </button>
                                        </form>
                                    </div>
                                )}

                                {/* 4. ACCOUNT SECURITY */}
                                {activeSection === 'ACCOUNT_SECURITY' && securityInfo && (
                                    <div>
                                        <h2>Account Security</h2>
                                        <p className="sp-sub-desc">
                                            Authentication metadata and session encryption status.
                                        </p>
                                        <div className="sp-security-panel">
                                            <div>
                                                <span>Login Identifiers</span>
                                                <strong>{securityInfo.loginStaffId} / {securityInfo.email}</strong>
                                            </div>
                                            <div>
                                                <span>Account Status</span>
                                                <strong>{securityInfo.accountStatus}</strong>
                                            </div>
                                            <div>
                                                <span>Last Login</span>
                                                <strong>
                                                    {securityInfo.lastLoginAt
                                                        ? new Date(securityInfo.lastLoginAt).toLocaleString()
                                                        : 'Current Session'}
                                                </strong>
                                            </div>
                                            <div>
                                                <span>Last Password Update</span>
                                                <strong>
                                                    {securityInfo.passwordChangedAt
                                                        ? new Date(securityInfo.passwordChangedAt).toLocaleString()
                                                        : 'Initial Provisioning'}
                                                </strong>
                                            </div>
                                            <div>
                                                <span>Encryption Standard</span>
                                                <strong>{securityInfo.encryptionStandard}</strong>
                                            </div>
                                        </div>
                                    </div>
                                )}

                                {/* 5. MY ATTENDANCE */}
                                {activeSection === 'ATTENDANCE' && (
                                    <div>
                                        <h2>My Attendance</h2>
                                        <p className="sp-sub-desc">Daily attendance logs recorded for {profile?.staffId}.</p>
                                        {attendanceList.length === 0 ? (
                                            <div className="sp-empty">No attendance records found yet.</div>
                                        ) : (
                                            <div className="sp-table-wrap">
                                                <table className="sp-table">
                                                    <thead>
                                                    <tr>
                                                        <th>Date</th>
                                                        <th>Status</th>
                                                        <th>Punch In</th>
                                                        <th>Punch Out</th>
                                                        <th>Working Hours</th>
                                                    </tr>
                                                    </thead>
                                                    <tbody>
                                                    {attendanceList.map((row, idx) => (
                                                        <tr key={row.id || idx}>
                                                            <td>{row.attendanceDate || '—'}</td>
                                                            <td><span className="sp-pill">{row.status || 'PRESENT'}</span></td>
                                                            <td>{row.punchIn || '—'}</td>
                                                            <td>{row.punchOut || '—'}</td>
                                                            <td>{row.workingHours ?? '—'}</td>
                                                        </tr>
                                                    ))}
                                                    </tbody>
                                                </table>
                                            </div>
                                        )}
                                    </div>
                                )}

                                {/* 6. LEAVE MANAGEMENT */}
                                {activeSection === 'LEAVES' && (
                                    <div>
                                        <h2>Leave Management</h2>
                                        <p className="sp-sub-desc">Your leave history and approval status.</p>
                                        {leaveList.length === 0 ? (
                                            <div className="sp-empty">No leave applications found.</div>
                                        ) : (
                                            <div className="sp-table-wrap">
                                                <table className="sp-table">
                                                    <thead>
                                                    <tr>
                                                        <th>Leave Type</th>
                                                        <th>Start Date</th>
                                                        <th>End Date</th>
                                                        <th>Reason</th>
                                                        <th>Status</th>
                                                    </tr>
                                                    </thead>
                                                    <tbody>
                                                    {leaveList.map((lv, idx) => (
                                                        <tr key={lv.id || idx}>
                                                            <td>{lv.leaveType || '—'}</td>
                                                            <td>{lv.startDate || '—'}</td>
                                                            <td>{lv.endDate || '—'}</td>
                                                            <td>{lv.reason || '—'}</td>
                                                            <td><span className="sp-pill">{lv.status || 'PENDING'}</span></td>
                                                        </tr>
                                                    ))}
                                                    </tbody>
                                                </table>
                                            </div>
                                        )}
                                    </div>
                                )}

                                {/* 7. SALARY & PAYSLIP */}
                                {activeSection === 'PAYROLL' && (
                                    <div>
                                        <h2>Salary & Payslip</h2>
                                        <p className="sp-sub-desc">Monthly processed salary statements for {profile?.staffName}.</p>
                                        {payrollList.length === 0 ? (
                                            <div className="sp-empty">No payroll records generated yet.</div>
                                        ) : (
                                            <div className="sp-table-wrap">
                                                <table className="sp-table">
                                                    <thead>
                                                    <tr>
                                                        <th>Month / Period</th>
                                                        <th>Basic</th>
                                                        <th>Allowances</th>
                                                        <th>Deductions</th>
                                                        <th>Net Salary</th>
                                                    </tr>
                                                    </thead>
                                                    <tbody>
                                                    {payrollList.map((pay, idx) => (
                                                        <tr key={pay.id || idx}>
                                                            <td>{pay.payMonth || pay.month || '—'}</td>
                                                            <td>₹{pay.basicSalary ?? pay.basic ?? 0}</td>
                                                            <td>₹{pay.allowances ?? 0}</td>
                                                            <td>₹{pay.deductions ?? 0}</td>
                                                            <td><strong>₹{pay.netSalary ?? 0}</strong></td>
                                                        </tr>
                                                    ))}
                                                    </tbody>
                                                </table>
                                            </div>
                                        )}
                                    </div>
                                )}

                                {/* 8. MY DOCUMENTS */}
                                {activeSection === 'DOCUMENTS' && (
                                    <div>
                                        <h2>My Documents</h2>
                                        <p className="sp-sub-desc">
                                            Upload and download your personal and institutional verification documents.
                                        </p>

                                        <form onSubmit={handleUploadDoc} className="sp-upload-bar">
                                            <select value={docType} onChange={(e) => setDocType(e.target.value)}>
                                                <option value="ID_PROOF">ID Proof</option>
                                                <option value="QUALIFICATION">Qualification Certificate</option>
                                                <option value="APPOINTMENT_LETTER">Appointment Letter</option>
                                                <option value="FORM_16">Tax / Form-16</option>
                                            </select>
                                            <input
                                                type="file"
                                                onChange={(e) => setSelectedFile(e.target.files?.[0] || null)}
                                                required
                                            />
                                            <button type="submit" className="sp-primary-btn">
                                                <Upload size={15} />
                                                <span>Upload</span>
                                            </button>
                                        </form>

                                        {documentsList.length === 0 ? (
                                            <div className="sp-empty">No documents uploaded yet.</div>
                                        ) : (
                                            <div className="sp-table-wrap">
                                                <table className="sp-table">
                                                    <thead>
                                                    <tr>
                                                        <th>Document Type</th>
                                                        <th>File Name</th>
                                                        <th>Status</th>
                                                        <th>Uploaded At</th>
                                                        <th>Download</th>
                                                    </tr>
                                                    </thead>
                                                    <tbody>
                                                    {documentsList.map((doc) => (
                                                        <tr key={doc.id}>
                                                            <td>{doc.documentType}</td>
                                                            <td>{doc.fileName}</td>
                                                            <td><span className="sp-pill">{doc.verificationStatus}</span></td>
                                                            <td>{new Date(doc.uploadedAt).toLocaleDateString()}</td>
                                                            <td>
                                                                <a
                                                                    href={staffApi.getDocumentDownloadUrl(doc.id)}
                                                                    target="_blank"
                                                                    rel="noreferrer"
                                                                    className="sp-download-link"
                                                                >
                                                                    <Download size={15} /> Download
                                                                </a>
                                                            </td>
                                                        </tr>
                                                    ))}
                                                    </tbody>
                                                </table>
                                            </div>
                                        )}
                                    </div>
                                )}

                                {/* 9. HELP & SUPPORT */}
                                {activeSection === 'SUPPORT' && (
                                    <div>
                                        <h2>Help & Support</h2>
                                        <p className="sp-sub-desc">
                                            Raise a query for School Administration and track ticket responses.
                                        </p>

                                        <form onSubmit={handleCreateTicket} className="sp-form sp-ticket-form">
                                            <div className="sp-form-grid">
                                                <div className="sp-input-group">
                                                    <label>Category</label>
                                                    <select
                                                        value={ticketForm.category}
                                                        onChange={(e) =>
                                                            setTicketForm({ ...ticketForm, category: e.target.value })
                                                        }
                                                    >
                                                        <option value="PAYROLL">Payroll & Salary</option>
                                                        <option value="ATTENDANCE">Attendance Correction</option>
                                                        <option value="PROFILE_UPDATE">Profile / Role Update</option>
                                                        <option value="IT_ACCESS">Portal / Account Access</option>
                                                    </select>
                                                </div>
                                                <div className="sp-input-group">
                                                    <label>Subject *</label>
                                                    <input
                                                        type="text"
                                                        placeholder="Brief summary of your request"
                                                        value={ticketForm.subject}
                                                        onChange={(e) =>
                                                            setTicketForm({ ...ticketForm, subject: e.target.value })
                                                        }
                                                        required
                                                    />
                                                </div>
                                            </div>
                                            <div className="sp-input-group">
                                                <label>Description *</label>
                                                <textarea
                                                    rows="3"
                                                    placeholder="Provide full details for the administrator..."
                                                    value={ticketForm.description}
                                                    onChange={(e) =>
                                                        setTicketForm({ ...ticketForm, description: e.target.value })
                                                    }
                                                    required
                                                />
                                            </div>
                                            <button type="submit" className="sp-primary-btn">
                                                <Send size={15} />
                                                <span>Submit Ticket</span>
                                            </button>
                                        </form>

                                        {ticketsList.length > 0 && (
                                            <div className="sp-table-wrap" style={{ marginTop: '1.5rem' }}>
                                                <table className="sp-table">
                                                    <thead>
                                                    <tr>
                                                        <th>Ticket #</th>
                                                        <th>Category</th>
                                                        <th>Subject</th>
                                                        <th>Status</th>
                                                        <th>Admin Remarks</th>
                                                    </tr>
                                                    </thead>
                                                    <tbody>
                                                    {ticketsList.map((tk) => (
                                                        <tr key={tk.id}>
                                                            <td>#{tk.id}</td>
                                                            <td>{tk.category}</td>
                                                            <td>{tk.subject}</td>
                                                            <td><span className="sp-pill">{tk.status}</span></td>
                                                            <td>{tk.adminRemarks || 'Awaiting review'}</td>
                                                        </tr>
                                                    ))}
                                                    </tbody>
                                                </table>
                                            </div>
                                        )}
                                    </div>
                                )}
                            </>
                        )}
                    </section>
                )}

                {/* Footer matching mockup */}
                <footer className="sp-footer">
                    <span>Smart-PayRoll</span>
                    <span>Staff Self-Service Portal</span>
                </footer>
            </div>
        </div>
    );
}