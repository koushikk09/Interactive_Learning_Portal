/**
 * @author srujana
 * @purpose API service for analytics data management
 * This service handles all API calls for performance analytics data, currently using mock services for testing
 */
import { Injectable, inject } from '@angular/core';
import { environment } from '../../../../../environments/environment';
import { Observable, of } from 'rxjs';
import { HttpClient, HttpParams } from '@angular/common/http';
import { StudentEnrollmentsResponse } from '../../models/api/student-enrollments.response.model';
import { StudentOverallAnalyticsResponse } from '../../models/api/student-overall-analytics.response.model';
import { ParentChildOverallAnalyticsResponse } from '../../models/api/parent-child-overall-analytics.response.model';
import { AnalyticsMock } from '../mock/analytics-mock';
import { RawTestReport } from '../../models/ui/subject-performance.model';
import { SubjectAnalysis } from '../../models/ui/subject-analysis.model';
import { TestReportResponse } from '../../models/api/test-report.response.model';
import { OverallAnalyticsMock } from '../../assets/mock-data/overall-analytics.mock';
import { StudentAnalyticsMock, StudentAnalyticsResponse, SubjectAnalyticsResponse, StudentCoursesResponse } from '../mock/student-analytics.mock';
import { TeacherAnalyticsMock, TeacherAnalyticsResponse } from '../../assets/mock-data/teacher-analytics.mock';
import { AdminAnalyticsMock, AdminAnalyticsResponse } from '../../assets/mock-data/admin-analytics.mock';
import {
  ScoreTrendResponse,
  OverallAnalyticsResponse,
  OverallDifficulty,
  SubjectOverallAnalytics,
  StudentProfile,
  CourseListResponse,
  LoginStreakResponse
} from '../../assets/mock-data/overall-analytics.mock';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsApiService {

  private http = inject(HttpClient);
  private baseUrl = `${environment.apiUrl}/api/analytics`;

  constructor(
    private mock: AnalyticsMock,
    private overallMock: OverallAnalyticsMock,
    private studentMock: StudentAnalyticsMock,
    private teacherMock: TeacherAnalyticsMock,
    private adminMock: AdminAnalyticsMock
  ) { }

  /* ================================
     TEST REPORT API - Mock Data
  ================================= */

  /**
   * MOCK DATA - Physics, Chemistry, Mathematics
   * Properly structured mock data with all fields
   */
  private MOCK_TEST_REPORT: TestReportResponse = {
    "test": {
      "attemptId": 100045,
      "testId": 520,
      "testName": "JEE Full Syllabus Mock Test 12",
      "examId": 1,
      "examName": "JEE Main",
      "courseId": 5,
      "courseName": "JEE Full Course",
      "submittedAt": "2026-03-01T14:15:21",
      "durationMinutes": 180
    },
    "summary": {
      "score": 245.00,
      "total": 360.00,
      "percentage": 68.00,
      "rank": 42,
      "percentile": 94.50,
      "totalStudents": 2500,
      "timeTaken": 165,
      "maxTime": 180,
      "totalQuestions": 90,
      "attempted": 85,
      "correct": 65,
      "incorrect": 20,
      "unattempted": 5,
      "accuracy": 0.76
    },
    "subjects": [
      {
        "subjectId": 1,
        "subjectName": "Physics",
        "questions": 30,
        "attempted": 28,
        "correct": 22,
        "wrong": 6,
        "unattempted": 2,
        "score": 88.00,
        "maxScore": 120.00,
        "accuracy": 0.79,
        "timeTakenSeconds": 3300,
        "avgTimePerQuestionSeconds": 118.0
      },
      {
        "subjectId": 2,
        "subjectName": "Chemistry",
        "questions": 30,
        "attempted": 29,
        "correct": 24,
        "wrong": 5,
        "unattempted": 1,
        "score": 92.00,
        "maxScore": 120.00,
        "accuracy": 0.83,
        "timeTakenSeconds": 3100,
        "avgTimePerQuestionSeconds": 107.0
      },
      {
        "subjectId": 3,
        "subjectName": "Mathematics",
        "questions": 30,
        "attempted": 28,
        "correct": 19,
        "wrong": 9,
        "unattempted": 2,
        "score": 65.00,
        "maxScore": 120.00,
        "accuracy": 0.68,
        "timeTakenSeconds": 3600,
        "avgTimePerQuestionSeconds": 129.0
      }
    ],
    "difficultyDistribution": { "easy": 35, "medium": 40, "hard": 15 },
    "accuracyAnalysis": {
      "subjectAccuracy": [
        { "subjectId": 1, "subjectName": "Physics", "questions": 30, "attempted": 28, "correct": 22, "wrong": 6, "unattempted": 2, "score": 88.00, "maxScore": 120.00, "accuracy": 0.79, "timeTakenSeconds": 3300, "avgTimePerQuestionSeconds": 118.0, "total": 28 },
        { "subjectId": 2, "subjectName": "Chemistry", "questions": 30, "attempted": 29, "correct": 24, "wrong": 5, "unattempted": 1, "score": 92.00, "maxScore": 120.00, "accuracy": 0.83, "timeTakenSeconds": 3100, "avgTimePerQuestionSeconds": 107.0, "total": 29 },
        { "subjectId": 3, "subjectName": "Mathematics", "questions": 30, "attempted": 28, "correct": 19, "wrong": 9, "unattempted": 2, "score": 65.00, "maxScore": 120.00, "accuracy": 0.68, "timeTakenSeconds": 3600, "avgTimePerQuestionSeconds": 129.0, "total": 28 }
      ],
      "difficultyAccuracy": [
        { "difficulty": "EASY", "questions": 35, "correct": 32, "incorrect": 3, "accuracy": 0.91 },
        { "difficulty": "MEDIUM", "questions": 40, "correct": 28, "incorrect": 12, "accuracy": 0.70 },
        { "difficulty": "HARD", "questions": 15, "correct": 5, "incorrect": 10, "accuracy": 0.33 }
      ]
    },
    "subjectTimeAnalysis": [
      { "subject": "Physics", "timeMinutes": 55 },
      { "subject": "Chemistry", "timeMinutes": 52 },
      { "subject": "Mathematics", "timeMinutes": 60 }
    ],
    "weakTopics": [
      { "name": "Physics: Electromagnetism", "chapterId": 15, "chapterName": "Electromagnetism", "subjectName": "Physics", "accuracy": 0.40, "correct": 2, "total": 5 },
      { "name": "Mathematics: Calculus", "chapterId": 45, "chapterName": "Calculus", "subjectName": "Mathematics", "accuracy": 0.50, "correct": 3, "total": 6 }
    ],
    "strongTopics": [
      { "name": "Chemistry: Organic Chemistry", "chapterId": 22, "chapterName": "Organic Chemistry", "subjectName": "Chemistry", "accuracy": 0.90, "correct": 9, "total": 10 },
      { "name": "Physics: Mechanics", "chapterId": 10, "chapterName": "Mechanics", "subjectName": "Physics", "accuracy": 0.85, "correct": 11, "total": 13 }
    ],
    "availableSubjects": ["ALL", "Physics", "Chemistry", "Mathematics"],
    "hasAllSubjects": true,
    "enrolledSubjectId": null
  };

  getTestReport(attemptId: string | number, subjectId?: string | number): Observable<TestReportResponse> {
    // REAL API - Get test report from backend
    let params = new HttpParams();
    if (subjectId !== undefined && subjectId !== null) {
      params = params.set('subjectId', subjectId.toString());
    }
    return this.http.get<TestReportResponse>(`${this.baseUrl}/test-report/${attemptId}`, { params });
  }

  /* ================================
     STUDENT DASHBOARD APIs - Mock Data
  ================================= */

  /**
   * MOCK: Student Enrollments for course dropdown
   * GET /api/analytics/student/enrollments
   */
  private MOCK_ENROLLMENTS: StudentEnrollmentsResponse = {
    studentId: 1,
    studentName: "Srujana D",
    courses: [
      { courseId: 1, courseName: "JEE 2026", examId: 1, examName: "JEE Main" },
      { courseId: 3, courseName: "BITSAT 2026", examId: 3, examName: "BITSAT" }
    ],
    defaultCourseId: 1
  };

  getStudentEnrollments(): Observable<StudentEnrollmentsResponse> {
    console.log('[MOCK] getStudentEnrollments called');
    return new Observable(observer => {
      setTimeout(() => {
        observer.next(this.MOCK_ENROLLMENTS);
        observer.complete();
      }, 200);
    });
    
    /* REAL API - Uncomment when backend is ready:
    return this.http.get<StudentEnrollmentsResponse>(
      `${this.baseUrl}/student/enrollments`
    );
    */
  }

  /**
   * MOCK: Student Overall Analytics
   * GET /api/analytics/student/overall?courseId={courseId}&last={last}&subjectId={subjectId}
   */
  private MOCK_OVERALL_ANALYTICS: StudentOverallAnalyticsResponse = {
    studentId: 1,
    studentName: "Srujana D",
    courseId: 1,
    courseName: "JEE 2026",
    dataContext: "Based on your last 5 test attempts",
    metrics: {
      rank: 124,
      totalStudents: 15000,
      avgScore: 280,
      totalMarks: 390,
      accuracy: 78.0,
      streak: 5
    },
    scoreTrend: {
      trend: [
        { attemptId: 1, testId: 1, testName: "Mock Test 1", score: 120, maxScore: 300, attemptDate: "2026-03-01" },
        { attemptId: 2, testId: 2, testName: "Mock Test 2", score: 138, maxScore: 300, attemptDate: "2026-03-03" },
        { attemptId: 3, testId: 3, testName: "Mock Test 3", score: 156, maxScore: 300, attemptDate: "2026-03-05" },
        { attemptId: 4, testId: 4, testName: "Mock Test 4", score: 165, maxScore: 300, attemptDate: "2026-03-07" },
        { attemptId: 5, testId: 5, testName: "Mock Test 5", score: 182, maxScore: 300, attemptDate: "2026-03-10" }
      ],
      averageScore: 149
    },
    leaderboard: {
      entries: [
        { rank: 1, name: "Aarav Sharma", isCurrentUser: false },
        { rank: 2, name: "Diya Patel", isCurrentUser: false },
        { rank: 3, name: "Rohan Verma", isCurrentUser: false },
        { rank: 4, name: "Isha Gupta", isCurrentUser: false },
        { rank: 5, name: "Arjun Mehta", isCurrentUser: false },
        { rank: 124, name: "You", isCurrentUser: true }
      ]
    },
    subjectPerformance: [
      { subjectId: 1, subject: "Physics", avgCorrect: 18, avgWrong: 4, avgUnattempted: 3, avgTime: 53 },
      { subjectId: 2, subject: "Chemistry", avgCorrect: 16, avgWrong: 5, avgUnattempted: 4, avgTime: 48 },
      { subjectId: 3, subject: "Mathematics", avgCorrect: 14, avgWrong: 8, avgUnattempted: 3, avgTime: 56 }
    ],
    difficultyDistribution: {
      easy: { total: 24, correct: 18, accuracy: 75 },
      medium: { total: 30, correct: 27, accuracy: 90 },
      hard: { total: 21, correct: 15, accuracy: 70 }
    },
    subjectAccuracy: [
      { subjectId: 1, subject: "Physics", accuracy: 82 },
      { subjectId: 2, subject: "Chemistry", accuracy: 76 },
      { subjectId: 3, subject: "Mathematics", accuracy: 64 }
    ],
    difficultyAccuracy: [
      { level: "Easy", accuracy: 75 },
      { level: "Medium", accuracy: 90 },
      { level: "Hard", accuracy: 70 }
    ],
    subjectTime: [
      { subjectId: 1, subject: "Physics", avgTime: 53 },
      { subjectId: 2, subject: "Chemistry", avgTime: 48 },
      { subjectId: 3, subject: "Mathematics", avgTime: 56 }
    ],
    strongChapters: [
      { chapter: "Physics: Kinematics", topics: ["Motion", "Velocity", "Acceleration"] },
      { chapter: "Chemistry: Organic Reactions", topics: ["Alkanes", "Alkenes", "Alkynes"] }
    ],
    weakChapters: [
      { chapter: "Mathematics: Calculus", topics: ["Limits", "Derivatives", "Integration"] },
      { chapter: "Physics: Electromagnetism", topics: ["Electric Field", "Magnetic Field", "EM Waves"] }
    ],
    testTracking: {
      tests: [
        { testId: 1, attemptId: 101, testName: "Mock Test 1", date: "2026-03-01", time: "10:00 AM", score: 120, total: 300, status: "ATTEMPTED" },
        { testId: 2, attemptId: 102, testName: "Mock Test 2", date: "2026-03-03", time: "10:00 AM", score: 138, total: 300, status: "ATTEMPTED" },
        { testId: 3, attemptId: 103, testName: "Mock Test 3", date: "2026-03-05", time: "10:00 AM", score: 156, total: 300, status: "ATTEMPTED" },
        { testId: 4, attemptId: null, testName: "Mock Test 4", date: "2026-03-07", time: "10:00 AM", score: 0, total: 300, status: "MISSED" },
        { testId: 5, attemptId: 105, testName: "Mock Test 5", date: "2026-03-10", time: "10:00 AM", score: 182, total: 300, status: "ATTEMPTED" },
        { testId: 6, attemptId: null, testName: "Mock Test 6", date: "2026-03-12", time: "10:00 AM", score: 0, total: 300, status: "MISSED" }
      ],
      attempted: 4,
      missed: 2
    }
  };

  getStudentOverallAnalytics(
    courseId: string | number,
    last: number = 5,
    subjectId?: string | number
  ): Observable<StudentOverallAnalyticsResponse> {
    console.log('[MOCK] getStudentOverallAnalytics called with:', { courseId, last, subjectId });
    // MOCK - Using mock data for UI testing:
    return new Observable(observer => {
      setTimeout(() => {
        observer.next(this.MOCK_OVERALL_ANALYTICS);
        observer.complete();
      }, 300);
    });
    
    /* REAL API - Uncomment when backend is ready:
    let params = new HttpParams()
      .set('courseId', courseId.toString())
      .set('last', last.toString());
    if (subjectId !== undefined) {
      params = params.set('subjectId', subjectId.toString());
    }
    return this.http.get<StudentOverallAnalyticsResponse>(
      `${this.baseUrl}/student/overall`,
      { params }
    );
    */
  }

  /**
   * GET /api/student/courses
   * Returns student's enrolled courses
   */
  getStudentCourses(studentId: string): Observable<StudentCoursesResponse> {
    return this.studentMock.getStudentCourses(studentId);
  }

  getScoreTrend(courseId?: string): Observable<ScoreTrendResponse> {
    return this.overallMock.getScoreTrend(courseId);
  }

  getOverallSubjectPerformance(courseId?: string): Observable<OverallAnalyticsResponse> {
    return this.overallMock.getOverallSubjectPerformance(courseId);
  }

  getSubjectAnalysis(subject: string): Observable<SubjectAnalysis> {
    return this.overallMock.getSubjectAnalysis(subject);
  }

  getOverallDifficulty(courseId?: string): Observable<{
    easy: number
    medium: number
    hard: number
  }> {
    return this.overallMock.getOverallDifficulty(courseId)
  }

  getOverallAccuracy(courseId?: string) {
    return this.overallMock.getOverallAccuracy(courseId)
  }

  getOverallTimeAnalysis(courseId?: string) {
    return this.overallMock.getOverallTimeAnalysis(courseId)
  }

  getOverallWeakStrong(courseId?: string) {
    return this.overallMock.getOverallWeakStrong(courseId)
  }

  getTestTracking(courseId?: string) {
    return this.overallMock.getTestTracking(courseId)
  }
  getSubjectOverallAnalytics(subject: string) {
    return this.overallMock.getSubjectOverallAnalytics(subject)
  }

  getStudentProfile(): Observable<StudentProfile> {
    return this.overallMock.getStudentProfile()
  }

  getCourses(): Observable<CourseListResponse> {
    return this.overallMock.getCourses()
  }

  getLoginStreak(): Observable<LoginStreakResponse> {
    return this.overallMock.getLoginStreak()
  }

  /* ================================
     TEACHER API
  ================================= */

  getTeacherAnalytics(courseId: string): Observable<TeacherAnalyticsResponse> {
    return this.teacherMock.getTeacherAnalytics(courseId);
  }

  /* ================================
     PARENT DASHBOARD APIs
  ================================= */

  /**
   * MOCK: Parent View of Child Overall Analytics
   * GET /api/analytics/parent/child/{childId}/overall?courseId={courseId}&last={last}&subjectId={subjectId}
   * Returns overall academic performance for a parent's child
   */
  private MOCK_PARENT_CHILD_ANALYTICS: ParentChildOverallAnalyticsResponse = {
    parentId: 1,
    childId: 1,
    childName: "Rahul Kumar",
    courseId: 1,
    courseName: "JEE 2026",
    dataContext: "Based on your child's last 5 test attempts",
    metrics: {
      rank: 245,
      totalStudents: 15000,
      avgScore: 252,
      totalMarks: 300,
      accuracy: 84.0,
      streak: 7
    },
    scoreTrend: {
      trend: [
        { attemptId: 1, testId: 1, testName: "Mock Test 1", score: 198, maxScore: 300, attemptDate: "2026-01-27" },
        { attemptId: 2, testId: 2, testName: "Mock Test 2", score: 215, maxScore: 300, attemptDate: "2026-02-03" },
        { attemptId: 3, testId: 3, testName: "Mock Test 3", score: 228, maxScore: 300, attemptDate: "2026-02-10" },
        { attemptId: 4, testId: 4, testName: "Mock Test 4", score: 232, maxScore: 300, attemptDate: "2026-02-17" },
        { attemptId: 5, testId: 5, testName: "Mock Test 5", score: 245, maxScore: 300, attemptDate: "2026-02-24" }
      ],
      averageScore: 224
    },
    leaderboard: {
      entries: [
        { rank: 1, name: "Aarav Sharma", isCurrentUser: false },
        { rank: 2, name: "Diya Patel", isCurrentUser: false },
        { rank: 3, name: "Rohan Verma", isCurrentUser: false },
        { rank: 4, name: "Isha Gupta", isCurrentUser: false },
        { rank: 5, name: "Arjun Mehta", isCurrentUser: false },
        { rank: 245, name: "Rahul (Your Child)", isCurrentUser: true }
      ]
    },
    subjectPerformance: [
      { subjectId: 1, subject: "Physics", avgCorrect: 22, avgWrong: 3, avgUnattempted: 0, avgTime: 45 },
      { subjectId: 2, subject: "Chemistry", avgCorrect: 20, avgWrong: 4, avgUnattempted: 1, avgTime: 42 },
      { subjectId: 3, subject: "Mathematics", avgCorrect: 18, avgWrong: 5, avgUnattempted: 2, avgTime: 50 }
    ],
    difficultyDistribution: {
      easy: { total: 25, correct: 22, accuracy: 88 },
      medium: { total: 30, correct: 25, accuracy: 83 },
      hard: { total: 20, correct: 13, accuracy: 65 }
    },
    subjectAccuracy: [
      { subjectId: 1, subject: "Physics", accuracy: 88 },
      { subjectId: 2, subject: "Chemistry", accuracy: 83 },
      { subjectId: 3, subject: "Mathematics", accuracy: 78 }
    ],
    difficultyAccuracy: [
      { level: "Easy", accuracy: 88 },
      { level: "Medium", accuracy: 83 },
      { level: "Hard", accuracy: 65 }
    ],
    subjectTime: [
      { subjectId: 1, subject: "Physics", avgTime: 45 },
      { subjectId: 2, subject: "Chemistry", avgTime: 42 },
      { subjectId: 3, subject: "Mathematics", avgTime: 50 }
    ],
    strongChapters: [
      { chapter: "Physics: Mechanics", topics: ["Newton's Laws", "Work Energy", "Rotational Motion"] },
      { chapter: "Chemistry: Atomic Structure", topics: ["Bohr Model", "Quantum Numbers", "Orbital Shapes"] }
    ],
    weakChapters: [
      { chapter: "Mathematics: Trigonometry", topics: ["Identities", "Equations", "Inverse Functions"] },
      { chapter: "Physics: Electromagnetism", topics: ["Coulomb's Law", "Electric Potential", "Capacitors"] }
    ],
    testTracking: {
      tests: [
        { testId: 1, attemptId: 101, testName: "Mock Test 1", date: "2026-01-27", time: "10:00 AM", score: 198, total: 300, status: "ATTEMPTED" },
        { testId: 2, attemptId: 102, testName: "Mock Test 2", date: "2026-02-03", time: "10:00 AM", score: 215, total: 300, status: "ATTEMPTED" },
        { testId: 3, attemptId: 103, testName: "Mock Test 3", date: "2026-02-10", time: "10:00 AM", score: 228, total: 300, status: "ATTEMPTED" },
        { testId: 4, attemptId: 104, testName: "Mock Test 4", date: "2026-02-17", time: "10:00 AM", score: 232, total: 300, status: "ATTEMPTED" },
        { testId: 5, attemptId: 105, testName: "Mock Test 5", date: "2026-02-24", time: "10:00 AM", score: 245, total: 300, status: "ATTEMPTED" }
      ],
      attempted: 5,
      missed: 0
    }
  };

  getParentChildOverallAnalytics(
    childId: string | number,
    courseId: string | number,
    last: number = 5,
    subjectId?: string | number
  ): Observable<ParentChildOverallAnalyticsResponse> {
    console.log('[MOCK] getParentChildOverallAnalytics called with:', { childId, courseId, last, subjectId });
    // MOCK - Using mock data for UI testing:
    return new Observable(observer => {
      setTimeout(() => {
        observer.next(this.MOCK_PARENT_CHILD_ANALYTICS);
        observer.complete();
      }, 300);
    });
    
    /* REAL API - Uncomment when backend is ready:
    let params = new HttpParams()
      .set('courseId', courseId.toString())
      .set('last', last.toString());
    if (subjectId !== undefined) {
      params = params.set('subjectId', subjectId.toString());
    }
    return this.http.get<ParentChildOverallAnalyticsResponse>(
      `${this.baseUrl}/parent/child/${childId}/overall`,
      { params }
    );
    */
  }

  /* ================================
     ADMIN API
  ================================= */

  getAdminAnalytics(): Observable<AdminAnalyticsResponse> {
    return this.adminMock.getAdminAnalytics();
  }

}