import React, { useState } from 'react';
import { staffApi } from '../services/staffApi';
import './StaffLogin.css';

function StaffLogin({
    onLoginSuccess,
    onLogin,
    onSuccess,
    onBack,
    onBackToRoles,
    onRegister,
    onSwitchToRegister,
    onNavigate,
}) {
    const [identifier, setIdentifier] = useState('');
    const [password, setPassword] = useState('');
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [success, setSuccess] = useState('');

    // Built-in Forgot Password OTP Modal State
    const [showForgot, setShowForgot] = useState(false);
    const [otpStep, setOtpStep] = useState(1);
    const [otpIdentifier, setOtpIdentifier] = useState('');
    const [otpCode, setOtpCode] = useState('');
    const [newPassword, setNewPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');
    const [otpLoading, setOtpLoading] = useState(false);
    const [otpError, setOtpError] = useState('');
    const [otpInfo, setOtpInfo] = useState('');

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        setSuccess('');
        setLoading(true);
        try {
            const res = await staffApi.login({
                empId: identifier.trim(),
                employeeId: identifier.trim(),
                username: identifier.trim(),
                password,
            });
            const loginCb = onLoginSuccess || onLogin || onSuccess;
            if (typeof loginCb === 'function') {
                loginCb(res);
            } else if (typeof onNavigate === 'function') {
                onNavigate('/staff/portal');
            } else {
                window.location.href = '/staff/portal';
            }
        } catch (err) {
            setError(err.message || 'Invalid Employee ID / Email or Password.');
        } finally {
            setLoading(false);
        }
    };

    const openForgotModal = () => {
        setOtpIdentifier(identifier);
        setOtpCode('');
        setNewPassword('');
        setConfirmPassword('');
        setOtpError('');
        setOtpInfo('');
        setOtpStep(1);
        setShowForgot(true);
    };

    const handleSendOtp = async (e) => {
        e.preventDefault();
        setOtpError('');
        setOtpInfo('');
        setOtpLoading(true);
        try {
            const res = await staffApi.forgotPassword(otpIdentifier.trim());
            const preview = res?.otpPreview ? ` (OTP: ${res.otpPreview})` : '';
            setOtpInfo(`${res?.message || 'OTP sent to registered Email/Phone.'}${preview}`);
            setOtpStep(2);
        } catch (err) {
            setOtpError(err.message || 'Failed to send OTP.');
        } finally {
            setOtpLoading(false);
        }
    };

    const handleVerifyOtp = async (e) => {
        e.preventDefault();
        setOtpError('');
        setOtpInfo('');
        setOtpLoading(true);
        try {
            const res = await staffApi.verifyOtp(otpIdentifier.trim(), otpCode.trim());
            if (res?.verified) {
                setOtpInfo(res.message || 'OTP verified! Set your new password.');
                setOtpStep(3);
            } else {
                setOtpError('Wrong OTP! Please enter the valid 6-digit OTP.');
            }
        } catch (err) {
            setOtpError(err.message || 'Wrong OTP! Please enter the valid 6-digit OTP.');
        } finally {
            setOtpLoading(false);
        }
    };

    const handleResetPassword = async (e) => {
        e.preventDefault();
        setOtpError('');
        if (newPassword !== confirmPassword) {
            setOtpError('New password and confirm password do not match.');
            return;
        }
        setOtpLoading(true);
        try {
            const res = await staffApi.resetPasswordWithOtp({
                identifier: otpIdentifier.trim(),
                otp: otpCode.trim(),
                newPassword,
                confirmPassword,
            });
            setShowForgot(false);
            setSuccess(res?.message || 'Password changed successfully! Please sign in.');
        } catch (err) {
            setOtpError(err.message || 'Failed to reset password.');
        } finally {
            setOtpLoading(false);
        }
    };

    const handleBackClick = (e) => {
        e.preventDefault();
        const backCb = onBack || onBackToRoles;
        if (typeof backCb === 'function') {
            backCb();
        } else if (typeof onNavigate === 'function') {
            onNavigate('/');
        } else {
            window.location.href = '/';
        }
    };

    const handleRegisterClick = (e) => {
        e.preventDefault();
        const regCb = onRegister || onSwitchToRegister;
        if (typeof regCb === 'function') {
            regCb();
        } else if (typeof onNavigate === 'function') {
            onNavigate('/staff/register');
        } else {
            window.location.href = '/staff/register';
        }
    };

    return (
        <div
            className="staff-login-page"
            style={{
                minHeight: '100vh',
                display: 'flex',
                alignItems: 'center',
                justifyContent: 'center',
                background: 'linear-gradient(135deg, #0f172a 0%, #1e3a8a 100%)',
                padding: '20px',
            }}
        >
            <div
                className="staff-login-card"
                style={{
                    background: '#ffffff',
                    color: '#0f172a',
                    width: '100%',
                    maxWidth: '430px',
                    borderRadius: '16px',
                    padding: '32px',
                    boxShadow: '0 20px 45px rgba(0, 0, 0, 0.35)',
                }}
            >
                <div style={{ textAlign: 'center', marginBottom: '22px' }}>
                    <img
                        src="/images/rms-world-school-shield.png"
                        alt="RMS World School"
                        style={{ width: '56px', height: '56px', objectFit: 'contain', marginBottom: '8px' }}
                        onError={(e) => {
                            e.currentTarget.style.display = 'none';
                        }}
                    />
                    <h2 style={{ margin: '0 0 4px', fontSize: '22px', color: '#0f172a' }}>
                        RMS World School
                    </h2>
                    <p style={{ margin: 0, fontSize: '13px', color: '#475569' }}>
                        Staff & Faculty Portal Login
                    </p>
                </div>

                {error && (
                    <div
                        style={{
                            background: '#fee2e2',
                            color: '#b91c1c',
                            padding: '10px 12px',
                            borderRadius: '8px',
                            fontSize: '13px',
                            fontWeight: 600,
                            marginBottom: '14px',
                        }}
                    >
                        {error}
                    </div>
                )}

                {success && (
                    <div
                        style={{
                            background: '#dcfce7',
                            color: '#15803d',
                            padding: '10px 12px',
                            borderRadius: '8px',
                            fontSize: '13px',
                            fontWeight: 600,
                            marginBottom: '14px',
                        }}
                    >
                        {success}
                    </div>
                )}

                <form onSubmit={handleSubmit} style={{ display: 'flex', flexDirection: 'column', gap: '14px' }}>
                    <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
                        <label style={{ fontSize: '13px', fontWeight: 600, color: '#334155' }}>
                            Employee ID or Registered Email
                        </label>
                        <input
                            type="text"
                            required
                            placeholder="e.g. EMP001 or rahul@school.com"
                            value={identifier}
                            onChange={(e) => setIdentifier(e.target.value)}
                            style={{
                                padding: '10px 12px',
                                borderRadius: '8px',
                                border: '1px solid #cbd5e1',
                                fontSize: '14px',
                            }}
                        />
                    </div>

                    <div style={{ display: 'flex', flexDirection: 'column', gap: '6px' }}>
                        <label style={{ fontSize: '13px', fontWeight: 600, color: '#334155' }}>
                            Password
                        </label>
                        <input
                            type="password"
                            required
                            placeholder="Enter your password"
                            value={password}
                            onChange={(e) => setPassword(e.target.value)}
                            style={{
                                padding: '10px 12px',
                                borderRadius: '8px',
                                border: '1px solid #cbd5e1',
                                fontSize: '14px',
                            }}
                        />
                    </div>

                    <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
                        <button
                            type="button"
                            onClick={openForgotModal}
                            style={{
                                background: 'none',
                                border: 'none',
                                color: '#1d4ed8',
                                fontSize: '13px',
                                fontWeight: 700,
                                cursor: 'pointer',
                                textDecoration: 'underline',
                                padding: 0,
                            }}
                        >
                            Forgot Password? Reset via Email / Phone OTP
                        </button>
                    </div>

                    <button
                        type="submit"
                        disabled={loading}
                        style={{
                            padding: '12px',
                            borderRadius: '10px',
                            border: 'none',
                            background: '#1d4ed8',
                            color: '#ffffff',
                            fontSize: '14px',
                            fontWeight: 700,
                            cursor: 'pointer',
                        }}
                    >
                        {loading ? 'Signing In...' : 'Sign In to Staff Portal'}
                    </button>
                </form>

                <div
                    style={{
                        marginTop: '20px',
                        paddingTop: '14px',
                        borderTop: '1px solid #e2e8f0',
                        textAlign: 'center',
                        fontSize: '13px',
                        color: '#475569',
                        lineHeight: 1.8,
                    }}
                >
                    <span>New staff member?</span>{' '}
                    <a href="/staff/register" onClick={handleRegisterClick} style={{ color: '#1d4ed8', fontWeight: 600 }}>
                        Activate Account
                    </a>
                    <br />
                    <a href="/" onClick={handleBackClick} style={{ color: '#334155', fontWeight: 600 }}>
                        ← Back to Role Selection
                    </a>
                </div>
            </div>

            {showForgot && (
                <div
                    style={{
                        position: 'fixed',
                        inset: 0,
                        background: 'rgba(15, 23, 42, 0.7)',
                        display: 'flex',
                        alignItems: 'center',
                        justifyContent: 'center',
                        zIndex: 1200,
                        padding: '16px',
                    }}
                >
                    <div
                        style={{
                            background: '#ffffff',
                            color: '#0f172a',
                            width: '100%',
                            maxWidth: '430px',
                            borderRadius: '16px',
                            padding: '24px',
                            boxShadow: '0 25px 50px rgba(0, 0, 0, 0.4)',
                        }}
                    >
                        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '12px' }}>
                            <h3 style={{ margin: 0, fontSize: '17px' }}>Reset Password via Email / Phone OTP</h3>
                            <button
                                type="button"
                                onClick={() => setShowForgot(false)}
                                style={{ border: 'none', background: '#f1f5f9', borderRadius: '6px', padding: '4px 10px', cursor: 'pointer', fontWeight: 700 }}
                            >
                                ✕
                            </button>
                        </div>

                        {otpError && (
                            <div style={{ background: '#fee2e2', color: '#b91c1c', padding: '10px', borderRadius: '8px', fontSize: '13px', fontWeight: 600, marginBottom: '12px' }}>
                                {otpError}
                            </div>
                        )}
                        {otpInfo && (
                            <div style={{ background: '#dcfce7', color: '#15803d', padding: '10px', borderRadius: '8px', fontSize: '13px', fontWeight: 600, marginBottom: '12px' }}>
                                {otpInfo}
                            </div>
                        )}

                        {otpStep === 1 && (
                            <form onSubmit={handleSendOtp} style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
                                <label style={{ fontSize: '13px', fontWeight: 600 }}>Registered Email ID or Phone Number</label>
                                <input
                                    type="text"
                                    required
                                    placeholder="e.g. rahul@school.com or 9876543210"
                                    value={otpIdentifier}
                                    onChange={(e) => setOtpIdentifier(e.target.value)}
                                    style={{ padding: '10px 12px', borderRadius: '8px', border: '1px solid #cbd5e1' }}
                                />
                                <button type="submit" disabled={otpLoading} style={{ padding: '10px', borderRadius: '8px', border: 'none', background: '#1d4ed8', color: '#fff', fontWeight: 700, cursor: 'pointer' }}>
                                    {otpLoading ? 'Sending OTP...' : 'Send 6-Digit OTP'}
                                </button>
                            </form>
                        )}

                        {otpStep === 2 && (
                            <form onSubmit={handleVerifyOtp} style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
                                <label style={{ fontSize: '13px', fontWeight: 600 }}>Enter 6-Digit OTP</label>
                                <input
                                    type="text"
                                    maxLength={6}
                                    required
                                    placeholder="000000"
                                    value={otpCode}
                                    onChange={(e) => setOtpCode(e.target.value.replace(/\D/g, ''))}
                                    style={{ padding: '10px', borderRadius: '8px', border: '1px solid #cbd5e1', textAlign: 'center', fontSize: '20px', fontWeight: 700, letterSpacing: '6px' }}
                                />
                                <button type="submit" disabled={otpLoading} style={{ padding: '10px', borderRadius: '8px', border: 'none', background: '#16a34a', color: '#fff', fontWeight: 700, cursor: 'pointer' }}>
                                    {otpLoading ? 'Verifying...' : 'Verify OTP'}
                                </button>
                            </form>
                        )}

                        {otpStep === 3 && (
                            <form onSubmit={handleResetPassword} style={{ display: 'flex', flexDirection: 'column', gap: '12px' }}>
                                <label style={{ fontSize: '13px', fontWeight: 600 }}>New Password</label>
                                <input
                                    type="password"
                                    required
                                    minLength={6}
                                    value={newPassword}
                                    onChange={(e) => setNewPassword(e.target.value)}
                                    style={{ padding: '10px 12px', borderRadius: '8px', border: '1px solid #cbd5e1' }}
                                />
                                <label style={{ fontSize: '13px', fontWeight: 600 }}>Confirm New Password</label>
                                <input
                                    type="password"
                                    required
                                    minLength={6}
                                    value={confirmPassword}
                                    onChange={(e) => setConfirmPassword(e.target.value)}
                                    style={{ padding: '10px 12px', borderRadius: '8px', border: '1px solid #cbd5e1' }}
                                />
                                <button type="submit" disabled={otpLoading} style={{ padding: '10px', borderRadius: '8px', border: 'none', background: '#1d4ed8', color: '#fff', fontWeight: 700, cursor: 'pointer' }}>
                                    {otpLoading ? 'Updating...' : 'Change Password'}
                                </button>
                            </form>
                        )}
                    </div>
                </div>
            )}
        </div>
    );
}

export default StaffLogin;
