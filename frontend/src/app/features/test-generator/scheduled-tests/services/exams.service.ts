import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, shareReplay } from 'rxjs';
import { SmeExamPattern, SmeExamSummary } from '../models/sme-test.models';

@Injectable({
  providedIn: 'root',
})
export class ExamsService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = 'http://localhost:8080/api/admin/sme';
  private readonly exams$ = this.http
    .get<SmeExamSummary[]>(`${this.baseUrl}/exams`)
    .pipe(shareReplay(1));

  getExams(): Observable<SmeExamSummary[]> {
    return this.exams$;
  }

  getExamPattern(examCode: string): Observable<SmeExamPattern> {
    return this.http.get<SmeExamPattern>(`${this.baseUrl}/exams/${examCode}/pattern`);
  }
  //student side
getStudentExams(): Observable<SmeExamSummary[]> {
  return this.http.get<SmeExamSummary[]>(
    `http://localhost:8080/api/student/attempts?Type=EXAM`
  );
}
}

