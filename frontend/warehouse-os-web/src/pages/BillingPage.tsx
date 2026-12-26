import { useState } from 'react';
import { fetchGstQuote, type GstQuoteResponse } from '../lib/apiClient';

function computeLocalQuote(
  taxableValue: number,
  gstRatePercent: number,
  supplierStateCode: string,
  recipientStateCode: string,
): GstQuoteResponse {
  const isIntraState = supplierStateCode.trim() === recipientStateCode.trim();
  const totalTax = Number(((taxableValue * gstRatePercent) / 100).toFixed(2));
  const cgstAmount = isIntraState ? Number((totalTax / 2).toFixed(2)) : 0;
  const sgstAmount = isIntraState ? Number((totalTax - cgstAmount).toFixed(2)) : 0;
  const igstAmount = isIntraState ? 0 : totalTax;
  return {
    taxableValue: Number(taxableValue.toFixed(2)),
    cgstAmount,
    sgstAmount,
    igstAmount,
    totalTax,
    grandTotal: Number((taxableValue + totalTax).toFixed(2)),
  };
}

export function BillingPage() {
  const [taxableValue, setTaxableValue] = useState('10000');
  const [gstRatePercent, setGstRatePercent] = useState('18');
  const [supplierState, setSupplierState] = useState('27');
  const [recipientState, setRecipientState] = useState('27');
  const [quote, setQuote] = useState<GstQuoteResponse>(() => computeLocalQuote(10000, 18, '27', '27'));
  const [source, setSource] = useState<'local' | 'api'>('local');
  const [loading, setLoading] = useState(false);

  const handleCalculate = async (e: React.FormEvent) => {
    e.preventDefault();
    const val = Number(taxableValue) || 0;
    const rate = Number(gstRatePercent) || 0;
    setLoading(true);
    try {
      const apiResult = await fetchGstQuote({
        taxableValue: val,
        gstRatePercent: rate,
        supplierStateCode: supplierState,
        recipientStateCode: recipientState,
      });
      setQuote(apiResult);
      setSource('api');
    } catch {
      setQuote(computeLocalQuote(val, rate, supplierState, recipientState));
      setSource('local');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div>
      <h1 style={{ fontSize: 22, marginBottom: 6 }}>GST Billing &amp; Delivery Challan</h1>
      <p style={{ color: '#64748b', marginTop: 0, marginBottom: 20 }}>
        Bizonet-parity intra-state (CGST/SGST) and inter-state (IGST) quote calculator backed by{' '}
        <code>/api/v1/billing/gst-quote</code>.
      </p>

      <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 20, maxWidth: 920 }}>
        <form className="wos-card" onSubmit={handleCalculate} style={{ display: 'grid', gap: 12 }}>
          <label style={{ display: 'grid', gap: 4, fontSize: 13 }}>
            <span>Taxable Value (INR)</span>
            <input
              type="number"
              min="0"
              step="0.01"
              value={taxableValue}
              onChange={(e) => setTaxableValue(e.target.value)}
            />
          </label>
          <label style={{ display: 'grid', gap: 4, fontSize: 13 }}>
            <span>GST Rate (%)</span>
            <select value={gstRatePercent} onChange={(e) => setGstRatePercent(e.target.value)}>
              <option value="0">0%</option>
              <option value="5">5%</option>
              <option value="12">12%</option>
              <option value="18">18%</option>
              <option value="28">28%</option>
            </select>
          </label>
          <div style={{ display: 'grid', gridTemplateColumns: '1fr 1fr', gap: 12 }}>
            <label style={{ display: 'grid', gap: 4, fontSize: 13 }}>
              <span>Supplier State Code</span>
              <input value={supplierState} onChange={(e) => setSupplierState(e.target.value)} />
            </label>
            <label style={{ display: 'grid', gap: 4, fontSize: 13 }}>
              <span>Recipient State Code</span>
              <input value={recipientState} onChange={(e) => setRecipientState(e.target.value)} />
            </label>
          </div>
          <button type="submit" disabled={loading}>
            {loading ? 'Calculating...' : 'Calculate GST Quote'}
          </button>
        </form>

        <div className="wos-card" style={{ display: 'grid', gap: 8, alignContent: 'start' }}>
          <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center' }}>
            <strong>Tax Breakdown</strong>
            <span style={{ fontSize: 11, color: '#64748b' }}>
              Source: {source === 'api' ? 'Live API' : 'Local Preview (API offline)'}
            </span>
          </div>
          <div style={{ display: 'flex', justifyContent: 'space-between' }}>
            <span>Taxable Value</span>
            <span>₹{quote.taxableValue.toFixed(2)}</span>
          </div>
          <div style={{ display: 'flex', justifyContent: 'space-between' }}>
            <span>CGST</span>
            <span>₹{quote.cgstAmount.toFixed(2)}</span>
          </div>
          <div style={{ display: 'flex', justifyContent: 'space-between' }}>
            <span>SGST</span>
            <span>₹{quote.sgstAmount.toFixed(2)}</span>
          </div>
          <div style={{ display: 'flex', justifyContent: 'space-between' }}>
            <span>IGST</span>
            <span>₹{quote.igstAmount.toFixed(2)}</span>
          </div>
          <hr style={{ width: '100%', border: 0, borderTop: '1px solid #e2e8f0' }} />
          <div style={{ display: 'flex', justifyContent: 'space-between', fontWeight: 700, fontSize: 16 }}>
            <span>Grand Total</span>
            <span>₹{quote.grandTotal.toFixed(2)}</span>
          </div>
        </div>
      </div>
    </div>
  );
}
