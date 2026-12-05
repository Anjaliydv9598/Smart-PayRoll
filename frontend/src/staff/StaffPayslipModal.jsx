import React from 'react';

function StaffPayslipModal({ payslip, onClose }) {
    if (!payslip) return null;

    const basic = Number(payslip.basicSalary || 0);
    const hra = Number(payslip.hra || 0);
    const allowances = Number(payslip.allowances || 0);
    const deductions = Number(payslip.deductions || 0);
    const net = Number(payslip.netSalary || basic + hra + allowances - deductions);

    return (
        <div className="staff-modal-backdrop" role="dialog" aria-modal="true">
            <style>{`
                @media print {
                    body * { visibility: hidden !important; }
                    #printable-staff-payslip, #printable-staff-payslip * {
                        visibility: visible !important;
                    }
                    #printable-staff-payslip {
                        position: fixed !important;
                        left: 0 !important;
                        top: 0 !important;
                        width: 100% !important;
                        max-width: 100% !important;
                        box-shadow: none !important;
                        border: 1px solid #cbd5e1 !important;
                        padding: 20px !important;
                    }
                    .no-print-actions { display: none !important; }
                }
            `}</style>

            <div id="printable-staff-payslip" className="staff-modal-card staff-payslip-card">
                <div className="payslip-header">
                    <div className="payslip-brand">
                        <img
                            src="/images/rms-world-school-shield.png"
                            alt="RMS World School"
                            onError={(e) => {
                                e.currentTarget.style.display = 'none';
                            }}
                        />
                        <div>
                            <h2>{payslip.schoolName || 'RMS WORLD SCHOOL'}</h2>
                            <p>{payslip.schoolAddress || 'Sector 37, Faridabad, Haryana, India'}</p>
                        </div>
                    </div>
                    <div className="payslip-meta">
                        <span className="staff-badge badge-success">{payslip.status || 'PAID'}</span>
                        <div className="payslip-receipt-no">{payslip.receiptNumber}</div>
                    </div>
                </div>

                <div className="payslip-banner">
                    <strong>OFFICIAL SALARY PAYSLIP RECEIPT — {payslip.payMonth}</strong>
                    <span>Payment Date: {payslip.paymentDate}</span>
                </div>

                <div className="payslip-info-grid">
                    <div>
                        <span>Employee Name:</span>
                        <strong>{payslip.staffName}</strong>
                    </div>
                    <div>
                        <span>Employee ID:</span>
                        <strong>{payslip.empId}</strong>
                    </div>
                    <div>
                        <span>Role / Designation:</span>
                        <strong>{payslip.designation || payslip.department || 'Staff'}</strong>
                    </div>
                    <div>
                        <span>Department:</span>
                        <strong>{payslip.department || 'Academics'}</strong>
                    </div>
                    <div>
                        <span>Payment Mode:</span>
                        <strong>{payslip.paymentMode || 'Direct Bank Transfer (NEFT)'}</strong>
                    </div>
                    <div>
                        <span>Transaction Ref:</span>
                        <strong className="text-primary">{payslip.transactionRef || 'N/A'}</strong>
                    </div>
                </div>

                <table className="payslip-table">
                    <thead>
                        <tr>
                            <th>Salary Component</th>
                            <th className="text-right">Amount (₹)</th>
                        </tr>
                    </thead>
                    <tbody>
                        <tr>
                            <td>Basic Salary</td>
                            <td className="text-right">₹{basic.toLocaleString('en-IN')}</td>
                        </tr>
                        {hra > 0 && (
                            <tr>
                                <td>House Rent Allowance (HRA)</td>
                                <td className="text-right text-success">
                                    + ₹{hra.toLocaleString('en-IN')}
                                </td>
                            </tr>
                        )}
                        <tr>
                            <td>Other Allowances & Incentives</td>
                            <td className="text-right text-success">
                                + ₹{allowances.toLocaleString('en-IN')}
                            </td>
                        </tr>
                        <tr>
                            <td>Tax / PF Deductions</td>
                            <td className="text-right text-danger">
                                - ₹{deductions.toLocaleString('en-IN')}
                            </td>
                        </tr>
                        <tr className="payslip-net-row">
                            <td>Net Salary Credited</td>
                            <td className="text-right">₹{net.toLocaleString('en-IN')}</td>
                        </tr>
                    </tbody>
                </table>

                <p className="payslip-footnote">
                    This is a computer-generated salary payslip receipt issued by RMS World School Payroll System.
                </p>

                <div className="staff-modal-actions no-print-actions">
                    <button type="button" className="btn-staff-secondary" onClick={onClose}>
                        Close
                    </button>
                    <button
                        type="button"
                        className="btn-staff-primary"
                        onClick={() => window.print()}
                    >
                        Download / Print PDF Receipt
                    </button>
                </div>
            </div>
        </div>
    );
}

export default StaffPayslipModal;
