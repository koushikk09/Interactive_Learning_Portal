import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Injectable({ providedIn: 'root' })
export class CourseService {

  base = 'http://localhost:8080/api';

  constructor(private http: HttpClient) { }

  private getHeaders() {
    const token = sessionStorage.getItem('token') || '';
    return new HttpHeaders({
      Authorization: `Bearer ${token}`,
      'Content-Type': 'application/json'
    });
  }

  // ✅ GET ALL EXAMS
  getExams() {
    return this.http.get<any[]>(`${this.base}/exams`, {
      headers: this.getHeaders()
    });
  }

  // ✅ GET SUBJECTS BASED ON EXAM ID
  getSubjectsByExam(examId: number) {
    return this.http.get<any[]>(`${this.base}/exams/${examId}/subjects`, {
      headers: this.getHeaders()
    });
  }

  // ✅ GET TEACHERS BASED ON SUBJECT ID
  getTeachersBySubject(subjectId: number) {
    return this.http.get<any[]>(
      `${this.base}/courses/subject/${subjectId}/teachers`,
      {
        headers: this.getHeaders()
      }
    );
  }
  // ✅ CREATE COURSE (FINAL API)
  createCourse(data: any) {
    return this.http.post(`${this.base}/courses`, data, {
      headers: this.getHeaders()
    });
  }
}