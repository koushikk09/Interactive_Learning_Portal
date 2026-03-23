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

  // GET courses by type
  getCoursesByType(typeId: number): Observable<Course[]> {
    return this.http.get<Course[]>(`${this.baseUrl}/course-types/${typeId}`);
  }

  // CREATE course
  createCourse(course: any): Observable<any> {
    return this.http.post(`${this.baseUrl}`, course);
  }

  //SUBJECT Name
  getSubjectsByExam(examId: number) {
    return this.http.get<any[]>(
      `http://localhost:8080/api/exams/${examId}/subjects`
    );
  }
}