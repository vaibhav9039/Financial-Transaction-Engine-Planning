import React from 'react';
import { CheckCircle2, Clock, XCircle, RefreshCw, Lock, ShieldAlert, BookOpen, AlertOctagon } from 'lucide-react';

export default function SagaVisualizer({ activeSaga }) {
  if (!activeSaga) {
    return (
      <div className="glass-card" style={{ display: 'flex', flexDirection: 'column', alignItems: 'center', justifyContent: 'center', minHeight: '300px', textAlign: 'center' }}>
        <Clock size={48} color="var(--text-muted)" style={{ opacity: 0.5, marginBottom: '1rem' }} />
        <h4 style={{ color: 'var(--text-secondary)' }}>Saga Orchestration Stream Ready</h4>
        <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)', maxWidth: '360px', marginTop: '0.5rem' }}>
          Execute a transfer above to watch the step-by-step distributed saga state transitions and compensating rollbacks in real time.
        </p>
      </div>
    );
  }

  const state = activeSaga.eventType || activeSaga.status;
  const isFailed = ['RISK_FAILED', 'LEDGER_FAILED', 'REVERTING_FUNDS', 'REVERTED', 'FAILED'].includes(state);
  const isCompleted = state === 'COMPLETED';

  const steps = [
    {
      id: 'STARTED',
      title: '1. Initiate Saga & Idempotency Check',
      desc: 'Recorded transaction intent & verified idempotency key',
      icon: <Clock size={18} />,
    },
    {
      id: 'FUNDS_RESERVED',
      title: '2. Acquire Redis Lock & Reserve Balance',
      desc: 'Acquired distributed lock & placed hold on source account',
      icon: <Lock size={18} />,
    },
    {
      id: 'RISK_APPROVED',
      title: '3. Risk & Fraud Assessment',
      desc: 'Evaluated fraud probability & regulatory compliance',
      icon: <ShieldAlert size={18} />,
    },
    {
      id: 'LEDGER_POSTED',
      title: '4. Double-Entry Ledger Posting',
      desc: 'Executed ACID Debits & Credits in PostgreSQL',
      icon: <BookOpen size={18} />,
    },
    {
      id: 'COMPLETED',
      title: '5. Saga Finalized',
      desc: 'Released holds and committed distributed transaction',
      icon: <CheckCircle2 size={18} />,
    },
  ];

  const getStepStatus = (stepId, index) => {
    if (isFailed) {
      if (state === 'REVERTED' || state === 'REVERTING_FUNDS') {
        if (stepId === 'STARTED' || stepId === 'FUNDS_RESERVED') return 'reverted';
      }
      if (state === 'RISK_FAILED' && stepId === 'RISK_APPROVED') return 'failed';
      if (state === 'LEDGER_FAILED' && stepId === 'LEDGER_POSTED') return 'failed';
    }

    const stateSequence = ['STARTED', 'FUNDS_RESERVED', 'RISK_APPROVED', 'LEDGER_POSTED', 'COMPLETED'];
    const currentIndex = stateSequence.indexOf(state);

    if (currentIndex >= index) {
      return index === currentIndex && !isCompleted ? 'active' : 'completed';
    }
    return 'pending';
  };

  return (
    <div className="glass-card">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1rem' }}>
        <div>
          <h3>Real-Time Saga Orchestrator Visualizer</h3>
          <p style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
            Saga ID: <span className="mono" style={{ color: 'var(--accent-cyan)' }}>{activeSaga.sagaId}</span> | Tx: <span className="mono">{activeSaga.transactionId}</span>
          </p>
        </div>
        <div>
          <span className={`badge ${isCompleted ? 'badge-emerald' : isFailed ? 'badge-rose' : 'badge-amber'}`}>
            {state}
          </span>
        </div>
      </div>

      {isFailed && (
        <div style={{ background: 'rgba(244, 63, 94, 0.12)', border: '1px solid rgba(244, 63, 94, 0.3)', padding: '1rem', borderRadius: '12px', marginBottom: '1.25rem', display: 'flex', gap: '0.75rem', alignItems: 'center' }}>
          <AlertOctagon size={24} color="#fb7185" />
          <div>
            <h5 style={{ color: '#fb7185', fontSize: '0.95rem' }}>Compensating Transaction Triggered!</h5>
            <p style={{ fontSize: '0.8rem', color: 'var(--text-secondary)' }}>
              {activeSaga.failureReason || 'Transaction step failed. Executing compensating rollback to release reserved funds & post reversing entries.'}
            </p>
          </div>
        </div>
      )}

      <div className="saga-stepper">
        {steps.map((step, idx) => {
          const stepStatus = getStepStatus(step.id, idx);
          return (
            <div key={step.id} className={`saga-step ${stepStatus}`}>
              <div className="step-icon">
                {stepStatus === 'completed' && <CheckCircle2 size={20} color="#10b981" />}
                {stepStatus === 'active' && <RefreshCw size={20} className="spin" color="#3b82f6" />}
                {stepStatus === 'failed' && <XCircle size={20} color="#f43f5e" />}
                {stepStatus === 'reverted' && <RefreshCw size={20} color="#f43f5e" />}
                {stepStatus === 'pending' && <span style={{ color: 'var(--text-muted)' }}>{idx + 1}</span>}
              </div>
              <div style={{ flex: 1 }}>
                <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
                  <h4 style={{ fontSize: '0.95rem', color: stepStatus === 'pending' ? 'var(--text-muted)' : 'var(--text-primary)' }}>
                    {step.title}
                  </h4>
                  {stepStatus === 'reverted' && (
                    <span className="badge badge-rose" style={{ fontSize: '0.65rem' }}>COMPENSATED</span>
                  )}
                </div>
                <p style={{ fontSize: '0.8rem', color: 'var(--text-muted)', marginTop: '0.15rem' }}>
                  {step.desc}
                </p>
              </div>
            </div>
          );
        })}
      </div>
    </div>
  );
}
