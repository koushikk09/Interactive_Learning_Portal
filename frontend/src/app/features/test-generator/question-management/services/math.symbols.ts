import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { SymbolCategory } from '../models/symbol-catogory-model';

@Injectable({
  providedIn: 'root'
})
export class MathSymbolsService {

  private apiUrl = 'http://localhost:8080/api/teacher/questions/symbols';

  constructor(private http: HttpClient) {}

  getAllSymbols(): Observable<SymbolCategory[]> {
    return this.http.get<SymbolCategory[]>(this.apiUrl);
  }

}