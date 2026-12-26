import { useEffect, useState } from 'react';
import { fetchInventoryBalances, type InventoryBalanceItem } from '../lib/apiClient';
import { useAppStore } from '../store/useAppStore';

const SAMPLE_BALANCES: InventoryBalanceItem[] = [
  { sku: 'SKU-AUTO-101', location: 'Z1-A01-R01-B01', ownerAccount: 'Internal Owner', onHand: 120, reserved: 20, blocked: 5, available: 95 },
  { sku: 'SKU-FMCG-204', location: 'Z2-B03-R02-B04', ownerAccount: '3PL Client — Demo A', onHand: 450, reserved: 100, blocked: 0, available: 350 },
  { sku: 'SKU-PHRM-009', location: 'Z3-C01-R01-B02', ownerAccount: '3PL Client — Demo A', onHand: 80, reserved: 10, blocked: 12, available: 58 },
];

export function InventoryPage() {
  const { activeOwnerAccount } = useAppStore();
  const [query, setQuery] = useState('');
  const [rows, setRows] = useState<InventoryBalanceItem[]>(SAMPLE_BALANCES);
  const [source, setSource] = useState<'api' | 'sample'>('sample');

  useEffect(() => {
    let active = true;
    fetchInventoryBalances()
      .then((data) => {
        if (active && Array.isArray(data) && data.length > 0) {
          setRows(data);
          setSource('api');
        }
      })
      .catch(() => {
        if (active) setSource('sample');
      });
    return () => {
      active = false;
    };
  }, []);

  const filtered = rows.filter((r) => {
    const matchesOwner =
      activeOwnerAccount === 'All Authorized Owners' || r.ownerAccount === activeOwnerAccount;
    const q = query.trim().toLowerCase();
    const matchesQuery =
      !q || r.sku.toLowerCase().includes(q) || r.location.toLowerCase().includes(q);
    return matchesOwner && matchesQuery;
  });

  return (
    <div>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'baseline' }}>
        <h1 style={{ fontSize: 22, marginBottom: 6 }}>Inventory Balances</h1>
        <span style={{ fontSize: 12, color: '#64748b' }}>
          Source: {source === 'api' ? 'Live API' : 'Local Sample (API offline)'}
        </span>
      </div>
      <p style={{ color: '#64748b', marginTop: 0, marginBottom: 16 }}>
        Formula: <code>Available = OnHand - Reserved - Blocked</code> · Scoped by 3PL{' '}
        <code>owner_account_id</code>.
      </p>

      <div style={{ marginBottom: 14 }}>
        <input
          type="search"
          placeholder="Search SKU or bin location..."
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          style={{ width: 300, padding: '8px 10px' }}
        />
      </div>

      <div className="wos-card" style={{ overflowX: 'auto' }}>
        <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 13 }}>
          <thead>
            <tr style={{ textAlign: 'left', borderBottom: '1px solid #e2e8f0' }}>
              <th style={{ padding: 8 }}>SKU</th>
              <th style={{ padding: 8 }}>Location</th>
              <th style={{ padding: 8 }}>Owner Account</th>
              <th style={{ padding: 8, textAlign: 'right' }}>On Hand</th>
              <th style={{ padding: 8, textAlign: 'right' }}>Reserved</th>
              <th style={{ padding: 8, textAlign: 'right' }}>Blocked</th>
              <th style={{ padding: 8, textAlign: 'right' }}>Available</th>
            </tr>
          </thead>
          <tbody>
            {filtered.map((row) => (
              <tr key={`${row.sku}-${row.location}-${row.ownerAccount}`} style={{ borderBottom: '1px solid #f1f5f9' }}>
                <td style={{ padding: 8, fontWeight: 600 }}>{row.sku}</td>
                <td style={{ padding: 8 }}>{row.location}</td>
                <td style={{ padding: 8 }}>{row.ownerAccount}</td>
                <td style={{ padding: 8, textAlign: 'right' }}>{row.onHand.toFixed(2)}</td>
                <td style={{ padding: 8, textAlign: 'right' }}>{row.reserved.toFixed(2)}</td>
                <td style={{ padding: 8, textAlign: 'right' }}>{row.blocked.toFixed(2)}</td>
                <td style={{ padding: 8, textAlign: 'right', fontWeight: 700, color: '#0f766e' }}>
                  {row.available.toFixed(2)}
                </td>
              </tr>
            ))}
            {filtered.length === 0 && (
              <tr>
                <td colSpan={7} style={{ padding: 16, textAlign: 'center', color: '#64748b' }}>
                  No stock balances match the current filter and owner scope.
                </td>
              </tr>
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
