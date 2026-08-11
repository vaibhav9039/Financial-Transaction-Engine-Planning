import React, { useState, useEffect } from 'react';
import { CheckCircle2, TrendingUp, ShieldAlert, DollarSign, Bell, Play, Plus, Trash2, Check, X, RefreshCw } from 'lucide-react';
import {
  runReconciliation, fetchReconciliationHistory,
  processDailyInterest, fetchInterestHistory,
  fetchComplianceHolds, approveComplianceHold, rejectComplianceHold,
  fetchFxRates, updateFxRate,
  fetchWebhooks, registerWebhook, deleteWebhook
} from '../services/api';

export default function EnterpriseToolbar({ user }) {
  const [activeTab, setActiveTab] = useState('reconciliation');

  // Reconciliation state
  const [recLogs, setRecLogs] = useState([]);
  const [recLoading, setRecLoading] = useState(false);

  // Interest state
  const [interestLogs, setInterestLogs] = useState([]);
  const [interestLoading, setInterestLoading] = useState(false);

  // Compliance holds state
  const [holds, setHolds] = useState([]);

  // FX Rates state
  const [fxRates, setFxRates] = useState([]);
  const [editingPair, setEditingPair] = useState(null);
  const [newRate, setNewRate] = useState('');
  const [newSpread, setNewSpread] = useState('0.0050');

  // Webhook state
  const [webhooks, setWebhooks] = useState([]);
  const [webhookUrl, setWebhookUrl] = useState('');

  const loadData = async () => {
    try {
      if (activeTab === 'reconciliation') {
        const data = await fetchReconciliationHistory();
        setRecLogs(data);
      } else if (activeTab === 'interest') {
        const data = await fetchInterestHistory();
        setInterestLogs(data);
      } else if (activeTab === 'compliance') {
        const data = await fetchComplianceHolds();
        setHolds(data);
      } else if (activeTab === 'fx') {
        const data = await fetchFxRates();
        setFxRates(data);
      } else if (activeTab === 'webhooks') {
        const data = await fetchWebhooks();
        setWebhooks(data);
      }
    } catch (err) {
      console.error('Error loading tab data:', err);
    }
  };

  useEffect(() => {
    loadData();
  }, [activeTab]);

  const handleRunReconciliation = async () => {
    setRecLoading(true);
    try {
      await runReconciliation();
      await loadData();
    } catch (err) {
      alert(err.message);
    } finally {
      setRecLoading(false);
    }
  };

  const handleProcessInterest = async () => {
    setInterestLoading(true);
    try {
      const accruals = await processDailyInterest();
      alert(`Successfully processed daily yield across ${accruals.length} accounts!`);
      await loadData();
    } catch (err) {
      alert(err.message);
    } finally {
      setInterestLoading(false);
    }
  };

  const handleApproveHold = async (id) => {
    try {
      await approveComplianceHold(id);
      await loadData();
    } catch (err) {
      alert(err.message);
    }
  };

  const handleRejectHold = async (id) => {
    try {
      await rejectComplianceHold(id);
      await loadData();
    } catch (err) {
      alert(err.message);
    }
  };

  const handleSaveFxRate = async (pair) => {
    try {
      await updateFxRate({
        fromCurrency: pair.fromCurrency,
        toCurrency: pair.toCurrency,
        rate: parseFloat(newRate || pair.rate),
        spreadPercentage: parseFloat(newSpread || pair.spreadPercentage),
      });
      setEditingPair(null);
      await loadData();
    } catch (err) {
      alert(err.message);
    }
  };

  const handleRegisterWebhook = async (e) => {
    e.preventDefault();
    if (!webhookUrl) return;
    try {
      await registerWebhook({ url: webhookUrl, eventTypes: 'SAGA_COMPLETED,SAGA_REVERTED,COMPLIANCE_HOLD' });
      setWebhookUrl('');
      await loadData();
    } catch (err) {
      alert(err.message);
    }
  };

  const handleDeleteWebhook = async (id) => {
    try {
      await deleteWebhook(id);
      await loadData();
    } catch (err) {
      alert(err.message);
    }
  };

  return (
    <div className="glass-card" style={{ marginBottom: '2rem' }}>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem', borderBottom: '1px solid var(--border-glass)', paddingBottom: '0.75rem' }}>
        <div>
          <h3>Enterprise Banking Features Suite</h3>
          <p style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
            Reconciliation, Interest Accrual, Fraud Compliance, FX Spread Engine, and Event Webhooks
          </p>
        </div>

        <div style={{ display: 'flex', gap: '0.5rem', background: 'rgba(10, 15, 26, 0.6)', padding: '0.35rem', borderRadius: '10px', border: '1px solid var(--border-glass)' }}>
          <button
            className={`badge ${activeTab === 'reconciliation' ? 'badge-purple' : ''}`}
            onClick={() => setActiveTab('reconciliation')}
            style={{ cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '0.3rem', padding: '0.4rem 0.75rem' }}
          >
            <CheckCircle2 size={14} /> Audit Reconciliation
          </button>
          <button
            className={`badge ${activeTab === 'interest' ? 'badge-emerald' : ''}`}
            onClick={() => setActiveTab('interest')}
            style={{ cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '0.3rem', padding: '0.4rem 0.75rem' }}
          >
            <TrendingUp size={14} /> Daily Interest (4.5% APY)
          </button>
          <button
            className={`badge ${activeTab === 'compliance' ? 'badge-rose' : ''}`}
            onClick={() => setActiveTab('compliance')}
            style={{ cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '0.3rem', padding: '0.4rem 0.75rem' }}
          >
            <ShieldAlert size={14} /> Compliance Holds
          </button>
          <button
            className={`badge ${activeTab === 'fx' ? 'badge-blue' : ''}`}
            onClick={() => setActiveTab('fx')}
            style={{ cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '0.3rem', padding: '0.4rem 0.75rem' }}
          >
            <DollarSign size={14} /> FX Spreads
          </button>
          <button
            className={`badge ${activeTab === 'webhooks' ? 'badge-amber' : ''}`}
            onClick={() => setActiveTab('webhooks')}
            style={{ cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '0.3rem', padding: '0.4rem 0.75rem' }}
          >
            <Bell size={14} /> Webhook Subscriptions
          </button>
        </div>
      </div>

      {/* TAB 1: RECONCILIATION */}
      {activeTab === 'reconciliation' && (
        <div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
            <h4 style={{ color: '#c084fc' }}>Zero-Money-Loss Ledger Reconciliation Engine</h4>
            <button className="btn-primary" onClick={handleRunReconciliation} disabled={recLoading} style={{ width: 'auto', padding: '0.4rem 1.25rem' }}>
              <RefreshCw size={14} /> {recLoading ? 'Auditing Ledger...' : 'Run Audit Reconciliation'}
            </button>
          </div>

          <div className="table-container">
            <table className="custom-table">
              <thead>
                <tr>
                  <th>Audit Date</th>
                  <th>Ledger Status</th>
                  <th>Total Debits</th>
                  <th>Total Credits</th>
                  <th>Discrepancy Delta</th>
                  <th>Audit Details</th>
                </tr>
              </thead>
              <tbody>
                {recLogs.length === 0 ? (
                  <tr><td colSpan="6" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>No audit logs run yet. Click 'Run Audit Reconciliation' above.</td></tr>
                ) : (
                  recLogs.map((log) => (
                    <tr key={log.id}>
                      <td>{new Date(log.checkedAt).toLocaleString()}</td>
                      <td>
                        <span className={`badge ${log.status === 'BALANCED' ? 'badge-emerald' : 'badge-rose'}`}>
                          {log.status}
                        </span>
                      </td>
                      <td style={{ color: '#34d399' }}>${parseFloat(log.totalDebits).toFixed(4)}</td>
                      <td style={{ color: '#60a5fa' }}>${parseFloat(log.totalCredits).toFixed(4)}</td>
                      <td>${parseFloat(log.discrepancyAmount).toFixed(4)}</td>
                      <td style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{log.details}</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* TAB 2: DAILY INTEREST YIELD */}
      {activeTab === 'interest' && (
        <div>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
            <h4 style={{ color: '#34d399' }}>Automated Daily Compound Interest Payout Engine (4.5% APY)</h4>
            <button className="btn-primary" onClick={handleProcessInterest} disabled={interestLoading} style={{ width: 'auto', padding: '0.4rem 1.25rem', background: 'linear-gradient(135deg, #10b981 0%, #059669 100%)' }}>
              <Play size={14} /> {interestLoading ? 'Processing Accruals...' : 'Process Daily Interest Payouts'}
            </button>
          </div>

          <div className="table-container">
            <table className="custom-table">
              <thead>
                <tr>
                  <th>Posted Date</th>
                  <th>Target Account</th>
                  <th>Balance Basis</th>
                  <th>Interest Payout</th>
                  <th>Applied APY</th>
                </tr>
              </thead>
              <tbody>
                {interestLogs.length === 0 ? (
                  <tr><td colSpan="5" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>No interest payouts processed yet. Click 'Process Daily Interest Payouts'.</td></tr>
                ) : (
                  interestLogs.map((log) => (
                    <tr key={log.id}>
                      <td>{new Date(log.postedAt).toLocaleString()}</td>
                      <td style={{ fontWeight: 600 }}>{log.accountNumber}</td>
                      <td>${parseFloat(log.balanceAmount).toFixed(2)}</td>
                      <td style={{ color: '#34d399', fontWeight: 600 }}>+${parseFloat(log.interestEarned).toFixed(4)}</td>
                      <td>{(parseFloat(log.apyRate) * 100).toFixed(2)}% APY</td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* TAB 3: COMPLIANCE HOLDS */}
      {activeTab === 'compliance' && (
        <div>
          <h4 style={{ color: '#fb7185', marginBottom: '1rem' }}>High-Value Risk Compliance Holds (&gt;$50,000 Transfers)</h4>
          <div className="table-container">
            <table className="custom-table">
              <thead>
                <tr>
                  <th>Timestamp</th>
                  <th>Saga ID</th>
                  <th>Transfer Amount</th>
                  <th>Risk Reason</th>
                  <th>Status</th>
                  <th>Superadmin Action</th>
                </tr>
              </thead>
              <tbody>
                {holds.length === 0 ? (
                  <tr><td colSpan="6" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>No compliance holds active. Initiate a &gt;$50,000 transfer to test compliance hold.</td></tr>
                ) : (
                  holds.map((hold) => (
                    <tr key={hold.id}>
                      <td>{new Date(hold.createdAt).toLocaleString()}</td>
                      <td style={{ fontWeight: 600 }}>{hold.sagaId}</td>
                      <td style={{ color: '#fb7185', fontWeight: 600 }}>${parseFloat(hold.amount).toLocaleString()} {hold.currency}</td>
                      <td style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>{hold.riskReason}</td>
                      <td>
                        <span className={`badge ${hold.status === 'APPROVED' ? 'badge-emerald' : hold.status === 'REJECTED' ? 'badge-rose' : 'badge-amber'}`}>
                          {hold.status}
                        </span>
                      </td>
                      <td>
                        {hold.status === 'PENDING_APPROVAL' && (
                          <div style={{ display: 'flex', gap: '0.35rem' }}>
                            <button className="badge badge-emerald" onClick={() => handleApproveHold(hold.id)} style={{ cursor: 'pointer' }}>
                              <Check size={12} /> Approve
                            </button>
                            <button className="badge badge-rose" onClick={() => handleRejectHold(hold.id)} style={{ cursor: 'pointer' }}>
                              <X size={12} /> Reject
                            </button>
                          </div>
                        )}
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* TAB 4: FX SPREAD ENGINE */}
      {activeTab === 'fx' && (
        <div>
          <h4 style={{ color: '#60a5fa', marginBottom: '1rem' }}>Multi-Currency Dynamic Rates & Bank Conversion Markup Spreads</h4>
          <div className="table-container">
            <table className="custom-table">
              <thead>
                <tr>
                  <th>Currency Pair</th>
                  <th>Base Exchange Rate</th>
                  <th>Bank FX Spread Markup</th>
                  <th>Effective Conversion Rate</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {fxRates.map((pair) => (
                  <tr key={pair.id}>
                    <td style={{ fontWeight: 600 }}>{pair.fromCurrency} / {pair.toCurrency}</td>
                    <td>
                      {editingPair === pair.id ? (
                        <input
                          type="number"
                          step="0.0001"
                          className="form-input"
                          defaultValue={pair.rate}
                          onChange={(e) => setNewRate(e.target.value)}
                          style={{ width: '100px', padding: '0.2rem 0.5rem' }}
                        />
                      ) : (
                        pair.rate
                      )}
                    </td>
                    <td>
                      {editingPair === pair.id ? (
                        <input
                          type="number"
                          step="0.0001"
                          className="form-input"
                          defaultValue={pair.spreadPercentage}
                          onChange={(e) => setNewSpread(e.target.value)}
                          style={{ width: '100px', padding: '0.2rem 0.5rem' }}
                        />
                      ) : (
                        `${(parseFloat(pair.spreadPercentage || 0.005) * 100).toFixed(2)}%`
                      )}
                    </td>
                    <td style={{ color: '#34d399', fontWeight: 600 }}>
                      {(parseFloat(pair.rate) * (1 - parseFloat(pair.spreadPercentage || 0.005))).toFixed(4)}
                    </td>
                    <td>
                      {editingPair === pair.id ? (
                        <button className="badge badge-emerald" onClick={() => handleSaveFxRate(pair)} style={{ cursor: 'pointer' }}>
                          Save Pair
                        </button>
                      ) : (
                        <button className="badge badge-blue" onClick={() => { setEditingPair(pair.id); setNewRate(pair.rate); setNewSpread(pair.spreadPercentage); }} style={{ cursor: 'pointer' }}>
                          Edit Rate & Spread
                        </button>
                      )}
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        </div>
      )}

      {/* TAB 5: WEBHOOK SUBSCRIPTIONS */}
      {activeTab === 'webhooks' && (
        <div>
          <h4 style={{ color: '#fbbf24', marginBottom: '1rem' }}>Async Event Notification Webhook Subscriptions</h4>

          <form onSubmit={handleRegisterWebhook} style={{ display: 'flex', gap: '0.75rem', marginBottom: '1.25rem' }}>
            <input
              type="url"
              className="form-input"
              placeholder="https://your-domain.com/webhooks/financial-engine"
              value={webhookUrl}
              onChange={(e) => setWebhookUrl(e.target.value)}
              required
              style={{ flex: 1 }}
            />
            <button type="submit" className="btn-primary" style={{ width: 'auto', padding: '0.4rem 1.5rem' }}>
              <Plus size={14} /> Subscribe Webhook
            </button>
          </form>

          <div className="table-container">
            <table className="custom-table">
              <thead>
                <tr>
                  <th>Subscriber URL</th>
                  <th>Subscribed Event Types</th>
                  <th>Secret Token</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>
              <tbody>
                {webhooks.length === 0 ? (
                  <tr><td colSpan="5" style={{ textAlign: 'center', color: 'var(--text-muted)' }}>No webhooks registered yet. Enter a subscriber URL above.</td></tr>
                ) : (
                  webhooks.map((wh) => (
                    <tr key={wh.id}>
                      <td style={{ fontWeight: 600 }}>{wh.url}</td>
                      <td style={{ fontSize: '0.8rem' }}>{wh.eventTypes}</td>
                      <td style={{ fontSize: '0.75rem', fontFamily: 'monospace', color: 'var(--text-muted)' }}>{wh.secret}</td>
                      <td>
                        <span className="badge badge-emerald">Active</span>
                      </td>
                      <td>
                        <button className="badge badge-rose" onClick={() => handleDeleteWebhook(wh.id)} style={{ cursor: 'pointer' }}>
                          <Trash2 size={12} /> Remove
                        </button>
                      </td>
                    </tr>
                  ))
                )}
              </tbody>
            </table>
          </div>
        </div>
      )}
    </div>
  );
}
