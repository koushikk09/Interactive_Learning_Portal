/**
 * Author: Srujana
 *
 * Purpose: Notification Service (Core State + API Layer)
 * Description:
 * - Manages notification state using Angular Signals
 * - Handles API calls (fetch, mark as read, delete)
 * - Supports optimistic UI updates
 * - Provides role-based filtering (via MockAuthService)
 * - Includes polling mechanism for real-time updates
 */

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
import { NOTIFICATION_REDIRECT_MAP } from '../config/notification-redirect.config';

@Injectable({
  providedIn: 'root'
})
export class NotificationService {

  // -------------------- Dependencies --------------------

  private readonly http = inject(HttpClient);
  private readonly destroyRef = inject(DestroyRef);
  private authService = inject(MockAuthService);

  // -------------------- Config --------------------

  private readonly apiUrl = '/api/notifications';

  /**
   * Purpose: Toggle between mock data and real API
   * - Set to false when backend is ready
   */
  private readonly useMockData = true;

  // -------------------- State (Signals) --------------------

  private readonly _notifications = signal<Notification[]>([]);
  private readonly _loading = signal<boolean>(false);
  private readonly _totalElements = signal<number>(0);

  /**
   * Purpose: Role-based filtered notifications
   */
  readonly notifications = computed(() => {
    const role = this.authService.role();
    return this._notifications().filter(n => n.role === role);
  });

  /**
   * Purpose: Loading state
   */
  readonly loading = this._loading.asReadonly();

  /**
   * Purpose: Total notification count (from backend)
   */
  readonly totalElements = this._totalElements.asReadonly();

  /**
   * Purpose: Count unread notifications
   */
  readonly unreadCount = computed(() =>
    this._notifications().reduce((acc, n) => acc + (n.read ? 0 : 1), 0)
  );

  // -------------------- Polling --------------------

  private pollingIntervalId: ReturnType<typeof setInterval> | null = null;

  constructor() {
    if (this.useMockData) {
      this.loadMockData();
    }
    this.setupCleanup();
  }

  /**
   * Purpose: Cleanup polling when service is destroyed
   */
  private setupCleanup(): void {
    this.destroyRef.onDestroy(() => {
      if (this.pollingIntervalId) {
        clearInterval(this.pollingIntervalId);
      }
    });
  }

  // -------------------- Mock Data --------------------

