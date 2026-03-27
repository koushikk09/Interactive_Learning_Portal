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
        attemptId: 100900,
        testId: 600,
        testName: "BITSAT Full Syllabus Mock Test 1",
        examId: 2,
        examName: "BITSAT",
        courseId: 10,
        courseName: "BITSAT Crash Course",
        submittedAt: "2026-03-25T10:30:00Z",
        durationMinutes: 180
      },

      summary: {
        score: 280,
        total: 390,
        rank: 150,
        totalStudents: 5000,
        accuracy: 0.78,
        timeTaken: 165,
        maxTime: 180
      },

      subjects: [
        {
          subjectId: 1,
          subjectName: "Physics",
          correct: 22,
          incorrect: 5,
          unattempted: 3,
          accuracy: 0.81,
          questions: 30,
          timeTakenSeconds: 3600,
          avgTimePerQuestionSeconds: 120.0
        },
        {
          subjectId: 2,
          subjectName: "Chemistry",
          correct: 25,
          incorrect: 3,
          unattempted: 2,
          accuracy: 0.89,
          questions: 30,
          timeTakenSeconds: 2400,
          avgTimePerQuestionSeconds: 80.0
        },
        {
          subjectId: 3,
          subjectName: "Mathematics",
          correct: 30,
          incorrect: 7,
          unattempted: 3,
          accuracy: 0.81,
          questions: 40,
          timeTakenSeconds: 4800,
          avgTimePerQuestionSeconds: 120.0
        },
        {
          subjectId: 4,
          subjectName: "English Proficiency",
          correct: 9,
          incorrect: 1,
          unattempted: 0,
          accuracy: 0.90,
          questions: 10,
          timeTakenSeconds: 600,
          avgTimePerQuestionSeconds: 60.0
        },
        {
          subjectId: 5,
          subjectName: "Logical Reasoning",
          correct: 18,
          incorrect: 2,
          unattempted: 0,
          accuracy: 0.90,
          questions: 20,
          timeTakenSeconds: 1200,
          avgTimePerQuestionSeconds: 60.0
        }
      ],

      difficultyDistribution: {
        easy: 45,
        medium: 55,
        hard: 30
      },
      weakTopics: [
        { name: "Thermodynamics" },
        { name: "Blood Relations" }
      ],
      strongTopics: [
        { name: "Atomic Structure" },
        { name: "Trigonometry" },
        { name: "Synonyms" }
      ],
      accuracyAnalysis: {
        difficultyAccuracy: [
          { difficulty: "EASY", questions: 45, correct: 42, incorrect: 3, accuracy: 0.93 },
          { difficulty: "MEDIUM", questions: 55, correct: 46, incorrect: 9, accuracy: 0.83 },
          { difficulty: "HARD", questions: 30, correct: 18, incorrect: 12, accuracy: 0.60 }
        ]
      }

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
        score: 66,
        total: 90,
        rank: 150,
        totalStudents: 5000,
        accuracy: 81,
        timeSpent: 60,
        maxTime: 65,
        performance: { correct: 22, wrong: 5, unattempted: 3 },
        difficultyBreakdown: { easy: 10, medium: 12, hard: 8 },
        difficultyAccuracy: { easy: 0.9, medium: 0.8, hard: 0.6 },
        strongTopics: [{ name: "Kinematics" }],
        weakTopics: [{ name: "Thermodynamics" }]
      },

      Chemistry: {
        subject: "Chemistry",
        score: 75,
        total: 90,
        rank: 150,
        totalStudents: 5000,
        accuracy: 89,
        timeSpent: 40,
        maxTime: 45,
        performance: { correct: 25, wrong: 3, unattempted: 2 },
        difficultyBreakdown: { easy: 12, medium: 12, hard: 6 },
        difficultyAccuracy: { easy: 0.95, medium: 0.9, hard: 0.7 },
        strongTopics: [{ name: "Atomic Structure" }],
        weakTopics: [{ name: "Hydrocarbons" }]
      },

      Mathematics: {
        subject: "Mathematics",
        score: 90,
        total: 120,
        rank: 150,
        totalStudents: 5000,
        accuracy: 81,
        timeSpent: 80,
        maxTime: 90,
        performance: { correct: 30, wrong: 7, unattempted: 3 },
        difficultyBreakdown: { easy: 15, medium: 15, hard: 10 },
        difficultyAccuracy: { easy: 0.9, medium: 0.8, hard: 0.6 },
        strongTopics: [{ name: "Trigonometry" }],
        weakTopics: [{ name: "Probability" }]
      },

      "English Proficiency": {
        subject: "English Proficiency",
        score: 27,
        total: 30,
        rank: 150,
        totalStudents: 5000,
        accuracy: 90,
        timeSpent: 10,
        maxTime: 15,
        performance: { correct: 9, wrong: 1, unattempted: 0 },
        difficultyBreakdown: { easy: 5, medium: 3, hard: 2 },
        difficultyAccuracy: { easy: 1.0, medium: 1.0, hard: 0.5 },
        strongTopics: [{ name: "Synonyms" }],
        weakTopics: [{ name: "Grammar" }]
      },

      "Logical Reasoning": {
        subject: "Logical Reasoning",
        score: 54,
        total: 60,
        rank: 150,
        totalStudents: 5000,
        accuracy: 90,
        timeSpent: 20,
        maxTime: 25,
        performance: { correct: 18, wrong: 2, unattempted: 0 },
        difficultyBreakdown: { easy: 10, medium: 7, hard: 3 },
        difficultyAccuracy: { easy: 1.0, medium: 0.85, hard: 0.66 },
        strongTopics: [{ name: "Puzzles" }],
        weakTopics: [{ name: "Blood Relations" }]
      }

    };

    return of(subjectData[subject]);
  }

}