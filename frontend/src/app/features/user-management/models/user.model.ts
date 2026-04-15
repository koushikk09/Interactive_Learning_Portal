export type UserRole = 'STUDENT' | 'TEACHER' | 'PARENT';
export type UserStatus = 'ACTIVE' | 'PENDING';

export interface User {
  id: string;
  fullName: string;
  email: string;
  role: UserRole;
  status: UserStatus;
  joined: string;
  courses: number;
  lastActive: string;
  avatarColor?: string;
}
