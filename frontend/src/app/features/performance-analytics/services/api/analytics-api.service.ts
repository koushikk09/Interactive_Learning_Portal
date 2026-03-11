import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AnalyticsMock } from '../mock/analytics-mock';
import { RawTestReport } from '../../models/ui/subject-performance.model';
import { SubjectAnalysis } from '../../models/ui/subject-analysis.model';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsApiService {

  constructor(private mock: AnalyticsMock) { }

  getTestReport(testId: string): Observable<RawTestReport> {
    return this.mock.getTestReport(testId);
  }

  getSubjectAnalysis(subject: string): Observable<SubjectAnalysis> {
    return this.mock.getSubjectAnalysis(subject);
  }
}