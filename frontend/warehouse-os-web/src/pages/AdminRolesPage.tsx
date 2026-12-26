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
    <div>
      <h1 style={{ fontSize: 22, marginBottom: 6 }}>Roles, Permissions &amp; FLS Matrix</h1>
      <p style={{ color: '#64748b', marginTop: 0, marginBottom: 16 }}>
        RBAC + Org/Warehouse/Owner ABAC + Field-Level Security (FLS) aligned with{' '}
        <code>FieldLevelPolicy</code> and <code>TenantScopeGuard</code>.
      </p>

      <div className="wos-card" style={{ overflowX: 'auto' }}>
        <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 13 }}>
          <thead>
            <tr style={{ textAlign: 'left', borderBottom: '1px solid #e2e8f0' }}>
              <th style={{ padding: 8 }}>Role</th>
              <th style={{ padding: 8 }}>Data Scope (ABAC)</th>
              <th style={{ padding: 8 }}>Granted Permissions</th>
              <th style={{ padding: 8 }}>Unit Cost (FLS)</th>
            </tr>
          </thead>
          <tbody>
            {roles.map((r) => (
              <tr key={r.role} style={{ borderBottom: '1px solid #f1f5f9' }}>
                <td style={{ padding: 8, fontWeight: 600 }}>{r.role}</td>
                <td style={{ padding: 8 }}>{r.scope}</td>
                <td style={{ padding: 8 }}>{r.permissions.join(', ')}</td>
                <td style={{ padding: 8, fontWeight: 600 }}>{r.costFieldAccess}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
