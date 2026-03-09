import {
  Injectable,
  signal,
  computed,
  inject,
  DestroyRef
} from '@angular/core';
import { HttpClient } from '@angular/common/http';
import type { Notification, NotificationPage } from '../models/notification.model';
import { catchError, of, tap } from 'rxjs';
import { MockAuthService } from './mock-auth.service';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {

  private readonly http = inject(HttpClient);
  private readonly destroyRef = inject(DestroyRef);
  //mockauth service to simulate role-based notifications (can be removed when backend is ready)
  private authService = inject(MockAuthService);
  private readonly apiUrl = '/api/notifications';

  // 🔴 TEMPORARY MOCK FLAG (SET TO false AFTER TESTING)
  readonly notifications = computed(() => {
  const role = this.authService.role();
  return this._notifications().filter(n => n.role === role);
});
  private readonly useMockData = true;
 
  private readonly _notifications = signal<Notification[]>([]);
  private readonly _loading = signal<boolean>(false);
  private readonly _totalElements = signal<number>(0);

  //readonly notifications = this._notifications.asReadonly();

  readonly loading = this._loading.asReadonly();
  readonly totalElements = this._totalElements.asReadonly();

  readonly unreadCount = computed(() =>
    this._notifications().reduce((acc, n) => acc + (n.read ? 0 : 1), 0)
  );

  private pollingIntervalId: ReturnType<typeof setInterval> | null = null;

  constructor() {
    if (this.useMockData) {
      this.loadMockData();
    }
    this.setupCleanup();
  }

  private setupCleanup(): void {
    this.destroyRef.onDestroy(() => {
      if (this.pollingIntervalId) {
        clearInterval(this.pollingIntervalId);
      }
    });
  }

  // 🔴 TEMPORARY MOCK DATA METHOD
  private loadMockData(): void {

  const now = new Date().toISOString();

  const mockNotifications: Notification[] = [

    // STUDENT
    {
      id: '1',
      title: 'Live Class Scheduled',
      message: 'Math class at 5 PM.',
      type: 'LIVE_CLASS_SCHEDULED',
      role: 'STUDENT',
      read: false,
      createdAt: now
    },
    {
      id: '2',
      title: 'Test Results Published',
      message: 'Your science results are available.',
      type: 'TEST_RESULTS_PUBLISHED',
      role: 'STUDENT',
      read: false,
      createdAt: now
    },

    // PARENT
    {
      id: '3',
      title: 'Student Inactivity Alert',
      message: 'Your child has been inactive for 3 days.',
      type: 'STUDENT_INACTIVITY_ALERT',
      role: 'PARENT',
      read: false,
      createdAt: now
    },

    // TEACHER
    {
      id: '4',
      title: 'Student Raised Doubt',
      message: 'A student posted a new doubt.',
      type: 'STUDENT_RAISED_DOUBT',
      role: 'TEACHER',
      read: false,
      createdAt: now
    },

    // ADMIN
    {
      id: '5',
      title: 'New User Registration',
      message: 'A new student registered.',
      type: 'NEW_USER_REGISTRATION',
      role: 'ADMIN',
      read: false,
      createdAt: now
    },

    // COMMON
    {
      id: '6',
      title: 'Password Changed',
      message: 'Your password was updated successfully.',
      type: 'PASSWORD_CHANGED',
      role: 'STUDENT',
      read: true,
      createdAt: now
    }

  ];

  this._notifications.set(mockNotifications);
}

  getNotifications(page = 0, size = 20): void {
    if (this.useMockData) return;
    if (this._loading()) return;

    this._loading.set(true);

    this.http
      .get<NotificationPage>(`${this.apiUrl}?page=${page}&size=${size}`)
      .pipe(
        tap(response => {
          this._notifications.set(response.content);
          this._totalElements.set(response.totalElements);
          this._loading.set(false);
        }),
        catchError(() => {
          this._loading.set(false);
          return of(null);
        })
      )
      .subscribe();
  }

  markAsRead(id: string): void {
    const current = this._notifications();
    const index = current.findIndex(n => n.id === id);
    if (index === -1) return;

    const updated = [...current];
    const previous = { ...updated[index] };

    updated[index] = { ...updated[index], read: true };
    this._notifications.set(updated);

    if (this.useMockData) return;

    this.http
      .patch(`${this.apiUrl}/${id}/read`, {})
      .pipe(
        catchError(() => {
          updated[index] = previous;
          this._notifications.set([...updated]);
          return of(null);
        })
      )
      .subscribe();
  }

  markAllAsRead(): void {
    const current = this._notifications();
    const previous = [...current];

    const updated = current.map(n => ({ ...n, read: true }));
    this._notifications.set(updated);

    if (this.useMockData) return;

    this.http
      .patch(`${this.apiUrl}/read-all`, {})
      .pipe(
        catchError(() => {
          this._notifications.set(previous);
          return of(null);
        })
      )
      .subscribe();
  }

  deleteNotification(id: string): void {
    const current = this._notifications();
    const previous = [...current];

    const updated = current.filter(n => n.id !== id);
    this._notifications.set(updated);

    if (this.useMockData) return;

    this.http
      .delete(`${this.apiUrl}/${id}`)
      .pipe(
        catchError(() => {
          this._notifications.set(previous);
          return of(null);
        })
      )
      .subscribe();
  }

  startPolling(intervalMs = 60000): void {
    if (this.pollingIntervalId) return;

    this.pollingIntervalId = setInterval(() => {
      this.getNotifications();
    }, intervalMs);
  }

  stopPolling(): void {
    if (this.pollingIntervalId) {
      clearInterval(this.pollingIntervalId);
      this.pollingIntervalId = null;
    }
  }

  connectWebSocket(): void {
    // Future implementation
  }
}