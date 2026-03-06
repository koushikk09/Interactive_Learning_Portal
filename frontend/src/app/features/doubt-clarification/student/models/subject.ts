// subject.model.ts
// Matches SubjectResponseDTO returned by GET /api/subjects
// NOTE: The backend returns a plain array — no ApiResponse wrapper

export interface Subject {
  id: number;
  name: string;
  description: string;
  iconUrl?: string | null;     // nullable per API docs
  displayOrder?: number;
  isActive: boolean;
  createdAt?: string;
  updatedAt?: string;
  // REMOVED: 'code' — this field does NOT exist in the backend DTO
}