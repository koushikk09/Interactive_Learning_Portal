export type UserRole = 'STUDENT' | 'TEACHER' | 'PARENT';
export type UserStatus = 'ACTIVE' | 'PENDING';

export interface User {
  id: string;
  name: string;
  email: string;
  role: UserRole;
  status: UserStatus;
  joinedDate: string;
  coursesCount: number;
  lastActive: string;
  avatarColor: string;
}
