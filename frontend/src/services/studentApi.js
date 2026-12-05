const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '';

async function request(endpoint, options = {}) {
    const headers = {
        Accept: 'application/json',
        ...(options.body ? { 'Content-Type': 'application/json' } : {}),
        ...(options.headers || {}),
    };

    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        ...options,
        credentials: 'include',
        headers,
    });

    const rawText = await response.text();
    let data;
    try {
        data = rawText ? JSON.parse(rawText) : null;
    } catch {
        data = null;
    }

    if (response.status === 401) {
        sessionStorage.removeItem('smart_payroll_student');
        throw new Error((data && (data.error || data.message)) || 'Invalid credentials or session expired.');
    }

    if (!response.ok) {
        const errMsg =
            (data && (data.error || data.message)) ||
            (rawText && !rawText.startsWith('<') ? rawText : `Server error (${response.status})`);
        throw new Error(errMsg);
    }

    return data !== null ? data : rawText;
}

export const studentApi = {
    // 1. Authentication & Password Management (/api/student/auth)
    login: async (admissionNumber, password) => {
        const student = await request('/api/student/auth/login', {
            method: 'POST',
            body: JSON.stringify({ admissionNumber, password }),
        });
        if (student.authRole !== 'STUDENT') {
            await request('/api/student/auth/logout', { method: 'POST' });
            throw new Error('Access denied: Only STUDENT accounts can access the Student Portal.');
        }
        sessionStorage.setItem('smart_payroll_student', JSON.stringify(student));
        return student;
    },

    getCurrentSession: () => request('/api/student/auth/me'),

    forgotPassword: (identifier) =>
        request('/api/student/auth/forgot-password', {
            method: 'POST',
            body: JSON.stringify({ identifier }),
        }),

    resetPassword: (payload) =>
        request('/api/student/auth/reset-password', {
            method: 'POST',
            body: JSON.stringify(payload),
        }),

    changePassword: (payload) =>
        request('/api/student/auth/change-password', {
            method: 'POST',
            body: JSON.stringify(payload),
        }),

    logout: async () => {
        try {
            await request('/api/student/auth/logout', { method: 'POST' });
        } finally {
            sessionStorage.removeItem('smart_payroll_student');
        }
    },

    // 2. Dashboard & Profile (/api/student)
    getDashboard: () => request('/api/student/dashboard'),
    getMyProfile: () => request('/api/student/me'),
    updateMyProfile: (payload) =>
        request('/api/student/me/profile', {
            method: 'PUT',
            body: JSON.stringify(payload),
        }),

    // 2B. Payment Gateway, QR Code & Official Receipts
    getPaymentConfig: () => request('/api/student/payment-config'),
    submitFeePayment: (payload) =>
        request('/api/student/fees/pay', {
            method: 'POST',
            body: JSON.stringify(payload),
        }),
    getFeeReceipt: (paymentId) => request(`/api/student/fees/receipt/${paymentId}`),

    // 3. Academics, Attendance, Fees & Exams
    getAttendance: (month) => {
        const query = month ? `?month=${encodeURIComponent(month)}` : '';
        return request(`/api/student/attendance${query}`);
    },
    getFees: () => request('/api/student/fees'),
    getTimetable: () => request('/api/student/timetable'),
    getExaminations: () => request('/api/student/examinations'),

    // 4. Leaves, Notifications & Help Support
    getLeaves: () => request('/api/student/leaves'),
    applyLeave: (payload) =>
        request('/api/student/leaves', {
            method: 'POST',
            body: JSON.stringify(payload),
        }),

    getNotifications: () => request('/api/student/notifications'),
    markNotificationRead: (id) =>
        request(`/api/student/notifications/${id}/read`, { method: 'PATCH' }),
    markAllNotificationsRead: () =>
        request('/api/student/notifications/read-all', { method: 'PATCH' }),

    getSupportQueries: () => request('/api/student/support'),
    submitSupportQuery: (payload) =>
        request('/api/student/support', {
            method: 'POST',
            body: JSON.stringify(payload),
        }),
};