import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Video } from '../models/models/video';

@Injectable({
  providedIn: 'root'
})
export class VideoService {

  private baseUrl = 'http://localhost:8080/api/videos';

  constructor(private http: HttpClient) {}

  getVideosByChapter(chapterId: number): Observable<Video[]> {
    return this.http.get<Video[]>(
      `${this.baseUrl}/chapter/${chapterId}`
    );
  }
}