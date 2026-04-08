import { Injectable } from '@angular/core'
import { Observable, of } from 'rxjs'
import { SubjectAnalysis } from '../../models/ui/subject-analysis.model'

/* ===============================
   STUDENT PROFILE
================================ */
export interface StudentProfile {
  name: string
  avatarInitials: string
}

/* ===============================
   COURSE LIST
================================ */
export interface CourseItem {
  id: string
  name: string
}
export interface CourseListResponse {
  courses: CourseItem[]
}

/* ===============================
   LOGIN STREAK
================================ */
export interface LoginStreakResponse {
  streak: number
}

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
  highestScore: number
  lowestScore: number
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
}

export interface OverallWeakStrong {
  weakChapters: {
    chapter: string
  }[]
  strongChapters: {
    chapter: string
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
  time: string
  score?: number
  subjectScore?: number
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
  }[]

  strongChapters: {
    chapter: string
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
  getScoreTrend(courseId?: string): Observable<ScoreTrendResponse> {
    const isBitsat = courseId === 'bitsat-2026';
    if (isBitsat) {
      return of({
        trend: [
          { testName: 'BITSAT Mock 1', score: 180 },
          { testName: 'BITSAT Mock 2', score: 210 },
          { testName: 'BITSAT Mock 3', score: 250 },
          { testName: 'BITSAT Mock 4', score: 280 }
        ],
        averageScore: 230
      });
    }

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
  getOverallSubjectPerformance(courseId?: string): Observable<OverallAnalyticsResponse> {
    const isBitsat = courseId === 'bitsat-2026';
    if (isBitsat) {
      return of({
        subjectPerformance: [
          { subject: 'Physics', avgCorrect: 22, avgWrong: 5, avgUnattempted: 3, highestScore: 280, lowestScore: 180 },
          { subject: 'Chemistry', avgCorrect: 25, avgWrong: 3, avgUnattempted: 2, highestScore: 290, lowestScore: 210 },
          { subject: 'Mathematics', avgCorrect: 30, avgWrong: 7, avgUnattempted: 3, highestScore: 320, lowestScore: 250 },
          { subject: 'English Proficiency', avgCorrect: 12, avgWrong: 2, avgUnattempted: 1, highestScore: 95, lowestScore: 85 },
          { subject: 'Logical Reasoning', avgCorrect: 18, avgWrong: 1, avgUnattempted: 1, highestScore: 100, lowestScore: 90 }
        ]
      });
    }

    return of({
      subjectPerformance: [
        {
          subject: 'Physics',
          avgCorrect: 18,
          avgWrong: 4,
          avgUnattempted: 3,
          highestScore: 182,
          lowestScore: 120
        },
        {
          subject: 'Chemistry',
          avgCorrect: 16,
          avgWrong: 5,
          avgUnattempted: 4,
          highestScore: 175,
          lowestScore: 110
        },
        {
          subject: 'Mathematics',
          avgCorrect: 14,
          avgWrong: 8,
          avgUnattempted: 3,
          highestScore: 165,
          lowestScore: 95
        }
      ]
    })

  }
  getOverallDifficulty(courseId?: string): Observable<OverallDifficulty> {
    const isBitsat = courseId === 'bitsat-2026';
    if (isBitsat) {
      return of({ easy: 45, medium: 55, hard: 30 })
    }
    return of({
      easy: 24,
      medium: 30,
      hard: 21
    })

  }


  getOverallAccuracy(courseId?: string) {
    const isBitsat = courseId === 'bitsat-2026';

    if (isBitsat) {
      return of({
        subjectAccuracy: [
          { subject: 'Physics', accuracy: 85 },
          { subject: 'Chemistry', accuracy: 92 },
          { subject: 'Mathematics', accuracy: 80 },
          { subject: 'English Proficiency', accuracy: 95 },
          { subject: 'Logical Reasoning', accuracy: 90 }
        ],
        difficultyAccuracy: [
          { level: 'Easy', accuracy: 90 },
          { level: 'Medium', accuracy: 82 },
          { level: 'Hard', accuracy: 65 }
        ]
      });
    }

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

  getOverallTimeAnalysis(courseId?: string) {
    const isBitsat = courseId === 'bitsat-2026';
    
    if (isBitsat) {
      return of({
        subjectTime: [
          { subject: 'Physics', avgTime: 30 },
          { subject: 'Chemistry', avgTime: 25 },
          { subject: 'Mathematics', avgTime: 40 },
          { subject: 'English Proficiency', avgTime: 10 },
          { subject: 'Logical Reasoning', avgTime: 15 }
        ]
      })
    }

    return of({
      subjectTime: [
        { subject: 'Physics', avgTime: 53 },
        { subject: 'Chemistry', avgTime: 48 },
        { subject: 'Mathematics', avgTime: 56 }
      ]
    })

  }
  getOverallWeakStrong(courseId?: string): Observable<OverallWeakStrong> {
    return of({
      weakChapters: [
        { chapter: 'Mathematics: Calculus' },
        { chapter: 'Physics: Electromagnetism' }
      ],
      strongChapters: [
        { chapter: 'Physics: Kinematics' },
        { chapter: 'Chemistry: Organic Reactions' }
      ]
    })

  }

  getTestTracking(courseId?: string): Observable<TestTrackingResponse> {
    const isBitsat = courseId === 'bitsat-2026';
    if (isBitsat) {
      return of({
        tests: [
          { testId: 600, testName: 'BITSAT Full Mock 1', date: '2026-03-25', time: '10:00 AM', score: 280, total: 390, status: 'ATTEMPTED' },
          { testId: 601, testName: 'BITSAT Full Mock 2', date: '2026-03-28', time: '10:00 AM', score: 0, total: 390, status: 'MISSED' }
        ],
        attempted: 1,
        missed: 1
      })
    }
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
        { chapter: 'Kinematics' }
      ],

      weakChapters: [
        { chapter: 'Electromagnetism' }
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

  /* ===== Subject Analysis ===== */
  getSubjectAnalysis(subject: string): Observable<SubjectAnalysis> {
    return of({
      subject: subject,
      score: 68,
      total: 100,
      rank: 42,
      totalStudents: 150,
      accuracy: 82,
      timeSpent: 120,
      maxTime: 180,
      performance: {
        correct: 18,
        wrong: 4,
        unattempted: 3
      },
      difficultyBreakdown: {
        easy: 8,
        medium: 10,
        hard: 7
      },
      difficultyAccuracy: {
        easy: 90,
        medium: 70,
        hard: 50
      },
      strongTopics: [
        { name: 'Kinematics' },
        { name: 'Dynamics' }
      ],
      weakTopics: [
        { name: 'Electromagnetism' }
      ]
    })
  }

  /* ===== Student Profile ===== */
  getStudentProfile(): Observable<StudentProfile> {
    return of({
      name: 'Srujana D',
      avatarInitials: 'SD'
    })
  }

  /* ===== Course List ===== */
  getCourses(): Observable<CourseListResponse> {
    return of({
      courses: [
        { id: 'jee-2026', name: 'JEE 2026' },
        { id: 'bitsat-2026', name: 'BITSAT 2026' }
      ]
    })
  }

  /* ===== Login Streak (consecutive login days) ===== */
  getLoginStreak(): Observable<LoginStreakResponse> {
    return of({
      streak: 5
    })
  }

}