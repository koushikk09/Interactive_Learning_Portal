import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class CustomTestsService {

private apiUrl = 'http://localhost:8080/api/student/tests/custom';

  constructor(private http: HttpClient) {}

  createCustomTest(payload: any): Observable<any> {
    return this.http.post(this.apiUrl, payload);
  }

}