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

  private authOptions() {
    const token = sessionStorage.getItem('token');
    return {
      headers: new HttpHeaders(token ? { Authorization: `Bearer ${token}` } : {})
    };
  }

  createQuestion(data: any) {
  return this.http.post(
    this.apiUrl,
    data,
    this.authOptions()
  );

}

 questions = signal<QuestionResponse[]>([]);
  loaded = false;


loadQuestions() {

    if (this.loaded) return;

    this.http.get<QuestionResponse[]>(this.apiUrl, this.authOptions())
      .subscribe(data => {
        this.questions.set(data);
        this.loaded = true;
      });

  }

  getAllQuestions(): Observable<QuestionResponse[]> {

    if (this.questionsCache) {
      return of(this.questionsCache); // return cached data
    }

    return this.http.get<QuestionResponse[]>(this.apiUrl, this.authOptions()).pipe(
      tap(data => this.questionsCache = data)
    );
  }
  deleteQuestion(questionId: number): Observable<any> {
    return this.http.delete(
      `${this.apiUrl}/${questionId}`,
      this.authOptions()
    );
  }
  bulkUpload(formData: FormData): Observable<any> {
    console.log('Uploading bulk questions with form data:', formData);
    for (let pair of formData.entries()) {
  console.log(pair[0], pair[1]);
}
    return this.http.post(
      `${this.apiUrl}/upload-pdf`,
      formData,
      this.authOptions()
    );
  }

  getQuestionById(questionId: number): Observable<QuestionResponse> {
    return this.http.get<QuestionResponse>(`${this.apiUrl}/${questionId}`, this.authOptions());
  }

  updateQuestion(questionId: number, payload: any) {
    return this.http.put(`${this.apiUrl}/${questionId}`, payload, this.authOptions());
  }
  uploadImage(file: File) {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post<{ fileName: string; imageUrl: string }>(
      `${this.apiUrl}/upload-image`,
      formData,
      this.authOptions()
    );
  }




  getQuestionSummary() {
    return this.http.get(this.apiUrl + '/summary', this.authOptions());
  }

  getQuestionBanks() {
    return this.http.get<any[]>(this.apiUrl + '/banks', this.authOptions());
  }

  getGroupedQuestions() {
    return this.http.get<any[]>(this.apiUrl + '/grouped-by-subject', this.authOptions());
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
        },
        ...this.authOptions()
      }
    );
  }

  getQuestionPage(page = 0, size = 1000) {
    return this.http.get<any>(
      this.apiUrl,
      {
        params: {
          page,
          size,
          includeOptions: true
        },
        ...this.authOptions()
      }
    );
  }
}
