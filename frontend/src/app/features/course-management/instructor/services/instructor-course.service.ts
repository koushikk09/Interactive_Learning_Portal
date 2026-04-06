import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Course } from '../../admin/models/admin-course';

// 🔹 Optional interfaces (lightweight)
interface Exam {
  id: number;
  name: string;
}

interface Subject {
  id: number;
  name: string;
  examId: number;
}

@Injectable({ providedIn: 'root' })
export class CourseService {

  private baseUrl = 'http://localhost:8080/api/courses';

  // ✅ New URLs (for breadcrumb)
  private examUrl = 'http://localhost:8080/api/exams';

  constructor(private http: HttpClient) {}

  // 🔹 Existing API (UNCHANGED)
  getCoursesByTeacher() {
    const teacherId = sessionStorage.getItem('teacherId');
    return this.http.get<Course[]>(`${this.baseUrl}/teacher/${teacherId}`);
  }

  // ===============================
  // 🔥 BREADCRUMB APIs
  // ===============================

  // ✅ Get Exam by ID
  getExamById(examId: number): Observable<Exam> {
    return this.http.get<Exam>(`${this.examUrl}/${examId}`);
  }

  // ✅ Get Subjects under Exam (YOUR API)
  getSubjectsByExam(examId: number): Observable<Subject[]> {
    return this.http.get<Subject[]>(`${this.examUrl}/${examId}/subjects`);
  }

}