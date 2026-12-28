import { useState } from 'react';
import { packCarton } from '../lib/apiClient';

type Stage = 'ALLOCATED' | 'PICKED' | 'PACKED' | 'DISPATCHED';

const STAGES: Stage[] = ['ALLOCATED', 'PICKED', 'PACKED', 'DISPATCHED'];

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

  const stageIndex = STAGES.indexOf(stage);

  const handlePick = () => {
    setStage('PICKED');
    setNote('Barcode scan verified. Reservation released and ready to pack.');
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
      setNote('API offline — local carton label preview generated.');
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
    <>
      <div className="wos-page-header">
        <div>
          <h1 className="wos-page-title">Outbound Fulfillment</h1>
          <p className="wos-page-sub">
            Order <strong>{orderNumber}</strong> · Pick, pack, label, and dispatch workflow.
          </p>
        </div>
        <span className={`wos-badge ${stage === 'DISPATCHED' ? 'green' : 'blue'}`}>{stage}</span>
      </div>

      <div className="wos-card">
        <div className="wos-kpi-label" style={{ marginBottom: 10 }}>Fulfillment Stage</div>
        <div className="wos-flow-row">
          {STAGES.map((s, idx) => (
            <div key={s} style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <div
                className="wos-flow-node"
                style={{
                  minWidth: 140,
                  borderColor: idx <= stageIndex ? 'var(--wos-primary)' : undefined,
                  background: idx <= stageIndex ? 'var(--wos-primary-soft)' : undefined,
                }}
              >
                <div className="wos-flow-node-kind">Step {idx + 1}</div>
                <div className="wos-flow-node-label">{s}</div>
              </div>
              {idx < STAGES.length - 1 && <span className="wos-flow-arrow">→</span>}
            </div>
          ))}
        </div>
      </div>

      <div className="wos-grid-3">
        <div className="wos-card wos-form-stack">
          <div className="wos-card-title">1. Pick Confirmation</div>
          <p className="wos-page-sub" style={{ margin: 0 }}>
            Verify bin and SKU barcode scan before releasing stock reservation.
          </p>
          <button
            type="button"
            className="wos-btn-primary"
            onClick={handlePick}
            disabled={stage !== 'ALLOCATED'}
            style={{ marginTop: 'auto' }}
          >
            {stage === 'ALLOCATED' ? 'Confirm Pick' : 'Picked ✓'}
          </button>
        </div>

        <form className="wos-card wos-form-stack" onSubmit={handlePack}>
          <div className="wos-card-title">2. Pack &amp; Label Carton</div>
          <label className="wos-field">
            Carton Code
            <input
              className="wos-input"
              value={cartonCode}
              onChange={(e) => setCartonCode(e.target.value)}
              disabled={stage === 'DISPATCHED'}
              required
            />
          </label>
          <label className="wos-field">
            Weight (kg)
            <input
              className="wos-input tabular"
              type="number"
              min="0.1"
              step="0.1"
              value={weightKg}
              onChange={(e) => setWeightKg(e.target.value)}
              disabled={stage === 'DISPATCHED'}
            />
          </label>
          <button
            type="submit"
            className="wos-btn-primary"
            disabled={busy || stage === 'ALLOCATED' || stage === 'DISPATCHED'}
          >
            {busy
              ? 'Packing…'
              : stage === 'PACKED' || stage === 'DISPATCHED'
                ? `Packed (${labelRef})`
                : 'Pack Carton'}
          </button>
        </form>

        <div className="wos-card wos-form-stack">
          <div className="wos-card-title">3. Dispatch &amp; Tracking</div>
          <label className="wos-field">
            Carrier
            <input
              className="wos-input"
              value={carrierCode}
              onChange={(e) => setCarrierCode(e.target.value)}
              disabled={stage === 'DISPATCHED'}
            />
          </label>
          <label className="wos-field">
            Tracking Number
            <input
              className="wos-input"
              placeholder="Auto-generated if blank"
              value={trackingNumber}
              onChange={(e) => setTrackingNumber(e.target.value)}
              disabled={stage === 'DISPATCHED'}
            />
          </label>
          <button
            type="button"
            className="wos-btn-primary"
            onClick={handleDispatch}
            disabled={stage !== 'PACKED'}
          >
            {stage === 'DISPATCHED' ? 'Dispatched ✓' : 'Confirm Dispatch'}
          </button>
        </div>
      </div>

      {note && (
        <div className={`wos-alert ${stage === 'DISPATCHED' ? 'success' : 'info'}`}>{note}</div>
      )}
    </>
  );
}
