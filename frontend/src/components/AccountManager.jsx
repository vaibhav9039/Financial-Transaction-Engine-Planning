import React, { useState } from 'react';
import { CreditCard, PlusCircle, UserCheck } from 'lucide-react';

export default function AccountManager({ accounts, onCreateAccount }) {
  const [showModal, setShowModal] = useState(false);
  const [holderName, setHolderName] = useState('');
  const [currency, setCurrency] = useState('USD');
  const [type, setType] = useState('ASSET');
  const [initialBalance, setInitialBalance] = useState('1000.00');

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!holderName) return;

    onCreateAccount({
      holderName,
      currency,
      type,
      initialBalance: parseFloat(initialBalance),
    });

    setHolderName('');
    setShowModal(false);
  };

  return (
    <div className="glass-card">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem' }}>
        <div>
          <h3>Account & Wallet Manager</h3>
          <p style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
            Multi-currency asset accounts with balance holds & optimistic locking
          </p>
        </div>
        <button
          className="badge badge-purple"
          style={{ cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '0.35rem', padding: '0.5rem 1rem' }}
          onClick={() => setShowModal(!showModal)}
        >
          <PlusCircle size={16} /> New Account
        </button>
      </div>

      {showModal && (
        <form onSubmit={handleSubmit} style={{ background: 'rgba(10, 15, 26, 0.8)', padding: '1.25rem', borderRadius: '12px', marginBottom: '1.25rem', border: '1px solid var(--accent-purple)' }}>
          <h4 style={{ marginBottom: '1rem', color: '#c084fc' }}>Create New Multi-Currency Account</h4>
          <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr 1fr 1fr', gap: '1rem' }}>
            <div className="form-group">
              <label className="form-label">Holder Name</label>
              <input
                type="text"
                className="form-input"
                placeholder="e.g. David Miller"
                value={holderName}
                onChange={(e) => setHolderName(e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Currency</label>
              <select className="form-select" value={currency} onChange={(e) => setCurrency(e.target.value)}>
                <option value="USD">USD ($)</option>
                <option value="EUR">EUR (€)</option>
                <option value="GBP">GBP (£)</option>
                <option value="INR">INR (₹)</option>
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Account Type</label>
              <select className="form-select" value={type} onChange={(e) => setType(e.target.value)}>
                <option value="ASSET">ASSET</option>
                <option value="LIABILITY">LIABILITY</option>
                <option value="REVENUE">REVENUE</option>
                <option value="EQUITY">EQUITY</option>
              </select>
            </div>

            <div className="form-group">
              <label className="form-label">Initial Deposit</label>
              <input
                type="number"
                step="0.01"
                className="form-input mono"
                value={initialBalance}
                onChange={(e) => setInitialBalance(e.target.value)}
              />
            </div>
          </div>
          <div style={{ display: 'flex', gap: '0.75rem', justifyContent: 'flex-end', marginTop: '0.5rem' }}>
            <button type="button" onClick={() => setShowModal(false)} style={{ background: 'none', border: 'none', color: 'var(--text-muted)', cursor: 'pointer' }}>
              Cancel
            </button>
            <button type="submit" className="btn-primary" style={{ width: 'auto', padding: '0.5rem 1.5rem' }}>
              Create Account
            </button>
          </div>
        </form>
      )}

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(280px, 1fr))', gap: '1rem' }}>
        {accounts.map((acc) => (
          <div key={acc.id} style={{ background: 'rgba(255, 255, 255, 0.02)', padding: '1rem', borderRadius: '12px', border: '1px solid var(--border-glass)' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'flex-start', marginBottom: '0.75rem' }}>
              <div>
                <h4 style={{ fontSize: '0.95rem' }}>{acc.holderName}</h4>
                <span className="mono" style={{ fontSize: '0.75rem', color: 'var(--text-muted)' }}>{acc.accountNumber}</span>
              </div>
              <span className="badge badge-blue">{acc.currency}</span>
            </div>

            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginTop: '1rem', paddingTop: '0.75rem', borderTop: '1px solid var(--border-glass)' }}>
              <div>
                <span style={{ fontSize: '0.7rem', color: 'var(--text-muted)', display: 'block' }}>Available Balance</span>
                <span className="mono" style={{ fontSize: '1.2rem', fontWeight: 800, color: '#34d399' }}>
                  {acc.currency === 'USD' ? '$' : acc.currency === 'EUR' ? '€' : acc.currency === 'GBP' ? '£' : '₹'}
                  {Number(acc.availableBalance).toLocaleString('en-US', { minimumFractionDigits: 2 })}
                </span>
              </div>

              {Number(acc.reservedBalance) > 0 && (
                <div style={{ textAlign: 'right' }}>
                  <span style={{ fontSize: '0.7rem', color: '#fbbf24', display: 'block' }}>Reserved Hold</span>
                  <span className="mono" style={{ fontSize: '0.9rem', color: '#fbbf24' }}>
                    {acc.reservedBalance} {acc.currency}
                  </span>
                </div>
              )}
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
