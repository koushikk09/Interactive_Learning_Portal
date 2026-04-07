// profile.service.ts
import { Injectable } from '@angular/core';
import { BehaviorSubject } from 'rxjs';

export interface ProfileResponse {
  id: number;
  fullName: string;
  email: string;
  role: string;
  profileImageUrl?: string;
  parentName?: string;
  parentEmail?: string;
  gradeLevel?: string;
  qualification?: string;
  subjects?: string[];
  subject?: string;
  Subject?: string;
  experienceYears?: number;
  bio?: string;
}

@Injectable({ providedIn: 'root' })
export class ProfileService {

  private profileSubject = new BehaviorSubject<ProfileResponse | null>(null);
  profile$ = this.profileSubject.asObservable();

  setProfile(profile: ProfileResponse) {
    this.profileSubject.next(profile);
  }

  getProfile(): ProfileResponse | null {
    return this.profileSubject.getValue();
  }

  clearProfile() {
    this.profileSubject.next(null);
       sessionStorage.removeItem('profile');
  }
}
