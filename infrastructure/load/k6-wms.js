import http from 'k6/http';
import { check, sleep } from 'k6';

/**
 * WarehouseOS baseline k6 load test (GATE-05).
 * NFR targets from WOS-ARC-001:
 *   - Read API P95 < 500 ms
 *   - Write / quote txn P95 < 1000 ms
 *   - Error rate < 1%
 *
 * Usage:
 *   BASE_URL=http://localhost:8080 k6 run infrastructure/load/k6-wms.js
 */
const BASE_URL = __ENV.BASE_URL || 'http://localhost:8080';

export const options = {
  stages: [
    { duration: '30s', target: 10 },
    { duration: '1m', target: 25 },
    { duration: '30s', target: 0 },
  ],
  thresholds: {
    http_req_failed: ['rate<0.01'],
    'http_req_duration{kind:read}': ['p(95)<500'],
    'http_req_duration{kind:txn}': ['p(95)<1000'],
  },
};

export default function () {
  const infoRes = http.get(`${BASE_URL}/api/v1/system/info`, {
    tags: { kind: 'read' },
  });
  check(infoRes, {
    'system info 200': (r) => r.status === 200,
  });

  const gstRes = http.post(
    `${BASE_URL}/api/v1/billing/gst-quote`,
    JSON.stringify({
      taxableValue: 1000,
      gstRatePercent: 18,
      supplierStateCode: '27',
      recipientStateCode: '27',
    }),
    {
      headers: { 'Content-Type': 'application/json' },
      tags: { kind: 'txn' },
    },
  );
  check(gstRes, {
    'gst quote 200': (r) => r.status === 200,
  });

  sleep(0.5);
}
