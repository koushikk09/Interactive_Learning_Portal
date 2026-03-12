import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CourseType } from '../models/models/course-type';

@Injectable({
  providedIn: 'root'
})
export class CourseTypeService {

  private api = "http://localhost:8080/api/coursetypes";

  constructor(private http: HttpClient) {}

  getCourseTypes(): Observable<CourseType[]> {
    return this.http.get<CourseType[]>(this.api);
  }

}