import { Injectable, computed, inject, signal } from '@angular/core';
import { UserMock } from './mock/user-mock';
import { UserRole, UserStatus } from '../models/user.model';

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private userMock = inject(UserMock);

  // Filter States
  searchTerm = signal('');
  roleFilter = signal<UserRole | 'ALL'>('ALL');
  statusFilter = signal<UserStatus | 'ALL'>('ALL');

  // Reactively computed data from "backend" (mock)
  filteredUsers = computed(() => 
    this.userMock.getUsers(this.roleFilter(), this.statusFilter(), this.searchTerm())
  );

  metrics = computed(() => 
    this.userMock.getMetrics()
  );

  constructor() {}

  setSearch(term: string) {
    this.searchTerm.set(term);
  }

  setRoleFilter(role: UserRole | 'ALL') {
    this.roleFilter.set(role);
  }

  setStatusFilter(status: UserStatus | 'ALL') {
    this.statusFilter.set(status);
  }
}
