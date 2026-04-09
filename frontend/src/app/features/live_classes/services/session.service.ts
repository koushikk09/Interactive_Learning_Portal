import { Injectable } from '@angular/core';
import { UserSession } from '../models/user.model';

@Injectable({ providedIn: 'root' })
export class SessionService {
  private readonly storageKey = 'liveclass_session';
  private readonly roleKey = 'role';
  private readonly userIdKey = 'userId';
  private readonly teacherIdKey = 'teacherId';
  private readonly studentIdKey = 'studentId';
  private readonly userNameKey = 'userName';

  private getStorage(): Storage | null {
    try {
      if (typeof globalThis === 'undefined' || !('localStorage' in globalThis)) {
        return null;
      }
      return globalThis.localStorage;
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
        return JSON.parse(raw) as UserSession;
      } catch {
        // fall through to sessionStorage recovery
      }
    }

    const recovered = this.recoverFromSessionStorage();
    if (recovered) {
      this.setSession(recovered);
    }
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
      if (typeof globalThis === 'undefined' || !('sessionStorage' in globalThis)) {
        return null;
      }
      const roleRaw = globalThis.sessionStorage.getItem(this.roleKey) ?? '';
      const role = this.normalizeRole(roleRaw)
        ?? (globalThis.sessionStorage.getItem(this.teacherIdKey) ? 'teacher'
          : globalThis.sessionStorage.getItem(this.studentIdKey) ? 'student' : null);
      if (!role) return null;

      const roleIdRaw = role === 'teacher'
        ? globalThis.sessionStorage.getItem(this.teacherIdKey)
        : globalThis.sessionStorage.getItem(this.studentIdKey);
      const fallbackId = globalThis.sessionStorage.getItem(this.userIdKey);
      let userId = Number(roleIdRaw ?? 0);
      if (!Number.isFinite(userId) || userId <= 0) {
        userId = Number(fallbackId ?? 0);
      }

      const userName = globalThis.sessionStorage.getItem(this.userNameKey)
        ?? (role === 'teacher' ? 'Teacher' : 'Student');

      if (!Number.isFinite(userId) || userId <= 0) {
        return { role, userId: 0, userName };
      }

      return { role, userId, userName };
    } catch {
      return null;
    }
  }

  private normalizeRole(raw: string | null): UserSession['role'] | null {
    if (!raw) return null;
    const value = raw.trim().toLowerCase();
    if (value === 'teacher') return 'teacher';
    if (value === 'student') return 'student';
    if (value === 'instructor') return 'teacher';
    return null;
  }
}
