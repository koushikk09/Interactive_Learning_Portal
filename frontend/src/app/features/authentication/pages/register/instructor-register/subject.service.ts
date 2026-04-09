// subject.service.ts
import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';

@Injectable({ providedIn: 'root' })
export class SubjectService {

  private api = 'http://localhost:8080/api/auth';

  constructor(private http: HttpClient) {}

  getSubjects() {
    return this.http.get<any[]>(`${this.api}/subjects`);
  }
}