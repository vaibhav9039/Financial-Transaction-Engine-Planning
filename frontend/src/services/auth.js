const AUTH_KEY = 'financial_engine_auth';

export async function login(username, password) {
  const res = await fetch('/api/v1/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ username, password }),
  });

  if (!res.ok) {
    const errorData = await res.json().catch(() => ({}));
    throw new Error(errorData.error || 'Invalid credentials');
  }

  const data = await res.json();
  localStorage.setItem(AUTH_KEY, JSON.stringify(data));
  return data;
}

export function getStoredAuth() {
  const data = localStorage.getItem(AUTH_KEY);
  if (!data) return null;
  try {
    return JSON.parse(data);
  } catch {
    return null;
  }
}

export function logout() {
  localStorage.removeItem(AUTH_KEY);
}

export function getAuthHeader() {
  const auth = getStoredAuth();
  if (auth && auth.token) {
    return { Authorization: `Bearer ${auth.token}` };
  }
  return {};
}
