export interface MeasurementImport {
  id: number;
  importStartTime: string; // ISO string (Instant from backend)
  importEndTime?: string;
  successCount?: number;
  errorCount?: number;
  source?: string;
}
