import { useQuery } from '@tanstack/react-query';
import { Link } from 'react-router-dom';
import { fetchSystemInfo } from '../lib/apiClient';

export function DashboardPage() {
  const { data, isError } = useQuery({
    queryKey: ['system-info'],
    queryFn: fetchSystemInfo,
    retry: false,
  });

  return (
    <>
      <div className="wos-page-header">
        <div>
          <h1 className="wos-page-title">Warehouse Command Center</h1>
          <p className="wos-page-sub">
            Real-time operational overview across inventory, inbound, outbound, and billing.
          </p>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: 8 }}>
          {data ? (
            <span className="wos-badge green">API {data.status}</span>
          ) : isError ? (
            <span className="wos-badge amber">API Offline — Preview Mode</span>
          ) : (
            <span className="wos-badge blue">Checking API…</span>
          )}
        </div>
      </div>

      <section className="wos-kpi-grid" aria-label="Inventory KPIs">
        <div className="wos-card">
          <div className="wos-kpi-label">On Hand</div>
          <div className="wos-kpi-value tabular">650.00</div>
          <div className="wos-kpi-meta">3 active SKUs · 3 bins</div>
        </div>
        <div className="wos-card">
          <div className="wos-kpi-label">Reserved</div>
          <div className="wos-kpi-value tabular">130.00</div>
          <div className="wos-kpi-meta">Allocated to open orders</div>
        </div>
        <div className="wos-card">
          <div className="wos-kpi-label">Blocked / Quarantine</div>
          <div className="wos-kpi-value tabular">17.00</div>
          <div className="wos-kpi-meta">Pending QC disposition</div>
        </div>
        <div className="wos-card">
          <div className="wos-kpi-label">Available Stock</div>
          <div className="wos-kpi-value tabular" style={{ color: 'var(--wos-green)' }}>
            503.00
          </div>
          <div className="wos-kpi-meta">OnHand − Reserved − Blocked</div>
        </div>
      </section>

      <section>
        <h2 className="wos-kpi-label" style={{ marginBottom: 10 }}>
          Quick Operational Workflows
        </h2>
        <div className="wos-grid-auto">
          <Link to="/wms/inventory" className="wos-action-card">
            <strong>Inventory Balances</strong>
            <span>Inspect SKU stock by bin and 3PL owner scope.</span>
          </Link>
          <Link to="/wms/receiving" className="wos-action-card">
            <strong>Inbound Receiving (GRN)</strong>
            <span>Post goods receipts with idempotency keys.</span>
          </Link>
          <Link to="/wms/outbound" className="wos-action-card">
            <strong>Outbound Fulfillment</strong>
            <span>Confirm picks, pack cartons, and dispatch shipments.</span>
          </Link>
          <Link to="/wms/billing" className="wos-action-card">
            <strong>GST Billing &amp; Challan</strong>
            <span>Compute intra-state CGST/SGST and inter-state IGST.</span>
          </Link>
        </div>
      </section>

      <section className="wos-card">
        <div className="wos-kpi-label">Platform Service Status</div>
        <div style={{ marginTop: 8, fontSize: 13.5, color: 'var(--wos-text-secondary)' }}>
          {data ? (
            <>
              Connected to <strong>{data.service}</strong> v{data.version} ({data.architecture}).
            </>
          ) : isError ? (
            <>
              Spring Boot API on port <code>8080</code> is not reachable. Screens are running safely with interactive
              local previews.
            </>
          ) : (
            <span>Checking backend connection…</span>
          )}
        </div>
      </section>
    </>
  );
}

export function LoginPage() {
  return (
    <div className="wos-login-wrap">
      <div className="wos-login-card">
        <div className="wos-brand" style={{ color: 'var(--wos-text)', padding: 0 }}>
          <div className="wos-brand-badge">WOS</div>
          <span>WarehouseOS</span>
        </div>
        <div>
          <h1 style={{ margin: 0, fontSize: 18, fontWeight: 700 }}>Sign in to your workspace</h1>
          <p className="wos-page-sub" style={{ marginTop: 4 }}>
            Multi-tenant Enterprise WMS &amp; Low-Code Platform.
          </p>
        </div>
        <label className="wos-field">
          Work Email
          <input className="wos-input" type="email" placeholder="you@company.com" />
        </label>
        <label className="wos-field">
          Password
          <input className="wos-input" type="password" placeholder="••••••••" />
        </label>
        <Link to="/wms/dashboard" style={{ textDecoration: 'none' }}>
          <button className="wos-btn-primary" type="button" style={{ width: '100%' }}>
            Enter Workspace
          </button>
        </Link>
      </div>
    </div>
  );
}
