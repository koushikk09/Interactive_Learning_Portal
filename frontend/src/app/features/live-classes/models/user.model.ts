/**
 * Author: Renikunta Shivani
 * Description: Defines the saved live class session details for the current logged-in user.
 */
// Stored user session details used to reopen live room screens with the correct role.
export interface UserSession {
  role: 'teacher' | 'student';
  userId: number;
  userName: string;
}
