export interface Subject {
  id: number;
  name: string;
  code: string;
  description: string;
  isActive: boolean;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
  error: any;
}