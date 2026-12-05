import React from "react";

export const PAYMENT_METHODS = [
    {
        id: "Google Pay",
        name: "Google Pay",
        tag: "UPI Instant",
        accent: "#1a73e8",
        bg: "#eff6ff",
        upiScheme: "tez://upi/pay",
    },
    {
        id: "PhonePe",
        name: "PhonePe",
        tag: "UPI Instant",
        accent: "#5f259f",
        bg: "#f5f3ff",
        upiScheme: "phonepe://pay",
    },
    {
        id: "Paytm",
        name: "Paytm",
        tag: "UPI / Wallet",
        accent: "#00baf2",
        bg: "#ecfeff",
        upiScheme: "paytmmp://pay",
    },
    {
        id: "Navi UPI",
        name: "Navi UPI",
        tag: "Zero-Fee UPI",
        accent: "#00b386",
        bg: "#ecfdf5",
        upiScheme: "upi://pay",
    },
    {
        id: "BHIM UPI",
        name: "BHIM UPI",
        tag: "NPCI Official",
        accent: "#f37021",
        bg: "#fff7ed",
        upiScheme: "upi://pay",
    },
    {
        id: "Bank Transfer",
        name: "Bank Account",
        tag: "NEFT / IMPS / RTGS",
        accent: "#0f766e",
        bg: "#f0fdfa",
        upiScheme: null,
    },
];

export function PaymentBrandLogo({ method, size = 34 }) {
    const key = (method || "").toLowerCase();

    if (key.includes("google") || key.includes("gpay")) {
        return (
            <svg width={size} height={size} viewBox="0 0 48 48" fill="none">
                <rect width="48" height="48" rx="12" fill="#EFF6FF" />
                <path
                    d="M24.2 21.8V26.4H30.7C30.4 27.9 29.5 29.2 28.2 30L32.1 33C34.4 30.9 35.7 27.8 35.7 24.1C35.7 23.3 35.6 22.5 35.5 21.8H24.2Z"
                    fill="#4285F4"
                />
                <path
                    d="M16.9 28.4L16 29.1L12.9 31.5C14.9 35.4 19.1 38 24 38C27.6 38 30.7 36.8 32.9 34.7L28.9 31.6C27.7 32.4 26 32.9 24 32.9C20.5 32.9 17.6 30.6 16.5 27.4L16.9 28.4Z"
                    fill="#34A853"
                />
                <path
                    d="M12.9 16.5C12.1 18.2 11.6 20 11.6 22C11.6 24 12.1 25.8 12.9 27.5C12.9 27.5 16.5 24.7 16.5 24.7C16.2 23.9 16.1 23 16.1 22C16.1 21 16.2 20.1 16.5 19.3L12.9 16.5Z"
                    fill="#FBBC05"
                />
                <path
                    d="M24 11.1C26.1 11.1 28 11.8 29.5 13.2L33.1 9.6C30.7 7.4 27.6 6 24 6C19.1 6 14.9 8.6 12.9 12.5L16.5 15.3C17.6 12.1 20.5 11.1 24 11.1Z"
                    fill="#EA4335"
                />
            </svg>
        );
    }

    if (key.includes("phonepe")) {
        return (
            <svg width={size} height={size} viewBox="0 0 48 48" fill="none">
                <rect width="48" height="48" rx="12" fill="#5F259F" />
                <text
                    x="24"
                    y="31"
                    textAnchor="middle"
                    fill="#FFFFFF"
                    fontSize="22"
                    fontWeight="800"
                    fontFamily="sans-serif"
                >
                    पे
                </text>
            </svg>
        );
    }

    if (key.includes("paytm")) {
        return (
            <svg width={size} height={size} viewBox="0 0 48 48" fill="none">
                <rect width="48" height="48" rx="12" fill="#E0F7FA" />
                <text
                    x="24"
                    y="23"
                    textAnchor="middle"
                    fill="#002970"
                    fontSize="11"
                    fontWeight="900"
                    fontFamily="sans-serif"
                >
                    Pay
                </text>
                <text
                    x="24"
                    y="35"
                    textAnchor="middle"
                    fill="#00BAF2"
                    fontSize="12"
                    fontWeight="900"
                    fontFamily="sans-serif"
                >
                    tm
                </text>
            </svg>
        );
    }

    if (key.includes("navi")) {
        return (
            <svg width={size} height={size} viewBox="0 0 48 48" fill="none">
                <rect width="48" height="48" rx="12" fill="#064E3B" />
                <text
                    x="24"
                    y="29"
                    textAnchor="middle"
                    fill="#34D399"
                    fontSize="14"
                    fontWeight="800"
                    fontFamily="sans-serif"
                >
                    navi
                </text>
            </svg>
        );
    }

    if (key.includes("bhim")) {
        return (
            <svg width={size} height={size} viewBox="0 0 48 48" fill="none">
                <rect width="48" height="48" rx="12" fill="#FFF7ED" />
                <polygon points="21,10 31,24 21,38 24,24" fill="#F37021" />
                <polygon points="26,10 36,24 26,38 29,24" fill="#008C45" />
            </svg>
        );
    }

    // Bank Account Transfer (NEFT / IMPS / RTGS)
    return (
        <svg width={size} height={size} viewBox="0 0 48 48" fill="none">
            <rect width="48" height="48" rx="12" fill="#CCFBF1" />
            <path d="M24 11L10 18H38L24 11Z" fill="#0F766E" />
            <rect x="14" y="20" width="4" height="12" fill="#0F766E" />
            <rect x="22" y="20" width="4" height="12" fill="#0F766E" />
            <rect x="30" y="20" width="4" height="12" fill="#0F766E" />
            <rect x="10" y="34" width="28" height="4" rx="1" fill="#0F766E" />
        </svg>
    );
}