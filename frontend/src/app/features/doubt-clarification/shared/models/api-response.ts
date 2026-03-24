// src/app/features/doubt-clarification/shared/models/api-response.ts
//author : Pavan Kuamr Jonnada
// This file defines a generic TypeScript interface for API responses from the backend. It includes fields for success status, message, data payload, and error details. This interface is used across all services in the doubt clarification feature to ensure consistent handling of API responses and errors.
export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  error: any;
}