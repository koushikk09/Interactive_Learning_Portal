import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient } from '@angular/common/http';
import { ProfileService } from './profile.service';

interface ProfileResponse {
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

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css']
})
export class ProfileComponent implements OnInit {

  constructor(
    private http: HttpClient,
    private cdr: ChangeDetectorRef,
    private profileServices: ProfileService
  ) {}

  profile: ProfileResponse = {} as ProfileResponse;
  loading = true;

  // password modal
  showPasswordModal = false;
  currentPassword = '';
  newPassword = '';
  confirmPassword = '';
  passwordError = '';
  saveSuccess = false;

  avatarUrl: string | null = null;
  twoFAEnabled = false;

  ngOnInit() {

    const existing=this.profileServices.getProfile();

    if(existing){
      this.profile=existing;
      this.loading=false;
      return;
    }
    this.loadProfile();
  }

  // ================= LOAD PROFILE =================
  loadProfile() {
    const token = sessionStorage.getItem('token');

    this.http.get<ProfileResponse>(
      'http://localhost:8080/api/auth/me',
      {
        headers: {
          Authorization: `Bearer ${token}`
        }
      }
    ).subscribe({
      next: (res) => {
        console.log("PROFILE:", res);

        this.profile = res;
        this.loading = false;

        this.profileServices.setProfile(res);
        this.cdr.detectChanges(); // FIX UI NOT UPDATING
      },
      error: (err) => {
        console.error("PROFILE ERROR:", err);
        this.loading = false;

        this.cdr.detectChanges(); // SAFE UPDATE
      }
    });
  }

  // ================= ROLE CHECK =================
  get isStudent() {
    return this.profile?.role === 'STUDENT';
  }

  get isTeacher() {
    return this.profile?.role === 'TEACHER';
  }

  // ================= UI HELPERS =================
  get initials(): string {
    return this.profile?.fullName
      ? this.profile.fullName.charAt(0).toUpperCase()
      : '';
  }

  get roleColor(): string {
    return '#2563eb';
  }

  get teacherSubjectsLabel(): string {
    const subjects = this.profile?.subjects?.map(subject => subject?.trim()).filter(Boolean) ?? [];
    if (subjects.length > 0) {
      return subjects.join(', ');
    }

    const legacySubject = this.profile?.Subject?.trim();
    return legacySubject || this.profile?.subject?.trim() || 'Not assigned';
  }

  // ================= AVATAR =================
  onAvatarChange(event: Event) {
    const input = event.target as HTMLInputElement;
    if (!input.files?.length) return;

    const file = input.files[0];
    const reader = new FileReader();

    reader.onload = () => {
      this.avatarUrl = reader.result as string;
      this.cdr.detectChanges();
    };

    reader.readAsDataURL(file);
  }

  // ================= PASSWORD =================
  openPasswordModal() {
    this.passwordError = '';
    this.showPasswordModal = true;
  }

  closePasswordModal() {
    this.showPasswordModal = false;
    this.currentPassword = '';
    this.newPassword = '';
    this.confirmPassword = '';
    this.passwordError = '';
  }

  changePassword() {
    if (!this.currentPassword) {
      this.passwordError = 'Enter current password';
      return;
    }

    if (this.newPassword.length < 6) {
      this.passwordError = 'Minimum 6 characters required';
      return;
    }

    if (this.newPassword !== this.confirmPassword) {
      this.passwordError = 'Passwords do not match';
      return;
    }

    const token = sessionStorage.getItem('token');

    this.http.post(
      'http://localhost:8080/api/auth/change-password',
      {
        oldPassword: this.currentPassword,
        newPassword: this.newPassword,
        confirmPassword: this.confirmPassword
      },
      {
        headers: {
          Authorization: `Bearer ${token}`
        },
        responseType: 'text'
      }
    ).subscribe({
      next: (res: any) => {
        console.log("PASSWORD CHANGED:", res);

        this.closePasswordModal();
        this.saveSuccess = true;

        setTimeout(() => {
          this.saveSuccess = false;
          this.cdr.detectChanges();
        }, 3000);

        this.cdr.detectChanges();
      },
      error: (err) => {
        console.error(err);
        this.passwordError =
          err?.error?.message || 'Failed to change password';

        this.cdr.detectChanges();
      }
    });
  }
}
