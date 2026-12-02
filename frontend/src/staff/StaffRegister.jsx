import React, { useState } from 'react';
import {
    ShieldCheck,
    Mail,
    Phone,
    Lock,
    User,
    Eye,
    EyeOff,
    AlertCircle,
    ArrowRight,
    ArrowLeft,
} from 'lucide-react';
import { staffApi } from '../services/staffApi';
import './StaffLogin.css';

export default function StaffRegister({ onOtpSent, onSwitchToLogin, onBack }) {
    const [fullName, setFullName] = useState('');
    const [email, setEmail] = useState('');
    const [phone, setPhone] = useState('');
    const [password, setPassword] = useState('');
    const [confirmPassword, setConfirmPassword] = useState('');
    const [showPassword, setShowPassword] = useState(false);
    const [showConfirm, setShowConfirm] = useState(false);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');

        if (!email.trim() || !phone.trim() || !password || !confirmPassword) {
            setError('Please fill in all required fields.');
            return;
        }
        if (password.length < 6) {
            setError('Password must be at least 6 characters long.');
            return;
        }
        if (password !== confirmPassword) {
            setError('Password and Confirm Password do not match.');
            return;
        }

        setLoading(true);
        try {
            await staffApi.sendRegistrationOtp({
                fullName: fullName.trim(),
                email: email.trim(),
                phone: phone.trim(),
                password,
                confirmPassword,
            });
            onOtpSent(email.trim().toLowerCase());
        } catch (err) {
            setError(err.message || 'Registration failed. Please try again.');
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="stf-login-page">
            <div className="stf-login-card">
                {onBack && (
                    <button type="button" className="stf-back-link" onClick={onBack}>
                        <ArrowLeft size={15} /> Back to Portal Selection
                    </button>
                )}

                <div className="stf-login-header">
                    <div className="stf-login-badge">
                        <ShieldCheck size={16} />
                        <span>SMART-PAYROLL • STAFF REGISTRATION</span>
                    </div>
                    <h1>Create Staff Account</h1>
                    <p>Enter your details to receive a 5-minute verification OTP on your email.</p>
                </div>

                {error && (
                    <div className="stf-login-error" role="alert">
                        <AlertCircle size={17} />
                        <span>{error}</span>
                    </div>
                )}

                <form onSubmit={handleSubmit} className="stf-login-form">
                    <div className="stf-field">
                        <label htmlFor="reg-name">Full Name</label>
                        <div className="stf-input-box">
                            <User size={17} className="stf-field-icon" />
                            <input
                                id="reg-name"
                                type="text"
                                placeholder="e.g. Rahul Shakya"
                                value={fullName}
                                onChange={(e) => setFullName(e.target.value)}
                                disabled={loading}
                                required
                            />
                        </div>
                    </div>

                    <div className="stf-field">
                        <label htmlFor="reg-email">Email Address</label>
                        <div className="stf-input-box">
                            <Mail size={17} className="stf-field-icon" />
                            <input
                                id="reg-email"
                                type="email"
                                placeholder="e.g. name@school.edu"
                                value={email}
                                onChange={(e) => setEmail(e.target.value)}
                                disabled={loading}
                                required
                            />
                        </div>
                    </div>

                    <div className="stf-field">
                        <label htmlFor="reg-phone">Phone Number</label>
                        <div className="stf-input-box">
                            <Phone size={17} className="stf-field-icon" />
                            <input
                                id="reg-phone"
                                type="tel"
                                placeholder="e.g. +91 98112 34510"
                                value={phone}
                                onChange={(e) => setPhone(e.target.value)}
                                disabled={loading}
                                required
                            />
                        </div>
                    </div>

                    <div className="stf-field">
                        <label htmlFor="reg-pass">Password</label>
                        <div className="stf-input-box">
                            <Lock size={17} className="stf-field-icon" />
                            <input
                                id="reg-pass"
                                type={showPassword ? 'text' : 'password'}
                                placeholder="Create password (min 6 chars)"
                                value={password}
                                onChange={(e) => setPassword(e.target.value)}
                                disabled={loading}
                                required
                            />
                            <button
                                type="button"
                                className="stf-eye-btn"
                                onClick={() => setShowPassword((prev) => !prev)}
                                tabIndex={-1}
                            >
                                {showPassword ? <EyeOff size={16} /> : <Eye size={16} />}
                            </button>
                        </div>
                    </div>

                    <div className="stf-field">
                        <label htmlFor="reg-confirm-pass">Confirm Password</label>
                        <div className="stf-input-box">
                            <Lock size={17} className="stf-field-icon" />
                            <input
                                id="reg-confirm-pass"
                                type={showConfirm ? 'text' : 'password'}
                                placeholder="Re-enter your password"
                                value={confirmPassword}
                                onChange={(e) => setConfirmPassword(e.target.value)}
                                disabled={loading}
                                required
                            />
                            <button
                                type="button"
                                className="stf-eye-btn"
                                onClick={() => setShowConfirm((prev) => !prev)}
                                tabIndex={-1}
                            >
                                {showConfirm ? <EyeOff size={16} /> : <Eye size={16} />}
                            </button>
                        </div>
                    </div>

                    <button type="submit" className="stf-submit-btn" disabled={loading}>
                        {loading ? 'Sending OTP...' : (
                            <>
                                <span>Register</span>
                                <ArrowRight size={17} />
                            </>
                        )}
                    </button>
                </form>

                <div className="stf-login-foot" style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
                    <button
                        type="button"
                        onClick={onSwitchToLogin}
                        style={{
                            background: 'none',
                            border: 'none',
                            color: '#2563eb',
                            fontWeight: 600,
                            cursor: 'pointer',
                            fontSize: '0.9rem',
                        }}
                    >
                        Already have an account? Sign In
                    </button>
                    <span>Protected by Spring Security • Email OTP Verification</span>
                </div>
            </div>
        </div>
    );
}
