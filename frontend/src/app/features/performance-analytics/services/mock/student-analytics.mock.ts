/**
 * @author srujana
 * @purpose Student-specific mock API structure
 * Hierarchical API structure for better performance and separation of concerns
 * 
 * API Flow:
 * 1. GET /api/student/courses → Get student's enrolled courses
 * 2. GET /api/analytics/student?courseId=xyz → Get analytics for selected course
 */
import { Injectable } from '@angular/core'
import { Observable, of } from 'rxjs'

/* ===============================
   STUDENT COURSES API
   GET /api/student/courses
================================ */
export interface StudentCourse {
  id: string
  name: string
  description: string
  progress: number
  totalTests: number
  completedTests: number
  startDate: string
  endDate: string
}

export interface StudentCoursesResponse {
  studentId: string
  studentName: string
  courses: StudentCourse[]
}

/* ===============================
   STUDENT ANALYTICS API
   GET /api/analytics/student?courseId=xyz
================================ */
export interface StudentAnalyticsRequest {
  courseId: string
  subject?: string  // 'ALL' or specific subject
}

export interface SubjectPerformance {
  subject: string
  avgCorrect: number
  avgWrong: number
  avgUnattempted: number
  highestScore: number
  lowestScore: number
}

export interface DifficultyDistribution {
  easy: number
  medium: number
  hard: number
}

export interface SubjectAccuracy {
  subject: string
  accuracy: number
}

export interface DifficultyAccuracy {
  level: string
  accuracy: number
}

export interface SubjectTime {
  subject: string
  avgTime: number
}

export interface ChapterInsight {
  chapter: string
}

export interface TestItem {
  testId: number
  testName: string
  date: string
  time: string
  score: number
  total: number
  status: 'ATTEMPTED' | 'MISSED'
}

export interface ScoreTrendPoint {
  testName: string
  score: number
}

export interface StudentAnalyticsResponse {
  courseId: string
  courseName: string
  
  // Profile & Streak
  studentProfile: {
    name: string
    avatarInitials: string
  }
  loginStreak: {
    streak: number
  }
  
  // Score Trend
  scoreTrend: {
    trend: ScoreTrendPoint[]
    averageScore: number
    highestScore: number
    lowestScore: number
  }
  
  // Subject Performance
  subjectPerformance: SubjectPerformance[]
  
  // Difficulty Distribution
  difficultyDistribution: DifficultyDistribution
  
  // Accuracy Analysis
  subjectAccuracy: SubjectAccuracy[]
  difficultyAccuracy: DifficultyAccuracy[]
  
  // Time Analysis
  subjectTime: SubjectTime[]
  
  // Chapter Analysis
  strongChapters: ChapterInsight[]
  weakChapters: ChapterInsight[]
  
  // Test Tracking
  testTracking: {
    tests: TestItem[]
    attempted: number
    missed: number
  }
}

/* ===============================
   SUBJECT-SPECIFIC ANALYTICS API
   GET /api/analytics/student/subject?courseId=xyz&subject=Physics
================================ */
export interface SubjectAnalyticsResponse {
  courseId: string
  subject: string
  
  metrics: {
    avgScore: number
    total: number
    accuracy: number
    avgTime: number
    questionsAttempted: number
  }
  
  scoreTrend: {
    trend: ScoreTrendPoint[]
    averageScore: number
    highestScore: number
    lowestScore: number
  }
  
  performance: {
    correct: number
    wrong: number
    unattempted: number
  }
  
  difficulty: DifficultyDistribution
  
  accuracyAnalysis: {
    subjectAccuracy: number
    difficultyAccuracy: DifficultyAccuracy[]
  }
  
  timeAnalysis: {
    avgTimePerQuestion: number
  }
  
  strongChapters: ChapterInsight[]
  weakChapters: ChapterInsight[]
  
  testTracking: {
    tests: TestItem[]
    attempted: number
    missed: number
  }
}

