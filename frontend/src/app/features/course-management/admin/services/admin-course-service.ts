import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Course } from '../models/admin-course';

@Injectable({
  providedIn: 'root'
})
export class AdminCourseService {

  private baseUrl = 'http://localhost:8080/api/courses';

  constructor(private http: HttpClient) { }

  // ================= GET =================
  getCoursesByType(typeId: number): Observable<Course[]> {
    return this.http.get<Course[]>(`${this.baseUrl}/course-types/${typeId}`);
  }

  getExams() {
  return this.http.get<any[]>('http://localhost:8080/api/exams');
}



  // ================= CREATE =================
  createCourse(course: any): Observable<any> {
    return this.http.post(`${this.baseUrl}`, course);
  }

  // ================= UPDATE (EDIT) =================
  updateCourse(course: any): Observable<any> {
    
    return this.http.put(`${this.baseUrl}/${course.id}`, course);
  }

  // ================= DELETE =================
  deleteCourse(courseId: number): Observable<any> {
    console.log('Sending delete request to:', `${this.baseUrl}/${courseId}`);
    return this.http.delete(`${this.baseUrl}/${courseId}`, { responseType: 'text' });
  }

  // ================= TEACHERS =================
  getTeachers(): Observable<any[]> {
    return this.http.get<any[]>(`${this.baseUrl}/teachers`);
  }

  // ================= SUBJECT =================
  getSubjectsByExam(examId: number) {
    return this.http.get<any[]>(
      `http://localhost:8080/api/exams/${examId}/subjects`
    );
  }
}