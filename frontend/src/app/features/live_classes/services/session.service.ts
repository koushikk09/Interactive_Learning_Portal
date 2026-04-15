import { Injectable } from '@angular/core';
import { UserSession } from '../models/live-session.model';

@Injectable({ providedIn: 'root' })
export class SessionService {
  private readonly storageKey = 'liveclass_session';

  private getStorage(): Storage | null {
    try {
      return typeof window !== 'undefined' ? window.sessionStorage : null;
    } catch {
      return null;
    }
  }

  getSession(): UserSession | null {
    const storage = this.getStorage();
    if (!storage) return null;

    const raw = storage.getItem(this.storageKey);
    if (raw) {
      try {
        const parsed = JSON.parse(raw) as UserSession;
        if (parsed?.role && parsed?.userId) return parsed;
      } catch { /* fall through */ }
    }

    // Recovery fallback from sessionStorage (set by the main app on login)
    const recovered = this.recoverFromSessionStorage();
    if (recovered) this.setSession(recovered);
    return recovered;
  }

  setSession(session: UserSession): void {
    const storage = this.getStorage();
    if (!storage) return;
    storage.setItem(this.storageKey, JSON.stringify(session));
  }

  clear(): void {
    const storage = this.getStorage();
    if (!storage) return;
    storage.removeItem(this.storageKey);
  }

  private recoverFromSessionStorage(): UserSession | null {
    try {
      if (typeof window === 'undefined') return null;
      const ss = window.sessionStorage;
      const roleRaw = ss.getItem('role') ?? '';
      const role = this.normalizeRole(roleRaw)
        ?? (ss.getItem('teacherId') ? 'teacher' : ss.getItem('studentId') ? 'student' : null);
      if (!role) return null;

      const roleIdKey = role === 'teacher' ? 'teacherId' : 'studentId';
      let userId = Number(ss.getItem(roleIdKey) || 0);
      if (!userId || userId <= 0) userId = Number(ss.getItem('userId') || 0);

      const userName = ss.getItem('userName') || (role === 'teacher' ? 'Teacher' : 'Student');
      return { role, userId: Number.isFinite(userId) ? userId : 0, userName };
    } catch {
      return null;
    }
  }

  private normalizeRole(raw: string | null): UserSession['role'] | null {
    if (!raw) return null;
    const v = raw.trim().toLowerCase();
    if (v === 'teacher' || v === 'instructor') return 'teacher';
    if (v === 'student') return 'student';
    return null;
  }
}
