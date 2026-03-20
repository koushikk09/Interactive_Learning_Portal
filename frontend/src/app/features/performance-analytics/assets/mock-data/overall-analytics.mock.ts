import { Injectable } from '@angular/core'
import { Observable, of } from 'rxjs'

/* ===============================
   SCORE TREND
================================ */

export interface ScoreTrendResponse {
  trend: { testName: string; score: number }[]
  averageScore: number
}

/* ===============================
   SUBJECT PERFORMANCE
================================ */

export interface OverallSubjectPerformance {
  subject: string
  avgCorrect: number
  avgWrong: number
  avgUnattempted: number
  avgTime: number
}

export interface OverallAnalyticsResponse {
  subjectPerformance: OverallSubjectPerformance[]
}

export interface OverallDifficulty {
  easy: number
  medium: number
  hard: number
}

export interface OverallChapterInsight {
  chapter: string
  correct: number
  total: number
}

export interface OverallWeakStrong {
  weakChapters: {
    chapter: string
    correct: number
    total: number
  }[]
  strongChapters: {
    chapter: string
    correct: number
    total: number
  }[]
}
export interface SubjectAccuracy {
  subject: string
  accuracy: number
}

export interface DifficultyAccuracy {
  level: string
  accuracy: number
}

export interface OverallAccuracyResponse {
  subjectAccuracy: SubjectAccuracy[]
  difficultyAccuracy: DifficultyAccuracy[]
}

export interface OverallTimeAnalysis {
  subjectTime: {
    subject: string
    avgTime: number
  }[]
}
export interface TestTracking {
  testName: string
  date: string
  time: string   // ✅ ADD THIS
  score: number
  total: number
  status: 'ATTEMPTED' | 'MISSED'
  testId: number
}

export interface TestTrackingResponse {
  tests: TestTracking[]
  attempted: number
  missed: number
}

@Injectable({
  providedIn: 'root'
})
export class OverallAnalyticsMock {

  /* ===== Score Trend ===== */
  getScoreTrend(): Observable<ScoreTrendResponse> {

    return of({
      trend: [
        { testName: 'Mock Test 1', score: 120 },
        { testName: 'Mock Test 2', score: 138 },
        { testName: 'Mock Test 3', score: 156 },
        { testName: 'Mock Test 5', score: 182 }
      ],
      averageScore: 149
    })

  }

  /* ===== Subject Performance ===== */
  getOverallSubjectPerformance(): Observable<OverallAnalyticsResponse> {

    return of({
      subjectPerformance: [
        {
          subject: 'Physics',
          avgCorrect: 18,
          avgWrong: 4,
          avgUnattempted: 3,
          avgTime: 42
        },
        {
          subject: 'Chemistry',
          avgCorrect: 16,
          avgWrong: 5,
          avgUnattempted: 4,
          avgTime: 38
        },
        {
          subject: 'Mathematics',
          avgCorrect: 14,
          avgWrong: 8,
          avgUnattempted: 3,
          avgTime: 48
        }
      ]
    })

  }
  getOverallDifficulty(): Observable<OverallDifficulty> {

    return of({
      easy: 24,
      medium: 30,
      hard: 21
    })

  }


  getOverallAccuracy() {

    return of({
      subjectAccuracy: [
        { subject: 'Physics', accuracy: 82 },
        { subject: 'Chemistry', accuracy: 76 },
        { subject: 'Mathematics', accuracy: 64 }
      ],
      difficultyAccuracy: [
        { level: 'Easy', accuracy: 75 },
        { level: 'Medium', accuracy: 90 },
        { level: 'Hard', accuracy: 70 }
      ]
    })

  }

  getOverallTimeAnalysis() {

    return of({
      subjectTime: [
        { subject: 'Physics', avgTime: 53 },
        { subject: 'Chemistry', avgTime: 48 },
        { subject: 'Mathematics', avgTime: 56 }
      ]
    })

  }
  getOverallWeakStrong(): Observable<OverallWeakStrong> {

    return of({
      weakChapters: [
        { chapter: 'Mathematics: Calculus', correct: 1, total: 4 },
        { chapter: 'Physics: Electromagnetism', correct: 2, total: 5 }
      ],
      strongChapters: [
        { chapter: 'Physics: Kinematics', correct: 5, total: 5 },
        { chapter: 'Chemistry: Organic Reactions', correct: 4, total: 5 }
      ]
    })

  }

  getTestTracking(): Observable<TestTrackingResponse> {

    return of({
      tests: [
        {
          testId: 1,
          testName: 'Mock Test 1',
          date: '2026-03-01',
          time: '10:00 AM',
          score: 120,
          total: 300,
          status: 'ATTEMPTED'
        },
        {
          testId: 4,
          testName: 'Mock Test 4',
          date: '2026-03-07',
          time: '10:00 AM',
          score: 0,
          total: 300,
          status: 'MISSED'
        }
      ],
      attempted: 4,
      missed: 1
    })

  }

}