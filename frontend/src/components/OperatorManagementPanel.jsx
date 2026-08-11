import React, { useState, useEffect } from 'react';
import { Users, UserPlus, Shield, Globe, CheckSquare, Power } from 'lucide-react';
import { fetchOperators, createOperator, updateOperator } from '../services/api';

export default function OperatorManagementPanel() {
  const [operators, setOperators] = useState([]);
  const [showModal, setShowModal] = useState(false);
  const [username, setUsername] = useState('');
  const [email, setEmail] = useState('');
  const [password, setPassword] = useState('Operator@123456');
  const [region, setRegion] = useState('US-EAST');
  const [selectedPermissions, setSelectedPermissions] = useState(['EXECUTE_TRANSFERS', 'VIEW_REPORTS']);
  const [loading, setLoading] = useState(false);

  const availablePermissions = [
    { id: 'EXECUTE_TRANSFERS', label: 'Execute Transfers' },
    { id: 'RESERVE_FUNDS', label: 'Reserve Funds' },
    { id: 'OVERRIDE_RISK', label: 'Override Risk Flags' },
    { id: 'MANAGE_ACCOUNTS', label: 'Manage Accounts' },
    { id: 'VIEW_REPORTS', label: 'View & Download Reports' },
  ];

  const loadOperators = async () => {
    try {
      const data = await fetchOperators();
      setOperators(data);
    } catch (err) {
      console.error('Failed loading operators:', err);
    }
  };

  useEffect(() => {
    loadOperators();
  }, []);

  const handlePermissionChange = (permId) => {
    if (selectedPermissions.includes(permId)) {
      setSelectedPermissions(selectedPermissions.filter((p) => p !== permId));
    } else {
      setSelectedPermissions([...selectedPermissions, permId]);
    }
  };

  const handleCreate = async (e) => {
    e.preventDefault();
    if (!username) return;

    setLoading(true);
    try {
      await createOperator({
        username,
        email,
        password,
        role: 'OPERATOR',
        region,
        permissions: selectedPermissions.join(','),
        enabled: true,
      });

      setUsername('');
      setEmail('');
      setShowModal(false);
      await loadOperators();
    } catch (err) {
      alert(err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleToggleEnabled = async (op) => {
    try {
      await updateOperator(op.id, { enabled: !op.enabled });
      await loadOperators();
    } catch (err) {
      alert(err.message);
    }
  };

  return (
    <div className="glass-card">
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '1.25rem' }}>
        <div>
          <h3>Superadmin Multi-Region Operator Management</h3>
          <p style={{ fontSize: '0.8rem', color: 'var(--text-muted)' }}>
            Provision regional operators & assign fine-grained jurisdiction permissions
          </p>
        </div>
        <button
          className="badge badge-purple"
          style={{ cursor: 'pointer', display: 'flex', alignItems: 'center', gap: '0.35rem', padding: '0.5rem 1rem' }}
          onClick={() => setShowModal(!showModal)}
        >
          <UserPlus size={16} /> Create Regional Operator
        </button>
      </div>

      {showModal && (
        <form onSubmit={handleCreate} style={{ background: 'rgba(10, 15, 26, 0.85)', padding: '1.25rem', borderRadius: '12px', marginBottom: '1.25rem', border: '1px solid var(--accent-purple)' }}>
          <h4 style={{ marginBottom: '1rem', color: '#c084fc' }}>Provision New Regional Operator</h4>
          
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr 1fr', gap: '1rem' }}>
            <div className="form-group">
              <label className="form-label">Username</label>
              <input
                type="text"
                className="form-input"
                placeholder="e.g. latam_op"
                value={username}
                onChange={(e) => setUsername(e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Email Address</label>
              <input
                type="email"
                className="form-input"
                placeholder="operator@financial.com"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
              />
            </div>

            <div className="form-group">
              <label className="form-label">Password</label>
              <input
                type="password"
                className="form-input"
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                required
              />
            </div>

            <div className="form-group">
              <label className="form-label">Regional Jurisdiction</label>
              <select className="form-select" value={region} onChange={(e) => setRegion(e.target.value)}>
                <option value="US-EAST">US-EAST (North America USD)</option>
                <option value="EU-WEST">EU-WEST (Europe EUR/GBP)</option>
                <option value="APAC-INDIA">APAC-INDIA (Asia INR)</option>
                <option value="GLOBAL">GLOBAL (Unrestricted Multi-Region)</option>
              </select>
            </div>
          </div>

          <div style={{ marginTop: '0.75rem' }}>
            <label className="form-label" style={{ display: 'block', marginBottom: '0.5rem' }}>Granted Operator Permissions</label>
            <div style={{ display: 'flex', flexWrap: 'wrap', gap: '0.75rem' }}>
              {availablePermissions.map((p) => (
                <label
                  key={p.id}
                  style={{ display: 'flex', alignItems: 'center', gap: '0.35rem', background: 'rgba(255,255,255,0.03)', padding: '0.4rem 0.75rem', borderRadius: '8px', border: '1px solid var(--border-glass)', cursor: 'pointer', fontSize: '0.85rem' }}
                >
                  <input
                    type="checkbox"
                    checked={selectedPermissions.includes(p.id)}
                    onChange={() => handlePermissionChange(p.id)}
                  />
                  {p.label}
                </label>
              ))}
            </div>
          </div>

          <div style={{ display: 'flex', gap: '0.75rem', justifyContent: 'flex-end', marginTop: '1.25rem' }}>
            <button type="button" onClick={() => setShowModal(false)} style={{ background: 'none', border: 'none', color: 'var(--text-muted)', cursor: 'pointer' }}>
              Cancel
            </button>
            <button type="submit" className="btn-primary" disabled={loading} style={{ width: 'auto', padding: '0.5rem 1.5rem' }}>
              Provision Operator
            </button>
          </div>
        </form>
      )}

      <div className="table-container">
        <table className="custom-table">
          <thead>
            <tr>
              <th>Operator Username</th>
              <th>Role</th>
              <th>Assigned Region</th>
              <th>Granted Permissions</th>
              <th>Status</th>
              <th>Action</th>
            </tr>
          </thead>
          <tbody>
            {operators.map((op) => (
              <tr key={op.id}>
                <td style={{ fontWeight: 600 }}>{op.username}</td>
                <td>
                  <span className={`badge ${op.role === 'SUPERADMIN' ? 'badge-purple' : 'badge-blue'}`}>
                    {op.role}
                  </span>
                </td>
                <td>
                  <span className={`badge ${op.region === 'GLOBAL' ? 'badge-purple' : op.region === 'US-EAST' ? 'badge-blue' : op.region === 'EU-WEST' ? 'badge-emerald' : 'badge-amber'}`}>
                    <Globe size={12} /> {op.region}
                  </span>
                </td>
                <td style={{ fontSize: '0.8rem' }}>
                  {op.permissions?.split(',').map((perm) => (
                    <span key={perm} className="badge badge-blue" style={{ fontSize: '0.65rem', marginRight: '0.25rem', marginBottom: '0.25rem' }}>
                      {perm.trim()}
                    </span>
                  ))}
                </td>
                <td>
                  <span className={`badge ${op.enabled ? 'badge-emerald' : 'badge-rose'}`}>
                    {op.enabled ? 'Active' : 'Disabled'}
                  </span>
                </td>
                <td>
                  {op.role !== 'SUPERADMIN' && (
                    <button
                      className={`badge ${op.enabled ? 'badge-rose' : 'badge-emerald'}`}
                      style={{ cursor: 'pointer', border: '1px solid var(--border-glass)' }}
                      onClick={() => handleToggleEnabled(op)}
                    >
                      <Power size={12} /> {op.enabled ? 'Disable' : 'Enable'}
                    </button>
                  )}
                </td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
