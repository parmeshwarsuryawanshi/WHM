import { useState } from 'react';

interface OwnerRow {
  id: string;
  tenant: string;
  ownerCode: string;
  name: string;
  type: 'INTERNAL' | 'THREE_PL_CLIENT';
  status: 'ACTIVE' | 'SUSPENDED';
}

const INITIAL_OWNERS: OwnerRow[] = [
  { id: '1', tenant: 'Acme Logistics', ownerCode: 'OWN-INT', name: 'Internal Owner', type: 'INTERNAL', status: 'ACTIVE' },
  { id: '2', tenant: 'Acme Logistics', ownerCode: '3PL-DEMO-A', name: '3PL Client — Demo A', type: 'THREE_PL_CLIENT', status: 'ACTIVE' },
];

export function AdminTenantsPage() {
  const [owners, setOwners] = useState<OwnerRow[]>(INITIAL_OWNERS);
  const [ownerCode, setOwnerCode] = useState('');
  const [name, setName] = useState('');
  const [type, setType] = useState<'INTERNAL' | 'THREE_PL_CLIENT'>('THREE_PL_CLIENT');

  const handleAdd = (e: React.FormEvent) => {
    e.preventDefault();
    if (!ownerCode.trim() || !name.trim()) return;
    setOwners((prev) => [
      ...prev,
      {
        id: crypto.randomUUID(),
        tenant: 'Acme Logistics',
        ownerCode: ownerCode.trim().toUpperCase(),
        name: name.trim(),
        type,
        status: 'ACTIVE',
      },
    ]);
    setOwnerCode('');
    setName('');
  };

  return (
    <div>
      <h1 style={{ fontSize: 22, marginBottom: 6 }}>Tenants &amp; 3PL Inventory Owners</h1>
      <p style={{ color: '#64748b', marginTop: 0, marginBottom: 16 }}>
        Multi-tenant isolation enforced via PostgreSQL RLS (<code>tenant_id</code>) and 3PL stock
        segregation via <code>owner_account_id</code>.
      </p>

      <form className="wos-card" onSubmit={handleAdd} style={{ display: 'flex', gap: 10, flexWrap: 'wrap', marginBottom: 16 }}>
        <input
          placeholder="Owner Code (e.g. 3PL-PHARMA)"
          value={ownerCode}
          onChange={(e) => setOwnerCode(e.target.value)}
          required
        />
        <input
          placeholder="Account Name"
          value={name}
          onChange={(e) => setName(e.target.value)}
          required
        />
        <select value={type} onChange={(e) => setType(e.target.value as 'INTERNAL' | 'THREE_PL_CLIENT')}>
          <option value="THREE_PL_CLIENT">3PL Client</option>
          <option value="INTERNAL">Internal Owner</option>
        </select>
        <button type="submit">Add Owner Account</button>
      </form>

      <div className="wos-card" style={{ overflowX: 'auto' }}>
        <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 13 }}>
          <thead>
            <tr style={{ textAlign: 'left', borderBottom: '1px solid #e2e8f0' }}>
              <th style={{ padding: 8 }}>Tenant</th>
              <th style={{ padding: 8 }}>Owner Code</th>
              <th style={{ padding: 8 }}>Account Name</th>
              <th style={{ padding: 8 }}>Type</th>
              <th style={{ padding: 8 }}>Status</th>
            </tr>
          </thead>
          <tbody>
            {owners.map((row) => (
              <tr key={row.id} style={{ borderBottom: '1px solid #f1f5f9' }}>
                <td style={{ padding: 8 }}>{row.tenant}</td>
                <td style={{ padding: 8, fontWeight: 600 }}>{row.ownerCode}</td>
                <td style={{ padding: 8 }}>{row.name}</td>
                <td style={{ padding: 8 }}>{row.type}</td>
                <td style={{ padding: 8, color: '#0f766e', fontWeight: 600 }}>{row.status}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
