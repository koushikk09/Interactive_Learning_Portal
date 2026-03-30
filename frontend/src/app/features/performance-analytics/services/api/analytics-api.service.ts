/**
 * @author srujana
 * @purpose API service for analytics data management
 * This service handles all API calls for performance analytics data, currently using mock services for testing
 */
import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AnalyticsMock } from '../mock/analytics-mock';
import { RawTestReport } from '../../models/ui/subject-performance.model';
import { SubjectAnalysis } from '../../models/ui/subject-analysis.model';
import { OverallAnalyticsMock } from '../../assets/mock-data/overall-analytics.mock';
import { StudentAnalyticsMock } from '../mock/student-analytics.mock';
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
import {
  StudentCoursesResponse,
  StudentAnalyticsResponse,
  SubjectAnalyticsResponse
} from '../mock/student-analytics.mock';


@Injectable({
  providedIn: 'root'
})
export class AnalyticsApiService {

  constructor(
    private mock: AnalyticsMock,
    private overallMock: OverallAnalyticsMock,
    private studentMock: StudentAnalyticsMock,
    private teacherMock: TeacherAnalyticsMock,
    private adminMock: AdminAnalyticsMock
  ) { }

  /* ================================
     STUDENT API - Hierarchical Structure
  ================================= */

  /**
   * GET /api/student/courses
   * Returns student's enrolled courses
   */
  getStudentCourses(studentId: string): Observable<StudentCoursesResponse> {
    return this.studentMock.getStudentCourses(studentId);
  }

  /**
   * GET /api/analytics/student?courseId=xyz
   * Returns complete analytics for a selected course
   */
  getStudentAnalytics(courseId: string): Observable<StudentAnalyticsResponse> {
    return this.studentMock.getStudentAnalytics(courseId);
  }

  /**
   * GET /api/analytics/student/subject?courseId=xyz&subject=Physics
   * Returns subject-specific analytics for a course
   */
  getStudentSubjectAnalytics(courseId: string, subject: string): Observable<SubjectAnalyticsResponse> {
    return this.studentMock.getSubjectAnalytics(courseId, subject);
  }

  /* ================================
     LEGACY APIs (for backward compatibility)
  ================================= */

  getTestReport(testId: string): Observable<RawTestReport> {
    return this.mock.getTestReport(testId);
  }

  getSubjectAnalysis(subject: string): Observable<SubjectAnalysis> {
    return this.mock.getSubjectAnalysis(subject);
  }
  getScoreTrend(courseId?: string): Observable<ScoreTrendResponse> {
    return this.overallMock.getScoreTrend(courseId)
  }

  getOverallSubjectPerformance(courseId?: string): Observable<OverallAnalyticsResponse> {
    return this.overallMock.getOverallSubjectPerformance(courseId)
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
     ADMIN API
  ================================= */

  getAdminAnalytics(): Observable<AdminAnalyticsResponse> {
    return this.adminMock.getAdminAnalytics();
  }

}