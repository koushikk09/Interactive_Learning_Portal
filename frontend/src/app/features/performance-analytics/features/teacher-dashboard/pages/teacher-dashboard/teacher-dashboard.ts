import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { TeacherAnalyticsStore } from '../../../../store/teacher-analytics.store';
import { MetricCardComponent } from '../../../../shared/components/metric-card/metric-card';
import { AnalyticsChartCard } from '../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card';
import { BarChart } from '../../../../shared/charts/bar-chart/bar-chart';
import { StudentRanking } from '../../../../assets/mock-data/teacher-analytics.mock';

@Component({
  selector: 'app-teacher-dashboard',
  standalone: true,
  imports: [CommonModule, MetricCardComponent, AnalyticsChartCard, BarChart],
  templateUrl: './teacher-dashboard.html',
  styleUrl: './teacher-dashboard.css',
})
export class TeacherDashboard implements OnInit {

  sortKey = signal<keyof StudentRanking>('rank');
  sortDirection = signal<'asc' | 'desc'>('asc');

  constructor(public store: TeacherAnalyticsStore) {}

  ngOnInit() {
    // In a real app, we'd get the courseId from params
    this.store.loadTeacherAnalytics('physics-101');
  }

  toggleSort(key: keyof StudentRanking) {
    if (this.sortKey() === key) {
      this.sortDirection.set(this.sortDirection() === 'asc' ? 'desc' : 'asc');
    } else {
      this.sortKey.set(key);
      this.sortDirection.set('asc');
    }
    this.store.sortRankingsBy(key, this.sortDirection());
  }

  getAttendanceChartData() {
    const data = this.store.attendanceTrend();
    return {
      labels: data.map(d => d.className),
      datasets: [
        {
          label: 'Attendance %',
          data: data.map(d => d.attendanceRate),
          backgroundColor: '#3b82f6'
        }
      ]
    };
  }

  getWeakTopicsData() {
    const data = this.store.weakTopics();
    return {
      labels: data.map(d => d.topicName),
      datasets: [
        {
          label: 'Failure Rate %',
          data: data.map(d => d.failureRate),
          backgroundColor: '#ef4444'
        }
      ]
    };
  }

  getDoubtsBreakdownData() {
    const data = this.store.doubtsBreakdown();
    return {
      labels: data.map(d => d.subject),
      datasets: [
        {
          label: 'Doubt Count',
          data: data.map(d => d.count),
          backgroundColor: ['#f59e0b', '#10b981', '#6366f1']
        }
      ]
    };
  }
}
