import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Exam } from '../models/models/exam';

@Injectable({
  providedIn: 'root'
})
export class ExamService {

  api="http://localhost:8080/api/exams";

  constructor(private http:HttpClient){}

  getExams():Observable<Exam[]>{
    return this.http.get<Exam[]>(this.api);
  }

}