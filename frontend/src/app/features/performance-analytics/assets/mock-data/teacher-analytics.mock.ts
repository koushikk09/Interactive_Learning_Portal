import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';

export interface TeachingActivityMetrics {
  liveClasses: number;
  topicsCovered: number;
  doubtsSolved: number;
  totalStudents: number;
  avgAttendance: number;
  doubtsResolvedRate: number; // percentage
}

export interface StudentRanking {
  rank: number;
  name: string;
  avgScore: number;
  accuracy: number;
  testsAttempted: number;
}

export interface AttendanceTrend {
  className: string;
  attendanceRate: number;
}

export interface WeakTopic {
  topicName: string;
  studentCount: number; // how many students struggle
  failureRate: number;
}

export interface DoubtBreakdown {
  subject: string;
  count: number;
  avgResponseTime: string; // e.g. "15m"
}

export interface TeacherAnalyticsResponse {
  metrics: TeachingActivityMetrics;
  rankings: StudentRanking[];
  topPerformers: StudentRanking[];
  atRiskStudents: StudentRanking[];
  attendanceTrend: AttendanceTrend[];
  weakTopics: WeakTopic[];
  doubtsBreakdown: DoubtBreakdown[];
}

@Injectable({
  providedIn: 'root'
})
export class TeacherAnalyticsMock {

  getTeacherAnalytics(courseId: string): Observable<TeacherAnalyticsResponse> {
    return of({
      metrics: {
        liveClasses: 45,
        topicsCovered: 120,
        doubtsSolved: 850,
        totalStudents: 1500,
        avgAttendance: 82,
        doubtsResolvedRate: 94
      },
      rankings: [
        { rank: 1, name: 'Srujana D', avgScore: 92, accuracy: 95, testsAttempted: 24 },
        { rank: 2, name: 'Aditya K', avgScore: 89, accuracy: 92, testsAttempted: 22 },
        { rank: 3, name: 'Priya S', avgScore: 87, accuracy: 90, testsAttempted: 25 },
        { rank: 4, name: 'Rahul M', avgScore: 85, accuracy: 88, testsAttempted: 21 },
        { rank: 5, name: 'Anjali R', avgScore: 83, accuracy: 86, testsAttempted: 23 },
        { rank: 6, name: 'Kiran G', avgScore: 78, accuracy: 81, testsAttempted: 19 },
        { rank: 7, name: 'Sneha P', avgScore: 75, accuracy: 78, testsAttempted: 20 },
        { rank: 8, name: 'Vikram B', avgScore: 72, accuracy: 75, testsAttempted: 18 },
        { rank: 9, name: 'Manoj T', avgScore: 68, accuracy: 71, testsAttempted: 17 },
        { rank: 10, name: 'Neha V', avgScore: 65, accuracy: 68, testsAttempted: 16 }
      ],
      topPerformers: [
        { rank: 1, name: 'Srujana D', avgScore: 92, accuracy: 95, testsAttempted: 24 },
        { rank: 2, name: 'Aditya K', avgScore: 89, accuracy: 92, testsAttempted: 22 },
        { rank: 3, name: 'Priya S', avgScore: 87, accuracy: 90, testsAttempted: 25 },
        { rank: 4, name: 'Rahul M', avgScore: 85, accuracy: 88, testsAttempted: 21 },
        { rank: 5, name: 'Anjali R', avgScore: 83, accuracy: 86, testsAttempted: 23 }
      ],
      atRiskStudents: [
        { rank: 142, name: 'Tanmay J', avgScore: 35, accuracy: 38, testsAttempted: 8 },
        { rank: 145, name: 'Aakash L', avgScore: 32, accuracy: 35, testsAttempted: 7 },
        { rank: 148, name: 'Divya K', avgScore: 28, accuracy: 31, testsAttempted: 6 },
        { rank: 150, name: 'Rohit P', avgScore: 25, accuracy: 28, testsAttempted: 5 }
      ],
      attendanceTrend: [
        { className: 'Physics - L1', attendanceRate: 85 },
        { className: 'Physics - L2', attendanceRate: 88 },
        { className: 'Physics - L3', attendanceRate: 82 },
        { className: 'Chemistry - L1', attendanceRate: 90 },
        { className: 'Chemistry - L2', attendanceRate: 86 },
        { className: 'Math - L1', attendanceRate: 78 },
        { className: 'Math - L2', attendanceRate: 80 }
      ],
      weakTopics: [
        { topicName: 'Calculus: Integration by Parts', studentCount: 45, failureRate: 65 },
        { topicName: 'Physics: Rotational Dynamics', studentCount: 38, failureRate: 58 },
        { topicName: 'Chemistry: Thermodynamics', studentCount: 32, failureRate: 52 },
        { topicName: 'Math: Probability', studentCount: 30, failureRate: 50 }
      ],
      doubtsBreakdown: [
        { subject: 'Physics', count: 320, avgResponseTime: '12m' },
        { subject: 'Chemistry', count: 280, avgResponseTime: '18m' },
        { subject: 'Mathematics', count: 250, avgResponseTime: '15m' }
      ]
    });
  }
}
