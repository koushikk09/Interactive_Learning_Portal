import { Injectable } from '@angular/core';
import { JwtHelperService } from '@auth0/angular-jwt';

export interface UserSession {
  role: 'teacher' | 'student';
  userId: number;
  userName: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly jwtHelper = new JwtHelperService();

  private getStorage(): Storage | null {
    try {
      if (typeof globalThis === 'undefined') {
        return null;
      }
      if ('sessionStorage' in globalThis && globalThis.sessionStorage.getItem('token')) {
        return globalThis.sessionStorage;
      }
      if ('localStorage' in globalThis) {
        return globalThis.localStorage;
      }
      return null;
    } catch {
      return null;
    }
  }

  private readValue(key: string): string | null {
    try {
      if (typeof globalThis === 'undefined') return null;
      if ('sessionStorage' in globalThis) {
        const sessionValue = globalThis.sessionStorage.getItem(key);
        if (sessionValue) return sessionValue;
      }
      if ('localStorage' in globalThis) {
        return globalThis.localStorage.getItem(key);
      }
      return null;
    } catch {
      return null;
    }
  }

  getSession(): UserSession | null {
    try {
      const token = this.readValue('token');
      if (!token) return null;

      const decoded: any = this.jwtHelper.decodeToken(token);
      const userId = Number(decoded?.sub);
      const role = String(decoded?.role || this.readValue('role') || '').toLowerCase();
      const userName = this.readValue('userName') || this.readValue('fullName') || '';

      if (!Number.isFinite(userId) || userId <= 0) return null;
      if (role !== 'teacher' && role !== 'student') return null;

      return {
        role: role as 'teacher' | 'student',
        userId,
        userName,
      };
    } catch {
      return null;
    }
  }

  setSession(session: UserSession): void {
    // Live classes now relies on the regular login token.
    // Keep this as a compatibility no-op so existing callers still work.
    void session;
  }

  clear(): void {
    const storage = this.getStorage();
    if (!storage) return;
    storage.removeItem('token');
    storage.removeItem('role');
    storage.removeItem('userId');
    storage.removeItem('userName');
    storage.removeItem('fullName');
  }
}
