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
    <>
      <div className="wos-page-header">
        <div>
          <h1 className="wos-page-title">Inventory Balances</h1>
          <p className="wos-page-sub">
            <code>Available = OnHand - Reserved - Blocked</code> · Scoped by 3PL{' '}
            <code>owner_account_id</code>.
          </p>
        </div>
        <span className={`wos-badge ${source === 'api' ? 'green' : 'amber'}`}>
          {source === 'api' ? 'Live API' : 'Sample Preview'}
        </span>
      </div>

      <div className="wos-toolbar">
        <input
          className="wos-input wos-search-input"
          type="search"
          placeholder="Search SKU or bin location…"
          aria-label="Search SKU or bin location"
          value={query}
          onChange={(e) => setQuery(e.target.value)}
        />
        <span className="wos-page-sub" style={{ margin: 0 }}>
          Showing <strong>{filtered.length}</strong> of {rows.length} balance rows
        </span>
      </div>

      <div className="wos-card wos-card-flush">
        <div className="wos-table-wrap">
          <table className="wos-table">
            <thead>
              <tr>
                <th>SKU</th>
                <th>Location</th>
                <th>Owner Account</th>
                <th className="num">On Hand</th>
                <th className="num">Reserved</th>
                <th className="num">Blocked</th>
                <th className="num">Available</th>
              </tr>
            </thead>
            <tbody>
              {filtered.map((row) => (
                <tr key={`${row.sku}-${row.location}-${row.ownerAccount}`}>
                  <td style={{ fontWeight: 600 }}>{row.sku}</td>
                  <td><code>{row.location}</code></td>
                  <td>{row.ownerAccount}</td>
                  <td className="num">{row.onHand.toFixed(2)}</td>
                  <td className="num">{row.reserved.toFixed(2)}</td>
                  <td className="num">{row.blocked.toFixed(2)}</td>
                  <td className="num" style={{ fontWeight: 700, color: 'var(--wos-green)' }}>
                    {row.available.toFixed(2)}
                  </td>
                </tr>
              ))}
              {filtered.length === 0 && (
                <tr>
                  <td colSpan={7} className="wos-table-empty">
                    No stock balances match the current search and owner scope.
                  </td>
                </tr>
              )}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}
