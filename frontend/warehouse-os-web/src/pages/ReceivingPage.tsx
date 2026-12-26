import { useState } from 'react';
import { postReceipt, type ReceiptSummaryResponse } from '../lib/apiClient';

export function ReceivingPage() {
  const [receiptNumber, setReceiptNumber] = useState('GRN-2026-0001');
  const [qtyExpected, setQtyExpected] = useState('100');
  const [qtyReceived, setQtyReceived] = useState('100');
  const [qtyDamaged, setQtyDamaged] = useState('0');
  const [result, setResult] = useState<ReceiptSummaryResponse | null>(null);
  const [statusNote, setStatusNote] = useState('');
  const [submitting, setSubmitting] = useState(false);

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    const expected = Number(qtyExpected) || 0;
    const received = Number(qtyReceived) || 0;
    const damaged = Number(qtyDamaged) || 0;
    const idempotencyKey = crypto.randomUUID();

    setSubmitting(true);
    setStatusNote('');
    try {
      const apiRes = await postReceipt(
        {
          orgId: '00000000-0000-0000-0000-000000000001',
          warehouseId: '00000000-0000-0000-0000-000000000002',
          ownerAccountId: '00000000-0000-0000-0000-000000000003',
          receiptNumber,
          lines: [
            {
              skuId: '00000000-0000-0000-0000-000000000004',
              dockLocationId: '00000000-0000-0000-0000-000000000005',
              qtyExpected: expected,
              qtyReceived: received,
              qtyDamaged: damaged,
            },
          ],
        },
        idempotencyKey,
      );
      setResult(apiRes);
      setStatusNote(`Posted via live API (Idempotency-Key: ${idempotencyKey})`);
    } catch {
      const hasDiscrepancy = received !== expected || damaged > 0;
      setResult({
        id: idempotencyKey,
        receiptNumber,
        status: hasDiscrepancy ? 'PARTIALLY_RECEIVED' : 'POSTED',
        hasDiscrepancy,
      });
      setStatusNote('API offline — simulated local GRN preview.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div>
      <h1 style={{ fontSize: 22, marginBottom: 6 }}>Inbound Receiving (GRN)</h1>
      <p style={{ color: '#64748b', marginTop: 0, marginBottom: 20 }}>
        Posts goods receipts atomically via <code>POST /api/v1/receipts</code> with an automatic{' '}
        <code>Idempotency-Key</code>.
      </p>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20, maxWidth: 920 }}>
        <form className="wos-card" onSubmit={handleSubmit} style={{ display: 'grid', gap: 12 }}>
          <label style={{ display: 'grid', gap: 4, fontSize: 13 }}>
            <span>GRN / Receipt Number</span>
            <input value={receiptNumber} onChange={(e) => setReceiptNumber(e.target.value)} required />
          </label>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr 1fr', gap: 10 }}>
            <label style={{ display: 'grid', gap: 4, fontSize: 13 }}>
              <span>Expected Qty</span>
              <input type="number" min="0" value={qtyExpected} onChange={(e) => setQtyExpected(e.target.value)} />
            </label>
            <label style={{ display: 'grid', gap: 4, fontSize: 13 }}>
              <span>Received Qty</span>
              <input type="number" min="0" value={qtyReceived} onChange={(e) => setQtyReceived(e.target.value)} />
            </label>
            <label style={{ display: 'grid', gap: 4, fontSize: 13 }}>
              <span>Damaged Qty</span>
              <input type="number" min="0" value={qtyDamaged} onChange={(e) => setQtyDamaged(e.target.value)} />
            </label>
          </div>
          <button type="submit" disabled={submitting}>
            {submitting ? 'Posting GRN...' : 'Post Goods Receipt'}
          </button>
        </form>

        <div className="wos-card" style={{ display: 'grid', gap: 8, alignContent: 'start' }}>
          <strong>Latest GRN Result</strong>
          {result ? (
            <>
              <div>Receipt: <strong>{result.receiptNumber}</strong></div>
              <div>Status: <strong>{result.status}</strong></div>
              <div>Discrepancy Flag: <strong>{result.hasDiscrepancy ? 'YES' : 'NO'}</strong></div>
              <div style={{ fontSize: 12, color: '#64748b' }}>{statusNote}</div>
            </>
          ) : (
            <p style={{ margin: 0, color: '#64748b', fontSize: 13 }}>
              Submit a receipt to verify idempotent posting and discrepancy detection.
            </p>
          )}
        </div>
      </div>
    </div>
  );
}
