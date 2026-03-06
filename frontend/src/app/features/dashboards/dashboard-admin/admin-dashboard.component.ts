import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent {

  constructor(private router: Router) {}

  darkMode = false;

  sidebarItems = [
    {
      label: 'Dashboard', active: true, badge: null,
      svg: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" width="17" height="17"><rect x="3" y="3" width="7" height="7"/><rect x="14" y="3" width="7" height="7"/><rect x="14" y="14" width="7" height="7"/><rect x="3" y="14" width="7" height="7"/></svg>`
    },
    {
      label: 'Users', active: false, badge: null,
      svg: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" width="17" height="17"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>`
    },
    {
      label: 'Courses', active: false, badge: null,
      svg: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" width="17" height="17"><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/></svg>`
    },
    {
      label: 'Feedback', active: false, badge: 3,
      svg: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" width="17" height="17"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>`
    },
    {
      label: 'Revenue', active: false, badge: null,
      svg: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" width="17" height="17"><line x1="12" y1="1" x2="12" y2="23"/><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"/></svg>`
    },
  ];

  bottomItems = [
    {
      label: 'Help & Support', action: null,
      svg: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" width="17" height="17"><circle cx="12" cy="12" r="10"/><path d="M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3"/><line x1="12" y1="17" x2="12.01" y2="17"/></svg>`
    },
    {
      label: 'Settings', action: null,
      svg: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" width="17" height="17"><circle cx="12" cy="12" r="3"/><path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1-2.83 2.83l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-4 0v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83-2.83l.06-.06A1.65 1.65 0 0 0 4.68 15a1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1 0-4h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 2.83-2.83l.06.06A1.65 1.65 0 0 0 9 4.68a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 4 0v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 2.83l-.06.06A1.65 1.65 0 0 0 19.4 9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 0 4h-.09a1.65 1.65 0 0 0-1.51 1z"/></svg>`
    },
    {
      label: 'Logout', action: () => this.logout(),
      svg: `<svg viewBox="0 0 24 24" fill="none" stroke="#ef4444" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" width="17" height="17"><path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/><polyline points="16 17 21 12 16 7"/><line x1="21" y1="12" x2="9" y2="12"/></svg>`
    },
  ];

  stats = [
    {
      label: 'Total Users', value: '3,212', sub: '+18%', up: true, color: '#3b82f6',
      svg: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" width="22" height="22"><path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/><circle cx="9" cy="7" r="4"/><path d="M23 21v-2a4 4 0 0 0-3-3.87"/><path d="M16 3.13a4 4 0 0 1 0 7.75"/></svg>`
    },
    {
      label: 'Active Courses', value: '145', sub: '+12', up: true, color: '#10b981',
      svg: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" width="22" height="22"><path d="M4 19.5A2.5 2.5 0 0 1 6.5 17H20"/><path d="M6.5 2H20v20H6.5A2.5 2.5 0 0 1 4 19.5v-15A2.5 2.5 0 0 1 6.5 2z"/></svg>`
    },
    {
      label: 'Monthly Revenue', value: '$32.4K', sub: '+22%', up: true, color: '#8b5cf6',
      svg: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" width="22" height="22"><line x1="12" y1="1" x2="12" y2="23"/><path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"/></svg>`
    },
    {
      label: 'Completion Rate', value: '73%', sub: '-2%', up: false, color: '#f59e0b',
      svg: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round" width="22" height="22"><polyline points="22 7 13.5 15.5 8.5 10.5 2 17"/><polyline points="16 7 22 7 22 13"/></svg>`
    },
  ];

  revenueData = [
    { month: 'Sep', value: 8000 },
    { month: 'Oct', value: 22000 },
    { month: 'Nov', value: 17000 },
    { month: 'Dec', value: 21000 },
    { month: 'Jan', value: 27000 },
    { month: 'Feb', value: 33000 },
  ];

  donut = [
    { label: 'Mathematics',      pct: 35, color: '#3b82f6' },
    { label: 'Science',          pct: 28, color: '#10b981' },
    { label: 'Computer Science', pct: 20, color: '#f59e0b' },
    { label: 'Languages',        pct: 12, color: '#8b5cf6' },
    { label: 'Others',           pct: 5,  color: '#ec4899' },
  ];

  userGrowth = [
    { month: 'Sep', users: 800  },
    { month: 'Oct', users: 1100 },
    { month: 'Nov', users: 1600 },
    { month: 'Dec', users: 2000 },
    { month: 'Jan', users: 2800 },
    { month: 'Feb', users: 3212 },
  ];

  recentUsers = [
    { initials: 'D', name: 'Dr. Priya Sharma', role: 'Teacher', time: 'Today',     status: 'Active',   color: '#10b981' },
    { initials: 'R', name: 'Raj Mehta',         role: 'Student', time: 'Today',     status: 'Active',   color: '#3b82f6' },
    { initials: 'A', name: 'Anita Gupta',        role: 'Parent',  time: 'Yesterday', status: 'Pending',  color: '#f59e0b' },
    { initials: 'M', name: 'Mike Kumar',         role: 'Student', time: 'Yesterday', status: 'Active',   color: '#8b5cf6' },
    { initials: 'S', name: 'Sara Khan',          role: 'Teacher', time: 'Yesterday', status: 'Active',   color: '#06b6d4' },
  ];

  toggleDarkMode() { this.darkMode = !this.darkMode; }

  setActive(index: number) {
    this.sidebarItems.forEach((item, i) => item.active = i === index);
  }

  logout() { this.router.navigate(['/login']); }

  // ── Revenue Line Chart (SVG 500x180) ──
  private readonly W = 500;
  private readonly H = 180;
  private readonly MAX_REV = 34000;

  get revenueSvgPath(): string {
    const pts = this.revenueData.map((d, i) => ({
      x: (i / (this.revenueData.length - 1)) * this.W,
      y: this.H - (d.value / this.MAX_REV) * this.H * 0.88
    }));
    let path = `M ${pts[0].x},${pts[0].y}`;
    for (let i = 0; i < pts.length - 1; i++) {
      const cpX = (pts[i].x + pts[i + 1].x) / 2;
      path += ` C ${cpX},${pts[i].y} ${cpX},${pts[i + 1].y} ${pts[i + 1].x},${pts[i + 1].y}`;
    }
    return path;
  }

  get revenueSvgArea(): string {
    const pts = this.revenueData.map((d, i) => ({
      x: (i / (this.revenueData.length - 1)) * this.W,
      y: this.H - (d.value / this.MAX_REV) * this.H * 0.88
    }));
    let path = `M ${pts[0].x},${pts[0].y}`;
    for (let i = 0; i < pts.length - 1; i++) {
      const cpX = (pts[i].x + pts[i + 1].x) / 2;
      path += ` C ${cpX},${pts[i].y} ${cpX},${pts[i + 1].y} ${pts[i + 1].x},${pts[i + 1].y}`;
    }
    path += ` L ${this.W},${this.H} L 0,${this.H} Z`;
    return path;
  }

  getRevenueX(i: number): number {
    return (i / (this.revenueData.length - 1)) * this.W;
  }

  getRevenueY(value: number): number {
    return this.H - (value / this.MAX_REV) * this.H * 0.88;
  }

  // ── Donut Chart Segments ──
  getDonutSegments(): { d: string; color: string; label: string; pct: number }[] {
    const cx = 80, cy = 80, r = 72, inner = 44;
    let startAngle = -Math.PI / 2;
    return this.donut.map(seg => {
      const angle = (seg.pct / 100) * 2 * Math.PI;
      const endAngle = startAngle + angle;
      const x1 = cx + r * Math.cos(startAngle);
      const y1 = cy + r * Math.sin(startAngle);
      const x2 = cx + r * Math.cos(endAngle);
      const y2 = cy + r * Math.sin(endAngle);
      const ix1 = cx + inner * Math.cos(endAngle);
      const iy1 = cy + inner * Math.sin(endAngle);
      const ix2 = cx + inner * Math.cos(startAngle);
      const iy2 = cy + inner * Math.sin(startAngle);
      const large = angle > Math.PI ? 1 : 0;
      const d = `M ${x1} ${y1} A ${r} ${r} 0 ${large} 1 ${x2} ${y2} L ${ix1} ${iy1} A ${inner} ${inner} 0 ${large} 0 ${ix2} ${iy2} Z`;
      startAngle = endAngle;
      return { d, color: seg.color, label: seg.label, pct: seg.pct };
    });
  }

  // ── Bar Chart Height ──
  get maxUsers(): number { return Math.max(...this.userGrowth.map(u => u.users)); }

  getBarHeight(users: number): number {
    return (users / this.maxUsers) * 140;
  }
}
