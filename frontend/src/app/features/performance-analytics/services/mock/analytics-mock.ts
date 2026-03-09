import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { TEST_REPORT_MOCK } from '../../assets/mock-data/test-report.mock';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsMock {

  getTestReport(testId: string): Observable<any> {
    return of(TEST_REPORT_MOCK);
  }

}