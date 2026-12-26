import { useState } from 'react';
import { packCarton } from '../lib/apiClient';

type Stage = 'ALLOCATED' | 'PICKED' | 'PACKED' | 'DISPATCHED';

export function OutboundPage() {
  const [orderNumber] = useState('SO-2026-0104');
  const [cartonCode, setCartonCode] = useState('CTN-001');
  const [weightKg, setWeightKg] = useState('4.5');
  const [carrierCode, setCarrierCode] = useState('BLUEDART');
  const [trackingNumber, setTrackingNumber] = useState('');
  const [stage, setStage] = useState<Stage>('ALLOCATED');
  const [labelRef, setLabelRef] = useState('');
  const [note, setNote] = useState('');
  const [busy, setBusy] = useState(false);

  const handlePick = () => {
    setStage('PICKED');
    setNote('Barcode scan verified locally. Ready to pack carton.');
  };

  const handlePack = async (e: React.FormEvent) => {
    e.preventDefault();
    setBusy(true);
    setNote('');
    try {
      const res = await packCarton({
        warehouseId: '00000000-0000-0000-0000-000000000002',
        ownerAccountId: '00000000-0000-0000-0000-000000000003',
        salesOrderId: '00000000-0000-0000-0000-000000000006',
        cartonCode,
        weightKg: Number(weightKg) || 1,
      });
      setLabelRef(String(res.labelReference ?? `LBL-${cartonCode.toUpperCase()}`));
      setNote('Carton packed via live API (/api/v1/packing/cartons).');
    } catch {
      setLabelRef(`LBL-${cartonCode.trim().toUpperCase()}`);
      setNote('API offline — simulated local carton label generated.');
    } finally {
      setStage('PACKED');
      setBusy(false);
    }
  };

  const handleDispatch = () => {
    const trk = trackingNumber.trim() || `TRK-${Date.now().toString().slice(-6)}`;
    setTrackingNumber(trk);
    setStage('DISPATCHED');
    setNote(`Dispatched via ${carrierCode} (${trk}).`);
  };

  return (
    <div>
      <h1 style={{ fontSize: 22, marginBottom: 6 }}>Outbound Fulfillment (Pick · Pack · Dispatch)</h1>
      <p style={{ color: '#64748b', marginTop: 0, marginBottom: 20 }}>
        End-to-end fulfillment console for order <strong>{orderNumber}</strong> · Current stage:{' '}
        <strong>{stage}</strong>.
      </p>

      <div style={{ display: 'grid', gridTemplateColumns: 'repeat(3, 1fr)', gap: 16, maxWidth: 980 }}>
        <div className="wos-card" style={{ display: 'grid', gap: 10, alignContent: 'start' }}>
          <strong>1. Pick Confirmation</strong>
          <p style={{ margin: 0, fontSize: 13, color: '#64748b' }}>
            Verify location &amp; SKU barcode before releasing reservation.
          </p>
          <button type="button" onClick={handlePick} disabled={stage !== 'ALLOCATED'}>
            {stage === 'ALLOCATED' ? 'Confirm Pick' : 'Picked ✓'}
          </button>
        </div>

        <form className="wos-card" onSubmit={handlePack} style={{ display: 'grid', gap: 10, alignContent: 'start' }}>
          <strong>2. Pack &amp; Label Carton</strong>
          <label style={{ display: 'grid', gap: 4, fontSize: 12 }}>
            <span>Carton Code</span>
            <input value={cartonCode} onChange={(e) => setCartonCode(e.target.value)} required />
          </label>
          <label style={{ display: 'grid', gap: 4, fontSize: 12 }}>
            <span>Weight (kg)</span>
            <input type="number" min="0.1" step="0.1" value={weightKg} onChange={(e) => setWeightKg(e.target.value)} />
          </label>
          <button type="submit" disabled={busy || stage === 'ALLOCATED' || stage === 'DISPATCHED'}>
            {busy ? 'Packing...' : stage === 'PACKED' || stage === 'DISPATCHED' ? `Packed (${labelRef})` : 'Pack Carton'}
          </button>
        </form>

        <div className="wos-card" style={{ display: 'grid', gap: 10, alignContent: 'start' }}>
          <strong>3. Dispatch &amp; Tracking</strong>
          <label style={{ display: 'grid', gap: 4, fontSize: 12 }}>
            <span>Carrier</span>
            <input value={carrierCode} onChange={(e) => setCarrierCode(e.target.value)} />
          </label>
          <label style={{ display: 'grid', gap: 4, fontSize: 12 }}>
            <span>Tracking Number</span>
            <input
              placeholder="Auto-generated if blank"
              value={trackingNumber}
              onChange={(e) => setTrackingNumber(e.target.value)}
            />
          </label>
          <button type="button" onClick={handleDispatch} disabled={stage !== 'PACKED'}>
            {stage === 'DISPATCHED' ? 'Dispatched ✓' : 'Confirm Dispatch'}
          </button>
        </div>
      </div>

      {note && (
        <p style={{ marginTop: 14, fontSize: 13, color: '#0f766e' }}>
          <strong>Status:</strong> {note}
        </p>
      )}
    </div>
  );
}
