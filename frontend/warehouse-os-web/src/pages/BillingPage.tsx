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
    <>
      <div className="wos-page-header">
        <div>
          <h1 className="wos-page-title">GST Billing &amp; Delivery Challan</h1>
          <p className="wos-page-sub">
            Intra-state (CGST/SGST) and inter-state (IGST) calculator backed by{' '}
            <code>/api/v1/billing/gst-quote</code>.
          </p>
        </div>
        <span className={`wos-badge ${source === 'api' ? 'green' : 'amber'}`}>
          {source === 'api' ? 'Live API' : 'Local Preview'}
        </span>
      </div>

      <div className="wos-grid-2">
        <form className="wos-card wos-form-stack" onSubmit={handleCalculate}>
          <div className="wos-card-title">Invoice Parameters</div>
          <label className="wos-field">
            Taxable Value (INR)
            <input
              className="wos-input tabular"
              type="number"
              min="0"
              step="0.01"
              value={taxableValue}
              onChange={(e) => setTaxableValue(e.target.value)}
            />
          </label>
          <label className="wos-field">
            GST Rate (%)
            <select
              className="wos-select"
              value={gstRatePercent}
              onChange={(e) => setGstRatePercent(e.target.value)}
            >
              <option value="0">0%</option>
              <option value="5">5%</option>
              <option value="12">12%</option>
              <option value="18">18%</option>
              <option value="28">28%</option>
            </select>
          </label>
          <div className="wos-grid-2">
            <label className="wos-field">
              Supplier State Code
              <input
                className="wos-input"
                value={supplierState}
                onChange={(e) => setSupplierState(e.target.value)}
              />
            </label>
            <label className="wos-field">
              Recipient State Code
              <input
                className="wos-input"
                value={recipientState}
                onChange={(e) => setRecipientState(e.target.value)}
              />
            </label>
          </div>
          <div style={{ display: 'flex', justifyContent: 'flex-end' }}>
            <button type="submit" className="wos-btn-primary" disabled={loading}>
              {loading ? 'Calculating…' : 'Calculate GST Quote'}
            </button>
          </div>
        </form>

        <div className="wos-card wos-form-stack">
          <div className="wos-card-title">
            <span>Tax Breakdown</span>
            <span className="wos-badge blue">
              {supplierState.trim() === recipientState.trim() ? 'Intra-State' : 'Inter-State'}
            </span>
          </div>
          <div className="wos-kv-list tabular">
            <div className="wos-kv-row">
              <span>Taxable Value</span>
              <strong>₹{quote.taxableValue.toFixed(2)}</strong>
            </div>
            <div className="wos-kv-row">
              <span>CGST</span>
              <span>₹{quote.cgstAmount.toFixed(2)}</span>
            </div>
            <div className="wos-kv-row">
              <span>SGST</span>
              <span>₹{quote.sgstAmount.toFixed(2)}</span>
            </div>
            <div className="wos-kv-row">
              <span>IGST</span>
              <span>₹{quote.igstAmount.toFixed(2)}</span>
            </div>
            <div className="wos-kv-row wos-kv-total">
              <span>Grand Total</span>
              <span>₹{quote.grandTotal.toFixed(2)}</span>
            </div>
          </div>
        </div>
      </div>
    </>
  );
}
