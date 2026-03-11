import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AuthService {  // This is a VALUE (class), not just a type

  private baseUrl = 'http://localhost:8080/api/auth';

  constructor(private http: HttpClient) {}

  login(data: { email: string; password: string }): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/login`, data);
  }

  registerStudent(data: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/register/student`, data,{
      responseType:'text'
    });
  }

  registerInstructor(data: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/register/teacher`, data,{
      responseType:'text'
    });
  }

  registerAdmin(data: any): Observable<any> {
    return this.http.post(`${this.baseUrl}/register/admin`, data);
  }

  forgotPassword(email: string): Observable<string> {
  return this.http.post(
    `${this.baseUrl}/forgot-password`,
    { email },
    { responseType: 'text' as const }   
  );
}

  resetPassword(data: any): Observable<any> {
    // console.log(data);
    return this.http.post(`${this.baseUrl}/reset-password`,
    data,
    {responseType: 'text' as const});
  }
}
