import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AdminDashboardService } from './services/admin-dashboard.service';
import { MetricCardComponent } from '../../performance-analytics/shared/components/metric-card/metric-card';
import { AnalyticsChartCard } from '../../performance-analytics/shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card';
import { LineChart } from '../../performance-analytics/shared/charts/line-chart/line-chart';
import { BarChart } from '../../performance-analytics/shared/charts/bar-chart/bar-chart';
import { FormsModule } from '@angular/forms';
import * as htmlToImage from 'html-to-image';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    MetricCardComponent,
    AnalyticsChartCard,
    LineChart,
    BarChart
  ],
  templateUrl: './admin-dashboard.component.html'
})
export class AdminDashboardComponent {
  private dashboardService = inject(AdminDashboardService);

  // Expose signals for the template
  readonly metrics = this.dashboardService.metrics;
  readonly teacherPerformance = this.dashboardService.teacherPerformance;
  readonly inactiveStudents = this.dashboardService.inactiveStudents;
  readonly recentUsers = this.dashboardService.recentUsers;
  readonly subjects = this.dashboardService.subjects;
  readonly subjectFilter = this.dashboardService.subjectFilter;
  readonly searchTerm = this.dashboardService.searchTerm;
  readonly loading = this.dashboardService.loading;

  // Chart data
  readonly activeUsersLabels = this.dashboardService.dailyActiveUsersLabels;
  readonly activeUsersData = this.dashboardService.dailyActiveUsersData;
  readonly enrollmentLabels = this.dashboardService.enrollmentLabels;
  readonly enrollmentData = this.dashboardService.enrollmentData;
  readonly courseEnrollmentLabels = this.dashboardService.courseEnrollmentLabels;
  readonly courseEnrollmentData = this.dashboardService.courseEnrollmentData;

  // Chart summaries
  readonly activeUsersSummary = this.dashboardService.activeUsersSummary;
  readonly enrollmentSummary = this.dashboardService.enrollmentSummary;
  readonly courseEnrollmentSummary = this.dashboardService.courseEnrollmentSummary;

  // Formatter for currency
  formatCurrency(value: number): string {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      maximumFractionDigits: 0
    }).format(value);
  }

  // Update subject filter
  onSubjectChange(event: any): void {
    this.dashboardService.setSubjectFilter(event.target.value);
  }

  // Update search term
  onSearchChange(event: any): void {
    this.dashboardService.setSearchTerm(event.target.value);
  }

  // Download Report Logic using html-to-image (Better CSS support)
  downloadDashboard() {
    const element = document.getElementById('admin-dashboard');
    if (!element) return;

    // Show a loading state if needed, or just proceed
    htmlToImage.toPng(element, {
      pixelRatio: 2,
      backgroundColor: '#f8fafc',
      style: {
        transform: 'scale(1)',
        transformOrigin: 'top left'
      }
    })
    .then((dataUrl :string) => {
      const link = document.createElement('a');
      link.download = `admin-dashboard-report-${new Date().toISOString().split('T')[0]}.png`;
      link.href = dataUrl;
      link.click();
    })
    .catch((error: Error) => {
      console.error('oops, something went wrong!', error);
    });
  }
}
