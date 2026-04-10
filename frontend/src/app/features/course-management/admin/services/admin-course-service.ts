import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Course } from '../models/admin-course';

@Injectable({
  providedIn: 'root'
})
export class AdminCourseService {

  private baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // ================= COURSES =================
  getCoursesByType(typeId: number): Observable<Course[]> {
    return this.http.get<Course[]>(`${this.baseUrl}/courses/course-types/${typeId}`);
  }

  createCourse(course: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/courses`, course);
  }

  updateCourse(course: any): Observable<any> {
    return this.http.put(`${this.baseUrl}/courses/${course.id}`, course);
  }

  deleteCourse(courseId: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/courses/${courseId}`, { responseType: 'text' });
  }

  // ================= EXAMS =================
  getExams(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/exams`);
  }

  // ================= SUBJECTS =================
  getSubjectsByExam(examId: number): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/exams/${examId}/subjects`);
  }

  // ================= TEACHERS =================
  getTeachersBySubject(subjectId: number): Observable<any[]> {
    return this.http.get<any[]>(
      `${this.baseUrl}/courses/subject/${subjectId}/teachers`
    );
  }
}