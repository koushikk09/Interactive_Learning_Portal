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

  constructor(private readonly http: HttpClient) {}

  refreshAccess(studentId: number, courseId: number = LIVE_CLASSES_COURSE_ID) {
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

  setAccess(value: boolean): void {
    this.hasAccessSignal.set(value);
    this.writeAccess(value);
  }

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

  private readAccess(): boolean {
    const storage = this.getStorage();
    if (!storage) return false;
    return storage.getItem(this.storageKey) === 'true';
  }

  private writeAccess(value: boolean): void {
    const storage = this.getStorage();
    if (!storage) return;
    storage.setItem(this.storageKey, value ? 'true' : 'false');
  }
}
