import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Course } from '../models/course.model';

@Injectable({
  providedIn: 'root'
})
export class CourseService {

  private baseUrl = 'http://localhost:8080/api/course-types';

  constructor(private http: HttpClient) {}

  getAllCourses(): Observable<Course[]> {
    return this.http.get<Course[]>(this.baseUrl);
  }
  getAllSubjects() {
  return this.http.get<any[]>('http://localhost:8080/api/subjects');
  
}
   getAllTopics() {
  return this.http.get<any[]>('http://localhost:8080/api/topics');
}
}