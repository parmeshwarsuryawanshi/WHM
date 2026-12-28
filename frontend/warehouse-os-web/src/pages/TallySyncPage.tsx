import { useState } from 'react';

function escapeXml(value: string): string {
  return value
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&apos;');
}

export function TallySyncPage() {
  const [voucherType, setVoucherType] = useState<'Sales' | 'Purchase' | 'Receipt'>('Sales');
  const [voucherNumber, setVoucherNumber] = useState('INV-2026-0042');
  const [partyName, setPartyName] = useState('Acme Retail Pvt Ltd');
  const [amount, setAmount] = useState('11800.00');
  const [narration, setNarration] = useState('WarehouseOS outbound dispatch sync');
  const [note, setNote] = useState('');

  const xmlPayload = `<?xml version="1.0" encoding="UTF-8"?>
<ENVELOPE>
  <HEADER>
    <TALLYREQUEST>Import Data</TALLYREQUEST>
  </HEADER>
  <BODY>
    <IMPORTDATA>
      <REQUESTDESC>
        <REPORTNAME>Vouchers</REPORTNAME>
      </REQUESTDESC>
      <REQUESTDATA>
        <TALLYMESSAGE>
          <VOUCHER VCHTYPE="${escapeXml(voucherType)}" ACTION="Create">
            <VOUCHERNUMBER>${escapeXml(voucherNumber)}</VOUCHERNUMBER>
            <PARTYLEDGERNAME>${escapeXml(partyName)}</PARTYLEDGERNAME>
            <NARRATION>${escapeXml(narration)}</NARRATION>
            <ALLLEDGERENTRIES.LIST>
              <LEDGERNAME>${escapeXml(partyName)}</LEDGERNAME>
              <AMOUNT>-${escapeXml(amount)}</AMOUNT>
            </ALLLEDGERENTRIES.LIST>
          </VOUCHER>
        </TALLYMESSAGE>
      </REQUESTDATA>
    </IMPORTDATA>
  </BODY>
</ENVELOPE>`;

  const handleDownload = () => {
    const blob = new Blob([xmlPayload], { type: 'application/xml;charset=utf-8;' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `tally-${voucherNumber.toLowerCase().replace(/[^a-z0-9-]+/g, '-')}.xml`;
    a.click();
    URL.revokeObjectURL(url);
    setNote(`Downloaded XML-escaped Tally voucher for ${voucherNumber}.`);
  };

  return (
    <>
      <div className="wos-page-header">
        <div>
          <h1 className="wos-page-title">Tally XML Sync Console</h1>
          <p className="wos-page-sub">
            Bizonet-parity accounting export generating XML-safe vouchers matching <code>TallyXmlAdapter</code>.
          </p>
        </div>
        <span className="wos-badge blue">v1.1 Integration</span>
      </div>

      <div className="wos-grid-2">
        <div className="wos-card wos-form-stack">
          <div className="wos-card-title">Voucher Parameters</div>
          <label className="wos-field">
            Voucher Type
            <select
              className="wos-select"
              value={voucherType}
              onChange={(e) => setVoucherType(e.target.value as 'Sales' | 'Purchase' | 'Receipt')}
            >
              <option value="Sales">Sales</option>
              <option value="Purchase">Purchase</option>
              <option value="Receipt">Receipt</option>
            </select>
          </label>
          <div className="wos-grid-2">
            <label className="wos-field">
              Voucher Number
              <input className="wos-input" value={voucherNumber} onChange={(e) => setVoucherNumber(e.target.value)} />
            </label>
            <label className="wos-field">
              Amount (INR)
              <input className="wos-input tabular" type="number" step="0.01" value={amount} onChange={(e) => setAmount(e.target.value)} />
            </label>
          </div>
          <label className="wos-field">
            Party Ledger Name
            <input className="wos-input" value={partyName} onChange={(e) => setPartyName(e.target.value)} />
          </label>
          <label className="wos-field">
            Narration
            <input className="wos-input" value={narration} onChange={(e) => setNarration(e.target.value)} />
          </label>
          <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
            <button type="button" className="wos-btn-primary" onClick={handleDownload}>
              Download Tally XML
            </button>
          </div>
          {note && <div className="wos-alert success">{note}</div>}
        </div>

        <div className="wos-card wos-form-stack">
          <div className="wos-card-title">
            <span>Generated XML Preview</span>
            <span className="wos-badge green">XML-Escaped</span>
          </div>
          <pre
            style={{
              margin: 0,
              padding: 14,
              borderRadius: 'var(--wos-radius-sm)',
              border: '1px solid var(--wos-border)',
              background: 'var(--wos-surface-muted)',
              color: 'var(--wos-text)',
              fontSize: 12,
              overflowX: 'auto',
              lineHeight: 1.5,
            }}
          >
            {xmlPayload}
          </pre>
        </div>
      </div>
    </>
  );
}
