import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Subject } from '../models/models/subject';

@Injectable({ providedIn: 'root' })
export class SubjectService {

  private api = 'http://localhost:8080/api/courses/subjects';

  constructor(private http: HttpClient) {}

  getSubjects(courseId:number):Observable<Subject[]>{
    return this.http.get<Subject[]>(`${this.api}/${courseId}`);
  }

}