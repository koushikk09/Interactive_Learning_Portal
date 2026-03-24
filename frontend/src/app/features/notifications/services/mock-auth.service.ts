/**
 * Author: Srujana
 *
 * Purpose: Mock Authentication Service
 * Description:
 * - Simulates user role management for testing
 * - Uses Angular Signals for reactive role state
 * - Allows switching roles dynamically (Student, Parent, Teacher, Admin)
 * - Helps test role-based notifications and UI behavior
 */

import { Injectable, signal } from '@angular/core';
import { UserRole } from '../models/notification.model';

@Injectable({
  providedIn: 'root' // Purpose: Makes service globally available (singleton)
})
export class MockAuthService {

  /**
   * Purpose: Internal signal storing current user role
   * Default: 'STUDENT'
   */
  private readonly _role = signal<UserRole>('STUDENT');

  /**
   * Purpose: Expose role as readonly signal
   * - Prevents external mutation
   * - Allows reactive subscriptions in components
   */
  readonly role = this._role.asReadonly();

  /**
   * Purpose: Update user role dynamically
   * Usage:
   * - Used for testing different role-based views
   */
  setRole(role: UserRole) {
    this._role.set(role);
  }

}