import { Component, OnInit, OnDestroy, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterOutlet, RouterModule } from '@angular/router';
import { ThemeService } from '../dashboard-student/theme.service';
import { ProfileService } from '../profile/profile.service';
import { HttpClient } from '@angular/common/http';


@Component({
  selector: 'app-admin-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet, RouterModule],
  templateUrl: './admin-layout.component.html',
  styleUrls: ['./admin-layout.component.css']
})
export class AdminLayoutComponent implements OnInit, OnDestroy {

  constructor(
    private router: Router,
    public themeService: ThemeService,
    public profileService: ProfileService, 
    private http: HttpClient 
  ) {}

  ngOnInit() {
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
    { key: 'dashboard', label: 'Dashboard', badge: null },
    { key: 'users',     label: 'Users',     badge: null },
    { key: 'courses',   label: 'Courses',   badge: null },
    { key: 'feedback',  label: 'Feedback',  badge: 3   },
    { key: 'revenue',   label: 'Revenue',   badge: null },
  ];

  activeKey = 'dashboard';

  setActive(key: string) { this.activeKey = key; }

  toggleDarkMode() { this.themeService.toggle(); }

  toggleUserDropdown(event: Event) {
    event.stopPropagation();
    this.showUserDropdown = !this.showUserDropdown;
  }

  @HostListener('document:click', ['$event'])
  onDocClick(e: MouseEvent) {
    const t = e.target as HTMLElement;
    if (!t.closest('.user-pill-wrap')) this.showUserDropdown = false;
  }

 goProfile() { this.showUserDropdown = false; this.router.navigate(['/admin/profile']); }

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
