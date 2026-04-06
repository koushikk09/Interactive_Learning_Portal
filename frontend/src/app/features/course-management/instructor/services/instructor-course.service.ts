import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Course } from '../../admin/models/admin-course';

@Injectable({ providedIn: 'root' })
export class CourseService {
  private baseUrl = 'http://localhost:8080/api/courses';

  constructor(private http: HttpClient) {}

  getCoursesByTeacher() {
    const teacherId = sessionStorage.getItem('teacherId');
    return this.http.get<Course[]>(`${this.baseUrl}/teacher/${teacherId}`);
  }
}
