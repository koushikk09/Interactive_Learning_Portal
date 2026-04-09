import { Injectable } from '@angular/core';
import { Observable, of } from 'rxjs';

import { Topic } from '../models/models/topic';

@Injectable({
  providedIn: 'root'
})
export class TopicService {

  private baseUrl = 'http://localhost:8080/api/topics';

  constructor() {}

  getTopicsBySubject(subjectId: number): Observable<Topic[]> {

    // return this.http.get<Topic[]>(`${this.baseUrl}/subject/${subjectId}`);

    const data: Topic[] = [
      { id: 1, name: 'Kinematics',  subjectId },
      { id: 2, name: 'Dynamics',  subjectId },
      { id: 3, name: 'Thermodynamics', subjectId }
    ];

    return of(data);
  }
}