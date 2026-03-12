import { inject, Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Question } from '../models/question.model';
import { QuestionResponse } from '../models/question-response.model';


@Injectable({
  providedIn: 'root',
})
export class QuestionService {

  constructor(private http: HttpClient) { }

  private apiUrl = 'http://localhost:8080/api/teacher/questions';

  createQuestion(data: any) {
    const token = localStorage.getItem("token");

     console.log("Token retrieved from localStorage:", token);
    const headers = {
      Authorization: `Bearer ${token}`
    };

    this.http.post(
      "http://localhost:8080/api/questions",
      data,
      { headers }
    ).subscribe(res => {
      console.log(res);
    });

    return this.http.post(this.apiUrl, data, {
      headers: {
        Authorization: `Bearer ${token}`
      }
    });
  }


  getAllQuestions(): Observable<QuestionResponse[]> {
    return this.http.get<QuestionResponse[]>(this.apiUrl);
  }
  deleteQuestion(questionNumber: number) {
    return this.http.delete(
      `${this.apiUrl}/number/${questionNumber}`
    );
  }
  bulkUpload(formData: FormData): Observable<any> {
    console.log('Uploading bulk questions with form data:', formData);
    for (let pair of formData.entries()) {
  console.log(pair[0], pair[1]);
}
    return this.http.post(`${this.apiUrl}/upload-pdf`, formData);
  }

  getQuestionById(questionNumber: number): Observable<QuestionResponse> {
    return this.http.get<QuestionResponse>(`${this.apiUrl}/number/${questionNumber}`);
  }

  updateQuestion(questionNumber: number, payload: any) {
    return this.http.put(`${this.apiUrl}/number/${questionNumber}`, payload);
  }
}
