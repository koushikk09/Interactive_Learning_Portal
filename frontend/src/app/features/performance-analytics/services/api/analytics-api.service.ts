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
import { ScoreTrendResponse } from '../../assets/mock-data/overall-analytics.mock';
import { OverallAnalyticsResponse } from '../../assets/mock-data/overall-analytics.mock';
import { OverallDifficulty } from '../../assets/mock-data/overall-analytics.mock';
import { SubjectOverallAnalytics } from '../../assets/mock-data/overall-analytics.mock';


@Injectable({
  providedIn: 'root'
})
export class AnalyticsApiService {

  constructor(
    private mock: AnalyticsMock,
    private overallMock: OverallAnalyticsMock
  ) { }

  getTestReport(testId: string): Observable<RawTestReport> {
    return this.mock.getTestReport(testId);
  }

  getSubjectAnalysis(subject: string): Observable<SubjectAnalysis> {
    return this.mock.getSubjectAnalysis(subject);
  }
  getScoreTrend(): Observable<ScoreTrendResponse> {
    return this.overallMock.getScoreTrend()
  }

  getOverallSubjectPerformance(): Observable<OverallAnalyticsResponse> {
    return this.overallMock.getOverallSubjectPerformance()
  }

  getOverallDifficulty(): Observable<{
    easy: number
    medium: number
    hard: number
  }> {
    return this.overallMock.getOverallDifficulty()
  }

  getOverallAccuracy() {
    return this.overallMock.getOverallAccuracy()
  }

  getOverallTimeAnalysis() {
    return this.overallMock.getOverallTimeAnalysis()
  }

  getOverallWeakStrong() {
    return this.overallMock.getOverallWeakStrong()
  }

  getTestTracking() {
    return this.overallMock.getTestTracking()
  }
  getSubjectOverallAnalytics(subject: string) {
    return this.overallMock.getSubjectOverallAnalytics(subject)
  }


}