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
    <>
      <div className="wos-page-header">
        <div>
          <h1 className="wos-page-title">3PL Customer Portal</h1>
          <p className="wos-page-sub">
            Read-only visibility strictly isolated by <code>owner_account_id</code>.
          </p>
        </div>
        <span className="wos-badge blue">Scope: {activeOwnerAccount}</span>
      </div>

      <div className="wos-card wos-card-flush">
        <div className="wos-table-wrap">
          <table className="wos-table">
            <thead>
              <tr>
                <th>Order #</th>
                <th>Items</th>
                <th>Owner Account</th>
                <th>Status</th>
                <th>Tracking</th>
              </tr>
            </thead>
            <tbody>
              {visibleOrders.map((order) => (
                <tr key={order.orderNumber}>
                  <td style={{ fontWeight: 600 }}>{order.orderNumber}</td>
                  <td>{order.skuSummary}</td>
                  <td>{order.ownerAccount}</td>
                  <td>
                    <span
                      className={`wos-badge ${
                        order.status === 'DELIVERED' || order.status === 'DISPATCHED' ? 'green' : 'blue'
                      }`}
                    >
                      {order.status}
                    </span>
                  </td>
                  <td><code>{order.trackingNumber}</code></td>
                </tr>
              ))}
              {visibleOrders.length === 0 && (
                <tr>
                  <td colSpan={5} className="wos-table-empty">
                    No orders found for the selected owner account.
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
