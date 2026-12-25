import { useState } from 'react';

type FieldType = 'TEXT' | 'DECIMAL' | 'PICKLIST' | 'BOOLEAN' | 'DATE';
type ConfigStatus = 'DRAFT' | 'TESTING' | 'PUBLISHED';

interface StudioField {
  apiName: string;
  label: string;
  type: FieldType;
  required: boolean;
}

const INITIAL_FIELDS: StudioField[] = [
  { apiName: 'inspectionGrade', label: 'Inspection Grade', type: 'PICKLIST', required: true },
  { apiName: 'temperatureC', label: 'Temperature (C)', type: 'DECIMAL', required: true },
  { apiName: 'sealIntact', label: 'Seal Intact', type: 'BOOLEAN', required: false },
];

export function StudioBuilderPage() {
  const [entityName, setEntityName] = useState('c_pallet_inspection');
  const [version, setVersion] = useState(1);
  const [status, setStatus] = useState<ConfigStatus>('DRAFT');
  const [fields, setFields] = useState<StudioField[]>(INITIAL_FIELDS);
  const [newLabel, setNewLabel] = useState('');
  const [newType, setNewType] = useState<FieldType>('TEXT');
  const [newRequired, setNewRequired] = useState(false);

  const editable = status === 'DRAFT';

  const addField = () => {
    const trimmed = newLabel.trim();
    if (!editable || !trimmed) return;
    const apiName = trimmed
      .toLowerCase()
      .replace(/[^a-z0-9]+/g, '_')
      .replace(/^_|_$/g, '');
    if (!apiName || fields.some((f) => f.apiName === apiName)) return;
    setFields([...fields, { apiName, label: trimmed, type: newType, required: newRequired }]);
    setNewLabel('');
    setNewRequired(false);
  };

  const advanceLifecycle = () => {
    if (status === 'DRAFT') setStatus('TESTING');
    else if (status === 'TESTING') setStatus('PUBLISHED');
  };

  const cloneNextDraft = () => {
    setVersion((v) => v + 1);
    setStatus('DRAFT');
  };

  return (
    <>
      <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', flexWrap: 'wrap', gap: 12 }}>
        <div>
          <h1 className="wos-page-title">Low-Code Studio — Entity & Form Builder</h1>
          <p className="wos-page-sub">
            Entity: <code>{entityName}</code> · Version <strong>v{version}</strong> ·{' '}
            <span className={`wos-badge ${status === 'PUBLISHED' ? 'green' : status === 'TESTING' ? 'amber' : 'red'}`}>
              {status}
            </span>
          </p>
        </div>
        <div style={{ display: 'flex', gap: 8 }}>
          {status !== 'PUBLISHED' ? (
            <button type="button" className="wos-btn-primary" onClick={advanceLifecycle}>
              {status === 'DRAFT' ? 'Send to Testing' : 'Publish Immutable v' + version}
            </button>
          ) : (
            <button type="button" className="wos-btn-primary" onClick={cloneNextDraft}>
              Create Draft v{version + 1}
            </button>
          )}
        </div>
      </div>

      <div className="wos-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <div className="wos-kpi-label">Entity & Field Metadata</div>
        <input
          className="wos-input"
          value={entityName}
          disabled={!editable}
          onChange={(e) => setEntityName(e.target.value)}
          aria-label="Entity API Name"
        />
        <div style={{ display: 'flex', gap: 8, flexWrap: 'wrap' }}>
          <input
            className="wos-input"
            style={{ flex: 1, minWidth: 180 }}
            placeholder="New field label (e.g. Carrier Seal No)"
            disabled={!editable}
            value={newLabel}
            onChange={(e) => setNewLabel(e.target.value)}
          />
          <select
            className="wos-input"
            style={{ width: 150 }}
            disabled={!editable}
            value={newType}
            onChange={(e) => setNewType(e.target.value as FieldType)}
          >
            <option value="TEXT">TEXT</option>
            <option value="DECIMAL">DECIMAL</option>
            <option value="PICKLIST">PICKLIST</option>
            <option value="BOOLEAN">BOOLEAN</option>
            <option value="DATE">DATE</option>
          </select>
          <label style={{ display: 'inline-flex', alignItems: 'center', gap: 6, fontSize: 13 }}>
            <input
              type="checkbox"
              disabled={!editable}
              checked={newRequired}
              onChange={(e) => setNewRequired(e.target.checked)}
            />
            Required
          </label>
          <button type="button" className="wos-btn-primary" disabled={!editable} onClick={addField}>
            Add Field
          </button>
        </div>
        {!editable && (
          <p className="wos-page-sub" style={{ margin: 0 }}>
            This version is locked ({status}). Publish or clone to a new Draft version to modify fields.
          </p>
        )}
      </div>

      <div className="wos-card" style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
        <div className="wos-kpi-label">Live Generated Form Preview ({fields.length} fields)</div>
        <div style={{ display: 'grid', gridTemplateColumns: 'repeat(auto-fit, minmax(220px, 1fr))', gap: 12 }}>
          {fields.map((f) => (
            <label key={f.apiName} style={{ display: 'flex', flexDirection: 'column', gap: 4, fontSize: 13, fontWeight: 600 }}>
              <span>
                {f.label} {f.required ? <span style={{ color: '#b91c1c' }}>*</span> : null}
              </span>
              {f.type === 'BOOLEAN' ? (
                <input type="checkbox" style={{ width: 18, height: 18 }} />
              ) : f.type === 'PICKLIST' ? (
                <select className="wos-input">
                  <option>Select…</option>
                  <option>A</option>
                  <option>B</option>
                  <option>REJECT</option>
                </select>
              ) : (
                <input
                  className="wos-input"
                  type={f.type === 'DECIMAL' ? 'number' : f.type === 'DATE' ? 'date' : 'text'}
                  placeholder={`Enter ${f.label.toLowerCase()}`}
                />
              )}
              <span style={{ fontSize: 11, color: '#64748b', fontWeight: 400 }}>
                {f.apiName} · {f.type}
              </span>
            </label>
          ))}
        </div>
      </div>
    </>
  );
}
