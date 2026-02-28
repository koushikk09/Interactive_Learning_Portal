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

@Injectable({
  providedIn: 'root'
})
export class NotificationService {

  private readonly http = inject(HttpClient);
  private readonly destroyRef = inject(DestroyRef);

  private readonly apiUrl = '/api/notifications';

  // 🔴 TEMPORARY MOCK FLAG (SET TO false AFTER TESTING)
  private readonly useMockData = true;

  private readonly _notifications = signal<Notification[]>([]);
  private readonly _loading = signal<boolean>(false);
  private readonly _totalElements = signal<number>(0);

  readonly notifications = this._notifications.asReadonly();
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
    const mockNotifications: Notification[] = [
      {
        id: '1',
        title: 'Live Class Scheduled',
        message: 'Your math class starts at 5 PM.',
        type: 'LIVE_CLASS_SCHEDULED',
        role: 'STUDENT',
        read: false,
        createdAt: new Date().toISOString()
      },
      {
        id: '2',
        title: 'Exam Scheduled',
        message: 'Science exam scheduled for Monday.',
        type: 'EXAM_SCHEDULED',
        role: 'STUDENT',
        read: false,
        createdAt: new Date().toISOString()
      },
      {
        id: '3',
        title: 'Payment Successful',
        message: 'Your subscription has been renewed.',
        type: 'PAYMENT_SUCCESSFUL',
        role: 'STUDENT',
        read: true,
        createdAt: new Date().toISOString()
      }
    ];

    this._notifications.set(mockNotifications);
    this._totalElements.set(mockNotifications.length);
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