  /**
   * Purpose: Load mock notifications for testing
   * Description:
   * - Populates a rich set of notifications across all roles
   * - Uses randomized timestamps within the last 24 hours
   */
  private loadMockData(): void {
    const now = new Date();
    const subHours = (h: number) => new Date(now.getTime() - h * 60 * 60 * 1000).toISOString();
    const subMins = (m: number) => new Date(now.getTime() - m * 60 * 1000).toISOString();

    const mockNotifications: Notification[] = [
      // -------------------- STUDENT --------------------
      {
        id: 's1',
        title: 'Live Class Scheduled',
        message: 'Mathematics: Calculus 101 starts at 5:00 PM today.',
        type: 'LIVE_CLASS_SCHEDULED',
        role: 'STUDENT',
        read: false,
        createdAt: subMins(15)
      },
      {
        id: 's2',
        title: 'Teacher Replied to Doubt',
        message: 'Srujana replied to your question about Organic Chemistry.',
        type: 'TEACHER_REPLIED_TO_DOUBT',
        role: 'STUDENT',
        read: false,
        createdAt: subHours(1)
      },
      {
        id: 's3',
        title: 'Student Inactive',
        message: 'You haven\'t logged in for 2 days. Keep up the momentum!',
        type: 'STUDENT_INACTIVE',
        role: 'STUDENT',
        read: false,
        createdAt: subHours(3)
      },
      {
        id: 's4',
        title: 'Exam Scheduled',
        message: 'Mid-term Biology Exam is scheduled for next Monday.',
        type: 'EXAM_SCHEDULED',
        role: 'STUDENT',
        read: true,
        createdAt: subHours(5)
      },
      {
        id: 's5',
        title: 'New Course Available',
        message: 'Advanced Physics with Dr. Sharma is now open for enrollment.',
        type: 'NEW_COURSE_AVAILABLE',
        role: 'STUDENT',
        read: false,
        createdAt: subHours(8)
      },
      {
        id: 's6',
        title: 'Test Results Published',
        message: 'Your results for "Weekly Quiz 5" are now available.',
        type: 'TEST_RESULTS_PUBLISHED',
        role: 'STUDENT',
        read: false,
        createdAt: subHours(12)
      },
      {
        id: 's7',
        title: 'Payment Successful',
        message: 'Payment for "JEE Main Prep Course" received successfully.',
        type: 'PAYMENT_SUCCESSFUL',
        role: 'STUDENT',
        read: true,
        createdAt: subHours(18)
      },
      {
        id: 's8',
        title: 'Missed Live Class',
        message: 'You missed today\'s English Literature session. Recording is available.',
        type: 'MISSED_LIVE_CLASS',
        role: 'STUDENT',
        read: false,
        createdAt: subHours(22)
      },

      // -------------------- PARENT --------------------
      {
        id: 'p1',
        title: 'Exam Scheduled',
        message: 'Your child\'s JEE Main Mock Test is scheduled for Sunday.',
        type: 'EXAM_SCHEDULED',
        role: 'PARENT',
        read: false,
        createdAt: subMins(30)
      },
      {
        id: 'p2',
        title: 'Latest Test Result Available',
        message: 'Sarah Kumar scored 280/300 in Physics Weekly Test.',
        type: 'LATEST_TEST_RESULT_AVAILABLE',
        role: 'PARENT',
        read: false,
        createdAt: subHours(2)
      },
      {
        id: 'p3',
        title: 'Student Inactivity Alert',
        message: 'Arjun hasn\'t completed any assignments this week.',
        type: 'STUDENT_INACTIVITY_ALERT',
        role: 'PARENT',
        read: false,
        createdAt: subHours(4)
      },
      {
        id: 'p4',
        title: 'Missed Live Class',
        message: 'Sarah missed the Chemistry live lab session today.',
        type: 'MISSED_LIVE_CLASS',
        role: 'PARENT',
        read: true,
        createdAt: subHours(6)
      },

      // -------------------- TEACHER --------------------
      {
        id: 't1',
        title: 'Student Raised a Doubt',
        message: 'Rohan Verma has a question in "Laws of Motion".',
        type: 'STUDENT_RAISED_DOUBT',
        role: 'TEACHER',
        read: false,
        createdAt: subMins(10)
      },
      {
        id: 't2',
        title: 'Test Results Published for All',
        message: 'Batch B-12 final test results have been announced.',
        type: 'TEST_RESULTS_PUBLISHED_ALL',
        role: 'TEACHER',
        read: false,
        createdAt: subHours(1)
      },
      {
        id: 't3',
        title: 'Student Report Available',
        message: 'Consolidated performance report for Batch A-5 is ready.',
        type: 'STUDENT_REPORT_AVAILABLE',
        role: 'TEACHER',
        read: true,
        createdAt: subHours(5)
      },

      // -------------------- ADMIN --------------------
      {
        id: 'a1',
        title: 'Exam Results Published',
        message: 'All-India Mock NEET Exam results are live.',
        type: 'EXAM_RESULTS_PUBLISHED',
        role: 'ADMIN',
        read: false,
        createdAt: subMins(5)
      },
      {
        id: 'a2',
        title: 'Teacher Performance Report',
        message: 'Monthly feedback report for all instructors is generated.',
        type: 'TEACHER_PERFORMANCE_REPORT',
        role: 'ADMIN',
        read: false,
        createdAt: subHours(2)
      },
      {
        id: 'a3',
        title: 'Fee Payment Received',
        message: 'Payment received from Student ID: 10245 (Rahul Mehra).',
        type: 'FEE_PAYMENT_RECEIVED',
        role: 'ADMIN',
        read: false,
        createdAt: subHours(4)
      },
      {
        id: 'a4',
        title: 'Payment Successful',
        message: 'Bulk enrollment transaction (Ref: #4456) completed.',
        type: 'PAYMENT_SUCCESSFUL',
        role: 'ADMIN',
        read: true,
        createdAt: subHours(8)
      },
      {
        id: 'a5',
        title: 'New User Registration',
        message: 'New Student: Siya Patel just registered.',
        type: 'NEW_USER_REGISTRATION',
        role: 'ADMIN',
        read: false,
        createdAt: subHours(12)
      },

      // -------------------- COMMON --------------------
      {
        id: 'c1',
        title: 'Password Changed Successfully',
        message: 'Your account password has been updated as requested.',
        type: 'PASSWORD_CHANGED',
        role: 'STUDENT',
        read: true,
        createdAt: subHours(2)
      },
      {
        id: 'c2',
        title: 'Feedback Submitted Successfully',
        message: 'Thank you for your valuable feedback on the last session.',
        type: 'FEEDBACK_SUBMITTED',
        role: 'PARENT',
        read: true,
        createdAt: subHours(1)
      }
    ];

    // Assign redirect URLs based on type
    const notificationsWithRedirects = mockNotifications.map(n => {
      const config = NOTIFICATION_REDIRECT_MAP[n.type];
      if (config) {
        let path = config.path;
        // Mock attempt ID for test reports
        if (path.endsWith('/')) {
          path += '101';
        }
        return { ...n, redirectUrl: path };
      }
      return n;
    });

    this._notifications.set(notificationsWithRedirects);
  }

