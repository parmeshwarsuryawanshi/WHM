import { useState } from 'react';
import { postReceipt, type ReceiptSummaryResponse } from '../lib/apiClient';

export function ReceivingPage() {
  const [receiptNumber, setReceiptNumber] = useState('GRN-2026-0001');
  const [qtyExpected, setQtyExpected] = useState('100');
  const [qtyReceived, setQtyReceived] = useState('100');
  const [qtyDamaged, setQtyDamaged] = useState('0');
  const [result, setResult] = useState<ReceiptSummaryResponse | null>(null);
  const [statusNote, setStatusNote] = useState('');
  const [source, setSource] = useState<'api' | 'local' | null>(null);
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
      setSource('api');
      setStatusNote(`Posted via live API (Idempotency-Key: ${idempotencyKey})`);
    } catch {
      const hasDiscrepancy = received !== expected || damaged > 0;
      setResult({
        id: idempotencyKey,
        receiptNumber,
        status: hasDiscrepancy ? 'PARTIALLY_RECEIVED' : 'POSTED',
        hasDiscrepancy,
      });
      setSource('local');
      setStatusNote('API offline — simulated local GRN preview generated.');
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <>
      <div className="wos-page-header">
        <div>
          <h1 className="wos-page-title">Inbound Receiving (GRN)</h1>
          <p className="wos-page-sub">
            Post goods receipts atomically via <code>POST /api/v1/receipts</code> with an automatic{' '}
            <code>Idempotency-Key</code>.
          </p>
        </div>
        {source && (
          <span className={`wos-badge ${source === 'api' ? 'green' : 'amber'}`}>
            {source === 'api' ? 'Live API' : 'Local Preview'}
          </span>
        )}
      </div>

      <div className="wos-grid-2">
        <form className="wos-card wos-form-stack" onSubmit={handleSubmit}>
          <div className="wos-card-title">Receipt Details</div>
          <label className="wos-field">
            GRN / Receipt Number
            <input
              className="wos-input"
              value={receiptNumber}
              onChange={(e) => setReceiptNumber(e.target.value)}
              required
            />
          </label>
          <div className="wos-grid-3">
            <label className="wos-field">
              Expected Qty
              <input
                className="wos-input tabular"
                type="number"
                min="0"
                value={qtyExpected}
                onChange={(e) => setQtyExpected(e.target.value)}
              />
            </label>
            <label className="wos-field">
              Received Qty
              <input
                className="wos-input tabular"
                type="number"
                min="0"
                value={qtyReceived}
                onChange={(e) => setQtyReceived(e.target.value)}
              />
            </label>
            <label className="wos-field">
              Damaged Qty
              <input
                className="wos-input tabular"
                type="number"
                min="0"
                value={qtyDamaged}
                onChange={(e) => setQtyDamaged(e.target.value)}
              />
            </label>
          </div>
          <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
            <button type="submit" className="wos-btn-primary" disabled={submitting}>
              {submitting ? 'Posting GRN…' : 'Post Goods Receipt'}
            </button>
          </div>
        </form>

        <div className="wos-card wos-form-stack">
          <div className="wos-card-title">Latest GRN Result</div>
          {result ? (
            <>
              <div className="wos-kv-list">
                <div className="wos-kv-row">
                  <span>Receipt Number</span>
                  <strong>{result.receiptNumber}</strong>
                </div>
                <div className="wos-kv-row">
                  <span>Status</span>
                  <span className={`wos-badge ${result.status === 'POSTED' ? 'green' : 'amber'}`}>
                    {result.status}
                  </span>
                </div>
                <div className="wos-kv-row">
                  <span>Discrepancy Flag</span>
                  <span className={`wos-badge ${result.hasDiscrepancy ? 'red' : 'green'}`}>
                    {result.hasDiscrepancy ? 'YES' : 'NO'}
                  </span>
                </div>
              </div>
              {statusNote && (
                <div className={`wos-alert ${source === 'api' ? 'success' : 'info'}`}>{statusNote}</div>
              )}
            </>
          ) : (
            <div className="wos-alert">
              Submit a receipt to verify idempotent posting and discrepancy detection.
            </div>
          )}
        </div>
      </div>
    </>
  );
}
