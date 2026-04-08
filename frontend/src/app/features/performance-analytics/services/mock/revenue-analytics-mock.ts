import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { RevenueAnalyticsResponse } from '../../models/api/revenue-analytics.model';

@Injectable({
  providedIn: 'root'
})
export class RevenueAnalyticsMock {
  getRevenueAnalytics(): Observable<RevenueAnalyticsResponse> {
    return of({
      metrics: {
        mrr: { value: 38200, trend: 211 }, // $38.2K
        activeSubscriptions: { value: 1242, trend: 47 },
        arr: { value: 458000, trend: 224 }, // $ 458 K
        enrollmentRate: { value: 18.5, trend: 12 } // 18.5%
      },
      mrrTrend: [
        { label: 'Sep', value: 22000 },
        { label: 'Oct', value: 25000 },
        { label: 'Nov', value: 29000 },
        { label: 'Dec', value: 28500 },
        { label: 'Jan', value: 34000 },
        { label: 'Feb', value: 40000 }
      ],
      enrollmentTrend: [
        { label: 'Sep', value: 23000 },
        { label: 'Oct', value: 32000 },
        { label: 'Nov', value: 36000 },
        { label: 'Dec', value: 40000 },
        { label: 'Jan', value: 47000 },
        { label: 'Feb', value: 58000 }
      ],
      examDistribution: {
        totalExams: 5000,
        distributions: [
          { exam: 'JEE', percentage: 24, count: 1200 },
          { exam: 'BITSAT', percentage: 20, count: 1000 },
          { exam: 'VIT', percentage: 16, count: 800 },
          { exam: 'MIT', percentage: 14, count: 700 },
          { exam: 'WBJEE', percentage: 13, count: 650 },
          { exam: 'NEET', percentage: 13, count: 650 }
        ]
      },
      summaries: {
        mrr: {
          average: 29750,
          peak: 40000,
          growthRate: 82
        },
        enrollment: {
          total: 236000,
          average: 39333,
          peakMonth: 'Feb'
        },
        exams: {
          averageVolume: 43,
          peakVolume: 58,
          topExams: ['JEE', 'BITSAT']
        }
      }
    });
  }
}
