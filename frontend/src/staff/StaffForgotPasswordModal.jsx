import React, { useState } from 'react';
import { staffApi } from '../services/staffApi';

function StaffForgotPasswordModal({ defaultIdentifier = '', onClose, onSuccess }) {
    const [step, setStep] = useState(1);
    const [identifier, setIdentifier] = useState(defaultIdentifier);
    const [otp, setOtp] = useState('');
    const [newPassword, setNewPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [info, setInfo] = useState('');

    const handleSendOtp = async (e) => {
        e.preventDefault();
        setError('');
        setInfo('');
        setLoading(true);
        try {
            const res = await staffApi.forgotPassword(identifier.trim());
            const preview = res?.otpPreview ? ` (Test OTP: ${res.otpPreview})` : '';
            setInfo(`${res?.message || 'OTP sent to your registered Email/Phone.'}${preview}`);
            setStep(2);
        } catch (err) {
            setError(err.message || 'Unable to send OTP.');
        } finally {
            setLoading(false);
        }
    };

    const handleVerifyOtp = async (e) => {
        e.preventDefault();
        setError('');
        setInfo('');
        setLoading(true);
        try {
            const res = await staffApi.verifyOtp(identifier.trim(), otp.trim());
            if (res?.verified) {
                setInfo(res.message || 'OTP verified! Please set your new password.');
                setStep(3);
            } else {
                setError('Wrong OTP! Please enter the valid 6-digit OTP.');
            }
        } catch (err) {
            setError(err.message || 'Wrong OTP! Please enter the valid 6-digit OTP.');
        } finally {
            setLoading(false);
        }
    };

    const handleResetPassword = async (e) => {
        e.preventDefault();
        setError('');
        if (newPassword.length < 6) {
            setError('New password must be at least 6 characters.');
            return;
        }
        if (newPassword !== confirmPassword) {
            setError('New password and confirm password do not match.');
            return;
        }
        setLoading(true);
        try {
            const res = await staffApi.resetPasswordWithOtp({
                identifier: identifier.trim(),
                otp: otp.trim(),
                newPassword,
                confirmPassword,
            });
            if (onSuccess) {
                onSuccess(res?.message || 'Password changed successfully!');
            }
        } catch (err) {
            setError(err.message || 'Failed to update password.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="staff-modal-backdrop" role="dialog" aria-modal="true">
            <div className="staff-modal-card staff-otp-card">
                <div className="staff-modal-header">
                    <h3>Reset Password via Email / Phone OTP</h3>
                    <button type="button" className="staff-modal-close" onClick={onClose}>
                        ✕
                    </button>
                </div>

                <div className="otp-step-indicator">
                    <span className={step >= 1 ? 'active' : ''}>1. Send OTP</span>
                    <span className={step >= 2 ? 'active' : ''}>2. Verify OTP</span>
                    <span className={step >= 3 ? 'active' : ''}>3. New Password</span>
                </div>

                {error && <div className="staff-alert alert-error">{error}</div>}
                {info && <div className="staff-alert alert-success">{info}</div>}

                {step === 1 && (
                    <form onSubmit={handleSendOtp} className="staff-form-stack">
                        <p className="staff-muted-text">
                            Enter your registered <strong>Email ID</strong> or <strong>Phone Number</strong> to receive a 6-digit OTP.
                        </p>
                        <div className="staff-field">
                            <label>Registered Email or Phone Number</label>
                            <input
                                type="text"
                                required
                                placeholder="e.g. rahul@school.com or 9876543210"
                                value={identifier}
                                onChange={(e) => setIdentifier(e.target.value)}
                            />
                        </div>
                        <div className="staff-modal-actions">
                            <button type="button" className="btn-staff-secondary" onClick={onClose}>
                                Cancel
                            </button>
                            <button type="submit" className="btn-staff-primary" disabled={loading}>
                                {loading ? 'Sending OTP...' : 'Send OTP'}
                            </button>
                        </div>
                    </form>
                )}

                {step === 2 && (
                    <form onSubmit={handleVerifyOtp} className="staff-form-stack">
                        <p className="staff-muted-text">
                            Enter the 6-digit OTP sent to <strong>{identifier}</strong>:
                        </p>
                        <div className="staff-field">
                            <label>6-Digit Verification OTP</label>
                            <input
                                type="text"
                                maxLength={6}
                                required
                                className="otp-code-input"
                                placeholder="000000"
                                value={otp}
                                onChange={(e) => setOtp(e.target.value.replace(/\D/g, ''))}
                            />
                        </div>
                        <div className="staff-modal-actions">
                            <button
                                type="button"
                                className="btn-staff-secondary"
                                onClick={() => {
                                    setStep(1);
                                    setError('');
                                }}
                            >
                                Back
                            </button>
                            <button type="submit" className="btn-staff-success" disabled={loading}>
                                {loading ? 'Verifying...' : 'Verify OTP'}
                            </button>
                        </div>
                    </form>
                )}

                {step === 3 && (
                    <form onSubmit={handleResetPassword} className="staff-form-stack">
                        <div className="staff-field">
                            <label>New Password</label>
                            <input
                                type="password"
                                required
                                minLength={6}
                                placeholder="Minimum 6 characters"
                                value={newPassword}
                                onChange={(e) => setNewPassword(e.target.value)}
                            />
                        </div>
                        <div className="staff-field">
                            <label>Confirm New Password</label>
                            <input
                                type="password"
                                required
                                minLength={6}
                                placeholder="Re-enter new password"
                                value={confirmPassword}
                                onChange={(e) => setConfirmPassword(e.target.value)}
                            />
                        </div>
                        <div className="staff-modal-actions">
                            <button type="button" className="btn-staff-secondary" onClick={onClose}>
                                Cancel
                            </button>
                            <button type="submit" className="btn-staff-primary" disabled={loading}>
                                {loading ? 'Updating...' : 'Change Password'}
                            </button>
                        </div>
                    </form>
                )}
            </div>
        </div>
    );
}

export default StaffForgotPasswordModal;
