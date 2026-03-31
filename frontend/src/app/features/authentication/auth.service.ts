import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { JwtHelperService } from '@auth0/angular-jwt';

@Injectable({
  providedIn: 'root'
})
export class AuthService {  

  private baseUrl = 'http://localhost:8080/api/auth';
  private jwtHelper = new JwtHelperService();

  constructor(private http: HttpClient) {}
  getUserId(): number | null {
  const token = sessionStorage.getItem('token');

  if (!token) return null;

  const decoded = this.jwtHelper.decodeToken(token);

  return decoded?.sub ? Number(decoded.sub) : null;   
}

getUserRole(): string | null {
  const token = sessionStorage.getItem('token');

  if (!token) return null;

  const decoded = this.jwtHelper.decodeToken(token);

  return decoded?.role || null;  
}

  login(data: { email: string; password: string }): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/login`, data,{withCredentials:true});
  }

  forceLogin(data: { email: string; password: string }): Observable<any> {
    return this.http.post<any>(`${this.baseUrl}/force-login`, data,{withCredentials:true});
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
  resendVerification(email: string) {
  return this.http.post(
    `http://localhost:8080/api/auth/resend-verification?email=${email}`,
    {}
  );
}
}
