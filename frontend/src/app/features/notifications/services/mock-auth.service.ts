import { Injectable, signal } from '@angular/core';
import { UserRole } from '../models/notification.model';

@Injectable({
  providedIn: 'root'
})
export class MockAuthService {

  // Default logged in role
  private readonly _role = signal<UserRole>('STUDENT');

  readonly role = this._role.asReadonly();

  setRole(role: UserRole) {
    this._role.set(role);
  }

}