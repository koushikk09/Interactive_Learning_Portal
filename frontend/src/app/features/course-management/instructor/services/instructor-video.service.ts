import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Video } from '../models/video.model';

@Injectable({ providedIn: 'root' })
export class VideoService {
  private baseUrl = 'http://localhost:8080/api/videos';

  constructor(private http: HttpClient) {}

  addVideo(video: Video) {
    return this.http.post(`${this.baseUrl}`, video);
  }

  deleteVideo(id: number) {
    return this.http.delete(`${this.baseUrl}/${id}`);
  }

  getByChapter(chapterId: number) {
    return this.http.get<Video[]>(`${this.baseUrl}/chapter/${chapterId}`);
  }
}
