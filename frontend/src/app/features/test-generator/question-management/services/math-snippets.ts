import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { SnippetCategory } from '../models/snippet-category.model'

@Injectable({
  providedIn: 'root',
})
export class MathSnippets {
  
  private apiUrl = 'http://localhost:8080/api/teacher/questions/latex-snippets';

  constructor(private http: HttpClient) {}

  getAllSnippets(): Observable<SnippetCategory[]> {
    return this.http.get<SnippetCategory[]>(this.apiUrl);
  }
}
