import { inject, Injectable, signal } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, of, tap } from 'rxjs';
import { Question } from '../models/question.model';
import { QuestionResponse } from '../models/question-response.model';


@Injectable({
  providedIn: 'root',
})
export class QuestionService {
    private questionsCache: QuestionResponse[] | null = null;


  constructor(private http: HttpClient) { }

  private apiUrl = 'http://localhost:8080/api/teacher/questions';

  createQuestion(data: any) {

  const token = sessionStorage.getItem("token");
  console.log("Token retrieved from sessionStorage:", token);

  return this.http.post(
    "http://localhost:8080/api/teacher/questions",
    data,
    {
      headers: {
        Authorization: `Bearer ${token}`
      }
    }
  );

}

 questions = signal<QuestionResponse[]>([]);
  loaded = false;


loadQuestions() {

    if (this.loaded) return;

    this.http.get<QuestionResponse[]>(this.apiUrl)
      .subscribe(data => {
        this.questions.set(data);
        this.loaded = true;
      });

  }

  getAllQuestions(): Observable<QuestionResponse[]> {

    if (this.questionsCache) {
      return of(this.questionsCache); // return cached data
    }

    return this.http.get<QuestionResponse[]>(this.apiUrl).pipe(
      tap(data => this.questionsCache = data)
    );
  }
  deleteQuestion(questionId: number): Observable<any> {
    return this.http.delete(
      `${this.apiUrl}/${questionId}`
    );
  }
  bulkUpload(formData: FormData): Observable<any> {
    console.log('Uploading bulk questions with form data:', formData);
    for (let pair of formData.entries()) {
  console.log(pair[0], pair[1]);
}
    const token = sessionStorage.getItem("token");
    return this.http.post(
      `${this.apiUrl}/upload-pdf`,
      formData,
      {
        headers: {
          Authorization: `Bearer ${token}`
        }
      }
    );
  }

  getQuestionById(questionId: number): Observable<QuestionResponse> {
    return this.http.get<QuestionResponse>(`${this.apiUrl}/${questionId}`);
  }

  updateQuestion(questionId: number, payload: any) {
    return this.http.put(`${this.apiUrl}/${questionId}`, payload);
  }
  uploadImage(file: File) {
    const formData = new FormData();
    formData.append('file', file);
    const token = sessionStorage.getItem("token");
    return this.http.post<{ fileName: string; imageUrl: string }>(
      `${this.apiUrl}/upload-image`,
      formData,
      {
        headers: {
          Authorization: `Bearer ${token}`
        }
      }
    );
  }




  getQuestionSummary() {
    const token = sessionStorage.getItem('token'); 

    const headers = new HttpHeaders({
      Authorization: `Bearer ${token}`
    });

    return this.http.get(this.apiUrl + '/summary', { headers });
  }

  getQuestionBanks() {
    return this.http.get<any[]>(this.apiUrl + '/banks');
  }

  getGroupedQuestions() {
    return this.http.get<any[]>(this.apiUrl + '/grouped-by-subject');
  }


  getFilteredQuestions(subjectId: number, topicId: number, chapterId: number) {
    return this.http.get<any>(
      `http://localhost:8080/api/teacher/questions`,
      {
        params: {
          subjectId: subjectId,
          topicId: topicId,
          chapterId: chapterId,
          page: 0,
          size: 1000,
          includeOptions: true
        }
      }
    );
  }
}
