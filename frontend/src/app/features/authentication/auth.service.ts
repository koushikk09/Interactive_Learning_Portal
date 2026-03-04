import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private baseUrl = 'http://localhost:8080/api/auth';

   constructor(private http: HttpClient) {}

  login(data: { email: string; password: string }) {
    return this.http.post<any>(`${this.baseUrl}/login`, data);
  }

  registerStudent(data: any) {
    return this.http.post(`${this.baseUrl}/register/student`, data);
  }

  registerInstructor(data: any) {
    return this.http.post(`${this.baseUrl}/register/teacher`, data);
  }

  registerAdmin(data: any) {
    return this.http.post(`${this.baseUrl}/register/admin`, data);
  }

  forgotPassword(email: string) {
    return this.http.post(`${this.baseUrl}/forgot-password`, { email });
  }

  resetPassword(data: any) {
    return this.http.post(`${this.baseUrl}/reset-password`, data);
  }

 
  
}