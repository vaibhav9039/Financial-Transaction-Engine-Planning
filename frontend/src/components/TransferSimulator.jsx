import React, { useState } from 'react';
import { Send, AlertTriangle, ShieldCheck, Zap } from 'lucide-react';

export default function TransferSimulator({ accounts, onExecuteTransfer, loading }) {
  const [sourceId, setSourceId] = useState('');
  const [targetId, setTargetId] = useState('');
  const [amount, setAmount] = useState('250.00');
  const [currency, setCurrency] = useState('USD');
  const [failureStep, setFailureStep] = useState('NONE');
  const [description, setDescription] = useState('P2P Money Transfer');

  // Auto select default accounts if available
  React.useEffect(() => {
    if (accounts && accounts.length >= 2) {
      if (!sourceId) setSourceId(accounts[0].id);
      if (!targetId) setTargetId(accounts[1].id);
    }
  }, [accounts]);

  const handleSubmit = (e) => {
    e.preventDefault();
    if (!sourceId || !targetId || !amount) return;

    onExecuteTransfer({
      sourceAccountId: sourceId,
      targetAccountId: targetId,
      amount: parseFloat(amount),
      currency,
      description,
      simulateFailureStep: failureStep,
    });
  };

  const applyPreset = (presetType) => {
    if (accounts.length < 2) return;

    if (presetType === 'NORMAL') {
      setSourceId(accounts[0].id);
      setTargetId(accounts[1].id);
      setAmount('150.00');
      setCurrency('USD');
      setFailureStep('NONE');
      setDescription('Standard USD -> EUR Multi-Currency Transfer');
    } else if (presetType === 'FRAUD') {
      setSourceId(accounts[0].id);
      setTargetId(accounts[1].id);
      setAmount('500.00');
      setCurrency('USD');
      setFailureStep('RISK_FAILURE');
      setDescription('Simulated Fraud Flagged Transfer (Saga Rollback)');
    } else if (presetType === 'LEDGER_FAIL') {
      setSourceId(accounts[0].id);
      setTargetId(accounts[1].id);
      setAmount('100.00');
      setCurrency('USD');
      setFailureStep('LEDGER_FAILURE');
      setDescription('Simulated DB Constraint Failure (Reversing Entry Rollback)');
    }
  };

  return (
    <div className="glass-card">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem' }}>
        <div>
          <h3>Transaction Simulator & Saga Trigger</h3>
          <p style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
            Initiate multi-currency transfers & simulate distributed saga rollbacks
          </p>
        </div>
        <Zap size={20} color="#fbbf24" />
      </div>

      <div style={{ display: 'flex', gap: '0.5rem', marginBottom: '1.25rem' }}>
        <button
          type="button"
          className="badge badge-blue"
          style={{ cursor: 'pointer', border: '1px solid var(--border-glass)' }}
          onClick={() => applyPreset('NORMAL')}
        >
          Preset 1: Success Saga
        </button>
        <button
          type="button"
          className="badge badge-rose"
          style={{ cursor: 'pointer', border: '1px solid var(--border-glass)' }}
          onClick={() => applyPreset('FRAUD')}
        >
          Preset 2: Fraud Rejection (Saga Rollback)
        </button>
        <button
          type="button"
          className="badge badge-amber"
          style={{ cursor: 'pointer', border: '1px solid var(--border-glass)' }}
          onClick={() => applyPreset('LEDGER_FAIL')}
        >
          Preset 3: DB Failure (Reversing Posting)
        </button>
      </div>

      <form onSubmit={handleSubmit}>
        <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: '1rem' }}>
          <div className="form-group">
            <label className="form-label">Source Account (Debit)</label>
            <select
              className="form-select"
              value={sourceId}
              onChange={(e) => setSourceId(e.target.value)}
              required
            >
              {accounts.map((acc) => (
                <option key={acc.id} value={acc.id}>
                  {acc.holderName} ({acc.accountNumber}) - Bal: {acc.availableBalance} {acc.currency}
                </option>
              ))}
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Target Account (Credit)</label>
            <select
              className="form-select"
              value={targetId}
              onChange={(e) => setTargetId(e.target.value)}
              required
            >
              {accounts.map((acc) => (
                <option key={acc.id} value={acc.id} disabled={acc.id === sourceId}>
                  {acc.holderName} ({acc.accountNumber}) - Bal: {acc.balance} {acc.currency}
                </option>
              ))}
            </select>
          </div>
        </div>

        <div style={{ display: 'grid', gridTemplateColumns: '2fr 1fr 2fr', gap: '1rem' }}>
          <div className="form-group">
            <label className="form-label">Transfer Amount</label>
            <input
              type="number"
              step="0.01"
              min="0.01"
              className="form-input mono"
              value={amount}
              onChange={(e) => setAmount(e.target.value)}
              required
            />
          </div>

          <div className="form-group">
            <label className="form-label">Currency</label>
            <select className="form-select" value={currency} onChange={(e) => setCurrency(e.target.value)}>
              <option value="USD">USD</option>
              <option value="EUR">EUR</option>
              <option value="GBP">GBP</option>
              <option value="INR">INR</option>
            </select>
          </div>

          <div className="form-group">
            <label className="form-label">Description</label>
            <input
              type="text"
              className="form-input"
              value={description}
              onChange={(e) => setDescription(e.target.value)}
            />
          </div>
        </div>

        <div className="form-group" style={{ background: 'rgba(255, 255, 255, 0.02)', padding: '1rem', borderRadius: '10px', border: '1px solid var(--border-glass)' }}>
          <label className="form-label" style={{ display: 'flex', alignItems: 'center', gap: '0.4rem', color: '#fbbf24' }}>
            <AlertTriangle size={16} /> Simulate Distributed Failure (Saga Chaos Injection)
          </label>
          <select
            className="form-select"
            value={failureStep}
            onChange={(e) => setFailureStep(e.target.value)}
            style={{ marginTop: '0.5rem' }}
          >
            <option value="NONE">NONE - Execute Full Saga Successfully (All Steps Pass)</option>
            <option value="RISK_FAILURE">RISK_FAILURE - Trigger Fraud Service Rejection (Tests Fund Reservation Compensation)</option>
            <option value="LEDGER_FAILURE">LEDGER_FAILURE - Trigger Database Ledger Constraint Failure (Tests Reversing Journal Entry)</option>
            <option value="LOCK_TIMEOUT">LOCK_TIMEOUT - Trigger Redis Distributed Lock Timeout</option>
          </select>
        </div>

        <button type="submit" className="btn-primary" disabled={loading}>
          <Send size={18} />
          {loading ? 'Processing Orchestrated Saga...' : 'Execute Saga Transfer'}
        </button>
      </form>
    </div>
  );
}
