import { useState } from 'react';

type WorkflowStatus = 'DRAFT' | 'TESTING' | 'PUBLISHED';

interface FlowStep {
  id: string;
  kind: 'TRIGGER' | 'CONDITION' | 'APPROVAL' | 'ACTION';
  label: string;
}

export function WorkflowBuilderPage() {
  const [name, setName] = useState('stock_adj_approval');
  const [triggerEvent, setTriggerEvent] = useState('inventory.adjustment.submitted');
  const [thresholdQty, setThresholdQty] = useState('10000');
  const [approverRole, setApproverRole] = useState('WAREHOUSE_MANAGER');
  const [version, setVersion] = useState(1);
  const [status, setStatus] = useState<WorkflowStatus>('DRAFT');
  const [testQty, setTestQty] = useState('12500');
  const [simResult, setSimResult] = useState<string | null>(null);

  const editable = status === 'DRAFT';

  const steps: FlowStep[] = [
    { id: '1', kind: 'TRIGGER', label: `On ${triggerEvent}` },
    { id: '2', kind: 'CONDITION', label: `|qty| > ${thresholdQty || '0'} units` },
    { id: '3', kind: 'APPROVAL', label: `Approval: ${approverRole}` },
    { id: '4', kind: 'ACTION', label: 'Post Ledger + Audit + Notify' },
  ];

  const simulate = () => {
    const qty = Math.abs(Number(testQty) || 0);
    const threshold = Number(thresholdQty) || 0;
    if (qty > threshold) {
      setSimResult(`WAITING_APPROVAL -> routed to ${approverRole} (v${version})`);
    } else {
      setSimResult(`COMPLETED -> auto-approved below threshold (v${version})`);
    }
  };

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12 }}>
        <div>
          <h1 className="wos-page-title">Workflow & Approval Designer</h1>
          <p className="wos-page-sub">
            Flow: <code>{name}</code> · Version <strong>v{version}</strong> ·{' '}
            <span className={`wos-badge ${status === 'PUBLISHED' ? 'green' : status === 'TESTING' ? 'amber' : 'red'}`}>
              {status}
            </span>
          </p>
        </div>
        <div style={{ display: 'flex', gap: 8 }}>
          {status !== 'PUBLISHED' ? (
            <button
              type="button"
              className="wos-btn-primary"
              onClick={() => setStatus(status === 'DRAFT' ? 'TESTING' : 'PUBLISHED')}
            >
              {status === 'DRAFT' ? 'Send to Testing' : `Publish Immutable v${version}`}
            </button>
          ) : (
            <button
              type="button"
              className="wos-btn-primary"
              onClick={() => {
                setVersion((v) => v + 1);
                setStatus('DRAFT');
              }}
            >
              Create Draft v{version + 1}
            </button>
          )}
        </div>
      </div>

      <div className="wos-card" style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: 12 }}>
        <label style={{ fontSize: 12, fontWeight: 600 }}>
          Workflow API Name
          <input className="wos-input" disabled={!editable} value={name} onChange={(e) => setName(e.target.value)} />
        </label>
        <label style={{ fontSize: 12, fontWeight: 600 }}>
          Trigger Event
          <select className="wos-input" disabled={!editable} value={triggerEvent} onChange={(e) => setTriggerEvent(e.target.value)}>
            <option value="inventory.adjustment.submitted">inventory.adjustment.submitted</option>
            <option value="inbound.receipt.discrepancy">inbound.receipt.discrepancy</option>
            <option value="outbound.order.shortfall">outbound.order.shortfall</option>
          </select>
        </label>
        <label style={{ fontSize: 12, fontWeight: 600 }}>
          Approval Threshold (Qty)
          <input className="wos-input" type="number" disabled={!editable} value={thresholdQty} onChange={(e) => setThresholdQty(e.target.value)} />
        </label>
        <label style={{ fontSize: 12, fontWeight: 600 }}>
          Approver Role
          <input className="wos-input" disabled={!editable} value={approverRole} onChange={(e) => setApproverRole(e.target.value)} />
        </label>
      </div>

      <div className="wos-card" style={{ display: 'flex', flexDirection: 'column', gap: 10 }}>
        <div className="wos-kpi-label">Visual Execution Flow</div>
        <div style={{ display: 'flex', flexWrap: 'wrap', alignItems: 'center', gap: 10 }}>
          {steps.map((s, idx) => (
            <div key={s.id} style={{ display: 'flex', alignItems: 'center', gap: 10 }}>
              <div style={{ border: '1px solid #cbd5e1', borderRadius: 10, padding: '10px 14px', background: '#f8fafc', minWidth: 165 }}>
                <div style={{ fontSize: 10, fontWeight: 700, color: '#1d4ed8', textTransform: 'uppercase' }}>{s.kind}</div>
                <div style={{ fontSize: 13, fontWeight: 600, marginTop: 2 }}>{s.label}</div>
              </div>
              {idx < steps.length - 1 && <span style={{ color: '#64748b', fontWeight: 700 }}>→</span>}
            </div>
          ))}
        </div>
      </div>

      <div className="wos-card" style={{ display: 'flex', alignItems: 'center', gap: 10, flexWrap: 'wrap' }}>
        <span className="wos-kpi-label">Dry-Run Simulator</span>
        <input className="wos-input" style={{ width: 160 }} type="number" value={testQty} onChange={(e) => setTestQty(e.target.value)} aria-label="Test quantity" />
        <button type="button" className="wos-btn-primary" onClick={simulate}>Simulate Event</button>
        {simResult && <span className={`wos-badge ${simResult.startsWith('WAITING') ? 'amber' : 'green'}`}>{simResult}</span>}
      </div>
    </>
  );
}
