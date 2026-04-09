import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';

import { Chapter } from '../models/models/chapter';

@Injectable({
  providedIn: 'root'
})
export class ChapterService {

  private baseUrl = 'http://localhost:8080/api/chapters';

  constructor() {}

  getChaptersByTopic(topicId: number): Observable<Chapter[]> {

    // 🔴 API (disabled)
    // return this.http.get<Chapter[]>(`${this.baseUrl}/topic/${topicId}`);

    // ✅ Mock Data
    const data: Chapter[] = [
      { id: 1, name: 'Introduction', topicId },
      { id: 2, name: 'Basics',  topicId },
      { id: 3, name: 'Advanced Concepts',  topicId }
    ]

    return of(data);
  }
}