import { getAuthHeader } from './auth';

const API_BASE = '/api/v1';

function getHeaders(customHeaders = {}) {
  return {
    'Content-Type': 'application/json',
    ...getAuthHeader(),
    ...customHeaders,
  };
}

export async function fetchAccounts() {
  const res = await fetch(`${API_BASE}/accounts`, { headers: getHeaders() });
  if (!res.ok) throw new Error('Failed to fetch accounts');
  return res.json();
}

export async function createAccount(data) {
  const res = await fetch(`${API_BASE}/accounts`, {
    method: 'POST',
    headers: getHeaders(),
    body: JSON.stringify(data),
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.error || 'Failed to create account');
  }
  return res.json();
}

export async function executeTransfer(data) {
  const res = await fetch(`${API_BASE}/transfers`, {
    method: 'POST',
    headers: getHeaders(),
    body: JSON.stringify(data),
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.error || 'Failed to execute transfer');
  }
  return res.json();
}

export async function fetchJournalEntries() {
  const res = await fetch(`${API_BASE}/ledger/entries`, { headers: getHeaders() });
  if (!res.ok) throw new Error('Failed to fetch journal entries');
  return res.json();
}

export async function fetchTrialBalance() {
  const res = await fetch(`${API_BASE}/ledger/trial-balance`, { headers: getHeaders() });
  if (!res.ok) throw new Error('Failed to fetch trial balance');
  return res.json();
}

// Superadmin Operator Management APIs
export async function fetchOperators() {
  const res = await fetch(`${API_BASE}/admin/operators`, { headers: getHeaders() });
  if (!res.ok) throw new Error('Failed to fetch operators');
  return res.json();
}

export async function createOperator(data) {
  const res = await fetch(`${API_BASE}/admin/operators`, {
    method: 'POST',
    headers: getHeaders(),
    body: JSON.stringify(data),
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.error || 'Failed to create operator');
  }
  return res.json();
}

export async function updateOperator(id, data) {
  const res = await fetch(`${API_BASE}/admin/operators/${id}`, {
    method: 'PUT',
    headers: getHeaders(),
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error('Failed to update operator');
  return res.json();
}

export async function deleteOperator(id) {
  const res = await fetch(`${API_BASE}/admin/operators/${id}`, {
    method: 'DELETE',
    headers: getHeaders(),
  });
  if (!res.ok) throw new Error('Failed to delete operator');
}

// Enterprise Feature 1: Reconciliation APIs
export async function runReconciliation() {
  const res = await fetch(`${API_BASE}/reconciliation/run`, {
    method: 'POST',
    headers: getHeaders(),
  });
  if (!res.ok) throw new Error('Failed to run reconciliation audit');
  return res.json();
}

export async function fetchReconciliationHistory() {
  const res = await fetch(`${API_BASE}/reconciliation/history`, { headers: getHeaders() });
  if (!res.ok) throw new Error('Failed to fetch reconciliation history');
  return res.json();
}

// Enterprise Feature 2: Daily Interest APIs
export async function processDailyInterest() {
  const res = await fetch(`${API_BASE}/interest/process-daily`, {
    method: 'POST',
    headers: getHeaders(),
  });
  if (!res.ok) throw new Error('Failed to process daily interest yield');
  return res.json();
}

export async function fetchInterestHistory() {
  const res = await fetch(`${API_BASE}/interest/history`, { headers: getHeaders() });
  if (!res.ok) throw new Error('Failed to fetch interest accrual history');
  return res.json();
}

// Enterprise Feature 3: Compliance Holds APIs
export async function fetchComplianceHolds() {
  const res = await fetch(`${API_BASE}/compliance/holds`, { headers: getHeaders() });
  if (!res.ok) throw new Error('Failed to fetch compliance holds');
  return res.json();
}

export async function approveComplianceHold(id) {
  const res = await fetch(`${API_BASE}/compliance/holds/${id}/approve`, {
    method: 'POST',
    headers: getHeaders(),
  });
  if (!res.ok) throw new Error('Failed to approve compliance hold');
  return res.json();
}

export async function rejectComplianceHold(id) {
  const res = await fetch(`${API_BASE}/compliance/holds/${id}/reject`, {
    method: 'POST',
    headers: getHeaders(),
  });
  if (!res.ok) throw new Error('Failed to reject compliance hold');
  return res.json();
}

// Enterprise Feature 4: Dynamic FX Rates APIs
export async function fetchFxRates() {
  const res = await fetch(`${API_BASE}/fx-rates`, { headers: getHeaders() });
  if (!res.ok) throw new Error('Failed to fetch FX rates');
  return res.json();
}

export async function updateFxRate(data) {
  const res = await fetch(`${API_BASE}/fx-rates`, {
    method: 'PUT',
    headers: getHeaders(),
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error('Failed to update FX rate and spread');
  return res.json();
}

// Enterprise Feature 5: Webhooks APIs
export async function fetchWebhooks() {
  const res = await fetch(`${API_BASE}/webhooks`, { headers: getHeaders() });
  if (!res.ok) throw new Error('Failed to fetch webhooks');
  return res.json();
}

export async function registerWebhook(data) {
  const res = await fetch(`${API_BASE}/webhooks`, {
    method: 'POST',
    headers: getHeaders(),
    body: JSON.stringify(data),
  });
  if (!res.ok) throw new Error('Failed to register webhook');
  return res.json();
}

export async function deleteWebhook(id) {
  const res = await fetch(`${API_BASE}/webhooks/${id}`, {
    method: 'DELETE',
    headers: getHeaders(),
  });
  if (!res.ok) throw new Error('Failed to delete webhook');
}

// Report Downloads
export function getReportDownloadUrl(reportType, format, accountId = null) {
  if (reportType === 'trial-balance') {
    return `${API_BASE}/reports/trial-balance/${format}`;
  } else if (reportType === 'account-statement' && accountId) {
    return `${API_BASE}/reports/account-statement/${accountId}/${format}`;
  } else if (reportType === 'saga-audit') {
    return `${API_BASE}/reports/saga-audit/csv`;
  }
  return '#';
}

export async function downloadReportFile(url, defaultFilename) {
  const res = await fetch(url, { headers: getAuthHeader() });
  if (!res.ok) throw new Error('Failed to download report file');

  const blob = await res.blob();
  const blobUrl = window.URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = blobUrl;
  a.download = defaultFilename;
  document.body.appendChild(a);
  a.click();
  a.remove();
  window.URL.revokeObjectURL(blobUrl);
}

export function subscribeSagaStream(onEvent, onError) {
  const eventSource = new EventSource(`${API_BASE}/saga/stream`);

  eventSource.addEventListener('SAGA_UPDATE', (event) => {
    try {
      const data = JSON.parse(event.data);
      onEvent(data);
    } catch (err) {
      console.error('Error parsing SSE event:', err);
    }
  });

  eventSource.onerror = (err) => {
    if (onError) onError(err);
  };

  return () => eventSource.close();
}
