import { Injectable, computed, signal, inject } from '@angular/core';
import { RevenueAnalyticsMock } from '../services/mock/revenue-analytics-mock';
import { RevenueAnalyticsResponse } from '../models/api/revenue-analytics.model';

@Injectable()
export class RevenueAnalyticsSignalStore {
  private mockService = inject(RevenueAnalyticsMock);

  private dataSignal = signal<RevenueAnalyticsResponse | null>(null);
  loading = signal(false);
  error = signal<string | null>(null);

  constructor() {}

  loadData() {
    this.loading.set(true);
    this.error.set(null);
    this.mockService.getRevenueAnalytics().subscribe({
      next: (data) => {
        this.dataSignal.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        this.error.set('Failed to load revenue analytics data');
        this.loading.set(false);
        console.error(err);
      }
    });
  }

  metrics = computed(() => this.dataSignal()?.metrics);
  mrrTrend = computed(() => this.dataSignal()?.mrrTrend ?? []);
  enrollmentTrend = computed(() => this.dataSignal()?.enrollmentTrend ?? []);
  examDistribution = computed(() => this.dataSignal()?.examDistribution);

  // Computed properties for charts
  mrrChartLabels = computed(() => this.mrrTrend().map(t => t.label));
  mrrChartData = computed(() => this.mrrTrend().map(t => t.value));

  enrollmentChartLabels = computed(() => this.enrollmentTrend().map(t => t.label));
  enrollmentChartData = computed(() => this.enrollmentTrend().map(t => t.value));

  examDonutLabels = computed(() => this.examDistribution()?.distributions.map(d => d.exam) ?? []);
  examDonutData = computed(() => this.examDistribution()?.distributions.map(d => d.percentage) ?? []);
  examDonutCounts = computed(() => this.examDistribution()?.distributions.map(d => d.count) ?? []);

  // Projections from backend summaries (Zero frontend logic)
  summaries = computed(() => this.dataSignal()?.summaries);

  mrrAverage = computed(() => this.summaries()?.mrr.average ?? 0);
  mrrPeak = computed(() => this.summaries()?.mrr.peak ?? 0);
  mrrGrowthRate = computed(() => this.summaries()?.mrr.growthRate ?? 0);

  enrollmentTotal = computed(() => this.summaries()?.enrollment.total ?? 0);
  enrollmentAverage = computed(() => this.summaries()?.enrollment.average ?? 0);
  enrollmentPeakMonth = computed(() => this.summaries()?.enrollment.peakMonth ?? '');

  examAverageVolume = computed(() => this.summaries()?.exams.averageVolume ?? 0);
  examPeakVolume = computed(() => this.summaries()?.exams.peakVolume ?? 0);
}
