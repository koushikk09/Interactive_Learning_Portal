import { Injectable } from '@angular/core';
import { ApiResponse,Subject} from '../models/subject';
import { Observable ,map} from 'rxjs';
import { HttpClient } from '@angular/common/http';
@Injectable({
  providedIn: 'root',
})
export class SubjectApi {
  private baseUrl = `${"http://localhost:8080/api"}/subjects`;

  constructor(private http: HttpClient) {}

  getAllSubjects(): Observable<Subject[]> {
    return this.http
      .get<ApiResponse<Subject[]>>(`${this.baseUrl}/unique`)
      .pipe(map(res => res.data));
  }

  getSubjectById(id: number): Observable<Subject> {
    return this.http
      .get<ApiResponse<Subject>>(`${this.baseUrl}/${id}`)
      .pipe(map(res => res.data));
  }
}
