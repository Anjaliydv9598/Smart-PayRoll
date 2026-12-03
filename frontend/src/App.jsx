import React, { useState, useEffect } from "react";
import "./App.css";
import RoleSelection from "./components/RoleSelection";
import AdminDashboard from "./admin/AdminDashboard";
import StudentLogin from "./components/StudentLogin";
import StudentDashboard from "./components/StudentDashboard";
import StaffLogin from "./staff/StaffLogin";
import StaffRegister from "./staff/StaffRegister";
import StaffVerifyOtp from "./staff/StaffVerifyOtp";
import StaffPortal from "./staff/StaffPortal";
import { staffApi } from "./services/staffApi";
import { studentApi } from "./services/studentApi";

function App() {
    const [selectedRole, setSelectedRole] = useState(() => {
        if (window.location.pathname.startsWith("/staff")) return "staff";
        if (window.location.pathname.startsWith("/student")) return "student";
        if (sessionStorage.getItem("smart_payroll_student")) return "student";
        return null;
    });

    // 'register' | 'verify-otp' | 'login'
    const [staffAuthStep, setStaffAuthStep] = useState("register");
    const [pendingEmail, setPendingEmail] = useState("");

    const [studentUser, setStudentUser] = useState(() => {
        try {
            const saved = sessionStorage.getItem("smart_payroll_student");
            return saved ? JSON.parse(saved) : null;
        } catch {
            return null;
        }
    });

    const [staffUser, setStaffUser] = useState(() => {
        try {
            const saved = sessionStorage.getItem("smart_payroll_staff");
            return saved ? JSON.parse(saved) : null;
        } catch {
            return null;
        }
    });

    useEffect(() => {
        if (selectedRole !== "staff") return;
        staffApi
            .getCurrentSession()
            .then((user) => {
                if (user?.authRole === "STAFF") {
                    setStaffUser(user);
                }
            })
            .catch(() => {
                setStaffUser(null);
            });
    }, [selectedRole]);

    useEffect(() => {
        if (selectedRole !== "student" || !studentUser) return;
        studentApi
            .getCurrentSession()
            .then((user) => {
                if (user?.authRole === "STUDENT") {
                    setStudentUser(user);
                    sessionStorage.setItem("smart_payroll_student", JSON.stringify(user));
                }
            })
            .catch(() => {
                setStudentUser(null);
            });
    }, [selectedRole]);

    // Staff Portal Flow
    if (selectedRole === "staff") {
        if (!staffUser) {
            if (staffAuthStep === "verify-otp") {
                return (
                    <StaffVerifyOtp
                        email={pendingEmail}
                        onVerified={(user) => {
                            setStaffUser(user);
                            setStaffAuthStep("register");
                        }}
                        onBackToRegister={() => setStaffAuthStep("register")}
                    />
                );
            }

            if (staffAuthStep === "login") {
                return (
                    <StaffLogin
                        onLoginSuccess={(user) => setStaffUser(user)}
                        onSwitchToRegister={() => setStaffAuthStep("register")}
                        onBack={() => {
                            window.history.pushState({}, "", "/");
                            setSelectedRole(null);
                            setStaffAuthStep("register");
                        }}
                    />
                );
            }

            return (
                <StaffRegister
                    onOtpSent={(registeredEmail) => {
                        setPendingEmail(registeredEmail);
                        setStaffAuthStep("verify-otp");
                    }}
                    onSwitchToLogin={() => setStaffAuthStep("login")}
                    onBack={() => {
                        window.history.pushState({}, "", "/");
                        setSelectedRole(null);
                        setStaffAuthStep("register");
                    }}
                />
            );
        }

        return (
            <StaffPortal
                onLogout={() => {
                    setStaffUser(null);
                    setStaffAuthStep("register");
                    window.history.pushState({}, "", "/");
                    setSelectedRole(null);
                }}
            />
        );
    }

    // Administrator Flow
    if (selectedRole === "admin") {
        return <AdminDashboard onBack={() => setSelectedRole(null)} />;
    }

    // Student Flow
    if (selectedRole === "student") {
        if (!studentUser) {
            return (
                <StudentLogin
                    onLoginSuccess={(student) => setStudentUser(student)}
                    onBack={() => {
                        window.history.pushState({}, "", "/");
                        setSelectedRole(null);
                    }}
                />
            );
        }
        return (
            <StudentDashboard
                student={studentUser}
                onLogout={() => {
                    setStudentUser(null);
                    window.history.pushState({}, "", "/");
                    setSelectedRole(null);
                }}
            />
        );
    }

    // Portal Selection Screen
    return (
        <RoleSelection
            onAdminClick={() => setSelectedRole("admin")}
            onStudentClick={() => setSelectedRole("student")}
            onStaffClick={() => {
                setStaffAuthStep("register");
                setSelectedRole("staff");
            }}
        />
    );
}

export default App;