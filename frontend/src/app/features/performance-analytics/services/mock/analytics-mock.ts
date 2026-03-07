import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsMock {

  getTestReport(testId: string): Observable<any> {

    const response = {

      test: {
        title: "Physics Mock Test",
        completedAt: "2026-03-01T15:45:00"
      },

      summary: {
        score: 85,
        total: 100,
        rank: 12,
        totalStudents: 850,
        timeTaken: 165,
        maxTime: 180,
        avgTimePerQuestion: 2.75
      },

      subjects: [
        { subject: "Physics", correct: 15, wrong: 3, unattempted: 2 },
        { subject: "Chemistry", correct: 12, wrong: 5, unattempted: 3 },
        { subject: "Maths", correct: 18, wrong: 1, unattempted: 1 }
      ],
//       subjects: [
//   {
//     subject: "Mathematics",
//     correct: 18,
//     wrong: 4,
//     unattempted: 3
//   }
// ],

      difficulty: {
        easy: 40,
        medium: 35,
        hard: 25
      },

      weakChapters: [
        { name: "Electromagnetic Induction", correct: 2, total: 5 },
        { name: "Thermodynamics", correct: 4, total: 8 }
      ],

      strongChapters: [
        { name: "Calculus", correct: 9, total: 10 },
        { name: "Organic Reactions", correct: 7, total: 8 }
      ]

    };

    return of(response);

  }

}