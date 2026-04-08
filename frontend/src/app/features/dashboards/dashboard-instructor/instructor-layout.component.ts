import { Component, OnInit, OnDestroy, HostListener, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterOutlet, RouterModule } from '@angular/router';
import { LucideAngularModule, Radio } from 'lucide-angular';
import { ThemeService } from '../dashboard-student/theme.service';
import { ProfileService } from '../profile/profile.service'
import { HttpClient } from '@angular/common/http';
import { BreadcrumbComponent } from '../../../layouts/components/breadcrumb.component/breadcrumb.component';
import { NotificationDropdownComponent } from '../../notifications/components/notification-dropdown/notification-dropdown';
import { NotificationService } from '../../notifications/services/notification.service';
import { MockAuthService } from '../../notifications/services/mock-auth.service';
import { SessionService } from '../../live_classes/services/session.service';

@Component({
  selector: 'app-instructor-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterModule, BreadcrumbComponent, LucideAngularModule, NotificationDropdownComponent],
  templateUrl: './instructor-layout.component.html',
  styleUrls: ['./instructor-layout.component.css']
})
export class InstructorLayoutComponent implements OnInit, OnDestroy {

  readonly RadioIcon = Radio;

  notifDropdownOpen = false;
  private notifTimeout: any;

  private authService = inject(MockAuthService);
  public notificationService = inject(NotificationService);

  constructor(
    private router: Router,
    public themeService: ThemeService,
    public profileService: ProfileService,
    private http: HttpClient,
    private liveSession: SessionService
  ) {}

  ngOnInit() {
    this.authService.setRole('TEACHER');
    this.ensureLiveClassSession();
    this.restoreProfile();
  }

  private restoreProfile() {
  if (!this.profileService.getProfile()) {
    const token = sessionStorage.getItem('token');
    if (token) {
      this.http.get<any>('http://localhost:8080/api/auth/me', {
        headers: { Authorization: `Bearer ${token}` }
      }).subscribe(profile => {
        this.profileService.setProfile(profile);
        this.ensureLiveClassSession(profile);
      });
    }
  }
}
  get darkMode() { return this.themeService.darkMode; }

  showUserDropdown = false;

  toggleDarkMode() { this.themeService.toggle(); }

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

  goProfile() { this.showUserDropdown = false; this.router.navigate(['/instructor/profile']); }

  goToNotifications() {
    this.router.navigate(['/notifications']);
  }

  logout() {
  this.showUserDropdown = false;
  this.profileService.clearProfile();
  sessionStorage.removeItem('token');
  sessionStorage.removeItem('role');
  this.router.navigate(['/login']);
}
  
  ngOnDestroy(){}

  private ensureLiveClassSession(profile?: { fullName?: string; id?: number; teacherId?: number }) {
    const teacherIdRaw = sessionStorage.getItem('teacherId');
    const userIdRaw = sessionStorage.getItem('userId');
    const teacherId = teacherIdRaw ? Number(teacherIdRaw) : (userIdRaw ? Number(userIdRaw) : 0);
    const userName = profile?.fullName || this.profileService.getProfile()?.fullName || 'Teacher';

    this.liveSession.setSession({
      role: 'teacher',
      userId: Number.isFinite(teacherId) && teacherId > 0 ? teacherId : 0,
      userName,
    });
  }
}
