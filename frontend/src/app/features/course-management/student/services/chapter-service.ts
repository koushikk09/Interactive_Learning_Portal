import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Chapter } from '../models/models/chapter';

@Injectable({
  providedIn: 'root'
})
export class ChapterService {

  private baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // ✅ Get chapters by topic
  getChaptersByTopic(topicId: number): Observable<Chapter[]> {
    return this.http.get<Chapter[]>(
      `${this.baseUrl}/chapters/topic/${topicId}`
    );
  }
}