import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Course } from '../models/admin-course';
import { Exam } from '../models/exam.model';

@Injectable({
  providedIn: 'root'
})
export class ComboCourseService {

  private base = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  private getHeaders(): HttpHeaders {
    const token = sessionStorage.getItem('token') || '';

    return new HttpHeaders({
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }

  // ================= GET EXAMS =================
  getExams(): Observable<Exam[]> {
    return this.http.get<Exam[]>(
      `${this.base}/exams`,
      { headers: this.getHeaders() }
    );
  }

  // ================= GET COURSES BY EXAM =================
  getCoursesByExam(examId: number): Observable<Course[]> {
    return this.http.get<Course[]>(
      `${this.base}/courses/exam/${examId}`,   // ✅ correct API
      { headers: this.getHeaders() }
    );
  }

  // ================= CREATE COMBO =================
  createCombo(form: any, selectedCourseIds: number[]): Observable<any> {

    const body = {
      title: form.title,
      description: form.description,
      thumbnailUrl: form.thumbnailUrl,
      price: Number(form.price),
      validityDays: Number(form.validityDays),
      examId: Number(form.examId),

      // fixed values
      courseTypeId: 4,
      teacherId: 1, // ⚠️ replace later with logged-in user
      includedCourseIds: selectedCourseIds
    };

    console.log('FINAL COMBO BODY:', body);

    return this.http.post(
      `${this.base}/combos`,
      body,
      { headers: this.getHeaders() }
    );
  }
}