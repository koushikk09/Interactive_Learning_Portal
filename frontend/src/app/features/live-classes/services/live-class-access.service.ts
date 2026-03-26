/**
 * Author: Renikunta Shivani
 * Description: Checks and stores whether a student can access the live classes course.
 */
import { Injectable, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { catchError, of, tap } from 'rxjs';

export const LIVE_CLASSES_COURSE_ID = 5;

@Injectable({ providedIn: 'root' })
export class LiveClassAccessService {
  private readonly baseUrl = 'http://localhost:8080/api/student/live-classes/access';
  private readonly storageKey = 'full_course_access';
  private readonly hasAccessSignal = signal<boolean>(this.readAccess());

  readonly hasAccess = this.hasAccessSignal.asReadonly();

  /**
   * Purpose: Creates the service with the HTTP dependency used for the access API call.
   * Inputs: http - Angular HTTP client.
   * Output: Does not return a value.
   */
  constructor(private readonly http: HttpClient) {}

  /**
   * Purpose: Refreshes the student's live class access from the backend and stores the latest result.
   * Inputs: studentId - Current student id, courseId - Optional course id for the access check.
   * Output: Returns an observable that emits true or false.
   */
  refreshAccess(studentId: number, courseId: number = LIVE_CLASSES_COURSE_ID) {
    // Guard against invalid ids so the feature does not call the API with empty student data.
    if (!studentId || studentId <= 0) {
      this.setAccess(false);
      return of(false);
    }
    return this.http.get<boolean>(this.baseUrl, {
      params: {
        studentId: String(studentId),
        courseId: String(courseId),
      },
    }).pipe(
      tap((allowed) => this.setAccess(!!allowed)),
      catchError(() => {
        this.setAccess(false);
        return of(false);
      })
    );
  }

  /**
   * Purpose: Updates the in-memory signal and saved storage value for access state.
   * Inputs: value - Latest access flag for the student.
   * Output: Does not return a value.
   */
  setAccess(value: boolean): void {
    this.hasAccessSignal.set(value);
    this.writeAccess(value);
  }

  /**
   * Purpose: Safely gets browser local storage for access caching.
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
   * Purpose: Reads the cached course access value from browser storage.
   * Inputs: None.
   * Output: Returns true when access is stored as allowed, otherwise false.
   */
  private readAccess(): boolean {
    const storage = this.getStorage();
    if (!storage) return false;
    return storage.getItem(this.storageKey) === 'true';
  }

  /**
   * Purpose: Writes the latest course access value into browser storage.
   * Inputs: value - Access flag to save.
   * Output: Does not return a value.
   */
  private writeAccess(value: boolean): void {
    const storage = this.getStorage();
    if (!storage) return;
    storage.setItem(this.storageKey, value ? 'true' : 'false');
  }
}
