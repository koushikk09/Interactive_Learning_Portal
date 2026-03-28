import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-parent-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './parent-dashboard.component.html',
  styleUrls: ['./parent-dashboard.component.css']
})
export class ParentDashboardComponent {
  private router = inject(Router);

  goToAnalytics() {
    this.router.navigate(['/parent/analytics/parent-dashboard']);
  }

  faculty = [
    { initials: 'DSC', name: 'Dr. Sarah Chen',   subject: 'Mathematics' },
    { initials: 'PRP', name: 'Prof. Ravi Patel', subject: 'Physics'     },
    { initials: 'DMG', name: 'Dr. Meera Gupta',  subject: 'Chemistry'   },
  ];

  mockTests = [
    { name: 'JEE Mock Test #5', date: 'Feb 24, 2026', score: '245/300', rank: 1245, pct: '92.5%' },
    { name: 'JEE Mock Test #4', date: 'Feb 17, 2026', score: '232/300', rank: 1580, pct: '90.2%' },
    { name: 'JEE Mock Test #3', date: 'Feb 10, 2026', score: '228/300', rank: 1720, pct: '89.1%' },
    { name: 'JEE Mock Test #2', date: 'Feb 03, 2026', score: '215/300', rank: 2100, pct: '86.4%' },
    { name: 'JEE Mock Test #1', date: 'Jan 27, 2026', score: '198/300', rank: 2850, pct: '82.1%' },
  ];
}
