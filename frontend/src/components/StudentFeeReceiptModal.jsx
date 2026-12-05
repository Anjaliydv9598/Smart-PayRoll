import React from "react";
import { PaymentBrandLogo } from "./PaymentBrandLogos";

function StudentFeeReceiptModal({ receipt, onClose }) {
    if (!receipt) return null;

    const handlePrint = () => {
        window.print();
    };

    const isVerified = receipt.status === "PAID & VERIFIED";

    return (
        <div
            style={{
                position: "fixed",
                inset: 0,
                background: "rgba(15, 23, 42, 0.65)",
                display: "flex",
                alignItems: "center",
                justifyContent: "center",
                zIndex: 1100,
                padding: "16px",
            }}
        >
            <style>{`
                @media print {
                    body * { visibility: hidden; }
                    #rms-printable-receipt, #rms-printable-receipt * {
                        visibility: visible;
                    }
                    #rms-printable-receipt {
                        position: fixed;
                        left: 0;
                        top: 0;
                        width: 100%;
                        box-shadow: none !important;
                        border: 1px solid #cbd5e1 !important;
                    }
                    .no-print-receipt-btn { display: none !important; }
                }
            `}</style>

            <div
                id="rms-printable-receipt"
                style={{
                    background: "#ffffff",
                    borderRadius: "16px",
                    maxWidth: "680px",
                    width: "100%",
                    maxHeight: "92vh",
                    overflowY: "auto",
                    boxShadow: "0 25px 50px -12px rgba(0, 0, 0, 0.35)",
                    border: "1px solid #e2e8f0",
                    padding: "28px",
                    color: "#0f172a",
                }}
            >
                {/* Top Header */}
                <div
                    style={{
                        display: "flex",
                        justifyContent: "space-between",
                        alignItems: "center",
                        borderBottom: "2px solid #1e3a8a",
                        paddingBottom: "16px",
                        marginBottom: "18px",
                    }}
                >
                    <div style={{ display: "flex", alignItems: "center", gap: "12px" }}>
                        <div
                            style={{
                                width: "48px",
                                height: "48px",
                                borderRadius: "12px",
                                background: "linear-gradient(135deg, #1d4ed8, #1e3a8a)",
                                color: "#fff",
                                fontWeight: 800,
                                display: "flex",
                                alignItems: "center",
                                justifyContent: "center",
                                fontSize: "16px",
                            }}
                        >
                            RMS
                        </div>
                        <div>
                            <h2 style={{ margin: 0, fontSize: "20px", color: "#1e3a8a" }}>
                                {receipt.schoolName || "RMS WORLD SCHOOL"}
                            </h2>
                            <p style={{ margin: "2px 0 0", fontSize: "12px", color: "#64748b" }}>
                                {receipt.schoolAddress || "Sector 37, Faridabad, Haryana, India"}
                            </p>
                        </div>
                    </div>

                    <div style={{ textAlign: "right" }}>
                        <span
                            style={{
                                display: "inline-block",
                                background: isVerified ? "#dcfce7" : "#fef3c7",
                                color: isVerified ? "#15803d" : "#b45309",
                                padding: "4px 12px",
                                borderRadius: "999px",
                                fontSize: "12px",
                                fontWeight: 700,
                            }}
                        >
                            {receipt.status}
                        </span>
                        <div style={{ marginTop: "6px", fontSize: "13px", fontWeight: 700 }}>
                            {receipt.receiptNumber}
                        </div>
                    </div>
                </div>

                {/* Title Banner */}
                <div
                    style={{
                        background: "#f8fafc",
                        border: "1px solid #e2e8f0",
                        borderRadius: "10px",
                        padding: "10px 14px",
                        display: "flex",
                        justifyContent: "space-between",
                        alignItems: "center",
                        marginBottom: "18px",
                        fontSize: "13px",
                    }}
                >
                    <strong>OFFICIAL STUDENT FEE RECEIPT</strong>
                    <span style={{ color: "#475569" }}>Date: {receipt.paymentDate}</span>
                </div>

                {/* Student & Transaction Metadata Grid */}
                <div
                    style={{
                        display: "grid",
                        gridTemplateColumns: "1fr 1fr",
                        gap: "12px",
                        fontSize: "13px",
                        marginBottom: "20px",
                    }}
                >
                    <div>
                        <span style={{ color: "#64748b" }}>Student Name:</span>{" "}
                        <strong>{receipt.studentName}</strong>
                    </div>
                    <div>
                        <span style={{ color: "#64748b" }}>Admission No:</span>{" "}
                        <strong>{receipt.admissionNumber}</strong>
                    </div>
                    <div>
                        <span style={{ color: "#64748b" }}>Class & Section:</span>{" "}
                        <strong>
                            {receipt.studentClass} - {receipt.section} (Roll: {receipt.rollNumber})
                        </strong>
                    </div>
                    <div>
                        <span style={{ color: "#64748b" }}>Academic Session:</span>{" "}
                        <strong>{receipt.academicSession}</strong>
                    </div>
                    <div>
                        <span style={{ color: "#64748b" }}>Father's Name:</span>{" "}
                        <strong>{receipt.fatherName}</strong>
                    </div>
                    <div>
                        <span style={{ color: "#64748b" }}>UTR / Ref Number:</span>{" "}
                        <strong style={{ color: "#1d4ed8" }}>{receipt.transactionReference}</strong>
                    </div>
                </div>

                {/* Payment Method Box */}
                <div
                    style={{
                        display: "flex",
                        alignItems: "center",
                        gap: "12px",
                        background: "#f1f5f9",
                        padding: "12px 14px",
                        borderRadius: "10px",
                        marginBottom: "18px",
                    }}
                >
                    <PaymentBrandLogo method={receipt.paymentApp} size={36} />
                    <div>
                        <div style={{ fontSize: "13px", fontWeight: 700 }}>
                            Paid via {receipt.paymentApp} ({receipt.paymentMode})
                        </div>
                        <div style={{ fontSize: "12px", color: "#475569" }}>
                            {receipt.payerDetail
                                ? `Payer Info: ${receipt.payerDetail} • `
                                : ""}
                            Recorded: {receipt.generatedTimestamp}
                        </div>
                    </div>
                </div>

                {/* Fee Breakdown Table */}
                <table
                    style={{
                        width: "100%",
                        borderCollapse: "collapse",
                        fontSize: "14px",
                        marginBottom: "18px",
                    }}
                >
                    <thead>
                    <tr style={{ background: "#1e3a8a", color: "#ffffff" }}>
                        <th style={{ textAlign: "left", padding: "10px 12px" }}>
                            Fee Description
                        </th>
                        <th style={{ textAlign: "right", padding: "10px 12px" }}>
                            Amount Paid
                        </th>
                    </tr>
                    </thead>
                    <tbody>
                    <tr style={{ borderBottom: "1px solid #e2e8f0" }}>
                        <td style={{ padding: "12px" }}>{receipt.feeType}</td>
                        <td
                            style={{
                                padding: "12px",
                                textAlign: "right",
                                fontWeight: 700,
                            }}
                        >
                            ₹{Number(receipt.amountPaid).toLocaleString("en-IN")}
                        </td>
                    </tr>
                    <tr style={{ background: "#f8fafc" }}>
                        <td style={{ padding: "10px 12px", color: "#475569" }}>
                            Remaining Session Fee Balance
                        </td>
                        <td
                            style={{
                                padding: "10px 12px",
                                textAlign: "right",
                                fontWeight: 700,
                                color:
                                    Number(receipt.remainingFeeBalance) > 0
                                        ? "#b45309"
                                        : "#15803d",
                            }}
                        >
                            ₹{Number(receipt.remainingFeeBalance).toLocaleString("en-IN")}
                        </td>
                    </tr>
                    </tbody>
                </table>

                {/* Footer & Signature */}
                <div
                    style={{
                        display: "flex",
                        justifyContent: "space-between",
                        alignItems: "flex-end",
                        borderTop: "1px dashed #cbd5e1",
                        paddingTop: "14px",
                        fontSize: "12px",
                        color: "#64748b",
                    }}
                >
                    <div>
                        <p style={{ margin: 0 }}>
                            This is a computer-generated receipt from RMS World School Portal.
                        </p>
                        {receipt.remarks && (
                            <p style={{ margin: "4px 0 0", color: "#334155" }}>
                                Note: {receipt.remarks}
                            </p>
                        )}
                    </div>
                    <div style={{ textAlign: "right" }}>
                        <strong style={{ color: "#1e3a8a" }}>Accounts Department</strong>
                        <div>RMS World School</div>
                    </div>
                </div>

                {/* Action Buttons */}
                <div
                    className="no-print-receipt-btn"
                    style={{
                        display: "flex",
                        justifyContent: "flex-end",
                        gap: "10px",
                        marginTop: "22px",
                    }}
                >
                    <button
                        type="button"
                        onClick={onClose}
                        style={{
                            padding: "10px 18px",
                            borderRadius: "8px",
                            border: "1px solid #cbd5e1",
                            background: "#ffffff",
                            cursor: "pointer",
                            fontWeight: 600,
                        }}
                    >
                        Close
                    </button>
                    <button
                        type="button"
                        onClick={handlePrint}
                        style={{
                            padding: "10px 20px",
                            borderRadius: "8px",
                            border: "none",
                            background: "#1d4ed8",
                            color: "#ffffff",
                            cursor: "pointer",
                            fontWeight: 600,
                        }}
                    >
                        🖨️ Print / Save PDF Receipt
                    </button>
                </div>
            </div>
        </div>
    );
}

export default StudentFeeReceiptModal;