@Injectable({
  providedIn: 'root'
})
export class StudentAnalyticsMock {

  /* ===== Student Courses API ===== */
  getStudentCourses(studentId: string): Observable<StudentCoursesResponse> {
    // Mock: Returns courses for the logged-in student
    return of({
      studentId: studentId || 'student-001',
      studentName: 'Srujana D',
      courses: [
        {
          id: 'jee-2026',
          name: 'JEE 2026',
          description: 'Joint Entrance Examination preparation course',
          progress: 65,
          totalTests: 12,
          completedTests: 8,
          startDate: '2025-04-01',
          endDate: '2026-04-15'
        },
        {
          id: 'bitsat-2026',
          name: 'BITSAT 2026',
          description: 'BITS Admission Test preparation course',
          progress: 45,
          totalTests: 8,
          completedTests: 4,
          startDate: '2025-05-01',
          endDate: '2026-05-30'
        },
        {
          id: 'neet-2026',
          name: 'NEET 2026',
          description: 'National Eligibility cum Entrance Test preparation',
          progress: 30,
          totalTests: 10,
          completedTests: 3,
          startDate: '2025-06-01',
          endDate: '2026-05-01'
        }
      ]
    })
  }

  /* ===== Student Analytics API ===== */
  getStudentAnalytics(courseId: string): Observable<StudentAnalyticsResponse> {
    // Return course-specific analytics
    const isBitsat = courseId === 'bitsat-2026'
    const isNeet = courseId === 'neet-2026'

    if (isBitsat) {
      return of({
        courseId: 'bitsat-2026',
        courseName: 'BITSAT 2026',
        studentProfile: {
          name: 'Srujana D',
          avatarInitials: 'SD'
        },
        loginStreak: { streak: 5 },
        scoreTrend: {
          trend: [
            { testName: 'BITSAT Mock 1', score: 180 },
            { testName: 'BITSAT Mock 2', score: 210 },
            { testName: 'BITSAT Mock 3', score: 250 },
            { testName: 'BITSAT Mock 4', score: 280 }
          ],
          averageScore: 230,
          highestScore: 280,
          lowestScore: 180
        },
        subjectPerformance: [
          { subject: 'Physics', avgCorrect: 22, avgWrong: 5, avgUnattempted: 3, highestScore: 280, lowestScore: 180 },
          { subject: 'Chemistry', avgCorrect: 25, avgWrong: 3, avgUnattempted: 2, highestScore: 290, lowestScore: 210 },
          { subject: 'Mathematics', avgCorrect: 30, avgWrong: 7, avgUnattempted: 3, highestScore: 320, lowestScore: 250 },
          { subject: 'English Proficiency', avgCorrect: 12, avgWrong: 2, avgUnattempted: 1, highestScore: 95, lowestScore: 85 },
          { subject: 'Logical Reasoning', avgCorrect: 18, avgWrong: 1, avgUnattempted: 1, highestScore: 100, lowestScore: 90 }
        ],
        difficultyDistribution: { easy: 45, medium: 55, hard: 30 },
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
        ],
        subjectTime: [
          { subject: 'Physics', avgTime: 30 },
          { subject: 'Chemistry', avgTime: 25 },
          { subject: 'Mathematics', avgTime: 40 },
          { subject: 'English Proficiency', avgTime: 10 },
          { subject: 'Logical Reasoning', avgTime: 15 }
        ],
        strongChapters: [
          { chapter: 'Chemistry: Atomic Structure' },
          { chapter: 'Mathematics: Trigonometry' },
          { chapter: 'English: Synonyms' }
        ],
        weakChapters: [
          { chapter: 'Physics: Thermodynamics' },
          { chapter: 'Mathematics: Calculus' }
        ],
        testTracking: {
          tests: [
            { testId: 600, testName: 'BITSAT Full Mock 1', date: '2026-03-25', time: '10:00 AM', score: 280, total: 390, status: 'ATTEMPTED' },
            { testId: 601, testName: 'BITSAT Full Mock 2', date: '2026-03-28', time: '10:00 AM', score: 0, total: 390, status: 'MISSED' },
            { testId: 602, testName: 'BITSAT Physics Test', date: '2026-03-30', time: '2:00 PM', score: 85, total: 120, status: 'ATTEMPTED' },
            { testId: 603, testName: 'BITSAT Chemistry Test', date: '2026-04-01', time: '2:00 PM', score: 0, total: 120, status: 'MISSED' }
          ],
          attempted: 2,
          missed: 2
        }
      })
    }

