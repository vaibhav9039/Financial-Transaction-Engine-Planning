import React, { useState, useEffect } from 'react';
import Sidebar from './components/Sidebar';
import Navbar from './components/Navbar';
import StatsCards from './components/StatsCards';
import TransferSimulator from './components/TransferSimulator';
import SagaVisualizer from './components/SagaVisualizer';
import LedgerInspector from './components/LedgerInspector';
import AccountManager from './components/AccountManager';
import ReportsPanel from './components/ReportsPanel';
import OperatorManagementPanel from './components/OperatorManagementPanel';
import EnterpriseToolbar from './components/EnterpriseToolbar';
import LoginPage from './components/LoginPage';
import {
  fetchAccounts,
  createAccount,
  executeTransfer,
  fetchJournalEntries,
  fetchTrialBalance,
  subscribeSagaStream,
} from './services/api';
import { getStoredAuth, logout as authLogout } from './services/auth';

export default function App() {
  const [userAuth, setUserAuth] = useState(() => getStoredAuth());
  const [activeView, setActiveView] = useState('dashboard');
  const [accounts, setAccounts] = useState([]);
  const [journalEntries, setJournalEntries] = useState([]);
  const [trialBalance, setTrialBalance] = useState(null);
  const [activeSaga, setActiveSaga] = useState(null);
  const [loading, setLoading] = useState(false);
  const [isStreamConnected, setIsStreamConnected] = useState(false);

  const loadData = async () => {
    if (!userAuth) return;
    try {
      const [accs, journals, tb] = await Promise.all([
        fetchAccounts(),
        fetchJournalEntries(),
        fetchTrialBalance(),
      ]);
      setAccounts(accs);
      setJournalEntries(journals);
      setTrialBalance(tb);
    } catch (err) {
      console.error('Failed loading dashboard data:', err);
    }
  };

  useEffect(() => {
    if (userAuth) {
      loadData();

      const unsubscribe = subscribeSagaStream(
        (eventData) => {
          setIsStreamConnected(true);
          setActiveSaga(eventData);
          loadData();
        },
        () => setIsStreamConnected(false)
      );

      return () => unsubscribe();
    }
  }, [userAuth]);

  const handleLoginSuccess = (authData) => {
    setUserAuth(authData);
  };

  const handleLogout = () => {
    authLogout();
    setUserAuth(null);
  };

  const handleExecuteTransfer = async (transferData) => {
    setLoading(true);
    try {
      const res = await executeTransfer(transferData);
      setActiveSaga(res);
      await loadData();
    } catch (err) {
      alert('Error executing transfer: ' + err.message);
    } finally {
      setLoading(false);
    }
  };

  const handleCreateAccount = async (accountData) => {
    try {
      await createAccount(accountData);
      await loadData();
    } catch (err) {
      alert(err.message);
    }
  };

  if (!userAuth) {
    return <LoginPage onLoginSuccess={handleLoginSuccess} />;
  }

  const isSuperadmin = userAuth.role === 'SUPERADMIN';

  return (
    <div className="app-layout">
      {/* Left Navigation Sidebar */}
      <Sidebar
        activeView={activeView}
        setActiveView={setActiveView}
        user={userAuth}
      />

      {/* Main Content View Container */}
      <main className="main-content">
        <Navbar
          isStreamConnected={isStreamConnected}
          user={userAuth}
          onLogout={handleLogout}
        />

        {/* PAGE 1: DASHBOARD OVERVIEW */}
        {activeView === 'dashboard' && (
          <>
            <StatsCards
              trialBalance={trialBalance}
              accountCount={accounts.length}
              journalCount={journalEntries.length}
              onRefresh={loadData}
            />
            <div className="main-grid">
              <TransferSimulator
                accounts={accounts}
                onExecuteTransfer={handleExecuteTransfer}
                loading={loading}
              />
              <SagaVisualizer activeSaga={activeSaga} />
            </div>
          </>
        )}

        {/* PAGE 2: ACCOUNTS & BALANCES */}
        {activeView === 'accounts' && (
          <AccountManager accounts={accounts} onCreateAccount={handleCreateAccount} />
        )}

        {/* PAGE 3: JOURNAL LEDGER ENTRIES */}
        {activeView === 'ledger' && (
          <LedgerInspector journalEntries={journalEntries} />
        )}

        {/* PAGE 4: ENTERPRISE SUITE */}
        {activeView === 'enterprise' && (
          <EnterpriseToolbar user={userAuth} />
        )}

        {/* PAGE 5: OPERATOR CONTROL (SUPERADMIN ONLY) */}
        {activeView === 'operators' && isSuperadmin && (
          <OperatorManagementPanel />
        )}

        {/* PAGE 6: FINANCIAL REPORTS CENTER */}
        {activeView === 'reports' && (
          <ReportsPanel accounts={accounts} />
        )}
      </main>
    </div>
  );
}
