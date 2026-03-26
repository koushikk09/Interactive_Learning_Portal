/**
 * @author srujana
 * @purpose Mock service for analytics data
 * This service provides mock data for test reports and subject analysis for development and testing
 */
import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';
import { RawTestReport } from '../../models/ui/subject-performance.model';
import { SubjectAnalysis } from '../../models/ui/subject-analysis.model';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsMock {

  /* ===============================
     TEST REPORT
  =============================== */

  getTestReport(testId: string): Observable<RawTestReport> {

    const response: RawTestReport = {

      test: {
        attemptId: 100845,
        testId: 520,
        testName: "JEE Full Syllabus Mock Test 12",
        submittedAt: "2026-03-03T08:45:21Z"
      },

      summary: {
        score: 182,
        total: 300,
        rank: 37,
        totalStudents: 1540,
        accuracy: 0.738,
        timeTaken: 125,
        maxTime: 180
      },

      subjects: [
        {
          subjectId: 1,
          subjectName: "Physics",
          correct: 18,
          incorrect: 4,
          unattempted: 3,
          accuracy: 0.818,
          questions: 25,
          timeTakenSeconds: 3200,
          avgTimePerQuestionSeconds: 145.5
        },
        {
          subjectId: 2,
          subjectName: "Chemistry",
          correct: 16,
          incorrect: 5,
          unattempted: 4,
          accuracy: 0.76,
          questions: 25,
          timeTakenSeconds: 2900,
          avgTimePerQuestionSeconds: 138.1
        },
        {
          subjectId: 3,
          subjectName: "Mathematics",
          correct: 14,
          incorrect: 8,
          unattempted: 3,
          accuracy: 0.636,
          questions: 25,
          timeTakenSeconds: 3380,
          avgTimePerQuestionSeconds: 153.6
        }
      ],

      difficultyDistribution: {
        easy: 24,
        medium: 30,
        hard: 21
      },
      weakTopics: [
        { topic: "Mathematics: Calculus", correct: 1, total: 4 },
        { topic: "Physics: Electromagnetism", correct: 2, total: 5 }
      ],
      strongTopics: [
        { topic: "Physics: Kinematics", correct: 5, total: 5 },
        { topic: "Chemistry: Organic Reactions", correct: 4, total: 5 }
      ]

    };

    return of(response);
  }



  /* ===============================
     SUBJECT ANALYSIS MOCK
  =============================== */

  getSubjectAnalysis(subject: string): Observable<SubjectAnalysis> {

    const subjectData: Record<string, SubjectAnalysis> = {

      Physics: {
        subject: "Physics",
        score: 68,
        total: 100,
        rank: 37,
        totalStudents: 1540,
        accuracy: 82,
        timeSpent: 53,
        maxTime: 60,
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
          easy: 0.9,
          medium: 0.7,
          hard: 0.5
        },
        strongTopics: [
          { topic: "Kinematics", correct: 5, total: 5 }
        ],
        weakTopics: [
          { topic: "Electromagnetism", correct: 2, total: 5 }
        ]
      },

      Chemistry: {
        subject: "Chemistry",
        score: 64,
        total: 100,
        rank: 37,
        totalStudents: 1540,
        accuracy: 76,
        timeSpent: 48,
        maxTime: 60,
        performance: {
          correct: 16,
          wrong: 5,
          unattempted: 4
        },
        difficultyBreakdown: {
          easy: 9,
          medium: 11,
          hard: 5
        },
        difficultyAccuracy: {
          easy: 0.89,
          medium: 0.73,
          hard: 0.4
        },
        strongTopics: [
          { topic: "Organic Reactions", correct: 4, total: 5 }
        ],
        weakTopics: [
          { topic: "Hydrocarbons", correct: 1, total: 4 }
        ]
      },

      Mathematics: {
        subject: "Mathematics",
        score: 50,
        total: 100,
        rank: 37,
        totalStudents: 1540,
        accuracy: 63,
        timeSpent: 56,
        maxTime: 60,
        performance: {
          correct: 14,
          wrong: 8,
          unattempted: 3
        },
        difficultyBreakdown: {
          easy: 7,
          medium: 9,
          hard: 9
        },
        difficultyAccuracy: {
          easy: 0.85,
          medium: 0.67,
          hard: 0.33
        },
        strongTopics: [
          { topic: "Algebra", correct: 4, total: 5 }
        ],
        weakTopics: [
          { topic: "Calculus", correct: 1, total: 4 }
        ]
      }

    };

    return of(subjectData[subject]);
  }

}