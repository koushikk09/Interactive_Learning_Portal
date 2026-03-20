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
export interface SubjectOverallAnalytics {

  subject: string

  metrics: {
    avgScore: number
    total: number
    accuracy: number
    avgTime: number
    questionsAttempted: number
  }

  scoreTrend: {
    testName: string
    score: number
  }[]

  performance: {
    correct: number
    wrong: number
    unattempted: number
  }

  difficulty: {
    easy: number
    medium: number
    hard: number
  }

  accuracyAnalysis: {
    subjectAccuracy: number
    difficultyAccuracy: {
      level: string
      accuracy: number
    }[]
  }

  timeAnalysis: {
    avgTimePerQuestion: number
  }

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

  testTracking: {
    testId: number
    testName: string
    date: string
    time: string
    subjectScore: number
    total: number
    status: 'ATTEMPTED' | 'MISSED'
  }[]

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
        { testId: 1, testName: 'Mock Test 1', date: '2026-03-01', time: '10:00 AM', score: 120, total: 300, status: 'ATTEMPTED' },
        { testId: 2, testName: 'Mock Test 2', date: '2026-03-03', time: '10:00 AM', score: 138, total: 300, status: 'ATTEMPTED' },
        { testId: 3, testName: 'Mock Test 3', date: '2026-03-05', time: '10:00 AM', score: 156, total: 300, status: 'ATTEMPTED' },
        { testId: 4, testName: 'Mock Test 4', date: '2026-03-07', time: '10:00 AM', score: 0, total: 300, status: 'MISSED' },
        { testId: 5, testName: 'Mock Test 5', date: '2026-03-10', time: '10:00 AM', score: 182, total: 300, status: 'ATTEMPTED' },
        { testId: 6, testName: 'Mock Test 6', date: '2026-03-12', time: '10:00 AM', score: 0, total: 300, status: 'MISSED' }
      ],
      attempted: 4,
      missed: 2
    })

  }
  getSubjectOverallAnalytics(subject: string): Observable<SubjectOverallAnalytics> {

    return of({

      subject,

      metrics: {
        avgScore: 68,
        total: 100,
        accuracy: 82,
        avgTime: 53,
        questionsAttempted: 22
      },

      scoreTrend: [
        { testName: 'Mock Test 1', score: 45 },
        { testName: 'Mock Test 2', score: 52 },
        { testName: 'Mock Test 3', score: 60 },
        { testName: 'Mock Test 5', score: 68 }
      ],

      performance: {
        correct: 18,
        wrong: 4,
        unattempted: 3
      },

      difficulty: {
        easy: 8,
        medium: 10,
        hard: 7
      },

      accuracyAnalysis: {
        subjectAccuracy: 82,
        difficultyAccuracy: [
          { level: 'Easy', accuracy: 90 },
          { level: 'Medium', accuracy: 70 },
          { level: 'Hard', accuracy: 50 }
        ]
      },

      timeAnalysis: {
        avgTimePerQuestion: 2.4
      },

      strongChapters: [
        { chapter: 'Kinematics', correct: 5, total: 5 }
      ],

      weakChapters: [
        { chapter: 'Electromagnetism', correct: 2, total: 5 }
      ],

      testTracking: [
        {
          testId: 1,
          testName: 'Mock Test 1',
          date: '2026-03-01',
          time: '10:00 AM',
          subjectScore: 45,
          total: 100,
          status: 'ATTEMPTED'
        },
        {
          testId: 4,
          testName: 'Mock Test 4',
          date: '2026-03-07',
          time: '10:00 AM',
          subjectScore: 0,
          total: 100,
          status: 'MISSED'
        }
      ]

    })

  }

}