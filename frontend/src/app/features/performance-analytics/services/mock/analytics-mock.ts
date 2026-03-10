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
  getSubjectAnalysis(subject: string): Observable<any> {

    const response = {
      subject: subject,

      score: 72,
      rank: 145,
      accuracy: 78,
      timeSpent: 42,

      performance: {
        correct: 18,
        wrong: 6,
        unattempted: 3
      },

      difficultyBreakdown: {
        easy: 10,
        medium: 9,
        hard: 5
      },

      difficultyAccuracy: {
        easy: 92,
        medium: 74,
        hard: 48
      },

      strongTopics: [
        { name: "Algebra", correct: 8, total: 9 },
        { name: "Functions", correct: 7, total: 8 }
      ],

      weakTopics: [
        { name: "Calculus", correct: 3, total: 8 },
        { name: "Probability", correct: 2, total: 7 }
      ]
    }

    return of(response)

  }
}