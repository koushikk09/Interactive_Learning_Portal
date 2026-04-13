import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Topic } from '../models/models/topic';

@Injectable({
  providedIn: 'root'
})
export class TopicService {

  private baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // ✅ Get topics by subject
  getTopicsBySubject(subjectId: number): Observable<Topic[]> {
    return this.http.get<Topic[]>(
      `${this.baseUrl}/topics/subject/${subjectId}`
    );
  }
}