import { Injectable } from '@angular/core';

export interface UserSession {
  role: 'teacher' | 'student';
  userId: number;
  userName: string;
}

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
    if (!raw) return null;
    try {
      return JSON.parse(raw) as UserSession;
    } catch {
      return null;
    }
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
}
