import { Injectable, computed, inject, signal } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { catchError, throwError, timeout } from 'rxjs';
import { UserRole, UserStatus, User } from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private http = inject(HttpClient);
  private apiUrl = 'http://localhost:8080/api/admin/users';

  // Filter States
  searchTerm = signal('');
  roleFilter = signal<UserRole | 'ALL'>('ALL');
  statusFilter = signal<UserStatus | 'ALL'>('ALL');

  // Loading and error states
  loading = signal(false);
  error = signal<string | null>(null);

  // Data signals
  users = signal<User[]>([]);
  metrics = signal({ total: 0, active: 0, pending: 0 });

  // Reactively computed data from API
  filteredUsers = computed(() => {
    let filtered = this.users();

    if (this.roleFilter() !== 'ALL') {
      filtered = filtered.filter(u => u.role === this.roleFilter());
    }

    if (this.statusFilter() !== 'ALL') {
      filtered = filtered.filter(u => u.status === this.statusFilter());
    }

    if (this.searchTerm()) {
      const term = this.searchTerm().toLowerCase();
      filtered = filtered.filter(u =>
        u.fullName.toLowerCase().includes(term) ||
        u.email.toLowerCase().includes(term)
      );
    }

    return filtered;
  });

  constructor() {
    this.loadUsers();
  }

  /**
   * Fetch users from the API
   * @param role Optional role filter
   * @param status Optional status filter
   * @param search Optional search term
   */
  loadUsers(role?: UserRole | 'ALL', status?: UserStatus | 'ALL', search?: string) {
    this.loading.set(true);
    this.error.set(null);

    let params = new HttpParams();
    if (role && role !== 'ALL') params = params.set('role', role);
    if (status && status !== 'ALL') params = params.set('status', status);
    if (search) params = params.set('search', search);

    this.http.get<{ summary: { totalUsers: number, activeUsers: number, pendingUsers: number }, users: User[] }>(this.apiUrl, { params }).pipe(
      timeout(10000),
      catchError((err) => {
        const errorMsg = err.name === 'TimeoutError'
          ? 'Request timed out. Backend server may not be running.'
          : err.message || 'Failed to load users';
        this.error.set(errorMsg);
        this.loading.set(false);
        return throwError(() => err);
      })
    ).subscribe({
      next: (response) => {
        this.users.set(response.users);
        this.metrics.set({
          total: response.summary.totalUsers,
          active: response.summary.activeUsers,
          pending: response.summary.pendingUsers,
        });
        this.loading.set(false);
      }
    });
  }

  setSearch(term: string) {
    this.searchTerm.set(term);
  }

  setRoleFilter(role: UserRole | 'ALL') {
    this.roleFilter.set(role);
  }

  setStatusFilter(status: UserStatus | 'ALL') {
    this.statusFilter.set(status);
  }

  /**
   * Refresh users from the API
   */
  refresh() {
    this.loadUsers(this.roleFilter(), this.statusFilter(), this.searchTerm());
  }
}
