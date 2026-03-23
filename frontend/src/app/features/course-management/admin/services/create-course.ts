import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';

@Injectable({ providedIn: 'root' })
export class CourseService {

  base = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  getExams() {
    return this.http.get<any[]>(`${this.base}/exams`);
  }

  getTeachers() {
    return this.http.get<any[]>(`${this.base}/courses/teachers`);
  }

  createSubject(examId: number, data: any) {
    return this.http.post(`${this.base}/exams/${examId}/subjects`, data);
  }

  createTopic(data: any) {
    return this.http.post(`${this.base}/topics`, data);
  }

  createChapter(data: any) {
    return this.http.post(`${this.base}/chapters`, data);
  }

  createVideo(data: any) {
    return this.http.post(`${this.base}/videos`, data);
  }

  createCourse(data: any) {
    return this.http.post(`${this.base}/courses`, data);
  }
}