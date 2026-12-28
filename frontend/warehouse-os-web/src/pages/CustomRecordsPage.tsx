import { useState } from 'react';

interface CustomRecordRow {
  id: string;
  recordNumber: string;
  entity: string;
  grade: 'A' | 'B' | 'REJECT';
  temperatureC: string;
  sealIntact: boolean;
  status: 'OPEN' | 'APPROVED' | 'QUARANTINED';
}

const INITIAL_RECORDS: CustomRecordRow[] = [
  {
    id: '1',
    recordNumber: 'PI-2026-001',
    entity: 'c_pallet_inspection',
    grade: 'A',
    temperatureC: '4.2',
    sealIntact: true,
    status: 'APPROVED',
  },
  {
    id: '2',
    recordNumber: 'PI-2026-002',
    entity: 'c_pallet_inspection',
    grade: 'REJECT',
    temperatureC: '19.5',
    sealIntact: false,
    status: 'QUARANTINED',
  },
];

export function CustomRecordsPage() {
  const [records, setRecords] = useState<CustomRecordRow[]>(INITIAL_RECORDS);
  const [grade, setGrade] = useState<'A' | 'B' | 'REJECT'>('A');
  const [temperatureC, setTemperatureC] = useState('5.0');
  const [sealIntact, setSealIntact] = useState(true);

  const handleCreate = (e: React.FormEvent) => {
    e.preventDefault();
    const num = `PI-2026-${String(records.length + 1).padStart(3, '0')}`;
    const status: CustomRecordRow['status'] = grade === 'REJECT' || !sealIntact ? 'QUARANTINED' : 'APPROVED';
    setRecords((prev) => [
      {
        id: crypto.randomUUID(),
        recordNumber: num,
        entity: 'c_pallet_inspection',
        grade,
        temperatureC,
        sealIntact,
        status,
      },
      ...prev,
    ]);
  };

  return (
    <>
      <div className="wos-page-header">
        <div>
          <h1 className="wos-page-title">Custom Record Runtime Viewer</h1>
          <p className="wos-page-sub">
            Live metadata-driven records for published Studio entity <code>c_pallet_inspection</code>.
          </p>
        </div>
        <span className="wos-badge blue">{records.length} Records</span>
      </div>

      <form className="wos-card wos-form-row" onSubmit={handleCreate}>
        <label className="wos-field" style={{ flex: '1 1 150px' }}>
          Inspection Grade
          <select
            className="wos-select"
            value={grade}
            onChange={(e) => setGrade(e.target.value as 'A' | 'B' | 'REJECT')}
          >
            <option value="A">A — Accepted</option>
            <option value="B">B — Minor Variance</option>
            <option value="REJECT">REJECT — Quarantine</option>
          </select>
        </label>
        <label className="wos-field" style={{ flex: '1 1 150px' }}>
          Temperature (°C)
          <input
            className="wos-input tabular"
            type="number"
            step="0.1"
            value={temperatureC}
            onChange={(e) => setTemperatureC(e.target.value)}
            required
          />
        </label>
        <label className="wos-field-inline" style={{ height: 38 }}>
          <input
            type="checkbox"
            checked={sealIntact}
            onChange={(e) => setSealIntact(e.target.checked)}
          />
          Seal Intact
        </label>
        <button type="submit" className="wos-btn-primary">
          Save Record
        </button>
      </form>

      <div className="wos-card wos-card-flush">
        <div className="wos-table-wrap">
          <table className="wos-table">
            <thead>
              <tr>
                <th>Record #</th>
                <th>Entity</th>
                <th>Grade</th>
                <th className="num">Temp (°C)</th>
                <th>Seal Intact</th>
                <th>Status</th>
              </tr>
            </thead>
            <tbody>
              {records.map((r) => (
                <tr key={r.id}>
                  <td style={{ fontWeight: 600 }}><code>{r.recordNumber}</code></td>
                  <td><code>{r.entity}</code></td>
                  <td>{r.grade}</td>
                  <td className="num">{Number(r.temperatureC).toFixed(1)}</td>
                  <td>{r.sealIntact ? 'YES' : 'NO'}</td>
                  <td>
                    <span className={`wos-badge ${r.status === 'APPROVED' ? 'green' : 'red'}`}>
                      {r.status}
                    </span>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </div>
    </>
  );
}
