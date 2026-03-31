import { Component, HostListener, OnInit, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, NavigationEnd, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { ThemeService } from '../dashboard-student/theme.service';
import { ProfileService } from '../profile/profile.service';
import { HttpClient } from '@angular/common/http'; 
import { NotificationDropdownComponent } from '../../notifications/components/notification-dropdown/notification-dropdown';
import { NotificationService } from '../../notifications/services/notification.service';
import { MockAuthService } from '../../notifications/services/mock-auth.service';

@Component({
  selector: 'app-parent-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet, NotificationDropdownComponent],
  templateUrl: './parent-layout.component.html',
  styleUrls: ['./parent-layout.component.css']
})
export class ParentLayoutComponent implements OnInit{

  dropdownOpen = false;
  notifDropdownOpen = false;
  private notifTimeout: any;

  activeKey = 'child';

  private authService = inject(MockAuthService);
  public notificationService = inject(NotificationService);

  
  ngOnInit() {
    this.authService.setRole('PARENT');
    this.restoreProfile();
    this.syncActiveKey();
  }

  syncActiveKey() {
    const url = this.router.url;
    if (url.includes('/parent/analytics')) {
      this.activeKey = 'academic';
    } else if (url === '/parent/dashboard' || url === '/parent') {
      const dashboardKeys = ['child', 'attendance', 'fee', 'feedback'];
      if (!dashboardKeys.includes(this.activeKey)) {
        this.activeKey = 'child';
      }
    }
  }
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
  sidebarItems = [
    { key: 'child',      label: 'Child Overview',       route: '/parent/dashboard' },
    { key: 'academic',   label: 'Academic Performance', route: '/parent/analytics/parent-dashboard' },
    { key: 'attendance', label: 'Attendance',           route: '/parent/dashboard' },
    { key: 'fee',        label: 'Fee Payment',          route: '/parent/dashboard' },
    { key: 'feedback',   label: 'Feedback',             route: '/parent/dashboard' },
  ];

  constructor(
    public theme: ThemeService, 
    private router: Router,
    public profileService: ProfileService,  // ← ADD
    private http: HttpClient    
  ) {
    this.router.events.pipe(filter(event => event instanceof NavigationEnd)).subscribe(() => {
      this.syncActiveKey();
    });
  }

  isActive(item: any): boolean {
    return this.activeKey === item.key;
  }

  navigate(item: any) { this.router.navigate([item.route]); }
  setKey(key: string) { this.activeKey = key; }

  toggleDarkMode() { this.theme.toggle(); }
  toggleDropdown()  { this.dropdownOpen = !this.dropdownOpen; }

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

  goToNotifications() {
    this.router.navigate(['/parent/notifications']);
  }

  goProfile() {
  this.dropdownOpen = false;
  this.router.navigate(['/parent/profile']);
}

  logout() {
    this.dropdownOpen = false;
    this.profileService.clearProfile();
    sessionStorage.removeItem('token');
    sessionStorage.removeItem('role');
    this.router.navigate(['/login']);
  }

  @HostListener('document:click', ['$event'])
  onDocClick(e: MouseEvent) {
    if (!(e.target as HTMLElement).closest('.user-pill-wrap')) {
      this.dropdownOpen = false;
    }
    if (!(e.target as HTMLElement).closest('.notif-dropdown-container')) {
      this.notifDropdownOpen = false;
    }
  }
}
