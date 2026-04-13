import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Course } from '../models/models/course';

@Injectable({
  providedIn: 'root'
})
export class CourseService {

  private baseUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) {}

  // ✅ Get all courses
  getAllCourses(): Observable<Course[]> {
    return this.http.get<Course[]>(`${this.baseUrl}/courses`);
  }

  // ✅ Get courses by exam + course type
  getCourses(examId: number, courseTypeId: number): Observable<Course[]> {
    return this.http.get<Course[]>(
      `${this.baseUrl}/courses/exams/${examId}/course-types/${courseTypeId}`
    );
  }

  // ✅ Get courses by subject
  getCoursesBySubject(subjectId: number): Observable<Course[]> {
    return this.http.get<Course[]>(
      `${this.baseUrl}/courses/subjects/${subjectId}`
    );
  }

  // ✅ Get student subscribed courses
  getMyCourses(studentId: number): Observable<Course[]> {
    return this.http.get<Course[]>(
      `${this.baseUrl}/courses/my-courses/${studentId}`
    );
  }

  // ✅ Get combo course inner courses
  getComboCourses(comboId: number): Observable<Course[]> {
    return this.http.get<Course[]>(
      `${this.baseUrl}/combos/${comboId}/courses`
    );
  }
}