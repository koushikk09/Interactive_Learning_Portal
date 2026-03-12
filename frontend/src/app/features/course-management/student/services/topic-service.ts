import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Topic } from '../models/models/topic';

@Injectable({ providedIn: 'root' })
export class TopicService {

  private api='http://localhost:8080/api/topics';

  constructor(private http:HttpClient){}

  getTopics(subjectId:number):Observable<Topic[]>{
    return this.http.get<Topic[]>(`${this.api}?subjectId=${subjectId}`);
  }

}