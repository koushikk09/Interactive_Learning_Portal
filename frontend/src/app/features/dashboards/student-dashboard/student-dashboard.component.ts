import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-student-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './student-dashboard.component.html',
  styleUrls: ['./student-dashboard.component.css']
})
export class StudentDashboardComponent {

  constructor(private router: Router) {}

  darkMode = false;

  sidebarItems = [
    { icon: '⊞', label: 'Dashboard',      active: true  },
    { icon: '📖', label: 'My Courses',     active: false },
    { icon: '🛒', label: 'Buy Courses',    active: false },
    { icon: '📝', label: 'Test Generator', active: false },
    { icon: '🎬', label: 'Video Lectures', active: false },
    { icon: '💬', label: 'Doubts & Chat',  active: false, badge: 3 },
  ];

  bottomItems = [
    { icon: '🖥', label: 'Sessions' },
    { icon: '❓', label: 'Help & Support' },
    { icon: '⚙', label: 'Settings' },
  ];

  stats = [
    { label: 'Courses Enrolled', value: '6',    sub: '+2 this month',   icon: '📘', color: '#3b82f6' },
    { label: 'Study Hours',      value: '18.3h', sub: '+4.2h this week', icon: '⏱',  color: '#10b981' },
    { label: 'Avg. Score',       value: '84%',   sub: '+3% improvement', icon: '📈', color: '#8b5cf6' },
    { label: 'Certificates',     value: '3',     sub: '1 pending',       icon: '🏅', color: '#f59e0b' },
  ];

  weeklyData = [
    { day: 'Mon', hours: 2.5 },
    { day: 'Tue', hours: 3.0 },
    { day: 'Wed', hours: 2.8 },
    { day: 'Thu', hours: 4.5 },
    { day: 'Fri', hours: 3.8 },
    { day: 'Sat', hours: 2.0 },
    { day: 'Sun', hours: 1.0 },
  ];

  subjects = [
    { name: 'Math',      score: 88 },
    { name: 'Physics',   score: 74 },
    { name: 'Chemistry', score: 92 },
  ];

  courses = [
    { icon: '📘', color: '#3b82f6', title: 'Advanced Mathematics',  teacher: 'Dr. Sarah Chen',    tag: 'Mathematics', done: 28, total: 42, pct: 68 },
    { icon: '🧪', color: '#10b981', title: 'Organic Chemistry',     teacher: 'Prof. James Wilson', tag: 'Science',     done: 16, total: 36, pct: 45 },
  ];

  classes = [
    { title: 'Calculus: Integration Techniques', time: 'Today, 10:00 AM',   status: 'Live',     live: true  },
    { title: 'Organic Reactions Review',          time: 'Today, 2:00 PM',    status: 'Recorded', live: false },
    { title: "Newton's Laws Workshop",            time: 'Tomorrow, 9:00 AM', status: 'Live',     live: true  },
  ];

  toggleDarkMode() {
    this.darkMode = !this.darkMode;
  }

  // Smooth bezier curve for line chart
  get svgPath(): string {
    const W = 500, H = 120, max = 6;
    const pts = this.weeklyData.map((d, i) => ({
      x: (i / (this.weeklyData.length - 1)) * W,
      y: H - (d.hours / max) * H * 0.85
    }));

    let path = `M ${pts[0].x},${pts[0].y}`;
    for (let i = 0; i < pts.length - 1; i++) {
      const cpX = (pts[i].x + pts[i + 1].x) / 2;
      path += ` C ${cpX},${pts[i].y} ${cpX},${pts[i + 1].y} ${pts[i + 1].x},${pts[i + 1].y}`;
    }
    return path;
  }

  get svgArea(): string {
    const W = 500, H = 120, max = 6;
    const pts = this.weeklyData.map((d, i) => ({
      x: (i / (this.weeklyData.length - 1)) * W,
      y: H - (d.hours / max) * H * 0.85
    }));

    let path = `M ${pts[0].x},${pts[0].y}`;
    for (let i = 0; i < pts.length - 1; i++) {
      const cpX = (pts[i].x + pts[i + 1].x) / 2;
      path += ` C ${cpX},${pts[i].y} ${cpX},${pts[i + 1].y} ${pts[i + 1].x},${pts[i + 1].y}`;
    }
    path += ` L ${W},${H} L 0,${H} Z`;
    return path;
  }

  getPointX(i: number): number {
    return (i / (this.weeklyData.length - 1)) * 500;
  }

  getPointY(hours: number): number {
    return 120 - (hours / 6) * 120 * 0.85;
  }

  setActive(index: number) {
    this.sidebarItems.forEach((item, i) => item.active = i === index);
  }

  logout() { this.router.navigate(['/login']); }
}
