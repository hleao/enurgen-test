export interface Upload {
  id: number;
  importStartTime: string; // ISO string (Instant from backend)
  importEndTime?: string;
  successCount?: number;
  errorCount?: number;
  source?: string;
}

export interface PendingUpload {
  uploadProgress: number;
  source: string;
}

