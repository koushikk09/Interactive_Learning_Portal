import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ThemeService } from '../dashboard-student/theme.service';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './admin-dashboard.component.html',
  styleUrls: ['./admin-dashboard.component.css']
})
export class AdminDashboardComponent {

  constructor(public themeService: ThemeService) {}

  get darkMode() { return this.themeService.darkMode; }

  revenueData = [
    { month: 'Sep', value: 8000  },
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

  getRevenueX(i: number): number { return (i / (this.revenueData.length - 1)) * this.W; }
  getRevenueY(value: number): number { return this.H - (value / this.MAX_REV) * this.H * 0.88; }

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
  getBarHeight(users: number): number { return (users / this.maxUsers) * 140; }
}