    if (isNeet) {
      return of({
        courseId: 'neet-2026',
        courseName: 'NEET 2026',
        studentProfile: {
          name: 'Srujana D',
          avatarInitials: 'SD'
        },
        loginStreak: { streak: 3 },
        scoreTrend: {
          trend: [
            { testName: 'NEET Mock 1', score: 480 },
            { testName: 'NEET Mock 2', score: 520 }
          ],
          averageScore: 500,
          highestScore: 520,
          lowestScore: 480
        },
        subjectPerformance: [
          { subject: 'Physics', avgCorrect: 35, avgWrong: 10, avgUnattempted: 5, highestScore: 150, lowestScore: 120 },
          { subject: 'Chemistry', avgCorrect: 40, avgWrong: 8, avgUnattempted: 2, highestScore: 160, lowestScore: 140 },
          { subject: 'Biology', avgCorrect: 75, avgWrong: 15, avgUnattempted: 10, highestScore: 320, lowestScore: 280 }
        ],
        difficultyDistribution: { easy: 60, medium: 70, hard: 50 },
        subjectAccuracy: [
          { subject: 'Physics', accuracy: 78 },
          { subject: 'Chemistry', accuracy: 83 },
          { subject: 'Biology', accuracy: 83 }
        ],
        difficultyAccuracy: [
          { level: 'Easy', accuracy: 88 },
          { level: 'Medium', accuracy: 80 },
          { level: 'Hard', accuracy: 65 }
        ],
        subjectTime: [
          { subject: 'Physics', avgTime: 45 },
          { subject: 'Chemistry', avgTime: 40 },
          { subject: 'Biology', avgTime: 65 }
        ],
        strongChapters: [
          { chapter: 'Biology: Genetics' },
          { chapter: 'Chemistry: Organic Chemistry' }
        ],
        weakChapters: [
          { chapter: 'Physics: Modern Physics' },
          { chapter: 'Biology: Ecology' }
        ],
        testTracking: {
          tests: [
            { testId: 700, testName: 'NEET Mock 1', date: '2026-03-20', time: '10:00 AM', score: 480, total: 720, status: 'ATTEMPTED' },
            { testId: 701, testName: 'NEET Mock 2', date: '2026-03-25', time: '10:00 AM', score: 520, total: 720, status: 'ATTEMPTED' },
            { testId: 702, testName: 'NEET Biology Test', date: '2026-03-28', time: '2:00 PM', score: 0, total: 360, status: 'MISSED' }
          ],
          attempted: 2,
          missed: 1
        }
      })
    }

