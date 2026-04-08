export interface RevenueMetrics {
  mrr: {
    value: number;
    trend: number;
  };
  activeSubscriptions: {
    value: number;
    trend: number;
  };
  arr: {
    value: number;
    trend: number;
  };
  enrollmentRate: {
    value: number;
    trend: number;
  };
}

export interface ChartPoint {
  label: string;
  value: number;
}

export interface ExamDistribution {
  exam: string;
  percentage: number;
  count: number;
}

export interface RevenueSummary {
  mrr: {
    average: number;
    peak: number;
    growthRate: number;
  };
  enrollment: {
    total: number;
    average: number;
    peakMonth: string;
  };
  exams: {
    averageVolume: number;
    peakVolume: number;
    topExams: string[];
  };
}

export interface RevenueAnalyticsResponse {
  metrics: RevenueMetrics;
  mrrTrend: ChartPoint[];
  enrollmentTrend: ChartPoint[];
  examDistribution: {
    totalExams: number;
    distributions: ExamDistribution[];
  };
  summaries: RevenueSummary;
}
