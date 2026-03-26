import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Injectable({ providedIn: 'root' })
export class CourseService {

  base = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // Common headers with Bearer token
  private getHeaders() {
    const token = sessionStorage.getItem('token') || '';
    return new HttpHeaders({
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }

  getExams() {
    return this.http.get<any[]>(`${this.base}/exams`, { headers: this.getHeaders() });
  }

  getTeachers() {
    return this.http.get<any[]>(`${this.base}/courses/teachers`, { headers: this.getHeaders() });
  }

  createSubject(examId: number, data: any) {
    return this.http.post(`${this.base}/exams/${examId}/subjects`, data, { headers: this.getHeaders() });
  }

  createTopic(data: any) {
    return this.http.post(`${this.base}/topics`, data, { headers: this.getHeaders() });
  }

  createChapter(data: any) {
    return this.http.post(`${this.base}/chapters`, data, { headers: this.getHeaders() });
  }

  createVideo(data: any) {
    return this.http.post(`${this.base}/videos`, data, { headers: this.getHeaders() });
  }

  createCourse(data: any) {
    return this.http.post(`${this.base}/courses`, data, { headers: this.getHeaders() });
  }
}