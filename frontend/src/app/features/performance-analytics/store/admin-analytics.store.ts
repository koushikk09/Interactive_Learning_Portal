import { Injectable, signal, computed } from '@angular/core';
import { AnalyticsApiService } from '../services/api/analytics-api.service';
import { AdminAnalyticsResponse } from '../assets/mock-data/admin-analytics.mock';

@Injectable({
  providedIn: 'root'
})
export class AdminAnalyticsStore {

  constructor(private api: AnalyticsApiService) { }

  private state = signal<AdminAnalyticsResponse | null>(null);
  loading = signal(false);
  error = signal<string | null>(null);

  userActivity = computed(() => this.state()?.userActivity || null);
  testMetrics = computed(() => this.state()?.testMetrics || null);
  revenueAnalytics = computed(() => this.state()?.revenueAnalytics || []);
  subscriptionAnalytics = computed(() => this.state()?.subscriptionAnalytics || []);
  courseDistribution = computed(() => this.state()?.courseDistribution || []);
  teacherPerformance = computed(() => this.state()?.teacherPerformance || []);
  studentActivityTrend = computed(() => this.state()?.studentActivityTrend || []);

  loadAdminAnalytics() {
    this.loading.set(true);
    this.api.getAdminAnalytics().subscribe({
      next: (data) => {
        this.state.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set('Failed to load admin analytics');
        this.loading.set(false);
      }
    });
  }
}
