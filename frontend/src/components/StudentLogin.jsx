import React, { useState } from "react";
import { studentApi } from "../services/studentApi";
import "./StudentLogin.css";

function StudentLogin({ onLoginSuccess, onBack }) {
    const [admission, setAdmission] = useState("");
    const [password, setPassword] = useState("");
    const [showPassword, setShowPassword] = useState(false);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");
    const [infoMessage, setInfoMessage] = useState("");

    // Forgot / Reset Password mode
    const [forgotMode, setForgotMode] = useState(false);
    const [resetIdentifier, setResetIdentifier] = useState("");
    const [resetToken, setResetToken] = useState("");
    const [newPassword, setNewPassword] = useState("");
    const [confirmPassword, setConfirmPassword] = useState("");
    const [codeRequested, setCodeRequested] = useState(false);

    const handleLogin = async (e) => {
        e.preventDefault();
        setError("");
        setInfoMessage("");

        if (!admission.trim() || !password.trim()) {
            setError("Please enter Admission Number and Password.");
            return;
        }

        setLoading(true);
        try {
            const student = await studentApi.login(admission.trim(), password);
            if (typeof onLoginSuccess === "function") {
                onLoginSuccess(student);
            }
        } catch (err) {
            setError(err.message || "Invalid Admission Number or Password.");
        } finally {
            setLoading(false);
        }
    };

    const handleRequestResetCode = async (e) => {
        e.preventDefault();
        setError("");
        setInfoMessage("");

        if (!resetIdentifier.trim()) {
            setError("Please enter your Admission Number or registered Email.");
            return;
        }

        setLoading(true);
        try {
            const res = await studentApi.forgotPassword(resetIdentifier.trim());
            setCodeRequested(true);
            setInfoMessage(
                `${res.message} (Verification Code: ${res.resetToken})`
            );
        } catch (err) {
            setError(err.message || "Unable to generate reset code.");
        } finally {
            setLoading(false);
        }
    };

    const handleResetPassword = async (e) => {
        e.preventDefault();
        setError("");
        setInfoMessage("");

        if (!resetToken.trim() || !newPassword || !confirmPassword) {
            setError("Please fill all reset fields.");
            return;
        }

        setLoading(true);
        try {
            const res = await studentApi.resetPassword({
                resetToken: resetToken.trim(),
                newPassword,
                confirmPassword,
            });
            setForgotMode(false);
            setCodeRequested(false);
            setResetToken("");
            setNewPassword("");
            setConfirmPassword("");
            setInfoMessage(res.message || "Password reset successful. Please log in.");
        } catch (err) {
            setError(err.message || "Failed to reset password.");
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="student-login-page">
            <div className="student-login-card">
                <div className="student-login-logo">
                    <span>RMS</span>
                </div>

                <h1>RMS WORLD SCHOOL</h1>
                <p className="student-portal">STUDENT PORTAL</p>

                {error && (
                    <div
                        style={{
                            background: "#fee2e2",
                            color: "#b91c1c",
                            padding: "10px 12px",
                            borderRadius: "8px",
                            fontSize: "13px",
                            marginBottom: "12px",
                        }}
                    >
                        {error}
                    </div>
                )}

                {infoMessage && (
                    <div
                        style={{
                            background: "#dcfce7",
                            color: "#15803d",
                            padding: "10px 12px",
                            borderRadius: "8px",
                            fontSize: "13px",
                            marginBottom: "12px",
                        }}
                    >
                        {infoMessage}
                    </div>
                )}

                {!forgotMode ? (
                    <div className="student-login-form">
                        <h2>Welcome Back!</h2>
                        <p>Login to access your student dashboard</p>

                        <form onSubmit={handleLogin}>
                            <label>Admission Number</label>
                            <input
                                type="text"
                                placeholder="e.g. RMS2026001"
                                value={admission}
                                onChange={(e) => setAdmission(e.target.value)}
                                disabled={loading}
                            />

                            <label>Password</label>
                            <div className="student-password">
                                <input
                                    type={showPassword ? "text" : "password"}
                                    placeholder="Enter Password"
                                    value={password}
                                    onChange={(e) => setPassword(e.target.value)}
                                    disabled={loading}
                                />

                                <button
                                    type="button"
                                    onClick={() => setShowPassword(!showPassword)}
                                >
                                    {showPassword ? "Hide" : "Show"}
                                </button>
                            </div>

                            <div
                                className="student-forgot"
                                style={{ cursor: "pointer" }}
                                onClick={() => {
                                    setForgotMode(true);
                                    setError("");
                                    setInfoMessage("");
                                }}
                            >
                                Forgot Password?
                            </div>

                            <button
                                type="submit"
                                className="student-login-btn"
                                disabled={loading}
                            >
                                {loading ? "LOGGING IN..." : "LOGIN →"}
                            </button>
                        </form>
                    </div>
                ) : (
                    <div className="student-login-form">
                        <h2>Reset Password</h2>
                        <p>Recover access using your Admission Number or Email</p>

                        {!codeRequested ? (
                            <form onSubmit={handleRequestResetCode}>
                                <label>Admission Number or Email</label>
                                <input
                                    type="text"
                                    placeholder="e.g. RMS2026001"
                                    value={resetIdentifier}
                                    onChange={(e) => setResetIdentifier(e.target.value)}
                                    disabled={loading}
                                />

                                <button
                                    type="submit"
                                    className="student-login-btn"
                                    disabled={loading}
                                >
                                    {loading ? "GENERATING CODE..." : "GET RESET CODE →"}
                                </button>
                            </form>
                        ) : (
                            <form onSubmit={handleResetPassword}>
                                <label>6-Digit Verification Code</label>
                                <input
                                    type="text"
                                    placeholder="Enter 6-digit code"
                                    value={resetToken}
                                    onChange={(e) => setResetToken(e.target.value)}
                                    disabled={loading}
                                />

                                <label>New Password</label>
                                <input
                                    type="password"
                                    placeholder="Minimum 6 characters"
                                    value={newPassword}
                                    onChange={(e) => setNewPassword(e.target.value)}
                                    disabled={loading}
                                />

                                <label>Confirm New Password</label>
                                <input
                                    type="password"
                                    placeholder="Re-enter new password"
                                    value={confirmPassword}
                                    onChange={(e) => setConfirmPassword(e.target.value)}
                                    disabled={loading}
                                />

                                <button
                                    type="submit"
                                    className="student-login-btn"
                                    disabled={loading}
                                >
                                    {loading ? "UPDATING..." : "UPDATE PASSWORD →"}
                                </button>
                            </form>
                        )}

                        <div
                            className="student-forgot"
                            style={{ cursor: "pointer", marginTop: "10px" }}
                            onClick={() => {
                                setForgotMode(false);
                                setCodeRequested(false);
                                setError("");
                                setInfoMessage("");
                            }}
                        >
                            ← Back to Login
                        </div>
                    </div>
                )}

                {typeof onBack === "function" && (
                    <div style={{ marginTop: "12px", textAlign: "center" }}>
                        <button
                            type="button"
                            onClick={onBack}
                            style={{
                                background: "transparent",
                                border: "none",
                                color: "#2563eb",
                                cursor: "pointer",
                                fontSize: "13px",
                                fontWeight: 600,
                            }}
                        >
                            ← Back to Role Selection
                        </button>
                    </div>
                )}

                <div className="student-login-footer">
                    © 2026 RMS WORLD SCHOOL. All Rights Reserved.
                </div>
            </div>
        </div>
    );
}

export default StudentLogin;