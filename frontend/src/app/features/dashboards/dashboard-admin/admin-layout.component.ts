import { Component, OnInit, OnDestroy, HostListener, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterOutlet, RouterModule } from '@angular/router';
import { ThemeService } from '../dashboard-student/theme.service';
import { ProfileService } from '../profile/profile.service';
import { HttpClient } from '@angular/common/http';
import { BreadcrumbComponent } from '../../../layouts/components/breadcrumb.component/breadcrumb.component';
import { NotificationDropdownComponent } from '../../notifications/components/notification-dropdown/notification-dropdown';
import { NotificationService } from '../../notifications/services/notification.service';
import { MockAuthService } from '../../notifications/services/mock-auth.service';


@Component({
  selector: 'app-admin-layout',
  standalone: true,

  imports: [CommonModule, RouterOutlet, RouterModule, BreadcrumbComponent, NotificationDropdownComponent],
  templateUrl: './admin-layout.component.html',
  styleUrls: ['./admin-layout.component.css']

  imports: [CommonModule, RouterOutlet, RouterModule, NotificationDropdownComponent],
  templateUrl: './admin-layout.component.html'

})
export class AdminLayoutComponent implements OnInit, OnDestroy {

  notifDropdownOpen = false;
  private notifTimeout: any;

  private authService = inject(MockAuthService);
  public notificationService = inject(NotificationService);

  constructor(
    private router: Router,
    public themeService: ThemeService,
    public profileService: ProfileService, 
    private http: HttpClient 
  ) {}

  ngOnInit() {
    this.authService.setRole('ADMIN');
    this.restoreProfile();
  }

// ADD this method
private restoreProfile() {
  if (!this.profileService.getProfile()) {
    const token = sessionStorage.getItem('token');
    if (token) {
      this.http.get<any>('http://localhost:8080/api/auth/me', {
        headers: { Authorization: `Bearer ${token}` }
      }).subscribe(profile => this.profileService.setProfile(profile));
    }
  }
}
  get darkMode() { return this.themeService.darkMode; }

  showUserDropdown = false;

  sidebarItems = [
    { key: 'dashboard', label: 'Dashboard', route: '/admin', badge: null },
    { key: 'users',     label: 'Users',     route: '/admin/users', badge: null },
    { key: 'courses',   label: 'Courses',   route: '/admin/courses', badge: null },
    { key: 'feedback',  label: 'Feedback',  route: '/admin/feedback', badge: 3 },
    { key: 'revenue',   label: 'Revenue',   route: '/admin/revenue-analytics', badge: null },
    { key: 'tests',     label: 'Tests',     route: '/admin/test-generator/scheduled-tests', badge: null },
  ];

  toggleDarkMode() { this.themeService.toggle(); }

  isFullScreenTestPage(): boolean {
    return this.router.url.startsWith('/admin/test-generator/scheduled-tests');
  }

  toggleUserDropdown(event: Event) {
    event.stopPropagation();
    this.showUserDropdown = !this.showUserDropdown;
  }

  toggleNotifDropdown() {
    this.notifDropdownOpen = !this.notifDropdownOpen;
  }

  showNotifications() {
    if (this.notifTimeout) clearTimeout(this.notifTimeout);
    this.notifDropdownOpen = true;
  }

  hideNotifications() {
    this.notifTimeout = setTimeout(() => {
      this.notifDropdownOpen = false;
    }, 300);
  }

  @HostListener('document:click', ['$event'])
  onDocClick(e: MouseEvent) {
    const t = e.target as HTMLElement;
    if (!t.closest('.user-pill-wrap')) this.showUserDropdown = false;
    if (!t.closest('.notif-dropdown-container')) this.notifDropdownOpen = false;
  }

 goProfile() { this.showUserDropdown = false; this.router.navigate(['/admin/profile']); }

  goToNotifications() {
    this.router.navigate(['/admin/notifications']);
  }

 logout() {
  this.showUserDropdown = false;
  this.profileService.clearProfile();
  sessionStorage.removeItem('token');
  sessionStorage.removeItem('role');
  this.router.navigate(['/login']);
}
goToTests() {
  this.router.navigate(['/admin/test-generator/scheduled-tests']);
}

  ngOnDestroy(){}
}
