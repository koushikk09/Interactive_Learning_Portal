// subject-api.ts (student side)
// FIX: GET /api/subjects returns a plain Subject[] — NOT wrapped in ApiResponse<Subject[]>
// The old code did .pipe(map(res => res.data)) which would return undefined because
// the response IS the array, not an object with a .data property.

import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Subject } from '../../student/models/subject';

@Injectable({ providedIn: 'root' })
export class SubjectApi {
  private http = inject(HttpClient);
  private baseUrl = 'http://localhost:8080/api';

  // ✅ FIX: No ApiResponse wrapper — backend returns plain Subject[]
  getAllSubjects(): Observable<Subject[]> {
    return this.http.get<Subject[]>(`${this.baseUrl}/subjects/unique`);
  }

  // ✅ FIX: No ApiResponse wrapper — backend returns plain Subject
  getSubjectById(id: number): Observable<Subject> {
    return this.http.get<Subject>(`${this.baseUrl}/subjects/${id}`);
  }
}