import { Injectable } from '@angular/core';
import { UserSession } from '../models/user.model';

@Injectable({ providedIn: 'root' })
export class SessionService {
  private readonly storageKey = 'liveclass_session';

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
        // fall through to hydrate from auth storage
      }
    }

    const hydrated = this.hydrateFromAuthStorage();
    if (!hydrated) return null;

    this.setSession(hydrated);
    return hydrated;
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

  private hydrateFromAuthStorage(): UserSession | null {
    if (typeof globalThis === 'undefined' || !('sessionStorage' in globalThis)) {
      return null;
    }

    const roleRaw = globalThis.sessionStorage.getItem('role');
    if (!roleRaw) return null;

    const normalizedRole = roleRaw.toLowerCase();
    if (normalizedRole !== 'teacher' && normalizedRole !== 'student') {
      return null;
    }

    const idKey = normalizedRole === 'teacher' ? 'teacherId' : 'studentId';
    const rawId =
      globalThis.sessionStorage.getItem(idKey) ??
      globalThis.sessionStorage.getItem('userId');

    const userId = rawId ? Number(rawId) : NaN;
    if (!Number.isFinite(userId) || userId <= 0) {
      return null;
    }

    const fallbackName = normalizedRole === 'teacher' ? 'Teacher' : 'Student';
    const userName =
      globalThis.sessionStorage.getItem('userName') ??
      fallbackName;

    return {
      role: normalizedRole as UserSession['role'],
      userId,
      userName,
    };
  }
}
