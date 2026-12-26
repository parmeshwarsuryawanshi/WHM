import { useAppStore } from '../store/useAppStore';

interface ClientOrder {
  orderNumber: string;
  skuSummary: string;
  status: 'ALLOCATED' | 'PACKED' | 'DISPATCHED' | 'DELIVERED';
  trackingNumber: string;
  ownerAccount: string;
}

const CLIENT_ORDERS: ClientOrder[] = [
  { orderNumber: 'SO-3PL-1001', skuSummary: 'SKU-FMCG-204 × 50', status: 'DISPATCHED', trackingNumber: 'BD-889201', ownerAccount: '3PL Client — Demo A' },
  { orderNumber: 'SO-3PL-1002', skuSummary: 'SKU-PHRM-009 × 20', status: 'ALLOCATED', trackingNumber: '—', ownerAccount: '3PL Client — Demo A' },
  { orderNumber: 'SO-INT-2041', skuSummary: 'SKU-AUTO-101 × 15', status: 'DELIVERED', trackingNumber: 'DL-441092', ownerAccount: 'Internal Owner' },
];

export function CustomerPortalPage() {
  const { activeOwnerAccount } = useAppStore();

  const visibleOrders = CLIENT_ORDERS.filter(
    (o) => activeOwnerAccount === 'All Authorized Owners' || o.ownerAccount === activeOwnerAccount,
  );

  return (
    <div>
      <h1 style={{ fontSize: 22, marginBottom: 6 }}>3PL Customer Portal</h1>
      <p style={{ color: '#64748b', marginTop: 0, marginBottom: 16 }}>
        Read-only visibility strictly isolated by <code>owner_account_id</code> (Current Scope:{' '}
        <strong>{activeOwnerAccount}</strong>).
      </p>

      <div className="wos-card" style={{ overflowX: 'auto' }}>
        <table style={{ width: '100%', borderCollapse: 'collapse', fontSize: 13 }}>
          <thead>
            <tr style={{ textAlign: 'left', borderBottom: '1px solid #e2e8f0' }}>
              <th style={{ padding: 8 }}>Order #</th>
              <th style={{ padding: 8 }}>Items</th>
              <th style={{ padding: 8 }}>Owner Account</th>
              <th style={{ padding: 8 }}>Status</th>
              <th style={{ padding: 8 }}>Tracking</th>
            </tr>
          </thead>
          <tbody>
            {visibleOrders.map((order) => (
              <tr key={order.orderNumber} style={{ borderBottom: '1px solid #f1f5f9' }}>
                <td style={{ padding: 8, fontWeight: 600 }}>{order.orderNumber}</td>
                <td style={{ padding: 8 }}>{order.skuSummary}</td>
                <td style={{ padding: 8 }}>{order.ownerAccount}</td>
                <td style={{ padding: 8, fontWeight: 600, color: '#0f766e' }}>{order.status}</td>
                <td style={{ padding: 8 }}>{order.trackingNumber}</td>
              </tr>
            ))}
          </tbody>
        </table>
      </div>
    </div>
  );
}
