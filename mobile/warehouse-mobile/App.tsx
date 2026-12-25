import React, { useState } from 'react';
import { SafeAreaView, StyleSheet, Text, TextInput, TouchableOpacity, View } from 'react-native';
import { OfflineScanQueue, type ScanTaskType } from './src/services/offlineQueue';

const queue = new OfflineScanQueue();
const TASKS: Array<{ type: ScanTaskType; label: string; count: number }> = [
  { type: 'RECEIVE', label: 'Receive (GRN)', count: 0 },
  { type: 'PUTAWAY', label: 'Putaway', count: 0 },
  { type: 'PICK', label: 'Pick Tasks', count: 0 },
  { type: 'MOVE', label: 'Bin Transfer', count: 0 },
  { type: 'COUNT', label: 'Cycle Count', count: 0 },
];

export default function App() {
  const [selected, setSelected] = useState<ScanTaskType | null>(null);
  const [locationBarcode, setLocationBarcode] = useState('');
  const [skuBarcode, setSkuBarcode] = useState('');
  const [qty, setQty] = useState('1');
  const [queuedCount, setQueuedCount] = useState(0);

  const handleConfirm = () => {
    if (!selected || !locationBarcode.trim() || !skuBarcode.trim()) return;
    queue.enqueue({
      idempotencyKey: `${Date.now()}-${Math.random().toString(16).slice(2)}`,
      taskType: selected,
      taskId: 'pending-task',
      locationBarcode: locationBarcode.trim(),
      skuBarcode: skuBarcode.trim(),
      qty: qty.trim() || '1',
      ownerAccountId: 'internal-owner',
      createdAt: new Date().toISOString(),
    });
    setQueuedCount(queue.size());
    setLocationBarcode('');
    setSkuBarcode('');
  };

  return (
    <SafeAreaView style={styles.root}>
      <Text style={styles.title}>WarehouseOS Mobile</Text>
      <Text style={styles.sub}>Offline Queue: {queuedCount} pending sync</Text>

      {!selected ? (
        <View style={styles.grid}>
          {TASKS.map((t) => (
            <TouchableOpacity key={t.type} style={styles.card} onPress={() => setSelected(t.type)}>
              <Text style={styles.cardTitle}>{t.label}</Text>
              <Text style={styles.cardCount}>{t.count} open</Text>
            </TouchableOpacity>
          ))}
        </View>
      ) : (
        <View style={styles.form}>
          <Text style={styles.section}>{selected} — Guided Scan</Text>
          <TextInput
            style={styles.input}
            placeholder="Step 1: Scan Location Barcode"
            value={locationBarcode}
            onChangeText={setLocationBarcode}
          />
          <TextInput
            style={styles.input}
            placeholder="Step 2: Scan SKU Barcode"
            value={skuBarcode}
            onChangeText={setSkuBarcode}
          />
          <TextInput
            style={styles.input}
            placeholder="Step 3: Quantity"
            keyboardType="decimal-pad"
            value={qty}
            onChangeText={setQty}
          />
          <TouchableOpacity style={styles.primaryBtn} onPress={handleConfirm}>
            <Text style={styles.primaryBtnText}>Confirm & Queue Scan</Text>
          </TouchableOpacity>
          <TouchableOpacity style={styles.backBtn} onPress={() => setSelected(null)}>
            <Text style={styles.backBtnText}>Back to Work Queue</Text>
          </TouchableOpacity>
        </View>
      )}
    </SafeAreaView>
  );
}

const styles = StyleSheet.create({
  root: { flex: 1, backgroundColor: '#f4f6f9', padding: 20 },
  title: { fontSize: 24, fontWeight: '700', color: '#0f172a' },
  sub: { fontSize: 13, color: '#475569', marginTop: 4, marginBottom: 16 },
  grid: { gap: 12 },
  card: { backgroundColor: '#fff', borderRadius: 12, padding: 18, minHeight: 64, justifyContent: 'space-between', flexDirection: 'row', alignItems: 'center' },
  cardTitle: { fontSize: 16, fontWeight: '600', color: '#0f172a' },
  cardCount: { fontSize: 13, color: '#1d4ed8', fontWeight: '600' },
  form: { gap: 12 },
  section: { fontSize: 18, fontWeight: '700', color: '#0f172a' },
  input: { backgroundColor: '#fff', borderRadius: 10, padding: 14, fontSize: 16, borderWidth: 1, borderColor: '#e2e8f0' },
  primaryBtn: { backgroundColor: '#1d4ed8', borderRadius: 10, padding: 16, alignItems: 'center', minHeight: 52 },
  primaryBtnText: { color: '#fff', fontSize: 16, fontWeight: '700' },
  backBtn: { padding: 12, alignItems: 'center' },
  backBtnText: { color: '#475569', fontSize: 14, fontWeight: '600' },
});
