const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || '';

function mapFriendlyError(status, data, rawText) {
    const serverMsg =
        (data && (data.error || data.message)) ||
        (rawText && !rawText.trim().startsWith('<') ? rawText.trim() : '');

    if (status === 502 || status === 503 || status === 504) {
        return {
            message: 'Our server is still starting up or temporarily unavailable. Please wait 5 seconds and try again.',
            retryable: true,
            status,
        };
    }
    if (status === 429) {
        return {
            message: serverMsg || 'Too many OTP requests. Please wait 60 seconds before trying again.',
            retryable: false,
            status,
        };
    }
    if (status === 409) {
        return {
            message: serverMsg || 'An account with this email or phone number already exists. Please sign in instead.',
            retryable: false,
            status,
        };
    }
    if (status === 400 || status === 401 || status === 403 || status === 404) {
        return {
            message: serverMsg || 'Please check your entered details and try again.',
            retryable: false,
            status,
        };
    }
    if (status >= 500) {
        return {
            message: serverMsg || 'Something went wrong on the server while processing your request. Please try again.',
            retryable: true,
            status,
        };
    }
    return {
        message: serverMsg || 'Unable to complete your request right now. Please try again.',
        retryable: true,
        status,
    };
}

async function request(endpoint, options = {}) {
    const isFormData = options.body instanceof FormData;
    const headers = {
        Accept: 'application/json',
        ...(!isFormData && options.body ? { 'Content-Type': 'application/json' } : {}),
        ...(options.headers || {}),
    };

    let response;
    try {
        response = await fetch(`${API_BASE_URL}${endpoint}`, {
            ...options,
            credentials: 'include',
            headers,
        });
    } catch {
        const netErr = new Error('Cannot connect to the server right now. Check your connection or wait a few seconds.');
        netErr.retryable = true;
        throw netErr;
    }

    const rawText = await response.text();
    let data = null;
    try {
        data = rawText ? JSON.parse(rawText) : null;
    } catch {
        data = null;
    }

    if (!response.ok) {
        const mapped = mapFriendlyError(response.status, data, rawText);
        const err = new Error(mapped.message);
        err.retryable = mapped.retryable;
        err.status = mapped.status;
        throw err;
    }

    return data !== null ? data : rawText;
}

export const staffApi = {
    // AuthController (/api/auth/*)
    getCurrentSession: () => request('/api/auth/me'),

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

    verifyRegistrationOtp: (emailOrPayload, otpArg) => {
        const body =
            typeof emailOrPayload === 'object' && emailOrPayload !== null
                ? emailOrPayload
                : { email: emailOrPayload, otp: otpArg };
        return request('/api/auth/register/verify-otp', {
            method: 'POST',
            body: JSON.stringify(body),
        });
    },

    login: (credentials) => {
        const id = credentials.identifier || credentials.email || credentials.empId || credentials.username || '';
        return request('/api/auth/login', {
            method: 'POST',
            body: JSON.stringify({
                ...credentials,
                identifier: id,
                email: id,
                username: id,
            }),
        });
    },

    logout: () =>
        request('/api/auth/logout', {
            method: 'POST',
        }),

    changePassword: (payload) =>
        request('/api/auth/change-password', {
            method: 'POST',
            body: JSON.stringify(payload),
        }),

    // Forgot Password OTP via Email or Phone (StaffFeatureController)
    forgotPassword: (identifier) =>
        request('/api/staff/auth/forgot-password', {
            method: 'POST',
            body: JSON.stringify({ identifier }),
        }),
    verifyOtp: (identifier, otp) =>
        request('/api/staff/auth/verify-otp', {
            method: 'POST',
            body: JSON.stringify({ identifier, otp }),
        }),
    resetPasswordWithOtp: (payload) =>
        request('/api/staff/auth/reset-password', {
            method: 'POST',
            body: JSON.stringify(payload),
        }),

    // StaffPortalController & StaffFeatureController (/api/staff/*)
    getDashboard: () => request('/api/staff/me'),
    getProfile: () => request('/api/staff/me'),
    updateProfile: (payload) =>
        request('/api/staff/me/profile', {
            method: 'PUT',
            body: JSON.stringify(payload),
        }),
    getSecurityInfo: () => request('/api/staff/security-info'),

    getTodayPunch: () => request('/api/staff/attendance/today'),
    punchIn: () => request('/api/staff/attendance/punch-in', { method: 'POST' }),
    punchOut: () => request('/api/staff/attendance/punch-out', { method: 'POST' }),
    getAttendance: (month) => {
        const query = month ? `?month=${encodeURIComponent(month)}` : '';
        return request(`/api/staff/attendance${query}`);
    },

    getLeaves: () => request('/api/staff/leaves'),
    applyLeave: (payload) =>
        request('/api/staff/leaves', {
            method: 'POST',
            body: JSON.stringify(payload),
        }),

    getSalary: () => request('/api/staff/payroll'),
    getPayslipReceipt: (payslipId) =>
        request(`/api/staff/salary/payslip/${payslipId}/receipt`),

    getDocuments: () => request('/api/staff/documents'),
    uploadDocument: (formData) =>
        request('/api/staff/documents', {
            method: 'POST',
            body: formData,
        }),
    deleteDocument: (documentId) =>
        request(`/api/staff/documents/${documentId}`, {
            method: 'DELETE',
        }),
    getDocumentDownloadUrl: (documentId) =>
        `${API_BASE_URL}/api/staff/documents/${documentId}/download`,

    getSupportTickets: () => request('/api/staff/support'),
    submitSupportTicket: (payload) =>
        request('/api/staff/support', {
            method: 'POST',
            body: JSON.stringify(payload),
        }),
};
