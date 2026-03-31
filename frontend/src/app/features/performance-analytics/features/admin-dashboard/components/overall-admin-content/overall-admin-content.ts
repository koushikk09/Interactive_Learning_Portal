import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AdminAnalyticsStore } from '../../../../store/admin-analytics.store';
import { MetricCardComponent } from '../../../../shared/components/metric-card/metric-card';
import { AnalyticsChartCard } from '../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card';
import { BarChart } from '../../../../shared/charts/bar-chart/bar-chart';
import { PieChart } from '../../../../shared/charts/pie-chart/pie-chart';
import { LineChart } from '../../../../shared/charts/line-chart/line-chart';

@Component({
  selector: 'app-overall-admin-content',
  standalone: true,
  imports: [
    CommonModule,
    MetricCardComponent,
    AnalyticsChartCard,
    BarChart,
    PieChart,
    LineChart
  ],
  templateUrl: './overall-admin-content.html',
  styleUrl: './overall-admin-content.css'
})
export class OverallAdminContent implements OnInit {

  constructor(public store: AdminAnalyticsStore) {}

  ngOnInit() {
    this.store.loadAdminAnalytics();
  }

  getRevenueChartData() {
    const data = this.store.revenueAnalytics();
    return {
      labels: data.map(d => d.month),
      datasets: [
        {
          label: 'Revenue ($)',
          data: data.map(d => d.revenue),
          backgroundColor: '#3b82f6'
        }
      ]
    };
  }

  getSubscriptionChartData() {
    const data = this.store.subscriptionAnalytics();
    return {
      labels: data.map(d => d.plan),
      data: data.map(d => d.userCount),
      colors: data.map(d => d.color)
    };
  }

  getCourseChartData() {
    const data = this.store.courseDistribution();
    return {
      labels: data.map(d => d.courseName),
      data: data.map(d => d.studentCount),
      colors: data.map(d => d.color)
    };
  }

  getActivityTrendData() {
    const data = this.store.studentActivityTrend();
    return {
      labels: data.map(d => d.date),
      data: data.map(d => d.activeUsers)
    };
  }
}
