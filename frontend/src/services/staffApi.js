const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '';

async function request(endpoint, options = {}) {
    const isFormData = options.body instanceof FormData;

    const headers = {
        Accept: 'application/json',
        ...(!isFormData && options.body ? { 'Content-Type': 'application/json' } : {}),
        ...(options.headers || {}),
    };

    const response = await fetch(`${API_BASE_URL}${endpoint}`, {
        ...options,
        credentials: 'include',
        headers,
    });

    const rawText = await response.text();
    let data = null;
    try {
        data = rawText ? JSON.parse(rawText) : null;
    } catch {
        data = null;
    }

    if (response.status === 401) {
        sessionStorage.removeItem('smart_payroll_staff');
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

export const staffApi = {
    // 1. Auth & Registration Endpoints (/api/auth)
    login: async (identifier, password) => {
        const user = await request('/api/auth/login', {
            method: 'POST',
            body: JSON.stringify({ identifier, password }),
        });
        if (user.authRole !== 'STAFF') {
            await request('/api/auth/logout', { method: 'POST' });
            throw new Error('Access denied: Only STAFF accounts can access the Staff Portal.');
        }
        sessionStorage.setItem('smart_payroll_staff', JSON.stringify(user));
        return user;
    },

    sendRegistrationOtp: (payload) =>
        request('/api/auth/register/send-otp', {
            method: 'POST',
            body: JSON.stringify(payload),
        }),

    resendRegistrationOtp: (email) =>
        request('/api/auth/register/resend-otp', {
            method: 'POST',
            body: JSON.stringify({ email }),
        }),

    verifyRegistrationOtp: async (email, otp) => {
        const user = await request('/api/auth/register/verify-otp', {
            method: 'POST',
            body: JSON.stringify({ email, otp }),
        });
        sessionStorage.setItem('smart_payroll_staff', JSON.stringify(user));
        return user;
    },

    getCurrentSession: () => request('/api/auth/me'),

    changePassword: (payload) =>
        request('/api/auth/change-password', {
            method: 'POST',
            body: JSON.stringify(payload),
        }),

    logout: async () => {
        try {
            await request('/api/auth/logout', { method: 'POST' });
        } finally {
            sessionStorage.removeItem('smart_payroll_staff');
        }
    },

    // 2. Staff Profile & Security (/api/staff)
    getMyProfile: () => request('/api/staff/me'),

    updatePersonalInfo: (phone) =>
        request('/api/staff/me/profile', {
            method: 'PUT',
            body: JSON.stringify({ phone }),
        }),

    getSecurityInfo: () => request('/api/staff/security-info'),

    // 3. Attendance, Leaves & Payroll (/api/staff)
    getMyAttendance: () => request('/api/staff/attendance'),
    getMyLeaves: () => request('/api/staff/leaves'),
    getMyPayroll: () => request('/api/staff/payroll'),

    // 4. My Documents (/api/staff/documents)
    getMyDocuments: () => request('/api/staff/documents'),

    uploadDocument: (documentType, file) => {
        const formData = new FormData();
        formData.append('documentType', documentType);
        formData.append('file', file);
        return request('/api/staff/documents', {
            method: 'POST',
            body: formData,
        });
    },

    getDocumentDownloadUrl: (documentId) =>
        `${API_BASE_URL}/api/staff/documents/${documentId}/download`,

    // 5. Help & Support (/api/staff/support)
    getMyTickets: () => request('/api/staff/support'),

    createTicket: (payload) =>
        request('/api/staff/support', {
            method: 'POST',
            body: JSON.stringify(payload),
        }),
};
