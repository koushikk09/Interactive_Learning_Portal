// Purpose: Implements live classes UI, API integration, and realtime room features.
// Author: shivani
import { CommonModule } from '@angular/common';
import { Component, Input, inject } from '@angular/core';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';

interface NavItem {
  label: string;
  route: string;
}

const TEACHER_NAV_ITEMS: NavItem[] = [
  { label: 'Dashboard', route: '/instructor/dashboard' },
  { label: 'Live Sessions', route: '/instructor/live-sessions' },
  { label: 'My Courses', route: '/my-courses' },
  { label: 'Buy Courses', route: '/buy-courses' },
  { label: 'Test Generator', route: '/test-generator' },
  { label: 'Doubts', route: '/doubts/student/1' }
];

const STUDENT_NAV_ITEMS: NavItem[] = [
  { label: 'Dashboard', route: '/student/dashboard' },
  { label: 'Live Classes', route: '/student/live-classes' },
  { label: 'My Courses', route: '/my-courses' },
  { label: 'Buy Courses', route: '/buy-courses' },
  { label: 'Test Generator', route: '/test-generator' },
  { label: 'Doubts & Chat', route: '/doubts/student/1' }
];

const TEACHER_FOOTER_ITEMS: NavItem[] = [
  { label: 'Sessions', route: '/instructor/live-sessions' },
  { label: 'Help & Support', route: '/doubts/student/1' },
  { label: 'Settings', route: '/instructor/dashboard' }
];

const STUDENT_FOOTER_ITEMS: NavItem[] = [
  { label: 'Sessions', route: '/student/live-classes' },
  { label: 'Help & Support', route: '/doubts/student/1' },
  { label: 'Settings', route: '/student/dashboard' }
];

@Component({
  selector: 'app-live-shell',
  standalone: true,
  imports: [CommonModule, RouterLink, RouterLinkActive],
  templateUrl: './live-shell.component.html',
  styleUrl: './live-shell.component.css'
})
export class LiveShellComponent {
  private readonly router = inject(Router);

  @Input() role: 'teacher' | 'student' = 'teacher';

  protected get portalLabel(): string {
    return this.role === 'teacher' ? 'Teacher Portal' : 'Student Portal';
  }

  protected get roleTitle(): string {
    return this.role === 'teacher' ? 'Teacher' : 'Student';
  }

  protected get navItems(): NavItem[] {
    return this.role === 'teacher' ? TEACHER_NAV_ITEMS : STUDENT_NAV_ITEMS;
  }

  protected get footerItems(): NavItem[] {
    return this.role === 'teacher' ? TEACHER_FOOTER_ITEMS : STUDENT_FOOTER_ITEMS;
  }

  protected goToPrimaryDashboard(): void {
    const route = this.role === 'teacher' ? '/instructor/live-sessions' : '/student/live-classes';
    void this.router.navigate([route]);
  }

  protected goToDoubts(): void {
    void this.router.navigate(['/doubts/student/1']);
  }
}

