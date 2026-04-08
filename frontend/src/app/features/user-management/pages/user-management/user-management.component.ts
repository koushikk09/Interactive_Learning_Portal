import { Component, computed, inject, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { UserService } from '../../services/user.service';
import { UserRole, UserStatus } from '../../models/user.model';

@Component({
  selector: 'app-user-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './user-management.component.html'
})
export class UserManagementComponent {
  public userService = inject(UserService);

  updateSearch(event: Event) {
    const target = event.target as HTMLInputElement;
    this.userService.setSearch(target.value);
  }

  updateRoleFilter(event: Event) {
    const target = event.target as HTMLSelectElement;
    this.userService.setRoleFilter(target.value as UserRole | 'ALL');
  }

  setRoleFilter(role: UserRole | 'ALL') {
    this.userService.setRoleFilter(role);
  }

  updateStatusFilter(event: Event) {
    const target = event.target as HTMLSelectElement;
    this.userService.setStatusFilter(target.value as UserStatus | 'ALL');
  }

  setStatusFilter(status: UserStatus | 'ALL') {
    this.userService.setStatusFilter(status);
  }

  getInitials(name: string): string {
    return name.split(' ').map(n => n[0]).join('').toUpperCase().substring(0, 2);
  }
}
