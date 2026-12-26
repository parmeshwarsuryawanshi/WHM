import { NavLink, Outlet, useNavigate } from 'react-router-dom';
import {
  Boxes,
  Building2,
  ClipboardList,
  Layers,
  LayoutDashboard,
  PackageCheck,
  Receipt,
  ShieldCheck,
  Truck,
  Workflow,
} from 'lucide-react';
import { useAppStore, type WorkspaceId } from '../store/useAppStore';

const NAV_BY_WS: Record<WorkspaceId, Array<{ to: string; label: string; icon: typeof Boxes }>> = {
  wms: [
    { to: '/wms/dashboard', label: 'Command Center', icon: LayoutDashboard },
    { to: '/wms/inventory', label: 'Inventory Balances', icon: Boxes },
    { to: '/wms/receiving', label: 'Inbound Receiving', icon: PackageCheck },
    { to: '/wms/outbound', label: 'Outbound Fulfillment', icon: Truck },
    { to: '/wms/billing', label: 'GST Billing & Challan', icon: Receipt },
  ],
  studio: [
    { to: '/studio/apps', label: 'Apps & Entities', icon: Layers },
    { to: '/studio/workflows', label: 'Workflows & Rules', icon: Workflow },
  ],
  admin: [
    { to: '/admin/tenants', label: 'Tenants & 3PL Owners', icon: Building2 },
    { to: '/admin/roles', label: 'Roles & Permissions', icon: ShieldCheck },
  ],
  portal: [
    { to: '/portal', label: 'Owner Stock & Orders', icon: ClipboardList },
  ],
};

const WORKSPACES: Array<{ id: WorkspaceId; label: string; defaultPath: string }> = [
  { id: 'wms', label: 'WMS', defaultPath: '/wms/dashboard' },
  { id: 'studio', label: 'Studio', defaultPath: '/studio/apps' },
  { id: 'admin', label: 'Admin', defaultPath: '/admin/tenants' },
  { id: 'portal', label: '3PL', defaultPath: '/portal' },
];

export function AppShell() {
  const { activeWorkspace, activeOwnerAccount, setWorkspace, setOwnerAccount } = useAppStore();
  const navigate = useNavigate();

  const handleSwitch = (ws: WorkspaceId, defaultPath: string) => {
    setWorkspace(ws);
    navigate(defaultPath);
  };

  return (
    <div className="wos-shell">
      <aside className="wos-sidebar">
        <div className="wos-brand">
          <div className="wos-brand-badge">WOS</div>
          <span>WarehouseOS</span>
        </div>

        <div className="wos-ws-switch" role="tablist" aria-label="Workspace Switcher">
          {WORKSPACES.map((ws) => (
            <button
              key={ws.id}
              type="button"
              className={`wos-ws-btn ${activeWorkspace === ws.id ? 'active' : ''}`}
              onClick={() => handleSwitch(ws.id, ws.defaultPath)}
            >
              {ws.label}
            </button>
          ))}
        </div>

        <nav className="wos-nav" aria-label="Primary Navigation">
          {NAV_BY_WS[activeWorkspace].map(({ to, label, icon: Icon }) => (
            <NavLink key={to} to={to} className={({ isActive }) => (isActive ? 'active' : '')}>
              <Icon size={16} />
              <span>{label}</span>
            </NavLink>
          ))}
        </nav>
      </aside>

      <div className="wos-main">
        <header className="wos-topbar">
          <div className="wos-topbar-left">
            <span className="wos-owner-chip">
              Owner Scope:
              <select
                aria-label="3PL Inventory Owner Scope"
                value={activeOwnerAccount}
                onChange={(e) => setOwnerAccount(e.target.value)}
                style={{ border: 0, background: 'transparent', fontWeight: 600, fontSize: 12 }}
              >
                <option>All Authorized Owners</option>
                <option>Internal Owner</option>
                <option>3PL Client — Demo A</option>
              </select>
            </span>
          </div>
          <NavLink to="/login" style={{ fontSize: 13, color: '#475569', textDecoration: 'none' }}>
            Sign Out
          </NavLink>
        </header>

        <main className="wos-content">
          <Outlet />
        </main>
      </div>
    </div>
  );
}
