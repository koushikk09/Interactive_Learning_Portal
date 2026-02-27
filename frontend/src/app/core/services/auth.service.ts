import { Injectable } from '@angular/core';

@Injectable({
  providedIn: 'root',
  // Standalone service
})
export class AuthService {
  private readonly ROLE_KEY = 'user_role';

  login(role: string): void {
    localStorage.setItem(this.ROLE_KEY, role);
  }

  logout(): void {
    localStorage.removeItem(this.ROLE_KEY);
  }

  getRole(): string | null {
    return localStorage.getItem(this.ROLE_KEY);
  }

  isLoggedIn(): boolean {
    return !!this.getRole();
  }
}
