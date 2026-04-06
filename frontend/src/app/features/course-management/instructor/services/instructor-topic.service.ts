import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Topic } from '../models/topic.model';

@Injectable({ providedIn: 'root' })
export class TopicService {
  private baseUrl = 'http://localhost:8080/api/topics';

  constructor(private http: HttpClient) {}

  getTopics(subjectId: number) {
    return this.http.get<Topic[]>(`${this.baseUrl}/subject/${subjectId}`);
  }
getTopicById(topicId: number): Observable<Topic> {
    return this.http.get<Topic>(`${this.baseUrl}/${topicId}`);
  }
  createTopic(topic: Topic) {
    return this.http.post(`${this.baseUrl}`, topic);
  }

  updateTopic(id: number, topic: Topic) {
    return this.http.put(`${this.baseUrl}/${id}`, topic);
  }

  deleteTopic(id: number) {
    return this.http.delete(`${this.baseUrl}/${id}`);
  }
}