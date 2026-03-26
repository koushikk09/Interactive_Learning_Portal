import { inject, Injectable, signal } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, tap ,of} from 'rxjs';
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
  deleteQuestion(questionnumber: number): Observable<any> {
    return this.http.delete(
      `${this.apiUrl}/number/${questionnumber}`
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

  getQuestionById(questionNumber: number): Observable<QuestionResponse> {
    return this.http.get<QuestionResponse>(`${this.apiUrl}/number/${questionNumber}`);
  }

  updateQuestion(questionNumber: number, payload: any) {
    return this.http.put(`${this.apiUrl}/number/${questionNumber}`, payload);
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


  getFilteredQuestions(subjectId: number, topicId: number, chapterId: number) {
  return this.http.get<QuestionResponse[]>(
    `http://localhost:8080/api/teacher/questions`,
    {
      params: {
        subjectId: subjectId,
        topicId: topicId,
        chapterId: chapterId
      }
    }
  );
}
}
