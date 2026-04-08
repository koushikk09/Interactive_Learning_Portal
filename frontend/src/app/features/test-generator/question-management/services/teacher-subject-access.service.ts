import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { catchError, map, Observable, of, shareReplay, tap } from 'rxjs';
import { ProfileService } from '../../../dashboards/profile/profile.service';

@Injectable({
  providedIn: 'root'
})
export class TeacherSubjectAccessService {
  private http = inject(HttpClient);
  private profileService = inject(ProfileService);
  private assignedSubjectNames$?: Observable<string[]>;

  getAssignedSubjectNames(): Observable<string[]> {
    const cachedProfile = this.profileService.getProfile();
    if (cachedProfile) {
      return of(this.extractSubjectNames(cachedProfile));
    }

    if (!this.assignedSubjectNames$) {
      const token = sessionStorage.getItem('token');
      this.assignedSubjectNames$ = this.http.get<any>('http://localhost:8080/api/auth/me', {
        headers: token ? { Authorization: `Bearer ${token}` } : {}
      }).pipe(
        tap((profile: any) => this.profileService.setProfile(profile)),
        map((profile: any) => this.extractSubjectNames(profile)),
        catchError(() => of<string[]>([])),
        shareReplay({ bufferSize: 1, refCount: false })
      ) as Observable<string[]>;
    }

    return this.assignedSubjectNames$;
  }

  private extractSubjectNames(profile: any): string[] {
    const rawSubjects = Array.isArray(profile?.subjects) ? profile.subjects : [];
    const normalized = rawSubjects
      .map((subject: unknown) => String(subject ?? '').trim())
      .filter((subject: string) => Boolean(subject));

    if (normalized.length > 0) {
      return normalized;
    }

    const fallback = String(profile?.subject ?? profile?.Subject ?? '').trim();
    return fallback ? [fallback] : [];
  }
}
