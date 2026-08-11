import React from 'react';
import { DollarSign, ShieldAlert, CheckCircle2, RefreshCw, Layers } from 'lucide-react';

export default function StatsCards({ trialBalance, accountCount, journalCount, onRefresh }) {
  const isBalanced = trialBalance?.isBalanced ?? true;

  return (
    <div className="stats-grid">
      <div className="glass-card stat-card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <span className="stat-title">Total Debits (USD Eq.)</span>
          <DollarSign size={18} color="#60a5fa" />
        </div>
        <div className="stat-value mono" style={{ color: '#60a5fa' }}>
          ${trialBalance?.totalDebits ? Number(trialBalance.totalDebits).toLocaleString('en-US', { minimumFractionDigits: 2 }) : '0.00'}
        </div>
        <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
          Sum of all posted DEBIT entries
        </span>
      </div>

      <div className="glass-card stat-card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <span className="stat-title">Total Credits (USD Eq.)</span>
          <DollarSign size={18} color="#34d399" />
        </div>
        <div className="stat-value mono" style={{ color: '#34d399' }}>
          ${trialBalance?.totalCredits ? Number(trialBalance.totalCredits).toLocaleString('en-US', { minimumFractionDigits: 2 }) : '0.00'}
        </div>
        <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>
          Sum of all posted CREDIT entries
        </span>
      </div>

      <div className="glass-card stat-card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <span className="stat-title">Zero Money Loss Invariant</span>
          {isBalanced ? <CheckCircle2 size={18} color="#34d399" /> : <ShieldAlert size={18} color="#fb7185" />}
        </div>
        <div>
          <span className={`badge ${isBalanced ? 'badge-emerald' : 'badge-rose'}`}>
            {isBalanced ? 'ACID Balanced (SUM = 0)' : 'IMBALANCE ALERT'}
          </span>
        </div>
        <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', marginTop: '0.25rem' }}>
          {trialBalance?.statusMessage || 'Verifying double-entry invariants...'}
        </span>
      </div>

      <div className="glass-card stat-card">
        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
          <span className="stat-title">Ledger & Accounts</span>
          <div style={{ display: 'flex', gap: '0.5rem' }}>
            <button onClick={onRefresh} style={{ background: 'none', border: 'none', color: 'var(--text-secondary)', cursor: 'pointer' }}>
              <RefreshCw size={16} />
            </button>
            <Layers size={18} color="#c084fc" />
          </div>
        </div>
        <div className="stat-value" style={{ display: 'flex', gap: '1rem', fontSize: '1.25rem' }}>
          <div>
            <span style={{ fontSize: '1.5rem', fontWeight: 800 }}>{accountCount}</span>
            <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', display: 'block' }}>Accounts</span>
          </div>
          <div style={{ borderLeft: '1px solid var(--border-glass)', paddingLeft: '1rem' }}>
            <span style={{ fontSize: '1.5rem', fontWeight: 800 }}>{journalCount}</span>
            <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', display: 'block' }}>Journals</span>
          </div>
        </div>
      </div>
    </div>
  );
}
