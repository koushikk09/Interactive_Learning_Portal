export interface UserSession {
  role: 'teacher' | 'student';
  userId: number;
  userName: string;
}
