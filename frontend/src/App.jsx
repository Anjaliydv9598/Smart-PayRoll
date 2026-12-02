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

function App() {
    const [selectedRole, setSelectedRole] = useState(() => {
        if (window.location.pathname.startsWith("/staff")) return "staff";
        return null;
    });

    // 'register' | 'verify-otp' | 'login'
    const [staffAuthStep, setStaffAuthStep] = useState("register");
    const [pendingEmail, setPendingEmail] = useState("");

    const [studentUser, setStudentUser] = useState(null);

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
                    onBack={() => setSelectedRole(null)}
                />
            );
        }
        return (
            <StudentDashboard
                student={studentUser}
                onLogout={() => {
                    setStudentUser(null);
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
