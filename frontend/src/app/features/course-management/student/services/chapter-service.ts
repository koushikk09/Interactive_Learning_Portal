import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Chapter } from '../models/models/chapter';

@Injectable({ providedIn:'root' })
export class ChapterService {

  private api='http://localhost:8080/api/chapters';

  constructor(private http:HttpClient){}

  getChapters(topicId:number):Observable<Chapter[]>{
    return this.http.get<Chapter[]>(`${this.api}?topicId=${topicId}`);
  }

}