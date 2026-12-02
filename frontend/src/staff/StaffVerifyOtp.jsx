import React, { useState, useEffect } from 'react';
import {
    ShieldCheck,
    KeyRound,
    AlertCircle,
    CheckCircle2,
    ArrowRight,
    ArrowLeft,
    RefreshCw,
    Clock,
} from 'lucide-react';
import { staffApi } from '../services/staffApi';
import './StaffLogin.css';

export default function StaffVerifyOtp({ email, onVerified, onBackToRegister }) {
    const [otp, setOtp] = useState('');
    const [secondsLeft, setSecondsLeft] = useState(300); // 5 minutes = 300 seconds
    const [loading, setLoading] = useState(false);
    const [resending, setResending] = useState(false);
    const [error, setError] = useState('');
    const [infoMsg, setInfoMsg] = useState('');

    useEffect(() => {
        if (secondsLeft <= 0) return;
        const timer = setInterval(() => {
            setSecondsLeft((prev) => (prev > 0 ? prev - 1 : 0));
        }, 1000);
        return () => clearInterval(timer);
    }, [secondsLeft]);

    const formatTime = (secs) => {
        const mins = Math.floor(secs / 60);
        const remSecs = secs % 60;
        return `${String(mins).padStart(2, '0')}:${String(remSecs).padStart(2, '0')}`;
    };

    const handleVerify = async (e) => {
        e.preventDefault();
        setError('');
        setInfoMsg('');

        if (!otp.trim()) {
            setError('Please enter the 6-digit OTP sent to your email.');
            return;
        }
        if (secondsLeft <= 0) {
            setError('OTP has expired (valid for 5 minutes only). Please click Resend OTP.');
            return;
        }

        setLoading(true);
        try {
            const authUser = await staffApi.verifyRegistrationOtp(email, otp.trim());
            onVerified(authUser);
        } catch (err) {
            setError(err.message || 'OTP is wrong.');
        } finally {
            setLoading(false);
        }
    };

    const handleResend = async () => {
        setError('');
        setInfoMsg('');
        setResending(true);
        try {
            const res = await staffApi.resendRegistrationOtp(email);
            setOtp('');
            setSecondsLeft(300); // Reset 5-minute timer
            setInfoMsg(res.message || 'A new OTP has been sent to your email.');
        } catch (err) {
            setError(err.message || 'Failed to resend OTP.');
        } finally {
            setResending(false);
        }
    };

    return (
        <div className="stf-login-page">
            <div className="stf-login-card">
                <button type="button" className="stf-back-link" onClick={onBackToRegister}>
                    <ArrowLeft size={15} /> Back to Registration
                </button>

                <div className="stf-login-header">
                    <div className="stf-login-badge">
                        <ShieldCheck size={16} />
                        <span>EMAIL VERIFICATION</span>
                    </div>
                    <h1>Verify OTP</h1>
                    <p>
                        We sent a 6-digit verification code to <strong>{email}</strong>
                    </p>
                </div>

                {/* Top Error Banner when OTP is wrong or expired */}
                {error && (
                    <div className="stf-login-error" role="alert">
                        <AlertCircle size={17} />
                        <span>{error}</span>
                    </div>
                )}

                {infoMsg && (
                    <div
                        style={{
                            display: 'flex',
                            alignItems: 'center',
                            gap: '8px',
                            backgroundColor: '#ecfdf5',
                            color: '#065f46',
                            border: '1px solid #a7f3d0',
                            borderRadius: '10px',
                            padding: '11px 14px',
                            fontSize: '0.88rem',
                            marginBottom: '16px',
                        }}
                    >
                        <CheckCircle2 size={17} />
                        <span>{infoMsg}</span>
                    </div>
                )}

                <form onSubmit={handleVerify} className="stf-login-form">
                    <div className="stf-field">
                        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                            <label htmlFor="otp-input">Enter 6-Digit OTP</label>
                            <span
                                style={{
                                    display: 'inline-flex',
                                    alignItems: 'center',
                                    gap: '4px',
                                    fontSize: '0.82rem',
                                    fontWeight: 600,
                                    color: secondsLeft > 60 ? '#059669' : '#dc2626',
                                }}
                            >
                                <Clock size={14} />
                                {secondsLeft > 0 ? `Valid for ${formatTime(secondsLeft)}` : 'OTP Expired'}
                            </span>
                        </div>
                        <div className="stf-input-box">
                            <KeyRound size={17} className="stf-field-icon" />
                            <input
                                id="otp-input"
                                type="text"
                                inputMode="numeric"
                                maxLength={6}
                                placeholder="Enter 6-digit OTP"
                                value={otp}
                                onChange={(e) => setOtp(e.target.value.replace(/\D/g, ''))}
                                disabled={loading}
                                style={{ letterSpacing: '0.25em', fontWeight: 700, fontSize: '1.05rem' }}
                                required
                            />
                        </div>
                    </div>

                    <button type="submit" className="stf-submit-btn" disabled={loading || secondsLeft <= 0}>
                        {loading ? 'Verifying OTP...' : (
                            <>
                                <span>Verify &amp; Log In</span>
                                <ArrowRight size={17} />
                            </>
                        )}
                    </button>
                </form>

                <div
                    className="stf-login-foot"
                    style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', gap: '8px' }}
                >
                    <button
                        type="button"
                        onClick={handleResend}
                        disabled={resending}
                        style={{
                            display: 'inline-flex',
                            alignItems: 'center',
                            gap: '6px',
                            background: 'none',
                            border: 'none',
                            color: '#2563eb',
                            fontWeight: 600,
                            cursor: resending ? 'not-allowed' : 'pointer',
                            fontSize: '0.9rem',
                        }}
                    >
                        <RefreshCw size={15} />
                        <span>{resending ? 'Resending OTP...' : 'Resend OTP'}</span>
                    </button>
                    <span>OTP expires automatically after 5 minutes</span>
                </div>
            </div>
        </div>
    );
}
