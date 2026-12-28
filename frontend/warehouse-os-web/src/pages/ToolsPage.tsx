import { useState } from 'react';

const EXPORT_ROWS = [
  { sku: 'SKU-AUTO-101', location: 'Z1-A01-R01-B01', owner: 'Internal Owner', onHand: 120, reserved: 20, blocked: 5, available: 95 },
  { sku: 'SKU-FMCG-204', location: 'Z2-B03-R02-B04', owner: '3PL Client — Demo A', onHand: 450, reserved: 100, blocked: 0, available: 350 },
  { sku: 'SKU-PHRM-009', location: 'Z3-C01-R01-B02', owner: '3PL Client — Demo A', onHand: 80, reserved: 10, blocked: 12, available: 58 },
];

function csvCell(value: string | number): string {
  const s = String(value);
  return /[",\n]/.test(s) ? `"${s.replace(/"/g, '""')}"` : s;
}

export function ToolsPage() {
  const [labelCode, setLabelCode] = useState('Z1-A01-R01-B01');
  const [labelTitle, setLabelTitle] = useState('Storage Bin Label');
  const [labelSub, setLabelSub] = useState('Warehouse: WH-MUM-01 · Owner: Internal');
  const [exportedNote, setExportedNote] = useState('');

  const handleExportCsv = () => {
    const header = ['SKU', 'Location', 'OwnerAccount', 'OnHand', 'Reserved', 'Blocked', 'Available'];
    const lines = [
      header.join(','),
      ...EXPORT_ROWS.map((r) =>
        [r.sku, r.location, r.owner, r.onHand, r.reserved, r.blocked, r.available].map(csvCell).join(','),
      ),
    ];
    const blob = new Blob([lines.join('\n')], { type: 'text/csv;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `warehouseos-inventory-${new Date().toISOString().slice(0, 10)}.csv`;
    a.click();
    URL.revokeObjectURL(url);
    setExportedNote(`Downloaded ${EXPORT_ROWS.length} rows as RFC 4180 CSV.`);
  };

  // Deterministic visual barcode pattern from string chars (for print preview)
  const bars = labelCode
    .toUpperCase()
    .split('')
    .flatMap((ch, idx) => {
      const n = ch.charCodeAt(0);
      return [(n % 3) + 1, ((n >> 2) % 2) + 1, ((idx + n) % 3) + 1];
    });

  return (
    <>
      <div className="wos-page-header">
        <div>
          <h1 className="wos-page-title">Labels &amp; CSV Export Tools</h1>
          <p className="wos-page-sub">
            v1.1 operations utilities: RFC 4180 inventory CSV export and printable bin/carton barcode labels.
          </p>
        </div>
        <span className="wos-badge blue">v1.1 Tools</span>
      </div>

      <div className="wos-grid-2">
        <div className="wos-card wos-form-stack">
          <div className="wos-card-title">Inventory CSV Export</div>
          <p className="wos-page-sub" style={{ margin: 0 }}>
            Exports current SKU balances (including <code>owner_account</code> and{' '}
            <code>Available = OnHand - Reserved - Blocked</code>) for Excel, Tally, or audits.
          </p>
          <div className="wos-kv-list">
            <div className="wos-kv-row">
              <span>Format</span>
              <strong>CSV (UTF-8, RFC 4180)</strong>
            </div>
            <div className="wos-kv-row">
              <span>Rows Ready</span>
              <strong>{EXPORT_ROWS.length}</strong>
            </div>
          </div>
          <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
            <button type="button" className="wos-btn-primary" onClick={handleExportCsv}>
              Download Inventory CSV
            </button>
          </div>
          {exportedNote && <div className="wos-alert success">{exportedNote}</div>}
        </div>

        <div className="wos-card wos-form-stack">
          <div className="wos-card-title">Printable Barcode Label</div>
          <label className="wos-field">
            Code (Bin / Carton / SKU)
            <input
              className="wos-input"
              value={labelCode}
              onChange={(e) => setLabelCode(e.target.value)}
            />
          </label>
          <div className="wos-grid-2">
            <label className="wos-field">
              Label Title
              <input
                className="wos-input"
                value={labelTitle}
                onChange={(e) => setLabelTitle(e.target.value)}
              />
            </label>
            <label className="wos-field">
              Metadata Line
              <input
                className="wos-input"
                value={labelSub}
                onChange={(e) => setLabelSub(e.target.value)}
              />
            </label>
          </div>

          <div
            className="wos-label-preview"
            style={{
              border: '2px dashed var(--wos-border-strong)',
              borderRadius: 'var(--wos-radius)',
              padding: 16,
              background: '#fff',
              color: '#0f172a',
              textAlign: 'center',
            }}
          >
            <div style={{ fontSize: 11, fontWeight: 700, textTransform: 'uppercase', letterSpacing: '0.06em', color: '#475569' }}>
              {labelTitle}
            </div>
            <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'stretch', height: 48, gap: 2, margin: '12px auto', maxWidth: 260 }}>
              {bars.slice(0, 42).map((w, i) => (
                <div
                  key={i}
                  style={{
                    width: w * 2,
                    background: i % 2 === 0 ? '#0f172a' : 'transparent',
                  }}
                />
              ))}
            </div>
            <div style={{ fontFamily: 'ui-monospace, monospace', fontSize: 18, fontWeight: 800, letterSpacing: '0.08em' }}>
              {labelCode || 'CODE'}
            </div>
            <div style={{ fontSize: 11, color: '#64748b', marginTop: 4 }}>{labelSub}</div>
          </div>

          <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
            <button type="button" className="wos-btn-secondary" onClick={() => window.print()}>
              Print Label
            </button>
          </div>
        </div>
      </div>
    </>
  );
}
