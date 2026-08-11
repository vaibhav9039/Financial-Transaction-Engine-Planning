import React from 'react';
import { LayoutDashboard, Wallet, BookOpen, Briefcase, ShieldCheck, FileSpreadsheet, Activity } from 'lucide-react';

export default function Sidebar({ activeView, setActiveView, user }) {
  const isSuperadmin = user?.role === 'SUPERADMIN';

  const menuItems = [
    { id: 'dashboard', label: 'Dashboard Overview', icon: LayoutDashboard },
    { id: 'accounts', label: 'Accounts & Balances', icon: Wallet },
    { id: 'ledger', label: 'Journal Ledger', icon: BookOpen },
    { id: 'enterprise', label: 'Enterprise Suite', icon: Briefcase },
    ...(isSuperadmin ? [{ id: 'operators', label: 'Operator Control', icon: ShieldCheck }] : []),
    { id: 'reports', label: 'Reports Center', icon: FileSpreadsheet },
  ];

  return (
    <aside className="sidebar">
      <div className="sidebar-brand">
        <div className="brand-icon" style={{ width: '38px', height: '38px' }}>
          <Activity size={20} />
        </div>
        <div>
          <h3 style={{ fontSize: '1rem', lineHeight: '1.2' }}>
            Financial Engine <span className="gradient-text">v1.0</span>
          </h3>
          <span style={{ fontSize: '0.7rem', color: 'var(--text-muted)' }}>Core Banking Ledger</span>
        </div>
      </div>

      <nav className="sidebar-nav">
        {menuItems.map((item) => {
          const Icon = item.icon;
          const isActive = activeView === item.id;
          return (
            <button
              key={item.id}
              className={`sidebar-item ${isActive ? 'active' : ''}`}
              onClick={() => setActiveView(item.id)}
            >
              <Icon size={18} color={isActive ? '#c084fc' : 'var(--text-secondary)'} />
              <span>{item.label}</span>
            </button>
          );
        })}
      </nav>

      <div style={{ marginTop: 'auto', paddingTop: '1rem', borderTop: '1px solid var(--border-glass)', fontSize: '0.75rem', color: 'var(--text-muted)', textAlign: 'center' }}>
        Double-Entry & Saga v1.0
      </div>
    </aside>
  );
}
