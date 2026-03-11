import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Course } from '../models/models/course';

@Injectable({
  providedIn: 'root'
})
export class CourseService {

  private api = "http://localhost:8080/api/courses";

  constructor(private http: HttpClient) {}

  getCoursesByType(typeId:number):Observable<Course[]>{
    return this.http.get<Course[]>(`${this.api}/course-types/${typeId}`);
  }

}