    // Default: JEE 2026
    return of({
      courseId: 'jee-2026',
      courseName: 'JEE 2026',
      studentProfile: {
        name: 'Srujana D',
        avatarInitials: 'SD'
      },
      loginStreak: { streak: 5 },
      scoreTrend: {
        trend: [
          { testName: 'Mock Test 1', score: 120 },
          { testName: 'Mock Test 2', score: 138 },
          { testName: 'Mock Test 3', score: 156 },
          { testName: 'Mock Test 5', score: 182 }
        ],
        averageScore: 149,
        highestScore: 182,
        lowestScore: 120
      },
      subjectPerformance: [
        { subject: 'Physics', avgCorrect: 18, avgWrong: 4, avgUnattempted: 3, highestScore: 182, lowestScore: 120 },
        { subject: 'Chemistry', avgCorrect: 16, avgWrong: 5, avgUnattempted: 4, highestScore: 175, lowestScore: 110 },
        { subject: 'Mathematics', avgCorrect: 14, avgWrong: 8, avgUnattempted: 3, highestScore: 165, lowestScore: 95 }
      ],
      difficultyDistribution: { easy: 24, medium: 30, hard: 21 },
      subjectAccuracy: [
        { subject: 'Physics', accuracy: 82 },
        { subject: 'Chemistry', accuracy: 76 },
        { subject: 'Mathematics', accuracy: 64 }
      ],
      difficultyAccuracy: [
        { level: 'Easy', accuracy: 75 },
        { level: 'Medium', accuracy: 90 },
        { level: 'Hard', accuracy: 70 }
      ],
      subjectTime: [
        { subject: 'Physics', avgTime: 53 },
        { subject: 'Chemistry', avgTime: 48 },
        { subject: 'Mathematics', avgTime: 56 }
      ],
      strongChapters: [
        { chapter: 'Physics: Kinematics' },
        { chapter: 'Chemistry: Organic Reactions' }
      ],
      weakChapters: [
        { chapter: 'Mathematics: Calculus' },
        { chapter: 'Physics: Electromagnetism' }
      ],
      testTracking: {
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
      }
    })
  }

  /* ===== Subject-Specific Analytics API ===== */
  getSubjectAnalytics(courseId: string, subject: string): Observable<SubjectAnalyticsResponse> {
    // Return subject-specific analytics for the course
    
    const baseAnalytics = {
      courseId,
      subject,
      metrics: {
        avgScore: 68,
        total: 100,
        accuracy: 82,
        avgTime: 53,
        questionsAttempted: 22
      },
      scoreTrend: {
        trend: [
          { testName: 'Mock Test 1', score: 45 },
          { testName: 'Mock Test 2', score: 52 },
          { testName: 'Mock Test 3', score: 60 },
          { testName: 'Mock Test 5', score: 68 }
        ],
        averageScore: 56,
        highestScore: 68,
        lowestScore: 45
      },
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
      testTracking: {
        tests: [
          {
            testId: 1,
            testName: 'Mock Test 1',
            date: '2026-03-01',
            time: '10:00 AM',
            score: 45,
            total: 100,
            status: 'ATTEMPTED' as const
          },
          {
            testId: 4,
            testName: 'Mock Test 4',
            date: '2026-03-07',
            time: '10:00 AM',
            score: 0,
            total: 100,
            status: 'MISSED' as const
          }
        ],
        attempted: 1,
        missed: 1
      }
    }

    // Course-specific subject data
    if (courseId === 'bitsat-2026') {
      return of({
        ...baseAnalytics,
        metrics: {
          avgScore: 85,
          total: 120,
          accuracy: 88,
          avgTime: 45,
          questionsAttempted: 35
        },
        scoreTrend: {
          trend: [
            { testName: 'BITSAT Mock 1', score: 75 },
            { testName: 'BITSAT Mock 2', score: 82 },
            { testName: 'BITSAT Mock 3', score: 88 },
            { testName: 'BITSAT Mock 4', score: 95 }
          ],
          averageScore: 85,
          highestScore: 95,
          lowestScore: 75
        },
        performance: {
          correct: 32,
          wrong: 3,
          unattempted: 2
        },
        difficulty: {
          easy: 15,
          medium: 12,
          hard: 10
        },
        accuracyAnalysis: {
          subjectAccuracy: 88,
          difficultyAccuracy: [
            { level: 'Easy', accuracy: 95 },
            { level: 'Medium', accuracy: 85 },
            { level: 'Hard', accuracy: 70 }
          ]
        },
        timeAnalysis: {
          avgTimePerQuestion: 1.3
        }
      })
    }

    return of(baseAnalytics)
  }

}
