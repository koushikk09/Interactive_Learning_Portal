import { Component, OnInit, OnDestroy, HostListener } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router, RouterOutlet, NavigationEnd } from '@angular/router';
import { filter, Subscription } from 'rxjs';
import { ThemeService } from './theme.service';

@Component({
  selector: 'app-student-layout',
  standalone: true,
  imports: [CommonModule, RouterOutlet],
  templateUrl: './student-layout.component.html',
  styleUrls: ['./student-layout.component.css']
})
export class StudentLayoutComponent implements OnInit, OnDestroy {

  dropdownOpen = false;
  private routerSub!: Subscription;

  sidebarItems = [
    { label: 'Dashboard',             route: '/student/dashboard', badge: null },
    { label: 'Buy Courses',           route: '/buy-courses',       badge: null },
    { label: 'My Courses',            route: '/my-courses',        badge: null },
    { label: 'Performance Analytics', route: '/analytics',         badge: null },
    { label: 'Doubts & Chat',         route: '/doubts',            badge: 3    },
    { label: 'Notes',                 route: '/student/notes',     badge: null },
    { label: 'Feedback',              route: '/student/dashboard', badge: null },
  ];

  constructor(public theme: ThemeService, private router: Router) {}

  ngOnInit() {
    // Keep active state in sync with URL on navigation
    this.routerSub = this.router.events
      .pipe(filter(e => e instanceof NavigationEnd))
      .subscribe(() => { /* active computed via isActive() */ });
  }

  ngOnDestroy() { this.routerSub?.unsubscribe(); }

  isActive(item: any): boolean {
    return this.router.url === item.route || this.router.url.startsWith(item.route + '/');
  }

  navigate(item: any) {
    this.router.navigate([item.route]);
  }

  toggleDarkMode() { this.theme.toggle(); }

  toggleDropdown()  { this.dropdownOpen = !this.dropdownOpen; }
  goToProfile()     { this.dropdownOpen = false; }
  logout()          { this.router.navigate(['/login']); }

  // Close dropdown when clicking outside
  @HostListener('document:click', ['$event'])
  onDocClick(e: MouseEvent) {
    const target = e.target as HTMLElement;
    if (!target.closest('.user-pill-wrap')) {
      this.dropdownOpen = false;
    }
  }
}
