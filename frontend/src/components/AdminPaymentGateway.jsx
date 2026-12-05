import React, { useState, useEffect } from "react";

function AdminPaymentGateway() {
    const [config, setConfig] = useState(null);
    const [qrFile, setQrFile] = useState(null);
    const [saving, setSaving] = useState(false);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");

    const loadConfig = async () => {
        try {
            const res = await fetch("/api/admin/payment-config", { credentials: "include" });
            if (!res.ok) throw new Error("Failed to load payment gateway config");
            const data = await res.json();
            setConfig(data);
        } catch (err) {
            setError(err.message);
        }
    };

    useEffect(() => {
        loadConfig();
    }, []);

    const handleSaveDetails = async (e) => {
        e.preventDefault();
        setSaving(true);
        setError("");
        setMessage("");
        try {
            const res = await fetch("/api/admin/payment-config", {
                method: "PUT",
                credentials: "include",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(config),
            });
            const data = await res.json();
            if (!res.ok) throw new Error(data.message || "Update failed");
            setConfig(data);
            setMessage("UPI & Bank Account details updated successfully!");
        } catch (err) {
            setError(err.message);
        } finally {
            setSaving(false);
        }
    };

    const handleUploadQr = async (e) => {
        e.preventDefault();
        if (!qrFile) return;
        setSaving(true);
        setError("");
        setMessage("");
        try {
            const formData = new FormData();
            formData.append("file", qrFile);
            const res = await fetch("/api/admin/payment-config/qr-code", {
                method: "POST",
                credentials: "include",
                body: formData,
            });
            const data = await res.json();
            if (!res.ok) throw new Error(data.message || "QR upload failed");
            setConfig(data);
            setQrFile(null);
            setMessage("New QR code uploaded! All students will see this QR immediately.");
        } catch (err) {
            setError(err.message);
        } finally {
            setSaving(false);
        }
    };

    if (!config) return <div style={{ padding: "20px" }}>Loading Payment Gateway Settings...</div>;

    return (
        <div style={{ padding: "20px", maxWidth: "900px" }}>
            <h2>💳 School Payment Gateway & QR Code Settings</h2>
            <p style={{ color: "#64748b" }}>
                Upload or replace your UPI QR code image and bank transfer details anytime.
            </p>

            {error && (
                <div
                    style={{
                        background: "#fee2e2",
                        color: "#b91c1c",
                        padding: "10px",
                        borderRadius: "8px",
                        marginBottom: "12px",
                    }}
                >
                    {error}
                </div>
            )}
            {message && (
                <div
                    style={{
                        background: "#dcfce7",
                        color: "#15803d",
                        padding: "10px",
                        borderRadius: "8px",
                        marginBottom: "12px",
                    }}
                >
                    {message}
                </div>
            )}

            <div style={{ display: "grid", gridTemplateColumns: "1fr 1.4fr", gap: "20px" }}>
                {/* QR Upload Card */}
                <form
                    onSubmit={handleUploadQr}
                    style={{
                        background: "#fff",
                        padding: "20px",
                        borderRadius: "12px",
                        border: "1px solid #e2e8f0",
                        textAlign: "center",
                    }}
                >
                    <h3>Active Payment QR Code</h3>
                    {config.hasQrImage && config.qrImageUrl ? (
                        <img
                            src={config.qrImageUrl}
                            alt="Active School QR"
                            style={{
                                width: "200px",
                                height: "200px",
                                objectFit: "contain",
                                border: "1px solid #cbd5e1",
                                borderRadius: "10px",
                                margin: "10px auto",
                            }}
                        />
                    ) : (
                        <p style={{ color: "#64748b", padding: "40px 0" }}>No QR uploaded yet</p>
                    )}

                    <input
                        type="file"
                        accept="image/png,image/jpeg,image/webp"
                        onChange={(e) => setQrFile(e.target.files?.[0] || null)}
                        style={{ marginTop: "10px", display: "block", width: "100%" }}
                    />

                    <button
                        type="submit"
                        disabled={!qrFile || saving}
                        style={{
                            marginTop: "12px",
                            width: "100%",
                            padding: "10px",
                            background: "#1d4ed8",
                            color: "#fff",
                            border: "none",
                            borderRadius: "8px",
                            fontWeight: 700,
                            cursor: "pointer",
                        }}
                    >
                        {saving ? "Uploading..." : "Upload / Replace QR Code"}
                    </button>
                </form>

                {/* UPI & Bank Details Card */}
                <form
                    onSubmit={handleSaveDetails}
                    style={{
                        background: "#fff",
                        padding: "20px",
                        borderRadius: "12px",
                        border: "1px solid #e2e8f0",
                        display: "grid",
                        gap: "10px",
                    }}
                >
                    <h3>UPI & Bank Account Configuration</h3>
                    <input
                        placeholder="Payee Name"
                        value={config.payeeName || ""}
                        onChange={(e) => setConfig({ ...config, payeeName: e.target.value })}
                        required
                    />
                    <input
                        placeholder="UPI ID (e.g. name@okicici)"
                        value={config.upiId || ""}
                        onChange={(e) => setConfig({ ...config, upiId: e.target.value })}
                        required
                    />
                    <input
                        placeholder="Bank Name"
                        value={config.bankName || ""}
                        onChange={(e) => setConfig({ ...config, bankName: e.target.value })}
                    />
                    <input
                        placeholder="Account Holder Name"
                        value={config.accountHolderName || ""}
                        onChange={(e) =>
                            setConfig({ ...config, accountHolderName: e.target.value })
                        }
                    />
                    <input
                        placeholder="Account Number"
                        value={config.accountNumber || ""}
                        onChange={(e) => setConfig({ ...config, accountNumber: e.target.value })}
                    />
                    <input
                        placeholder="IFSC Code"
                        value={config.ifscCode || ""}
                        onChange={(e) => setConfig({ ...config, ifscCode: e.target.value })}
                    />
                    <input
                        placeholder="Branch Name"
                        value={config.branchName || ""}
                        onChange={(e) => setConfig({ ...config, branchName: e.target.value })}
                    />
                    <textarea
                        rows="2"
                        placeholder="Payment Instructions"
                        value={config.instructions || ""}
                        onChange={(e) => setConfig({ ...config, instructions: e.target.value })}
                    />

                    <button
                        type="submit"
                        disabled={saving}
                        style={{
                            padding: "10px",
                            background: "#16a34a",
                            color: "#fff",
                            border: "none",
                            borderRadius: "8px",
                            fontWeight: 700,
                            cursor: "pointer",
                        }}
                    >
                        Save Payment Settings
                    </button>
                </form>
            </div>
        </div>
    );
}

export default AdminPaymentGateway;