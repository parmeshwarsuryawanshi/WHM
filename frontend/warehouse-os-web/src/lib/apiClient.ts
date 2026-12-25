const API_BASE = import.meta.env.VITE_API_BASE_URL || '/api/v1';

export interface SystemInfo {
  service: string;
  version: string;
  architecture: string;
  status: string;
  timestamp: string;
}

export async function apiGet<T>(path: string): Promise<T> {
  const res = await fetch(`${API_BASE}${path}`, {
    headers: { Accept: 'application/json' },
  });
  if (!res.ok) {
    throw new Error(`API request failed (${res.status}): ${path}`);
  }
  return res.json() as Promise<T>;
}

export function fetchSystemInfo(): Promise<SystemInfo> {
  return apiGet<SystemInfo>('/system/info');
}
