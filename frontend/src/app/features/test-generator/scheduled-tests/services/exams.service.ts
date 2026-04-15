import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import {
  SmeExamPattern,
  SmeExamSummary,
  StudentSmeTestLaunchResponse,
  StudentSmeTestSummary,
} from '../models/sme-test.models';

export interface StudentAttemptSummary {
  id: number;
  testId: number;
  attemptNumber: number | null;
  status: string | null;
  score: number | null;
  totalQuestions: number | null;
  startedAt: string | null;
  completedAt: string | null;
}

export interface StudentRecentAttemptSummary {
  attemptId: number;
  testId: number;
  testName: string;
  totalQuestions: number | null;
  totalMarks: number | null;
  score: number | null;
  completedAt: string | null;
  attemptNumber: number | null;
}

@Injectable({
  providedIn: 'root',
})
export class ExamsService {
  private readonly http = inject(HttpClient);
  private get baseUrl() {
    return this.isTeacherRole()
      ? 'http://localhost:8080/api/teacher/sme'
      : 'http://localhost:8080/api/admin/sme';
  }

  getExams(): Observable<SmeExamSummary[]> {
    return this.http.get<SmeExamSummary[]>(`${this.baseUrl}/exams`);
  }

  getExamPattern(examCode: string): Observable<SmeExamPattern> {
    return this.http.get<SmeExamPattern>(`${this.baseUrl}/exams/${examCode}/pattern`);
  }

  // student side
  getStudentExams(): Observable<StudentSmeTestSummary[]> {
    return this.getStudentTests();
  }

  getStudentTests(): Observable<StudentSmeTestSummary[]> {
    return this.http.get<StudentSmeTestSummary[]>(`http://localhost:8080/api/student/sme/tests`);
  }

  getStudentTest(testId: number): Observable<StudentSmeTestSummary> {
    return this.http.get<StudentSmeTestSummary>(`http://localhost:8080/api/student/sme/tests/${testId}`);
  }

  launchStudentTest(testId: number): Observable<StudentSmeTestLaunchResponse> {
    return this.http.post<StudentSmeTestLaunchResponse>(
      `http://localhost:8080/api/student/sme/tests/${testId}/start`,
      {},
    );
  }

  getStudentAttempts(): Observable<StudentAttemptSummary[]> {
    return this.http.get<StudentAttemptSummary[]>(`http://localhost:8080/api/student/attempts`);
  }

  getRecentPracticeAttempts(): Observable<StudentRecentAttemptSummary[]> {
    return this.http.get<StudentRecentAttemptSummary[]>(
      `http://localhost:8080/api/student/attempts/recent/practice`,
    );
  }

  getRecentCustomAttempts(): Observable<StudentRecentAttemptSummary[]> {
    return this.http.get<StudentRecentAttemptSummary[]>(
      `http://localhost:8080/api/student/attempts/recent/custom`,
    );
  }

  getRecentScheduledAttempts(): Observable<StudentRecentAttemptSummary[]> {
    return this.http.get<StudentRecentAttemptSummary[]>(
      `http://localhost:8080/api/student/attempts/recent/scheduled`,
    );
  }

  getPracticeAttempts(): Observable<StudentAttemptSummary[]> {
    return this.http.get<StudentAttemptSummary[]>(`http://localhost:8080/api/student/attempts/practice`);
  }

  getCustomAttempts(): Observable<StudentAttemptSummary[]> {
    return this.http.get<StudentAttemptSummary[]>(`http://localhost:8080/api/student/attempts/custom`);
  }

  getScheduledAttempts(): Observable<StudentAttemptSummary[]> {
    return this.http.get<StudentAttemptSummary[]>(`http://localhost:8080/api/student/attempts/scheduled`);
  }

  private isTeacherRole(): boolean {
    return (sessionStorage.getItem('role') || '').toUpperCase() === 'TEACHER';
  }
}
  
