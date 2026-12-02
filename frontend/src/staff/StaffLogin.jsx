import React, { useState } from 'react';
import { ShieldCheck, UserCheck, Lock, Eye, EyeOff, AlertCircle, ArrowRight, ArrowLeft } from 'lucide-react';
import { staffApi } from '../services/staffApi';
import './StaffLogin.css';

export default function StaffLogin({ onLoginSuccess, onSwitchToRegister, onBack }) {
    const [identifier, setIdentifier] = useState('');
    const [password, setPassword] = useState('');
    const [showPassword, setShowPassword] = useState(false);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');

        if (!identifier.trim() || !password) {
            setError('Please enter both Staff ID / Email and Password.');
            return;
        }

        setLoading(true);
        try {
            const authUser = await staffApi.login(identifier.trim(), password);
            onLoginSuccess(authUser);
        } catch (err) {
            setError(err.message || 'Invalid credentials or inactive account.');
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
                        <span>SMART-PAYROLL • STAFF PORTAL</span>
                    </div>
                    <h1>Staff Sign In</h1>
                    <p>Log in with your assigned <strong>Staff ID</strong> or <strong>official Email</strong>.</p>
                </div>

                {error && (
                    <div className="stf-login-error" role="alert">
                        <AlertCircle size={17} />
                        <span>{error}</span>
                    </div>
                )}

                <form onSubmit={handleSubmit} className="stf-login-form">
                    <div className="stf-field">
                        <label htmlFor="staff-id-input">Staff ID or Email</label>
                        <div className="stf-input-box">
                            <UserCheck size={17} className="stf-field-icon" />
                            <input
                                id="staff-id-input"
                                type="text"
                                placeholder="e.g. TCH-1001 or anjali.yadav@school.edu"
                                value={identifier}
                                onChange={(e) => setIdentifier(e.target.value)}
                                disabled={loading}
                                required
                            />
                        </div>
                    </div>

                    <div className="stf-field">
                        <label htmlFor="staff-pass-input">Password</label>
                        <div className="stf-input-box">
                            <Lock size={17} className="stf-field-icon" />
                            <input
                                id="staff-pass-input"
                                type={showPassword ? 'text' : 'password'}
                                placeholder="Enter your password"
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

                    <button type="submit" className="stf-submit-btn" disabled={loading}>
                        {loading ? 'Authenticating...' : (
                            <>
                                <span>Access Staff Portal</span>
                                <ArrowRight size={17} />
                            </>
                        )}
                    </button>
                </form>

                <div className="stf-login-foot" style={{ display: 'flex', flexDirection: 'column', gap: '8px' }}>
                    {onSwitchToRegister && (
                        <button
                            type="button"
                            onClick={onSwitchToRegister}
                            style={{
                                background: 'none',
                                border: 'none',
                                color: '#2563eb',
                                fontWeight: 600,
                                cursor: 'pointer',
                                fontSize: '0.9rem',
                            }}
                        >
                            New Staff Member? Register Here
                        </button>
                    )}
                    <span>Protected by Spring Security • Session Encrypted</span>
                </div>
            </div>
        </div>
    );
}
