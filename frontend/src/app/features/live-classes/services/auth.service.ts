/**
 * Author: Renikunta Shivani
 * Description: Stores and reads the lightweight live class session used by the live classes feature.
 */
import { Injectable } from '@angular/core';

// Local session model saved specifically for the live classes feature.
export interface UserSession {
  role: 'teacher' | 'student';
  userId: number;
  userName: string;
}

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly storageKey = 'liveclass_session';

  /**
   * Purpose: Safely gets browser local storage for the live classes auth feature.
   * Inputs: None.
   * Output: Returns the Storage object when available, otherwise null.
   */
  private getStorage(): Storage | null {
    try {
      if (typeof globalThis === 'undefined' || !('sessionStorage' in globalThis)) {
        return null;
      }
      return globalThis.sessionStorage;
    } catch {
      return null;
    }
  }

  /**
   * Purpose: Reads the current live class session from browser storage.
   * Inputs: None.
   * Output: Returns the saved live class session or null when nothing valid is stored.
   */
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

  /**
   * Purpose: Saves the current live class session for later route access.
   * Inputs: session - The live class session object to store.
   * Output: Does not return a value.
   */
  setSession(session: UserSession): void {
    const storage = this.getStorage();
    if (!storage) return;
    storage.setItem(this.storageKey, JSON.stringify(session));
  }

  /**
   * Purpose: Clears the saved live class session from browser storage.
   * Inputs: None.
   * Output: Does not return a value.
   */
  clear(): void {
    const storage = this.getStorage();
    if (!storage) return;
    storage.removeItem(this.storageKey);
  }
}
