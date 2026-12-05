import React, { useState, useEffect } from "react";
import { studentApi } from "../services/studentApi";
import { PAYMENT_METHODS, PaymentBrandLogo } from "./PaymentBrandLogos";

function StudentPayFeeModal({ feeData, studentInfo, onClose, onPaymentSuccess }) {
    const [config, setConfig] = useState(null);
    const [loadingConfig, setLoadingConfig] = useState(true);
    const [submitting, setSubmitting] = useState(false);
    const [error, setError] = useState("");
    const [copiedText, setCopiedText] = useState("");

    const unpaidHeads = (feeData?.feeDetails || []).filter(
        (item) => Number(item.pendingAmount) > 0
    );

    const [selectedAllocationId, setSelectedAllocationId] = useState(() =>
        unpaidHeads.length > 0 ? String(unpaidHeads[0].id) : "0"
    );
    const [amount, setAmount] = useState(() =>
        unpaidHeads.length > 0
            ? String(unpaidHeads[0].pendingAmount)
            : String(feeData?.pendingAmount || "")
    );
    const [selectedApp, setSelectedApp] = useState("Google Pay");
    const [transactionReference, setTransactionReference] = useState("");
    const [payerDetail, setPayerDetail] = useState("");
    const [remarks, setRemarks] = useState("");

    useEffect(() => {
        studentApi
            .getPaymentConfig()
            .then((data) => setConfig(data))
            .catch((err) => setError(err.message || "Failed to load payment QR configuration."))
            .finally(() => setLoadingConfig(false));
    }, []);

    const handleFeeHeadChange = (val) => {
        setSelectedAllocationId(val);
        if (val === "0") {
            setAmount(String(feeData?.pendingAmount || ""));
        } else {
            const found = unpaidHeads.find((h) => String(h.id) === val);
            if (found) setAmount(String(found.pendingAmount));
        }
    };

    const handleCopy = (label, value) => {
        if (!value) return;
        navigator.clipboard?.writeText(value);
        setCopiedText(label);
        setTimeout(() => setCopiedText(""), 2000);
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");

        const numericAmount = parseFloat(amount);
        if (!numericAmount || numericAmount <= 0) {
            setError("Please enter a valid payment amount.");
            return;
        }
        if (!transactionReference.trim() || transactionReference.trim().length < 6) {
            setError("Please enter the valid 12-digit UTR / Bank Reference number.");
            return;
        }

        setSubmitting(true);
        try {
            const receipt = await studentApi.submitFeePayment({
                feeAllocationId: selectedAllocationId === "0" ? null : Number(selectedAllocationId),
                amount: numericAmount,
                paymentApp: selectedApp,
                transactionReference: transactionReference.trim(),
                payerDetail: payerDetail.trim() || null,
                remarks: remarks.trim() || null,
            });
            onPaymentSuccess(receipt);
        } catch (err) {
            setError(err.message || "Unable to record payment.");
        } finally {
            setSubmitting(false);
        }
    };

    const upiDeepLink = config
        ? `upi://pay?pa=${encodeURIComponent(config.upiId)}&pn=${encodeURIComponent(
            config.payeeName
        )}&am=${encodeURIComponent(amount || "0")}&cu=INR&tn=${encodeURIComponent(
            `Fee ${studentInfo?.admissionNumber || ""}`
        )}`
        : "#";

    const isBankMethod = selectedApp === "Bank Transfer";

    return (
        <div
            style={{
                position: "fixed",
                inset: 0,
                background: "rgba(15, 23, 42, 0.65)",
                display: "flex",
                alignItems: "center",
                justifyContent: "center",
                zIndex: 1050,
                padding: "16px",
            }}
        >
            <div
                style={{
                    background: "#ffffff",
                    borderRadius: "18px",
                    maxWidth: "880px",
                    width: "100%",
                    maxHeight: "92vh",
                    overflowY: "auto",
                    padding: "24px",
                    boxShadow: "0 25px 50px -12px rgba(0, 0, 0, 0.35)",
                }}
            >
                {/* Modal Header */}
                <div
                    style={{
                        display: "flex",
                        justifyContent: "space-between",
                        alignItems: "center",
                        borderBottom: "1px solid #e2e8f0",
                        paddingBottom: "14px",
                        marginBottom: "18px",
                    }}
                >
                    <div>
                        <h2 style={{ margin: 0, fontSize: "20px", color: "#0f172a" }}>
                            💳 Pay School Fees Online
                        </h2>
                        <p style={{ margin: "3px 0 0", fontSize: "13px", color: "#64748b" }}>
                            Pending Session Balance:{" "}
                            <strong style={{ color: "#dc2626" }}>
                                ₹{Number(feeData?.pendingAmount ?? 0).toLocaleString("en-IN")}
                            </strong>
                        </p>
                    </div>
                    <button
                        type="button"
                        onClick={onClose}
                        style={{
                            border: "none",
                            background: "#f1f5f9",
                            borderRadius: "8px",
                            width: "34px",
                            height: "34px",
                            cursor: "pointer",
                            fontSize: "16px",
                            fontWeight: 700,
                        }}
                    >
                        ✕
                    </button>
                </div>

                {error && (
                    <div
                        style={{
                            background: "#fee2e2",
                            color: "#b91c1c",
                            padding: "10px 14px",
                            borderRadius: "8px",
                            fontSize: "13px",
                            marginBottom: "14px",
                            fontWeight: 600,
                        }}
                    >
                        {error}
                    </div>
                )}

                {copiedText && (
                    <div
                        style={{
                            background: "#dcfce7",
                            color: "#15803d",
                            padding: "8px 14px",
                            borderRadius: "8px",
                            fontSize: "13px",
                            marginBottom: "14px",
                            fontWeight: 600,
                        }}
                    >
                        ✓ {copiedText} copied to clipboard!
                    </div>
                )}

                <div
                    style={{
                        display: "grid",
                        gridTemplateColumns: "repeat(auto-fit, minmax(320px, 1fr))",
                        gap: "22px",
                    }}
                >
                    {/* LEFT COLUMN: QR CODE & BANK TRANSFER DETAILS */}
                    <div
                        style={{
                            background: "#f8fafc",
                            border: "1px solid #e2e8f0",
                            borderRadius: "14px",
                            padding: "18px",
                            textAlign: "center",
                        }}
                    >
                        <div
                            style={{
                                fontSize: "13px",
                                fontWeight: 700,
                                color: "#1e3a8a",
                                marginBottom: "8px",
                            }}
                        >
                            {isBankMethod
                                ? "🏦 Official School Bank Account (NEFT / IMPS / RTGS)"
                                : "📲 Scan QR Code with Any UPI App"}
                        </div>

                        {loadingConfig ? (
                            <p style={{ color: "#64748b", padding: "30px 0" }}>
                                Loading payment details...
                            </p>
                        ) : !isBankMethod ? (
                            <>
                                {/* Admin's Uploaded Dynamic QR Code */}
                                <div
                                    style={{
                                        background: "#ffffff",
                                        padding: "12px",
                                        borderRadius: "12px",
                                        border: "2px solid #cbd5e1",
                                        display: "inline-block",
                                        marginBottom: "12px",
                                    }}
                                >
                                    {config?.hasQrImage && config?.qrImageUrl ? (
                                        <img
                                            src={config.qrImageUrl}
                                            alt="School Payment QR Code"
                                            style={{
                                                width: "210px",
                                                height: "210px",
                                                objectFit: "contain",
                                                display: "block",
                                            }}
                                        />
                                    ) : (
                                        <div
                                            style={{
                                                width: "210px",
                                                height: "210px",
                                                display: "flex",
                                                flexDirection: "column",
                                                alignItems: "center",
                                                justifyContent: "center",
                                                background: "#f1f5f9",
                                                color: "#475569",
                                                fontSize: "12px",
                                                padding: "12px",
                                            }}
                                        >
                                            <strong style={{ fontSize: "14px", marginBottom: "6px" }}>
                                                UPI ID Payment Ready
                                            </strong>
                                            <span>Pay directly to the UPI ID below</span>
                                        </div>
                                    )}
                                </div>

                                <div style={{ fontWeight: 700, fontSize: "15px", color: "#0f172a" }}>
                                    {config?.payeeName}
                                </div>

                                <div
                                    style={{
                                        display: "flex",
                                        alignItems: "center",
                                        justifyContent: "center",
                                        gap: "8px",
                                        marginTop: "6px",
                                    }}
                                >
                                    <code
                                        style={{
                                            background: "#e2e8f0",
                                            padding: "4px 10px",
                                            borderRadius: "6px",
                                            fontSize: "13px",
                                            fontWeight: 700,
                                        }}
                                    >
                                        {config?.upiId}
                                    </code>
                                    <button
                                        type="button"
                                        onClick={() => handleCopy("UPI ID", config?.upiId)}
                                        style={{
                                            border: "none",
                                            background: "#1d4ed8",
                                            color: "#fff",
                                            padding: "5px 10px",
                                            borderRadius: "6px",
                                            fontSize: "12px",
                                            cursor: "pointer",
                                        }}
                                    >
                                        Copy
                                    </button>
                                </div>

                                {/* Mobile UPI App Direct Launch Link */}
                                <div style={{ marginTop: "12px" }}>
                                    <a
                                        href={upiDeepLink}
                                        style={{
                                            display: "inline-block",
                                            background: "#0f172a",
                                            color: "#ffffff",
                                            padding: "8px 14px",
                                            borderRadius: "8px",
                                            fontSize: "12px",
                                            fontWeight: 600,
                                            textDecoration: "none",
                                        }}
                                    >
                                        Open in {selectedApp} App (Mobile) ↗
                                    </a>
                                </div>
                            </>
                        ) : (
                            /* Bank Account Transfer Card */
                            <div
                                style={{
                                    background: "#ffffff",
                                    border: "1px solid #cbd5e1",
                                    borderRadius: "12px",
                                    padding: "16px",
                                    textAlign: "left",
                                    fontSize: "13px",
                                    display: "grid",
                                    gap: "10px",
                                }}
                            >
                                <div>
                                    <span style={{ color: "#64748b" }}>Account Holder:</span>
                                    <div style={{ fontWeight: 700 }}>{config?.accountHolderName}</div>
                                </div>
                                <div>
                                    <span style={{ color: "#64748b" }}>Bank & Branch:</span>
                                    <div style={{ fontWeight: 700 }}>
                                        {config?.bankName} ({config?.branchName})
                                    </div>
                                </div>
                                <div
                                    style={{
                                        display: "flex",
                                        justifyContent: "space-between",
                                        alignItems: "center",
                                    }}
                                >
                                    <div>
                                        <span style={{ color: "#64748b" }}>Account Number:</span>
                                        <div style={{ fontWeight: 700, fontSize: "15px" }}>
                                            {config?.accountNumber}
                                        </div>
                                    </div>
                                    <button
                                        type="button"
                                        onClick={() =>
                                            handleCopy("Account Number", config?.accountNumber)
                                        }
                                        style={{
                                            border: "none",
                                            background: "#0f766e",
                                            color: "#fff",
                                            padding: "5px 10px",
                                            borderRadius: "6px",
                                            fontSize: "12px",
                                            cursor: "pointer",
                                        }}
                                    >
                                        Copy
                                    </button>
                                </div>
                                <div
                                    style={{
                                        display: "flex",
                                        justifyContent: "space-between",
                                        alignItems: "center",
                                    }}
                                >
                                    <div>
                                        <span style={{ color: "#64748b" }}>IFSC Code:</span>
                                        <div style={{ fontWeight: 700, fontSize: "15px" }}>
                                            {config?.ifscCode}
                                        </div>
                                    </div>
                                    <button
                                        type="button"
                                        onClick={() => handleCopy("IFSC Code", config?.ifscCode)}
                                        style={{
                                            border: "none",
                                            background: "#0f766e",
                                            color: "#fff",
                                            padding: "5px 10px",
                                            borderRadius: "6px",
                                            fontSize: "12px",
                                            cursor: "pointer",
                                        }}
                                    >
                                        Copy
                                    </button>
                                </div>
                            </div>
                        )}

                        <p
                            style={{
                                fontSize: "12px",
                                color: "#475569",
                                marginTop: "12px",
                                lineHeight: 1.45,
                            }}
                        >
                            {config?.instructions}
                        </p>
                    </div>

                    {/* RIGHT COLUMN: PAYMENT METHOD LOGOS & UTR CONFIRMATION */}
                    <form onSubmit={handleSubmit}>
                        <div style={{ marginBottom: "14px" }}>
                            <label
                                style={{
                                    display: "block",
                                    fontSize: "13px",
                                    fontWeight: 700,
                                    marginBottom: "8px",
                                }}
                            >
                                1. Choose Payment App / Bank Method
                            </label>
                            <div
                                style={{
                                    display: "grid",
                                    gridTemplateColumns: "repeat(2, 1fr)",
                                    gap: "8px",
                                }}
                            >
                                {PAYMENT_METHODS.map((pm) => {
                                    const active = selectedApp === pm.id;
                                    return (
                                        <button
                                            key={pm.id}
                                            type="button"
                                            onClick={() => setSelectedApp(pm.id)}
                                            style={{
                                                display: "flex",
                                                alignItems: "center",
                                                gap: "10px",
                                                padding: "9px 10px",
                                                borderRadius: "10px",
                                                border: active
                                                    ? `2px solid ${pm.accent}`
                                                    : "1px solid #cbd5e1",
                                                background: active ? pm.bg : "#ffffff",
                                                cursor: "pointer",
                                                textAlign: "left",
                                            }}
                                        >
                                            <PaymentBrandLogo method={pm.id} size={30} />
                                            <div>
                                                <div
                                                    style={{
                                                        fontSize: "13px",
                                                        fontWeight: 700,
                                                        color: "#0f172a",
                                                    }}
                                                >
                                                    {pm.name}
                                                </div>
                                                <div
                                                    style={{
                                                        fontSize: "10px",
                                                        color: "#64748b",
                                                    }}
                                                >
                                                    {pm.tag}
                                                </div>
                                            </div>
                                        </button>
                                    );
                                })}
                            </div>
                        </div>

                        <div
                            style={{
                                display: "grid",
                                gridTemplateColumns: "1fr 1fr",
                                gap: "10px",
                                marginBottom: "12px",
                            }}
                        >
                            <div>
                                <label
                                    style={{
                                        display: "block",
                                        fontSize: "12px",
                                        fontWeight: 700,
                                        marginBottom: "4px",
                                    }}
                                >
                                    2. Select Fee Head
                                </label>
                                <select
                                    value={selectedAllocationId}
                                    onChange={(e) => handleFeeHeadChange(e.target.value)}
                                    style={{
                                        width: "100%",
                                        padding: "9px",
                                        borderRadius: "8px",
                                        border: "1px solid #cbd5e1",
                                        fontSize: "13px",
                                    }}
                                >
                                    {unpaidHeads.map((h) => (
                                        <option key={h.id} value={h.id}>
                                            {h.feeType} (Due: ₹{h.pendingAmount})
                                        </option>
                                    ))}
                                    <option value="0">
                                        Pay Full Pending (₹{feeData?.pendingAmount})
                                    </option>
                                </select>
                            </div>

                            <div>
                                <label
                                    style={{
                                        display: "block",
                                        fontSize: "12px",
                                        fontWeight: 700,
                                        marginBottom: "4px",
                                    }}
                                >
                                    3. Amount Paid (₹)
                                </label>
                                <input
                                    type="number"
                                    step="0.01"
                                    min="1"
                                    max={feeData?.pendingAmount}
                                    required
                                    value={amount}
                                    onChange={(e) => setAmount(e.target.value)}
                                    style={{
                                        width: "100%",
                                        padding: "9px",
                                        borderRadius: "8px",
                                        border: "1px solid #cbd5e1",
                                        fontSize: "13px",
                                        fontWeight: 700,
                                    }}
                                />
                            </div>
                        </div>

                        <div style={{ marginBottom: "12px" }}>
                            <label
                                style={{
                                    display: "block",
                                    fontSize: "12px",
                                    fontWeight: 700,
                                    marginBottom: "4px",
                                }}
                            >
                                4. UTR / UPI Transaction Reference ID *
                            </label>
                            <input
                                type="text"
                                placeholder="e.g. 433819284756 (12-digit UTR)"
                                required
                                value={transactionReference}
                                onChange={(e) => setTransactionReference(e.target.value)}
                                style={{
                                    width: "100%",
                                    padding: "10px",
                                    borderRadius: "8px",
                                    border: "1px solid #cbd5e1",
                                    fontSize: "13px",
                                }}
                            />
                        </div>

                        <div style={{ marginBottom: "14px" }}>
                            <label
                                style={{
                                    display: "block",
                                    fontSize: "12px",
                                    fontWeight: 700,
                                    marginBottom: "4px",
                                }}
                            >
                                Payer UPI ID / Sender Account Name (Optional)
                            </label>
                            <input
                                type="text"
                                placeholder="e.g. rajesh.sharma@okicici"
                                value={payerDetail}
                                onChange={(e) => setPayerDetail(e.target.value)}
                                style={{
                                    width: "100%",
                                    padding: "9px",
                                    borderRadius: "8px",
                                    border: "1px solid #cbd5e1",
                                    fontSize: "13px",
                                }}
                            />
                        </div>

                        <button
                            type="submit"
                            disabled={submitting}
                            style={{
                                width: "100%",
                                padding: "12px",
                                borderRadius: "10px",
                                border: "none",
                                background: "linear-gradient(135deg, #16a34a, #15803d)",
                                color: "#ffffff",
                                fontSize: "14px",
                                fontWeight: 700,
                                cursor: "pointer",
                            }}
                        >
                            {submitting
                                ? "Generating Official Receipt..."
                                : "Confirm Payment & Generate Receipt →"}
                        </button>
                    </form>
                </div>
            </div>
        </div>
    );
}

export default StudentPayFeeModal;