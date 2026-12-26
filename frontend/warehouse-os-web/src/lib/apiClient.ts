const API_BASE = import.meta.env.VITE_API_BASE_URL || '/api/v1';

export interface SystemInfo {
  service: string;
  version: string;
  architecture: string;
  status: string;
  timestamp: string;
}

export interface ApiRequestOptions {
  token?: string;
  idempotencyKey?: string;
}

function buildHeaders(options?: ApiRequestOptions, jsonBody = false): HeadersInit {
  const headers: Record<string, string> = { Accept: 'application/json' };
  if (jsonBody) headers['Content-Type'] = 'application/json';
  if (options?.token) headers.Authorization = `Bearer ${options.token}`;
  if (options?.idempotencyKey) headers['Idempotency-Key'] = options.idempotencyKey;
  return headers;
}

export async function apiGet<T>(path: string, options?: ApiRequestOptions): Promise<T> {
  const res = await fetch(`${API_BASE}${path}`, {
    headers: buildHeaders(options, false),
  });
  if (!res.ok) {
    throw new Error(`API GET failed (${res.status}): ${path}`);
  }
  return res.json() as Promise<T>;
}

export async function apiPost<TReq, TRes>(
  path: string,
  body: TReq,
  options?: ApiRequestOptions,
): Promise<TRes> {
  const res = await fetch(`${API_BASE}${path}`, {
    method: 'POST',
    headers: buildHeaders(options, true),
    body: JSON.stringify(body),
  });
  if (!res.ok) {
    throw new Error(`API POST failed (${res.status}): ${path}`);
  }
  return res.json() as Promise<TRes>;
}

export function fetchSystemInfo(): Promise<SystemInfo> {
  return apiGet<SystemInfo>('/system/info');
}

export interface GstQuoteRequest {
  taxableValue: number;
  gstRatePercent: number;
  supplierStateCode: string;
  recipientStateCode: string;
}

export interface GstQuoteResponse {
  taxableValue: number;
  cgstAmount: number;
  sgstAmount: number;
  igstAmount: number;
  totalTax: number;
  grandTotal: number;
}

export function fetchGstQuote(req: GstQuoteRequest, options?: ApiRequestOptions): Promise<GstQuoteResponse> {
  return apiPost<GstQuoteRequest, GstQuoteResponse>('/billing/gst-quote', req, options);
}

export interface PackCartonRequest {
  warehouseId: string;
  ownerAccountId: string;
  salesOrderId: string;
  cartonCode: string;
  weightKg: number;
}

export function packCarton(req: PackCartonRequest, options?: ApiRequestOptions): Promise<Record<string, unknown>> {
  return apiPost('/packing/cartons', req, options);
}

export function evaluateWorkflow(
  payload: Record<string, unknown>,
  options?: ApiRequestOptions,
): Promise<Record<string, unknown>> {
  return apiPost('/workflows/evaluate', payload, options);
}

export function validateStudioEntity(
  payload: Record<string, unknown>,
  options?: ApiRequestOptions,
): Promise<Record<string, unknown>> {
  return apiPost('/studio/validate', payload, options);
}

export interface InventoryBalanceItem {
  sku: string;
  location: string;
  ownerAccount: string;
  onHand: number;
  reserved: number;
  blocked: number;
  available: number;
}

export function fetchInventoryBalances(
  options?: ApiRequestOptions,
): Promise<InventoryBalanceItem[]> {
  return apiGet<InventoryBalanceItem[]>('/inventory/balances', options);
}

export interface CreateReceiptPayload {
  orgId: string;
  warehouseId: string;
  ownerAccountId: string;
  receiptNumber: string;
  lines: Array<{
    skuId: string;
    dockLocationId: string;
    qtyExpected: number;
    qtyReceived: number;
    qtyDamaged: number;
  }>;
}

export interface ReceiptSummaryResponse {
  id: string;
  receiptNumber: string;
  status: string;
  hasDiscrepancy: boolean;
}

export function postReceipt(
  payload: CreateReceiptPayload,
  idempotencyKey: string,
  options?: ApiRequestOptions,
): Promise<ReceiptSummaryResponse> {
  return apiPost<CreateReceiptPayload, ReceiptSummaryResponse>('/receipts', payload, {
    ...options,
    idempotencyKey,
  });
}
