import { Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AnalyticsMock } from '../mock/analytics-mock';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsApiService {

  constructor(private mock: AnalyticsMock) { }

  getTestReport(testId: string): Observable<any> {

    // Future Spring Boot call
    // return this.http.get(`/api/analytics/test-report/${testId}`);

    return this.mock.getTestReport(testId);

  }
  getSubjectAnalysis(subject: string) {

    //return this.http.get(`/api/analytics/subject-analysis/${subject}`)
    return this.mock.getSubjectAnalysis(subject);
  }
}