import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ThemeService } from '../dashboard-student/theme.service';

@Component({
  selector: 'app-dashboard-instructor',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './instructor-dashboard.component.html',
  styleUrls: ['./instructor-dashboard.component.css']
})
export class DashboardInstructorComponent {

  constructor(public themeService: ThemeService) {}

  get darkMode() { return this.themeService.darkMode; }

  enrollmentData = [
    { month: 'Sep', value: 130 },
    { month: 'Oct', value: 175 },
    { month: 'Nov', value: 200 },
    { month: 'Dec', value: 185 },
    { month: 'Jan', value: 260 },
    { month: 'Feb', value: 375 },
  ];

  schedule = [
    { title: 'Advanced Math – Live Session', time: 'Today, 10:00 AM',   students: 45 },
    { title: 'Calculus II – Q&A Session',    time: 'Today, 2:00 PM',    students: 32 },
    { title: 'Linear Algebra – Workshop',    time: 'Tomorrow, 9:00 AM', students: 28 },
  ];

  courses = [
    { title: 'Advanced Mathematics',     color: '#3b82f6', students: 234, rating: 4.8, lessons: 42 },
    { title: 'Calculus II: Integration', color: '#8b5cf6', students: 156, rating: 4.7, lessons: 38 },
    { title: 'Linear Algebra',           color: '#10b981', students: 189, rating: 4.9, lessons: 30 },
  ];

  doubts = [
    { initials: 'P', name: 'Priya S.', time: '10m ago', question: 'How to solve partial derivatives?', course: 'Advanced Mathematics', color: '#3b82f6' },
    { initials: 'R', name: 'Raj M.',   time: '25m ago', question: 'Explain eigenvalues concept',       course: 'Linear Algebra',       color: '#10b981' },
    { initials: 'A', name: 'Anita G.', time: '1h ago',  question: 'Integration by parts steps',        course: 'Calculus II',          color: '#f97316' },
  ];

  // ── SVG Line Chart (500 × 200) ──
  private readonly W   = 500;
  private readonly H   = 200;
  private readonly MAX = 400;

  get svgPath(): string {
    const pts = this.enrollmentData.map((d, i) => ({
      x: (i / (this.enrollmentData.length - 1)) * this.W,
      y: this.H - (d.value / this.MAX) * this.H * 0.88
    }));
    let path = `M ${pts[0].x},${pts[0].y}`;
    for (let i = 0; i < pts.length - 1; i++) {
      const cpX = (pts[i].x + pts[i + 1].x) / 2;
      path += ` C ${cpX},${pts[i].y} ${cpX},${pts[i + 1].y} ${pts[i + 1].x},${pts[i + 1].y}`;
    }
    return path;
  }

  get svgArea(): string {
    const pts = this.enrollmentData.map((d, i) => ({
      x: (i / (this.enrollmentData.length - 1)) * this.W,
      y: this.H - (d.value / this.MAX) * this.H * 0.88
    }));
    let path = `M ${pts[0].x},${pts[0].y}`;
    for (let i = 0; i < pts.length - 1; i++) {
      const cpX = (pts[i].x + pts[i + 1].x) / 2;
      path += ` C ${cpX},${pts[i].y} ${cpX},${pts[i + 1].y} ${pts[i + 1].x},${pts[i + 1].y}`;
    }
    path += ` L ${this.W},${this.H} L 0,${this.H} Z`;
    return path;
  }

  getX(i: number): number { return (i / (this.enrollmentData.length - 1)) * this.W; }
  getY(v: number): number { return this.H - (v / this.MAX) * this.H * 0.88; }
  gotoTestDashboard() {
    this.router.navigate(['/test-generator/question-management/create-question']);
  }
}
