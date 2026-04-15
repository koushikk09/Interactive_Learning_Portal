import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { map, Observable } from 'rxjs';

import { Video } from '../models/models/video';

type VideoApiItem = Partial<Video> & {
  id?: number | string;
  studymaterialUrl?: string;
};

type VideosApiResponse = VideoApiItem[] | { videos?: VideoApiItem[] };

@Injectable({
  providedIn: 'root'
})
export class VideoService {
  private baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  getVideosByChapter(chapterId: number): Observable<Video[]> {
    return this.http
      .get(`${this.baseUrl}/videos/chapter/${chapterId}`, { responseType: 'text' })
      .pipe(
        map((rawResponse) => {
          const response = this.parseVideosResponse(rawResponse);
          const rawVideos = Array.isArray(response)
            ? response
            : Array.isArray(response?.videos)
              ? response.videos
              : [];

          return rawVideos.map((item) => this.toVideoModel(item));
        })
      );
  }

  getFirstVideoTitleByChapter(chapterId: number): Observable<string> {
    return this.getVideosByChapter(chapterId).pipe(
      map((videos) => {
        const sortedVideos = [...videos].sort((a, b) => a.displayOrder - b.displayOrder);
        return sortedVideos[0]?.title?.trim() || 'Video Lecture';
      })
    );
  }

  private toVideoModel(item: VideoApiItem): Video {
    return {
      id: Number(item.id ?? 0),
      title: String(item.title ?? ''),
      videoUrl: String(item.videoUrl ?? ''),
      durationSeconds: Number(item.durationSeconds ?? 0),
      displayOrder: Number(item.displayOrder ?? 0),
      studyMaterialUrl: String(item.studyMaterialUrl ?? item.studymaterialUrl ?? '')
    };
  }

  private parseVideosResponse(rawResponse: string): VideosApiResponse {
    const parsed = this.tryParseJson<VideosApiResponse>(rawResponse);
    if (parsed) {
      return parsed;
    }

    const extractedJson = this.extractFirstJsonPayload(rawResponse);
    const reparsed = extractedJson ? this.tryParseJson<VideosApiResponse>(extractedJson) : null;
    if (reparsed) {
      return reparsed;
    }

    const titles = this.extractTitles(rawResponse);
    return titles.map((title, index) => ({
      id: index + 1,
      title,
      videoUrl: '',
      durationSeconds: 0,
      displayOrder: index + 1,
      studyMaterialUrl: ''
    }));
  }

  private tryParseJson<T>(value: string): T | null {
    try {
      return JSON.parse(value) as T;
    } catch {
      return null;
    }
  }

  private extractFirstJsonPayload(value: string): string | null {
    const start = value.search(/[\[{]/);
    if (start === -1) {
      return null;
    }

    const open = value[start];
    const close = open === '[' ? ']' : '}';
    let depth = 0;
    let inString = false;
    let escaped = false;

    for (let i = start; i < value.length; i += 1) {
      const char = value[i];

      if (inString) {
        if (escaped) {
          escaped = false;
        } else if (char === '\\') {
          escaped = true;
        } else if (char === '"') {
          inString = false;
        }
        continue;
      }

      if (char === '"') {
        inString = true;
      } else if (char === open) {
        depth += 1;
      } else if (char === close) {
        depth -= 1;
        if (depth === 0) {
          return value.slice(start, i + 1);
        }
      }
    }

    return null;
  }

  private extractTitles(value: string): string[] {
    const pattern = /"title"\s*:\s*"((?:\\.|[^"\\])*)"/g;
    const titles: string[] = [];
    let match: RegExpExecArray | null = pattern.exec(value);

    while (match) {
      titles.push(this.decodeJsonString(match[1]));
      match = pattern.exec(value);
    }

    return titles;
  }

  private decodeJsonString(value: string): string {
    try {
      return JSON.parse(`"${value}"`) as string;
    } catch {
      return value;
    }
  }
}
