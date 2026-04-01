import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root',
})
export class PracticeTestsService {
  private apiUrl = 'http://localhost:8080/api/student/tests/practice';

  constructor(private http: HttpClient) {}

  createPracticeTest(payload: any): Observable<any> {
    return this.http.post(this.apiUrl, payload);
  }

  getTest(testId: number): Observable<any> {
    return this.http.post(`http://localhost:8080/api/student/tests/${testId}/start`,{});
  }

  getAttempt(attemptId: number): Observable<any> {
    return this.http.get(`http://localhost:8080/api/student/attempts/${attemptId}`);
  }

  submitAnswer(payload: any, attemptId: number): Observable<any> {
    return this.http.post(
      `http://localhost:8080/api/student/attempts/${attemptId}/answer`,
      payload
    );
  }

  submitTest(payload: any, attemptId: number): Observable<any> {

    return this.http.post(
      `http://localhost:8080/api/student/attempts/${attemptId}/submit`,
      payload
    );

  }
}
