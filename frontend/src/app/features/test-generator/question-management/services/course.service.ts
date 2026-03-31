import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, shareReplay } from 'rxjs';
import { Course } from '../models/course.model';

@Injectable({
  providedIn: 'root'
})
export class CourseService {

  private baseUrl = 'http://localhost:8080/api/exams';
  private allCourses$?: Observable<Course[]>;
  private allSubjects$?: Observable<any[]>;
  private allTopics$?: Observable<any[]>;
  private subjectsByExamCache = new Map<number, Observable<any[]>>();
  private topicsBySubjectCache = new Map<number, Observable<any[]>>();
  private chaptersByTopicCache = new Map<number, Observable<any[]>>();

  constructor(private http: HttpClient) {}

  getAllCourses(): Observable<Course[]> {
    if (!this.allCourses$) {
      this.allCourses$ = this.http.get<Course[]>(this.baseUrl).pipe(
        shareReplay({ bufferSize: 1, refCount: false })
      );
    }

    return this.allCourses$;
  }
  getAllSubjects() {
    if (!this.allSubjects$) {
      this.allSubjects$ = this.http.get<any[]>('http://localhost:8080/api/subjects').pipe(
        shareReplay({ bufferSize: 1, refCount: false })
      );
    }

    return this.allSubjects$;
  
}
   getAllTopics() {
    if (!this.allTopics$) {
      this.allTopics$ = this.http.get<any[]>('http://localhost:8080/api/topics').pipe(
        shareReplay({ bufferSize: 1, refCount: false })
      );
    }

    return this.allTopics$;
}
getSubjectsByExam(examId: number) {
  return this.getCachedLookup(
    this.subjectsByExamCache,
    examId,
    () => this.http.get<any[]>(`http://localhost:8080/api/exams/${examId}/subjects`)
  );
}
getTopicsBySubject(subjectId: number) {
  return this.getCachedLookup(
    this.topicsBySubjectCache,
    subjectId,
    () => this.http.get<any[]>(`http://localhost:8080/api/topics/subject/${subjectId}`)
  );
}
getChaptersByTopic(topicId: number) {
  return this.getCachedLookup(
    this.chaptersByTopicCache,
    topicId,
    () => this.http.get<any[]>(`http://localhost:8080/api/chapters/topic/${topicId}`)
  );
}

  private getCachedLookup(
    cache: Map<number, Observable<any[]>>,
    key: number,
    loader: () => Observable<any[]>
  ): Observable<any[]> {
    const normalizedKey = Number(key);

    if (cache.has(normalizedKey)) {
      return cache.get(normalizedKey)!;
    }

    const request$ = loader().pipe(
      shareReplay({ bufferSize: 1, refCount: false })
    );

    cache.set(normalizedKey, request$);
    return request$;
  }
}
