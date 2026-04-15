import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { LookupOption } from '../models/sme-test.models';

@Injectable({
  providedIn: 'root',
})
export class SmeCatalogService {
  private readonly http = inject(HttpClient);

  getSubjects(): Observable<LookupOption[]> {
    return this.http.get<LookupOption[]>(`http://localhost:8080/api/student/subjects`);
  }

  getTopics(subjectName: string): Observable<LookupOption[]> {
    return this.http.get<LookupOption[]>(`http://localhost:8080/api/student/topics`, {
      params: { subjectName },
    });
  }

  getChapters(subjectName: string, topicName: string): Observable<LookupOption[]> {
    return this.http.get<LookupOption[]>(`http://localhost:8080/api/student/chapters`, {
      params: { subjectName, topicName },
    });
  }
}
