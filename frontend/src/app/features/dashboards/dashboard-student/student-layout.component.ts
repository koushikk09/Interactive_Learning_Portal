import { Component, OnInit, OnDestroy, HostListener, inject, computed, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterOutlet, RouterModule, NavigationEnd } from '@angular/router';
import { filter, Subscription } from 'rxjs';
import { ThemeService } from './theme.service';
import { NotificationService } from '../../notifications/services/notification.service';
import { NotificationDropdownComponent } from '../../notifications/components/notification-dropdown/notification-dropdown';

@Component({
  selector: 'app-student-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterModule, NotificationDropdownComponent],
  templateUrl: './student-layout.component.html',
  styleUrls: ['./student-layout.component.css']
})
export class StudentLayoutComponent implements OnInit, OnDestroy {

  dropdownOpen = false;
  private routerSub!: Subscription;

  sidebarItems = [
    { label: 'Dashboard', route: '/student/dashboard', badge: null },
    { label: 'Buy Courses', route: '/student/buy-courses', badge: null },
    { label: 'My Courses', route: '/my-courses', badge: null },
    { label: 'Performance Analytics', route: '/student/analytics', badge: null },
    { label: 'Doubts & Chat', route: 'student/doubts/student', badge: 3 },
    { label: 'Notes', route: '/student/notes', badge: null },
    { label: 'Feedback', route: '/feedback', badge: null },
  ];

  constructor(public theme: ThemeService, private router: Router) { }

  private notificationService = inject(NotificationService);
  unreadCount = this.notificationService.unreadCount;

  // --- Notification Hover Logic ---
  isHovering = signal(false);
  private closeTimeout: any = null;

  openDropdown() {
    if (this.closeTimeout) clearTimeout(this.closeTimeout);
    this.isHovering.set(true);
  }

  closeDropdown() {
    this.closeTimeout = setTimeout(() => {
      this.isHovering.set(false);
    }, 150);
  }

  goToDashboard() {
    this.router.navigate(['/student/notifications']);
  }

  ngOnInit() {
    this.routerSub = this.router.events
      .pipe(filter(e => e instanceof NavigationEnd))
      .subscribe(() => { });
  }

  ngOnDestroy() { this.routerSub?.unsubscribe(); }

  isActive(item: any): boolean {
    return this.router.url === item.route || this.router.url.startsWith(item.route + '/');
  }

  navigate(item: any) {
    this.router.navigate([item.route]);
  }

  toggleDarkMode() { this.theme.toggle(); }

  toggleDropdown() { this.dropdownOpen = !this.dropdownOpen; }
  goProfile() { this.dropdownOpen = false; this.router.navigate(['/student/profile']); }

  logout() { this.dropdownOpen = false; this.router.navigate(['/login']); }

  @HostListener('document:click', ['$event'])
  onDocClick(e: MouseEvent) {
    const target = e.target as HTMLElement;
    if (!target.closest('.user-pill-wrap')) {
      this.dropdownOpen = false;
    }
  }
}
