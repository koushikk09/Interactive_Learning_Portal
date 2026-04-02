import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Chapter } from '../models/chapter.model';    

@Injectable({ providedIn: 'root' })
export class ChapterService {
  private baseUrl = 'http://localhost:8080/api/chapters';

  constructor(private http: HttpClient) {}

  getChapters(topicId: number) {
    return this.http.get<Chapter[]>(`${this.baseUrl}/topic/${topicId}`);
  }

  createChapter(chapter: Chapter) {
    return this.http.post(`${this.baseUrl}`, chapter);
  }

  updateChapter(id: number, chapter: Chapter) {
    return this.http.put(`${this.baseUrl}/${id}`, chapter);
  }

  deleteChapter(id: number) {
    return this.http.delete(`${this.baseUrl}/${id}`);
  }
}
