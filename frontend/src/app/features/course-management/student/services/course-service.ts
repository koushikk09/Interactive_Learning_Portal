import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Course } from '../models/models/course';

@Injectable({
  providedIn: 'root'
})
export class CourseService {

  private baseUrl = 'http://localhost:8080/api/courses';

  constructor(private http: HttpClient) {}

  getAllCourses(): Observable<Course[]> {
    return this.http.get<Course[]>(this.baseUrl);
  }

  getCourses(examId: number, courseTypeId: number): Observable<Course[]> {
    return this.http.get<Course[]>(
      `${this.baseUrl}/exams/${examId}/course-types/${courseTypeId}`
    );
  }
}
