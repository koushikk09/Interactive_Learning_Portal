import { Component, inject } from '@angular/core';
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

  /**
   * Update search term
   */
  updateSearch(event: Event) {
    const target = event.target as HTMLInputElement;
    this.userService.setSearch(target.value);
  }

  /**
   * Update role filter from dropdown
   */
  updateRoleFilter(event: Event) {
    const target = event.target as HTMLSelectElement;
    this.userService.setRoleFilter(target.value as UserRole | 'ALL');
  }

  /**
   * Set role filter programmatically
   */
  setRoleFilter(role: UserRole | 'ALL') {
    this.userService.setRoleFilter(role);
  }

  /**
   * Update status filter from dropdown
   */
  updateStatusFilter(event: Event) {
    const target = event.target as HTMLSelectElement;
    this.userService.setStatusFilter(target.value as UserStatus | 'ALL');
  }

  /**
   * Set status filter programmatically
   */
  setStatusFilter(status: UserStatus | 'ALL') {
    this.userService.setStatusFilter(status);
  }

  /**
   * Refresh users from API
   */
  refresh() {
    this.userService.refresh();
  }

  /**
   * Get initials from name
   */
  getInitials(name: string): string {
    return name.split(' ').map(n => n[0]).join('').toUpperCase().substring(0, 2);
  }
}
