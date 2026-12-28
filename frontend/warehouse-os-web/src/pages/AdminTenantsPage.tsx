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
    <>
      <div className="wos-page-header">
        <div>
          <h1 className="wos-page-title">Tenants &amp; 3PL Inventory Owners</h1>
          <p className="wos-page-sub">
            Multi-tenant isolation via PostgreSQL RLS (<code>tenant_id</code>) and 3PL stock
            segregation via <code>owner_account_id</code>.
          </p>
        </div>
        <span className="wos-badge blue">{owners.length} Owners</span>
      </div>

      <form className="wos-card wos-form-row" onSubmit={handleAdd}>
        <label className="wos-field" style={{ flex: '1 1 180px' }}>
          Owner Code
          <input
            className="wos-input"
            placeholder="e.g. 3PL-PHARMA"
            value={ownerCode}
            onChange={(e) => setOwnerCode(e.target.value)}
            required
          />
        </label>
        <label className="wos-field" style={{ flex: '2 1 220px' }}>
          Account Name
          <input
            className="wos-input"
            placeholder="Client legal name"
            value={name}
            onChange={(e) => setName(e.target.value)}
            required
          />
        </label>
        <label className="wos-field" style={{ flex: '1 1 160px' }}>
          Owner Type
          <select
            className="wos-select"
            value={type}
            onChange={(e) => setType(e.target.value as 'INTERNAL' | 'THREE_PL_CLIENT')}
          >
            <option value="THREE_PL_CLIENT">3PL Client</option>
            <option value="INTERNAL">Internal Owner</option>
          </select>
        </label>
        <button type="submit" className="wos-btn-primary">
          Add Owner Account
        </button>
      </form>

      <div className="wos-card wos-card-flush">
        <div className="wos-table-wrap">
          <table className="wos-table">
            <thead>
              <tr>
                <th>Tenant</th>
                <th>Owner Code</th>
                <th>Account Name</th>
                <th>Type</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {owners.map((row) => (
                <tr key={row.id}>
                  <td>{row.tenant}</td>
                  <td style={{ fontWeight: 600 }}><code>{row.ownerCode}</code></td>
                  <td>{row.name}</td>
                  <td>
                    <span className={`wos-badge ${row.type === 'THREE_PL_CLIENT' ? 'blue' : 'amber'}`}>
                      {row.type}
                    </span>
                  </td>
                  <td>
                    <span className="wos-badge green">{row.status}</span>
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
