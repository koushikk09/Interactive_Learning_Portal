import { Component, HostListener, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, NavigationEnd, RouterOutlet } from '@angular/router';
import { filter } from 'rxjs';
import { ThemeService } from '../dashboard-student/theme.service';
import { ProfileService } from '../profile/profile.service';
import { HttpClient } from '@angular/common/http'; 

@Component({
  selector: 'app-parent-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet],
  templateUrl: './parent-layout.component.html',
  styleUrls: ['./parent-layout.component.css']
})
export class ParentLayoutComponent implements OnInit{

  dropdownOpen = false;
  activeKey = 'child';

  
  ngOnInit() {
    this.restoreProfile();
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
  ) {}

  isActive(item: any): boolean {
    return this.router.url === item.route || this.router.url.startsWith(item.route + '/');
  }

  navigate(item: any) { this.router.navigate([item.route]); }
  setKey(key: string) { this.activeKey = key; }

  toggleDarkMode() { this.theme.toggle(); }
  toggleDropdown()  { this.dropdownOpen = !this.dropdownOpen; }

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
  }
}
