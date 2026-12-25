/**
 * Offline-first scan mutation queue contract for rugged Android PDAs (WOS-MOB-001 / WOS-ARC-002).
 * Every mutation carries a client-generated idempotencyKey so retries never duplicate stock postings.
 */
export type ScanTaskType = 'RECEIVE' | 'PUTAWAY' | 'PICK' | 'MOVE' | 'COUNT';

export interface PendingScanEvent {
  idempotencyKey: string;
  taskType: ScanTaskType;
  taskId: string;
  locationBarcode: string;
  skuBarcode: string;
  qty: string; // Decimal string matching API contract
  ownerAccountId: string;
  createdAt: string;
}

export class OfflineScanQueue {
  private readonly items: PendingScanEvent[] = [];

  enqueue(event: PendingScanEvent): void {
    if (this.items.some((e) => e.idempotencyKey === event.idempotencyKey)) {
      return; // Idempotent client-side dedupe
    }
    this.items.push(event);
  }

  pending(): ReadonlyArray<PendingScanEvent> {
    return this.items;
  }

  size(): number {
    return this.items.length;
  }

  acknowledge(idempotencyKey: string): void {
    const idx = this.items.findIndex((e) => e.idempotencyKey === idempotencyKey);
    if (idx >= 0) {
      this.items.splice(idx, 1);
    }
  }
}
