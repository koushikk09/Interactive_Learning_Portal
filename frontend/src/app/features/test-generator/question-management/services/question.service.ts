import { inject,Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Question } from '../models/question.model';  

@Injectable({
  providedIn: 'root',
})
export class QuestionService {

  constructor(private http: HttpClient) {}

  private apiUrl = 'http://localhost:8080/api/questions';

  createQuestion(question:Question): Observable<Question> {
    console.log('Creating question:', question);
    return this.http.post<Question>(this.apiUrl, question);
  }
  deleteQuestion(id: number) {
  return this.http.delete(`/api/questions/${id}`);
  }
  bulkUpload(formData: FormData): Observable<any> {
    return this.http.post(`${this.apiUrl}/bulk-upload`, formData);
  }
}
