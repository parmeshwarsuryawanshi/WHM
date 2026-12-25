import { useQuery } from '@tanstack/react-query';
import { fetchSystemInfo } from '../lib/apiClient';

export function DashboardPage() {
  const { data, isError } = useQuery({
    queryKey: ['system-info'],
    queryFn: fetchSystemInfo,
    retry: false,
  });

  return (
    <>
      <div>
        <h1 className="wos-page-title">Warehouse Command Center</h1>
        <p className="wos-page-sub">
          Real-time operational overview — Sprint S01 application shell.
        </p>
      </div>

      <section className="wos-kpi-grid">
        <div className="wos-card">
          <div className="wos-kpi-label">On Hand</div>
          <div className="wos-kpi-value tabular">0.000000</div>
        </div>
        <div className="wos-card">
          <div className="wos-kpi-label">Reserved</div>
          <div className="wos-kpi-value tabular">0.000000</div>
        </div>
        <div className="wos-card">
          <div className="wos-kpi-label">Blocked / Quarantine</div>
          <div className="wos-kpi-value tabular">0.000000</div>
        </div>
        <div className="wos-card">
          <div className="wos-kpi-label">Available (OnHand − Res − Blk)</div>
          <div className="wos-kpi-value tabular">0.000000</div>
        </div>
      </section>

      <section className="wos-card">
        <div className="wos-kpi-label">Backend API Status</div>
        <div style={{ marginTop: 8, fontSize: 14 }}>
          {data ? (
            <>
              <span className="wos-badge green">{data.status}</span>{' '}
              {data.service} v{data.version} ({data.architecture})
            </>
          ) : isError ? (
            <>
              <span className="wos-badge amber">OFFLINE</span>{' '}
              Start Spring Boot API on port 8080 to connect live platform metadata.
            </>
          ) : (
            <span>Checking API…</span>
          )}
        </div>
      </section>
    </>
  );
}

export function InventoryPlaceholderPage() {
  return (
    <>
      <div>
        <h1 className="wos-page-title">Inventory Balances</h1>
        <p className="wos-page-sub">
          Scheduled for Sprint S07 (<code>WOS-INV-001</code>) — tenant + 3PL owner scoped.
        </p>
      </div>
      <div className="wos-card" style={{ padding: 0, overflow: 'hidden' }}>
        <table className="wos-table">
          <thead>
            <tr>
              <th>Owner Account</th>
              <th>Location</th>
              <th>SKU</th>
              <th>Status</th>
              <th>On Hand</th>
              <th>Reserved</th>
              <th>Blocked</th>
              <th>Available</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td colSpan={8} style={{ textAlign: 'center', color: '#64748b', padding: 24 }}>
                No inventory data loaded yet — ledger API lands in Milestone M2.
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </>
  );
}

export function ModulePlaceholderPage({ title, detail }: { title: string; detail: string }) {
  return (
    <>
      <div>
        <h1 className="wos-page-title">{title}</h1>
        <p className="wos-page-sub">{detail}</p>
      </div>
      <div className="wos-card">
        <span className="wos-badge amber">PLANNED</span>{' '}
        <span style={{ fontSize: 14, marginLeft: 8 }}>
          Workspace scaffold is ready; domain screens will be delivered incrementally per the Sprint roadmap.
        </span>
      </div>
    </>
  );
}

export function LoginPage() {
  return (
    <div className="wos-login-wrap">
      <div className="wos-login-card">
        <div className="wos-brand" style={{ color: '#0f172a', padding: 0 }}>
          <div className="wos-brand-badge">WOS</div>
          <span>Sign in to WarehouseOS</span>
        </div>
        <p className="wos-page-sub" style={{ margin: 0 }}>
          Enterprise WMS & Low-Code Platform (Auth lands in Sprint S04).
        </p>
        <input className="wos-input" type="email" placeholder="work@company.com" aria-label="Email" />
        <input className="wos-input" type="password" placeholder="Password" aria-label="Password" />
        <a href="/wms/dashboard" style={{ textDecoration: 'none' }}>
          <button className="wos-btn-primary" type="button" style={{ width: '100%' }}>
            Enter Workspace Shell
          </button>
        </a>
      </div>
    </div>
  );
}
