import React, { useState } from 'react';
import { BookOpen, FileText, ArrowRightLeft } from 'lucide-react';

export default function LedgerInspector({ journalEntries }) {
  const [selectedEntry, setSelectedEntry] = useState(null);

  return (
    <div className="glass-card">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem' }}>
        <div>
          <h3>Double-Entry Bookkeeping Ledger Inspector</h3>
          <p style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
            Immutable journal entries & balanced Debit/Credit postings
          </p>
        </div>
        <BookOpen size={20} color="#60a5fa" />
      </div>

      <div className="table-container" style={{ marginBottom: '1.5rem' }}>
        <table className="custom-table">
          <thead>
            <tr>
              <th>Tx ID</th>
              <th>Description</th>
              <th>Status</th>
              <th>Postings Count</th>
              <th>Timestamp</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {journalEntries.length === 0 ? (
              <tr>
                <td colSpan="6" style={{ textAlign: 'center', color: 'var(--text-muted)', padding: '2rem' }}>
                  No journal entries posted yet. Execute a transfer to post double-entry records.
                </td>
              </tr>
            ) : (
              journalEntries.map((je) => (
                <tr key={je.id}>
                  <td className="mono" style={{ color: 'var(--accent-cyan)', fontWeight: 600 }}>{je.transactionId}</td>
                  <td>{je.description}</td>
                  <td>
                    <span className={`badge ${je.status === 'POSTED' ? 'badge-emerald' : 'badge-rose'}`}>
                      {je.status}
                    </span>
                  </td>
                  <td>{je.postings?.length || 0} Entries</td>
                  <td style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
                    {new Date(je.createdAt).toLocaleTimeString()}
                  </td>
                  <td>
                    <button
                      className="badge badge-blue"
                      style={{ cursor: 'pointer', border: '1px solid var(--border-glass)' }}
                      onClick={() => setSelectedEntry(je)}
                    >
                      Inspect T-Account
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>

      {selectedEntry && (
        <div style={{ background: 'rgba(10, 15, 26, 0.7)', padding: '1.25rem', borderRadius: '12px', border: '1px solid var(--border-glass)' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '0.75rem' }}>
            <h4 style={{ display: 'flex', alignItems: 'center', gap: '0.5rem' }}>
              <ArrowRightLeft size={16} color="#60a5fa" /> T-Account Detail for {selectedEntry.transactionId}
            </h4>
            <button
              onClick={() => setSelectedEntry(null)}
              style={{ background: 'none', border: 'none', color: 'var(--text-muted)', cursor: 'pointer' }}
            >
              Close
            </button>
          </div>

          <div className="t-account-grid">
            <div className="t-account-box">
              <div className="t-account-header" style={{ color: '#60a5fa' }}>DEBIT POSTINGS (Left Side)</div>
              <div className="t-debits">
                {selectedEntry.postings?.filter(p => p.postingType === 'DEBIT').map(p => (
                  <div key={p.id} style={{ padding: '0.5rem 0', borderBottom: '1px dashed var(--border-glass)' }}>
                    <div style={{ fontWeight: 600, fontSize: '0.85rem' }}>{p.holderName} ({p.accountNumber})</div>
                    <div className="mono" style={{ color: '#60a5fa', fontWeight: 700 }}>
                      + {p.amount} {p.currency}
                    </div>
                  </div>
                ))}
              </div>
            </div>

            <div className="t-account-box">
              <div className="t-account-header" style={{ color: '#34d399' }}>CREDIT POSTINGS (Right Side)</div>
              <div className="t-credits">
                {selectedEntry.postings?.filter(p => p.postingType === 'CREDIT').map(p => (
                  <div key={p.id} style={{ padding: '0.5rem 0', borderBottom: '1px dashed var(--border-glass)' }}>
                    <div style={{ fontWeight: 600, fontSize: '0.85rem' }}>{p.holderName} ({p.accountNumber})</div>
                    <div className="mono" style={{ color: '#34d399', fontWeight: 700 }}>
                      + {p.amount} {p.currency}
                    </div>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
}
