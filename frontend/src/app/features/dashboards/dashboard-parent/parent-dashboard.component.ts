import { Component } from '@angular/core';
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

  constructor(private router: Router) {}

  darkMode = false;

  // Track active nav item by key string (no more emoji icons needed)
  activeItem = 'child';

  // Icons are now SVGs in the HTML — label only needed here
  sidebarItems = [
    { key: 'child',      label: 'Child Overview'        },
    { key: 'academic',   label: 'Academic Performance'  },
    { key: 'attendance', label: 'Attendance'            },
    { key: 'fee',        label: 'Fee Payment'           },
    { key: 'feedback',   label: 'Feedback'              },
  ];

  bottomItems = [
    { key: 'sessions', label: 'Sessions'       },
    { key: 'help',     label: 'Help & Support' },
    { key: 'settings', label: 'Settings'       },
  ];

  stats = [
    { label: 'Overall Score',  value: '78%',   sub: '+5%',      subColor: '#10b981', icon: 'score'  },
    { label: 'Attendance',     value: '95%',   sub: '+2%',      subColor: '#10b981', icon: 'attend' },
    { label: 'Tests Taken',    value: '12',    sub: '+3',       subColor: '#10b981', icon: 'tests'  },
    { label: 'Rank Progress',  value: '↑ 245', sub: 'Improved', subColor: '#10b981', icon: 'rank'   },
  ];

  faculty = [
    { initials: 'DSC', color: '#3b82f6', name: 'Dr. Sarah Chen',   subject: 'Mathematics' },
    { initials: 'PRP', color: '#3b82f6', name: 'Prof. Ravi Patel', subject: 'Physics'     },
    { initials: 'DMG', color: '#3b82f6', name: 'Dr. Meera Gupta',  subject: 'Chemistry'   },
  ];

  mockTests = [
    { name: 'JEE Mock Test #5', date: 'Feb 24, 2026', score: '245/300', rank: 1245, pct: '92.5%' },
    { name: 'JEE Mock Test #4', date: 'Feb 17, 2026', score: '232/300', rank: 1580, pct: '90.2%' },
    { name: 'JEE Mock Test #3', date: 'Feb 10, 2026', score: '228/300', rank: 1720, pct: '89.1%' },
    { name: 'JEE Mock Test #2', date: 'Feb 03, 2026', score: '215/300', rank: 2100, pct: '86.4%' },
    { name: 'JEE Mock Test #1', date: 'Jan 27, 2026', score: '198/300', rank: 2850, pct: '82.1%' },
  ];

  toggleDarkMode() { this.darkMode = !this.darkMode; }

  // Now sets active by key string instead of index
  setActive(key: string) { this.activeItem = key; }

  logout() { this.router.navigate(['/login']); }
}