  // -------------------- API Calls --------------------

  /**
   * Purpose: Fetch notifications from backend
   */
  getNotifications(page = 0, size = 20): void {
    if (this.useMockData || this._loading()) return;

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

  // -------------------- Actions --------------------

  /**
   * Purpose: Mark notification as read (Optimistic Update)
   */
  markAsRead(id: string): void {
    const current = this._notifications();
    const index = current.findIndex(n => n.id === id);
    if (index === -1) return;

    const updated = [...current];
    const previous = { ...updated[index] };

    updated[index] = { ...updated[index], read: true };
    this._notifications.set(updated);

    if (this.useMockData) return;

    this.http.patch(`${this.apiUrl}/${id}/read`, {}).pipe(
      catchError(() => {
        updated[index] = previous;
        this._notifications.set([...updated]);
        return of(null);
      })
    ).subscribe();
  }

  /**
   * Purpose: Mark all notifications as read
   */
  markAllAsRead(): void {
    const current = this._notifications();
    const previous = [...current];

    const updated = current.map(n => ({ ...n, read: true }));
    this._notifications.set(updated);

    if (this.useMockData) return;

    this.http.patch(`${this.apiUrl}/read-all`, {}).pipe(
      catchError(() => {
        this._notifications.set(previous);
        return of(null);
      })
    ).subscribe();
  }

  /**
   * Purpose: Delete notification (Optimistic Update)
   */
  deleteNotification(id: string): void {
    const current = this._notifications();
    const previous = [...current];

    const updated = current.filter(n => n.id !== id);
    this._notifications.set(updated);

    if (this.useMockData) return;

    this.http.delete(`${this.apiUrl}/${id}`).pipe(
      catchError(() => {
        this._notifications.set(previous);
        return of(null);
      })
    ).subscribe();
  }

  /**
   * Purpose: Delete all notifications (Optimistic Update)
   */
  deleteAll(): void {
    const previous = [...this._notifications()];
    this._notifications.set([]);

    if (this.useMockData) return;

    this.http.delete(`${this.apiUrl}/all`).pipe(
      catchError(() => {
        this._notifications.set(previous);
        return of(null);
      })
    ).subscribe();
  }

  // -------------------- Real-time Updates --------------------

  /**
   * Purpose: Start polling notifications periodically
   */
  startPolling(intervalMs = 60000): void {
    if (this.pollingIntervalId) return;

    this.pollingIntervalId = setInterval(() => {
      this.getNotifications();
    }, intervalMs);
  }

  /**
   * Purpose: Stop polling
   */
  stopPolling(): void {
    if (this.pollingIntervalId) {
      clearInterval(this.pollingIntervalId);
      this.pollingIntervalId = null;
    }
  }

  /**
   * Purpose: Placeholder for WebSocket integration (future)
   */
  connectWebSocket(): void {
    // Future implementation
  }
}