import React, { useState } from 'react';
import { Download, FileText, FileSpreadsheet, ShieldCheck, CheckCircle2 } from 'lucide-react';
import { downloadReportFile, getReportDownloadUrl } from '../services/api';

export default function ReportsPanel({ accounts }) {
  const [selectedAccountId, setSelectedAccountId] = useState('');
  const [downloading, setDownloading] = useState('');

  React.useEffect(() => {
    if (accounts && accounts.length > 0 && !selectedAccountId) {
      setSelectedAccountId(accounts[0].id);
    }
  }, [accounts]);

  const handleDownload = async (reportType, format, filename) => {
    const key = `${reportType}_${format}`;
    setDownloading(key);
    try {
      let url = '';
      if (reportType === 'trial-balance') {
        url = getReportDownloadUrl('trial-balance', format);
      } else if (reportType === 'account-statement') {
        url = getReportDownloadUrl('account-statement', format, selectedAccountId);
      } else if (reportType === 'saga-audit') {
        url = getReportDownloadUrl('saga-audit', 'csv');
      }

      await downloadReportFile(url, filename);
    } catch (err) {
      alert('Error downloading report: ' + err.message);
    } finally {
      setDownloading('');
    }
  };

  const selectedAccount = accounts.find((a) => a.id === selectedAccountId);

  return (
    <div className="glass-card">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem' }}>
        <div>
          <h3>Financial Reports & Compliance Export Center</h3>
          <p style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
            Download PDF financial statements & CSV compliance audit logs
          </p>
        </div>
        <Download size={20} color="#34d399" />
      </div>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(300px, 1fr))', gap: '1.25rem' }}>
        {/* Trial Balance Download Card */}
        <div style={{ background: 'rgba(255, 255, 255, 0.02)', padding: '1.25rem', borderRadius: '12px', border: '1px solid var(--border-glass)' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginBottom: '0.75rem' }}>
            <FileText size={22} color="#60a5fa" />
            <div>
              <h4 style={{ fontSize: '0.95rem' }}>Trial Balance Statement</h4>
              <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Debits == Credits Zero Loss Audit Sheet</span>
            </div>
          </div>
          <p style={{ fontSize: '0.8rem', color: 'var(--text-secondary)', marginBottom: '1rem' }}>
            Official audit report validating multi-currency double-entry ledger equalization across all posted journal entries.
          </p>
          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <button
              className="btn-primary"
              style={{ flex: 1, padding: '0.5rem', fontSize: '0.8rem' }}
              disabled={downloading === 'trial-balance_pdf'}
              onClick={() => handleDownload('trial-balance', 'pdf', 'trial_balance_report.pdf')}
            >
              <FileText size={14} /> PDF Report
            </button>
            <button
              className="badge badge-emerald"
              style={{ flex: 1, cursor: 'pointer', justifyContent: 'center', fontSize: '0.8rem' }}
              disabled={downloading === 'trial-balance_csv'}
              onClick={() => handleDownload('trial-balance', 'csv', 'trial_balance_report.csv')}
            >
              <FileSpreadsheet size={14} /> CSV Data
            </button>
          </div>
        </div>

        {/* Bank Account Statement Card */}
        <div style={{ background: 'rgba(255, 255, 255, 0.02)', padding: '1.25rem', borderRadius: '12px', border: '1px solid var(--border-glass)' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginBottom: '0.75rem' }}>
            <FileSpreadsheet size={22} color="#34d399" />
            <div>
              <h4 style={{ fontSize: '0.95rem' }}>Account Bank Statement</h4>
              <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Itemized Debits/Credits & Balances</span>
            </div>
          </div>

          <div className="form-group" style={{ marginBottom: '1rem' }}>
            <select
              className="form-select"
              style={{ padding: '0.4rem 0.75rem', fontSize: '0.85rem' }}
              value={selectedAccountId}
              onChange={(e) => setSelectedAccountId(e.target.value)}
            >
              {accounts.map((acc) => (
                <option key={acc.id} value={acc.id}>
                  {acc.holderName} ({acc.accountNumber}) - {acc.currency}
                </option>
              ))}
            </select>
          </div>

          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <button
              className="btn-primary"
              style={{ flex: 1, padding: '0.5rem', fontSize: '0.8rem' }}
              disabled={downloading === 'account-statement_pdf'}
              onClick={() => handleDownload('account-statement', 'pdf', `statement_${selectedAccount?.accountNumber || 'account'}.pdf`)}
            >
              <FileText size={14} /> Statement PDF
            </button>
            <button
              className="badge badge-emerald"
              style={{ flex: 1, cursor: 'pointer', justifyContent: 'center', fontSize: '0.8rem' }}
              disabled={downloading === 'account-statement_csv'}
              onClick={() => handleDownload('account-statement', 'csv', `statement_${selectedAccount?.accountNumber || 'account'}.csv`)}
            >
              <FileSpreadsheet size={14} /> CSV Statement
            </button>
          </div>
        </div>

        {/* Saga Compliance Audit Card */}
        <div style={{ background: 'rgba(255, 255, 255, 0.02)', padding: '1.25rem', borderRadius: '12px', border: '1px solid var(--border-glass)' }}>
          <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem', marginBottom: '0.75rem' }}>
            <ShieldCheck size={22} color="#c084fc" />
            <div>
              <h4 style={{ fontSize: '0.95rem' }}>Saga Audit Compliance Log</h4>
              <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>Distributed Transaction History</span>
            </div>
          </div>
          <p style={{ fontSize: '0.8rem', color: 'var(--text-secondary)', marginBottom: '1rem' }}>
            Complete audit trail of all executed Saga state machines, step timings, failure reasons, and compensating rollbacks.
          </p>
          <button
            className="badge badge-purple"
            style={{ width: '100%', padding: '0.6rem', justifyContent: 'center', fontSize: '0.8rem', cursor: 'pointer' }}
            disabled={downloading === 'saga-audit_csv'}
            onClick={() => handleDownload('saga-audit', 'csv', 'saga_audit_compliance_log.csv')}
          >
            <Download size={14} /> Export Saga Audit Log (CSV)
          </button>
        </div>
      </div>
    </div>
  );
}
