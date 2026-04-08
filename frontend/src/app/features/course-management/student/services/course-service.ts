import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

import { Course } from '../models/models/course';
import { CourseGroup } from '../models/models/course-group';
import { CourseStructure } from '../models/models/course-structure';

@Injectable({
  providedIn: 'root'
})
export class CourseService {

  private baseUrl = 'http://localhost:8080/api/courses';
  private studentUrl = 'http://localhost:8080/api/students';

  constructor(private http: HttpClient) {}

  // 🔹 Existing
  getAllCourses(): Observable<Course[]> {
    return this.http.get<Course[]>(this.baseUrl);
  }

  getCourses(examId: number, courseTypeId: number): Observable<Course[]> {
    return this.http.get<Course[]>(
      `${this.baseUrl}/exams/${examId}/course-types/${courseTypeId}`
    );
  }

  // 🔹 NEW (My Courses Module)

  getCoursesBySubject(subjectId: number): Observable<Course[]> {
    return this.http.get<Course[]>(
      `${this.baseUrl}/subjects/${subjectId}`
    );
  }

  getCourseGroups(studentId: number): Observable<CourseGroup[]> {
    return this.http.get<CourseGroup[]>(
      `${this.studentUrl}/${studentId}/course-groups`
    );
  }

  getCourseStructure(courseId: number): Observable<CourseStructure> {
    return this.http.get<CourseStructure>(
      `${this.baseUrl}/${courseId}/structure`
    );
  }
}