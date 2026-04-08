import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface ScheduledTestDetailResponse {
  testId: number;
  testName: string;
  testType: string | null;
  status: string | null;
  totalQuestions: number | null;
  totalMarks: number | null;
  durationMinutes: number | null;
  chapterName: string | null;
}

export interface ScheduledTestRunnerOption {
  id: number;
  optionText: string | null;
  optionImageUrl: string | null;
}

export interface ScheduledTestRunnerQuestion {
  id: number;
  subjectId: number | null;
  subjectName?: string | null;
  questionText: string | null;
  questionType: string | null;
  marks: number | null;
  numericalMin?: number | null;
  numericalMax?: number | null;
  options: ScheduledTestRunnerOption[];
  correctOptionId?: number | null;
  correctOptionIds?: number[] | null;
}

export interface ScheduledTestAttemptQuestion {
  id: number;
  question: ScheduledTestRunnerQuestion;
  selectedOptionId: number | null;
  selectedOptionIds: number[] | null;
  correct: boolean;
  marksObtained: number | null;
  maxMarks: number | null;
}

export interface ScheduledTestAttempt {
  id: number;
  testId: number;
  studentId: number | null;
  attemptNumber: number | null; 
  status: string | null;
  score: number | null;
  startedAt: string | null;
  completedAt: string | null;
  totalQuestions: number | null;
  durationMinutes: number | null;
  testAttemptQuestions: ScheduledTestAttemptQuestion[];
}

export interface ScheduledSubjectSummary {
  id: number;
  name: string;
}

export interface ScheduledSubmitTestPayload {
  answers: Array<{
    attemptQuestionId: number;
    selectedOptionId: number | null;
    selectedOptionIds: number[];
    numericalAnswer?: string | null;
  }>;
}

@Injectable({
  providedIn: 'root',
})
export class ScheduledTestRunnerService {
  private readonly http = inject(HttpClient);

  getTestDetails(testId: number): Observable<ScheduledTestDetailResponse> {
    return this.http.get<ScheduledTestDetailResponse>(`http://localhost:8080/api/student/tests/${testId}`);
  }

  startAttempt(testId: number): Observable<ScheduledTestAttempt> {
    console.log(`Starting test with ID: ${testId}`);
    
    return this.http.post<ScheduledTestAttempt>(`http://localhost:8080/api/student/tests/${testId}/start`, {});
  }

  getAttempt(attemptId: number): Observable<ScheduledTestAttempt> {
    return this.http.get<ScheduledTestAttempt>(`http://localhost:8080/api/student/attempts/${attemptId}`);
  }

  submitTest(attemptId: number, payload: ScheduledSubmitTestPayload): Observable<ScheduledTestAttempt> {
    return this.http.post<ScheduledTestAttempt>(`http://localhost:8080/api/student/attempts/${attemptId}/submit`, payload);
  }

  getSubjects(): Observable<ScheduledSubjectSummary[]> {
    return this.http.get<ScheduledSubjectSummary[]>(`http://localhost:8080/api/student/subjects`);
  }
}
