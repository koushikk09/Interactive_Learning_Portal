import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Chapter } from '../models/models/chapter';

@Injectable({
  providedIn: 'root'
})
export class ChapterService {

  private baseUrl = 'http://localhost:8080/api/chapters';

  constructor(private http: HttpClient) {}

  getChaptersByTopic(topicId: number): Observable<Chapter[]> {
    return this.http.get<Chapter[]>(
      `${this.baseUrl}/topic/${topicId}`
    );
  }
}