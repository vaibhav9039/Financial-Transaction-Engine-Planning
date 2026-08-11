import React, { useState } from 'react';
import { Lock, User, Key, ShieldCheck, Globe } from 'lucide-react';
import { login } from '../services/auth';

export default function LoginPage({ onLoginSuccess }) {
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const authData = await login(username, password);
      onLoginSuccess(authData);
    } catch (err) {
      setError(err.message || 'Authentication failed. Verify credentials.');
    } finally {
      setLoading(false);
    }
  };

  const quickFill = (userType) => {
    if (userType === 'SUPERADMIN') {
      setUsername('admin');
      setPassword('Admin@123456');
    } else if (userType === 'US_OP') {
      setUsername('us_operator');
      setPassword('Operator@123456');
    } else if (userType === 'EU_OP') {
      setUsername('eu_operator');
      setPassword('Operator@123456');
    } else if (userType === 'APAC_OP') {
      setUsername('apac_operator');
      setPassword('Operator@123456');
    }
  };

  return (
    <div style={{ minHeight: '100vh', display: 'flex', alignItems: 'center', justifyContent: 'center', padding: '1rem' }}>
      <div className="glass-card" style={{ width: '100%', maxWidth: '480px', padding: '2.5rem 2rem' }}>
        <div style={{ textAlign: 'center', marginBottom: '2rem' }}>
          <div className="brand-icon" style={{ margin: '0 auto 1rem', width: '56px', height: '56px' }}>
            <ShieldCheck size={32} />
          </div>
          <h2 style={{ fontSize: '1.5rem', marginBottom: '0.25rem' }}>
            Financial Engine <span className="gradient-text">Auth</span>
          </h2>
          <p style={{ fontSize: '0.85rem', color: 'var(--text-muted)' }}>
            Authenticate with JWT & Multi-Region Operator Scoping
          </p>
        </div>

        {error && (
          <div style={{ background: 'rgba(244, 63, 94, 0.15)', border: '1px solid rgba(244, 63, 94, 0.4)', color: '#fb7185', padding: '0.75rem 1rem', borderRadius: '10px', fontSize: '0.85rem', marginBottom: '1.25rem', textAlign: 'center' }}>
            {error}
          </div>
        )}

        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label className="form-label" style={{ display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
              <User size={14} /> Username
            </label>
            <input
              type="text"
              className="form-input"
              placeholder="e.g. admin or us_operator"
              value={username}
              onChange={(e) => setUsername(e.target.value)}
              required
            />
          </div>

          <div className="form-group" style={{ marginBottom: '1.5rem' }}>
            <label className="form-label" style={{ display: 'flex', alignItems: 'center', gap: '0.4rem' }}>
              <Key size={14} /> Password
            </label>
            <input
              type="password"
              className="form-input"
              placeholder="••••••••"
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              required
            />
          </div>

          <button type="submit" className="btn-primary" disabled={loading} style={{ width: '100%', marginBottom: '1.5rem' }}>
            <Lock size={18} />
            {loading ? 'Authenticating Token...' : 'Sign In'}
          </button>
        </form>

        <div style={{ borderTop: '1px solid var(--border-glass)', paddingTop: '1.25rem', textAlign: 'center' }}>
          <span style={{ fontSize: '0.75rem', color: 'var(--text-muted)', display: 'block', marginBottom: '0.75rem' }}>
            Quick Demo Login Accounts:
          </span>
          <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.4rem', justifyContent: 'center' }}>
            <button
              type="button"
              className="badge badge-purple"
              style={{ cursor: 'pointer', border: '1px solid var(--border-glass)' }}
              onClick={() => quickFill('SUPERADMIN')}
            >
              Superadmin
            </button>
            <button
              type="button"
              className="badge badge-blue"
              style={{ cursor: 'pointer', border: '1px solid var(--border-glass)' }}
              onClick={() => quickFill('US_OP')}
            >
              US-EAST Op
            </button>
            <button
              type="button"
              className="badge badge-emerald"
              style={{ cursor: 'pointer', border: '1px solid var(--border-glass)' }}
              onClick={() => quickFill('EU_OP')}
            >
              EU-WEST Op
            </button>
            <button
              type="button"
              className="badge badge-amber"
              style={{ cursor: 'pointer', border: '1px solid var(--border-glass)' }}
              onClick={() => quickFill('APAC_OP')}
            >
              APAC Op
            </button>
          </div>
        </div>
      </div>
    </div>
  );
}
