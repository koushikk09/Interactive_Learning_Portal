import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';

export interface UserActivityMetrics {
  dau: number;
  mau: number;
  totalUsers: number;
  weeklyNewUsers: number;
}

export interface TestMetrics {
  totalTestsConducted: number;
  avgPlatformScore: number;
}

export interface RevenueData {
  month: string;
  revenue: number;
}

export interface SubscriptionDistribution {
  plan: string;
  userCount: number;
  color: string;
}

export interface CourseDistribution {
  courseName: string;
  studentCount: number;
  color: string;
}

export interface TeacherPerformance {
  name: string;
  classesConducted: number;
  doubtsSolved: number;
  studentFeedback: number; // 0-5 scale
}

export interface StudentActivityTrend {
  date: string;
  activeUsers: number;
}

export interface AdminAnalyticsResponse {
  userActivity: UserActivityMetrics;
  testMetrics: TestMetrics;
  revenueAnalytics: RevenueData[];
  subscriptionAnalytics: SubscriptionDistribution[];
  courseDistribution: CourseDistribution[];
  teacherPerformance: TeacherPerformance[];
  studentActivityTrend: StudentActivityTrend[];
}

@Injectable({
  providedIn: 'root'
})
export class AdminAnalyticsMock {

  getAdminAnalytics(): Observable<AdminAnalyticsResponse> {
    return of({
      userActivity: {
        dau: 12500,
        mau: 85000,
        totalUsers: 250000,
        weeklyNewUsers: 3200
      },
      testMetrics: {
        totalTestsConducted: 45000,
        avgPlatformScore: 72
      },
      revenueAnalytics: [
        { month: 'Jan', revenue: 45000 },
        { month: 'Feb', revenue: 52000 },
        { month: 'Mar', revenue: 48000 },
        { month: 'Apr', revenue: 61000 },
        { month: 'May', revenue: 55000 },
        { month: 'Jun', revenue: 67000 }
      ],
      subscriptionAnalytics: [
        { plan: 'Free', userCount: 150000, color: '#94a3b8' },
        { plan: 'Pro', userCount: 75000, color: '#3b82f6' },
        { plan: 'Ultimate', userCount: 25000, color: '#8b5cf6' }
      ],
      courseDistribution: [
        { courseName: 'JEE 2026', studentCount: 120000, color: '#ef4444' },
        { courseName: 'NEET 2026', studentCount: 85000, color: '#22c55e' },
        { courseName: 'BITSAT', studentCount: 45000, color: '#f59e0b' }
      ],
      teacherPerformance: [
        { name: 'Dr. Arun K.', classesConducted: 120, doubtsSolved: 2400, studentFeedback: 4.8 },
        { name: 'Prof. Sneha R.', classesConducted: 95, doubtsSolved: 1800, studentFeedback: 4.6 },
        { name: 'Amit Verma', classesConducted: 110, doubtsSolved: 2100, studentFeedback: 4.7 },
        { name: 'Dr. Priya S.', classesConducted: 85, doubtsSolved: 1500, studentFeedback: 4.9 }
      ],
      studentActivityTrend: [
        { date: '2026-03-24', activeUsers: 11200 },
        { date: '2026-03-25', activeUsers: 12500 },
        { date: '2026-03-26', activeUsers: 11800 },
        { date: '2026-03-27', activeUsers: 13200 },
        { date: '2026-03-28', activeUsers: 12900 },
        { date: '2026-03-29', activeUsers: 14500 }
      ]
    });
  }
}
