// ✅ FIXED: removed 'code' field (backend has no such column)
// Matches exactly what the backend Subject entity returns
export interface Subject {
  id: number;
  name: string;
  description: string;
  isActive: boolean;
  createdAt?: string;
  updatedAt?: string;
}