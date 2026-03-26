import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Course } from '../models/admin-course';
import { Exam } from '../models/exam.model';

@Injectable({ providedIn: 'root' })
export class ComboCourseService {

  base = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  private getHeaders() {
    const token = localStorage.getItem('token') || '';
    return new HttpHeaders({
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }

  getExams(): Observable<Exam[]> {
    return this.http.get<Exam[]>(`${this.base}/exams`, { headers: this.getHeaders() });
  }

  getCoursesByExam(examId: number): Observable<Course[]> {
    return this.http.get<Course[]>(`${this.base}/courses/exams/${examId}`, { headers: this.getHeaders() });
  }

  createCombo(form: any, selectedCourseIds: number[]): Observable<any> {
    // Service handles courseTypeId, teacherId, isActive, includedCourseIds
    const body = {
      ...form,
      courseTypeId: 4,
      teacherId: 1, // replace with actual logged-in teacher
      isActive: true,
      includedCourseIds: selectedCourseIds
    };
    return this.http.post(`${this.base}/combos`, body, { headers: this.getHeaders() });
  }
}