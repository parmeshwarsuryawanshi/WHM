import { useState } from 'react';

interface RoleRow {
  role: string;
  scope: string;
  permissions: string[];
  costFieldAccess: 'VISIBLE' | 'MASKED' | 'HIDDEN';
}

const DEFAULT_ROLES: RoleRow[] = [
  {
    role: 'TENANT_ADMIN',
    scope: 'All Orgs / All Warehouses',
    permissions: ['TENANT_WRITE', 'IAM_WRITE', 'INV_READ', 'INV_ADJUST', 'STUDIO_PUBLISH'],
    costFieldAccess: 'VISIBLE',
  },
  {
    role: 'WAREHOUSE_MANAGER',
    scope: 'Assigned Warehouses',
    permissions: ['INV_READ', 'INV_ADJUST', 'INB_POST', 'OUT_ALLOCATE', 'WORKFLOW_APPROVE'],
    costFieldAccess: 'MASKED',
  },
  {
    role: 'PDA_OPERATOR',
    scope: 'Assigned Warehouse',
    permissions: ['INV_READ', 'PICK_CONFIRM', 'PUTAWAY_CONFIRM'],
    costFieldAccess: 'HIDDEN',
  },
  {
    role: 'THREE_PL_CLIENT',
    scope: 'Single owner_account_id',
    permissions: ['INV_READ', 'ORDER_CREATE', 'SHIPMENT_TRACK'],
    costFieldAccess: 'HIDDEN',
  },
];

export function AdminRolesPage() {
  const [roles] = useState<RoleRow[]>(DEFAULT_ROLES);

  return (
    <>
      <div className="wos-page-header">
        <div>
          <h1 className="wos-page-title">Roles, Permissions &amp; FLS Matrix</h1>
          <p className="wos-page-sub">
            RBAC + Org/Warehouse/Owner ABAC + Field-Level Security (FLS) aligned with{' '}
            <code>FieldLevelPolicy</code> and <code>TenantScopeGuard</code>.
          </p>
        </div>
        <span className="wos-badge blue">{roles.length} Roles</span>
      </div>

      <div className="wos-card wos-card-flush">
        <div className="wos-table-wrap">
          <table className="wos-table">
            <thead>
              <tr>
                <th>Role</th>
                <th>Data Scope (ABAC)</th>
                <th>Granted Permissions</th>
                <th>Unit Cost (FLS)</th>
              </tr>
            </thead>
            <tbody>
              {roles.map((r) => (
                <tr key={r.role}>
                  <td style={{ fontWeight: 600 }}><code>{r.role}</code></td>
                  <td>{r.scope}</td>
                  <td>
                    <div style={{ display: 'flex', flexWrap: 'wrap', gap: 4 }}>
                      {r.permissions.map((p) => (
                        <span key={p} className="wos-badge blue" style={{ textTransform: 'none' }}>
                          {p}
                        </span>
                      ))}
                    </div>
                  </td>
                  <td>
                    <span
                      className={`wos-badge ${
                        r.costFieldAccess === 'VISIBLE'
                          ? 'green'
                          : r.costFieldAccess === 'MASKED'
                            ? 'amber'
                            : 'red'
                      }`}
                    >
                      {r.costFieldAccess}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}
