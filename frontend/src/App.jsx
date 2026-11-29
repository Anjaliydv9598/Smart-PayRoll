import React, { useState, useEffect } from "react";
import "./App.css";
import RoleSelection from "./components/RoleSelection";
import AdminDashboard from "./admin/AdminDashboard";
import StudentLogin from "./components/StudentLogin";
import StudentDashboard from "./components/StudentDashboard";
import StaffLogin from "./staff/StaffLogin";
import StaffPortal from "./staff/StaffPortal";
import { staffApi } from "./services/staffApi";

function App() {
    const [selectedRole, setSelectedRole] = useState(() => {
        if (window.location.pathname.startsWith("/staff")) return "staff";
        return null;
    });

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
            return (
                <StaffLogin
                    onLoginSuccess={(user) => setStaffUser(user)}
                    onBack={() => {
                        window.history.pushState({}, "", "/");
                        setSelectedRole(null);
                    }}
                />
            );
        }

        return (
            <StaffPortal
                onLogout={() => {
                    setStaffUser(null);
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
            onStaffClick={() => setSelectedRole("staff")}
        />
    );
}

export default App;