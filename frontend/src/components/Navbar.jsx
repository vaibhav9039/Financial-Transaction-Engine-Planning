import React from 'react';
import { Database, Cpu, Radio, LogOut, UserCheck, Globe } from 'lucide-react';

export default function Navbar({ isStreamConnected, user, onLogout }) {
  return (
    <header className="glass-card navbar" style={{ padding: '0.85rem 1.25rem' }}>
      <div style={{ display: 'flex', alignItems: 'center', gap: '0.75rem' }}>
        <h3 style={{ fontSize: '1.1rem' }}>
          Financial Transaction Engine
        </h3>
      </div>

      <div className="status-pills">
        <div className="status-pill">
          <Database size={14} color="#34d399" />
          <span>PostgreSQL</span>
        </div>
        <div className="status-pill">
          <Cpu size={14} color="#60a5fa" />
          <span>Kafka & Redis</span>
        </div>
        <div className="status-pill">
          <span className={`dot ${isStreamConnected ? 'dot-pulse' : ''}`} style={{ background: isStreamConnected ? '#10b981' : '#f59e0b' }} />
          <Radio size={14} color={isStreamConnected ? '#10b981' : '#f59e0b'} />
          <span>{isStreamConnected ? 'Saga Live Stream' : 'Connecting SSE'}</span>
        </div>

        {user && (
          <div className="status-pill" style={{ background: 'rgba(139, 92, 246, 0.12)', border: '1px solid rgba(139, 92, 246, 0.3)' }}>
            <UserCheck size={14} color="#c084fc" />
            <span style={{ color: '#c084fc', fontWeight: 600 }}>{user.username}</span>
            <span className={`badge ${user.role === 'SUPERADMIN' ? 'badge-purple' : 'badge-blue'}`} style={{ fontSize: '0.65rem' }}>
              {user.role}
            </span>
            <span className="badge badge-emerald" style={{ fontSize: '0.65rem' }}>
              <Globe size={10} /> {user.region || 'GLOBAL'}
            </span>
            <button
              onClick={onLogout}
              title="Sign Out"
              style={{ background: 'none', border: 'none', color: 'var(--text-muted)', cursor: 'pointer', marginLeft: '0.25rem', display: 'flex', alignItems: 'center' }}
            >
              <LogOut size={14} />
            </button>
          </div>
        )}
      </div>
    </header>
  );
}
