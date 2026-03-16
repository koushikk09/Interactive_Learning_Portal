import { Component, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterOutlet, NavigationEnd } from '@angular/router';
import { filter } from 'rxjs';
import { ThemeService } from '../dashboard-student/theme.service';

@Component({
  selector: 'app-parent-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet],
  templateUrl: './parent-layout.component.html',
  styleUrls: ['./parent-layout.component.css']
})
export class ParentLayoutComponent {

  dropdownOpen = false;
  activeKey = 'child';

  sidebarItems = [
    { key: 'child',      label: 'Child Overview',       route: '/parent/dashboard' },
    { key: 'academic',   label: 'Academic Performance', route: '/parent/dashboard' },
    { key: 'attendance', label: 'Attendance',           route: '/parent/dashboard' },
    { key: 'fee',        label: 'Fee Payment',          route: '/parent/dashboard' },
    { key: 'feedback',   label: 'Feedback',             route: '/parent/dashboard' },
  ];

  constructor(public theme: ThemeService, private router: Router) {}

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

  logout()          { this.router.navigate(['/login']); }

  @HostListener('document:click', ['$event'])
  onDocClick(e: MouseEvent) {
    if (!(e.target as HTMLElement).closest('.user-pill-wrap')) {
      this.dropdownOpen = false;
    }
  }
}
