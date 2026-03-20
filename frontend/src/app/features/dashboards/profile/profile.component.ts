import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ThemeService } from '../dashboard-student/theme.service';

interface ProfileData {
  fullName: string; lastName: string; email: string;
  dob: string; location: string; bio: string; initials: string;
  institution?: string; grade?: string; studentId?: string; enrollmentDate?: string;
  enrolled?: number; progress?: number;
  childName?: string; childClass?: string; childSchool?: string; childRollNo?: string;
  children?: number; activePlans?: number;
  department?: string; specialization?: string; employeeId?: string; joinDate?: string;
  totalStudents?: number; totalCourses?: number;
  adminDept?: string; accessLevel?: string; adminId?: string; adminSince?: string;
  usersManaged?: number;
}

const DEFAULTS: Record<string, ProfileData> = {
  student: {
    fullName: 'Alex', lastName: 'Kumar', email: 'alex.kumar@example.com',
    dob: '2000-06-15', location: 'Hyderabad, India',
    bio: 'Passionate learner exploring new technologies and skills.',
    initials: 'AK', institution: 'University of Technology', grade: '12th Grade',
    studentId: 'STU2024001', enrollmentDate: '2024-01-15', enrolled: 6, progress: 84,
  },
  parent: {
    fullName: 'Alex', lastName: 'Kumar', email: 'alex.kumar@example.com',
    dob: '1985-03-22', location: 'Hyderabad, India',
    bio: "Dedicated parent supporting my child's academic journey.",
    initials: 'AK', childName: 'Rahul Kumar', childClass: 'Class 12 - Science',
    childSchool: 'DPS Hyderabad', childRollNo: '12-A-045', children: 1, activePlans: 2,
  },
  instructor: {
    fullName: 'Alex', lastName: 'Kumar', email: 'alex.kumar@example.com',
    dob: '1988-09-10', location: 'Hyderabad, India',
    bio: 'Experienced educator with a passion for mathematics and sciences.',
    initials: 'AK', department: 'Mathematics',
    specialization: 'Advanced Calculus & Linear Algebra',
    employeeId: 'TCH2022045', joinDate: '2022-07-01', totalStudents: 579, totalCourses: 3,
  },
  admin: {
    fullName: 'Alex', lastName: 'Kumar', email: 'alex.kumar@example.com',
    dob: '1982-11-05', location: 'Hyderabad, India',
    bio: 'Platform administrator ensuring smooth operations for all users.',
    initials: 'AK', adminDept: 'Platform Operations', accessLevel: 'Super Admin',
    adminId: 'ADM2021001', adminSince: '2021-01-01', usersManaged: 3212,
  },
};

@Component({
  selector: 'app-profile',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './profile.component.html',
  styleUrls: ['./profile.component.css']
})
export class ProfileComponent implements OnInit {

  constructor(private router: Router, public themeService: ThemeService) {}

  get darkMode() { return this.themeService.darkMode; }

  role: 'student' | 'parent' | 'instructor' | 'admin' = 'student';
  editMode = false;
  showPasswordModal = false;
  twoFAEnabled = false;
  saveSuccess = false;
  profile!: ProfileData;
  editProfile!: ProfileData;
  currentPassword = ''; newPassword = ''; confirmPassword = ''; passwordError = '';

  // ── Avatar photo ──
  avatarUrl: string | null = null;

  onAvatarChange(event: Event) {
    const input = event.target as HTMLInputElement;
    if (!input.files?.length) return;
    const file = input.files[0];
    const reader = new FileReader();
    reader.onload = () => { this.avatarUrl = reader.result as string; };
    reader.readAsDataURL(file);
  }

  showAvatarModal = false;
openAvatarModal() { if (this.avatarUrl) this.showAvatarModal = true; }
closeAvatarModal() { this.showAvatarModal = false; }

  ngOnInit() {
    const url = this.router.url;
    if (url.includes('/student/'))         this.role = 'student';
    else if (url.includes('/parent/'))     this.role = 'parent';
    else if (url.includes('/instructor/')) this.role = 'instructor';
    else if (url.includes('/admin/'))      this.role = 'admin';
    this.profile = { ...DEFAULTS[this.role] };
  }

  get roleLabel(): string {
    return { student:'Student', parent:'Parent', instructor:'Teacher', admin:'Admin' }[this.role];
  }

  get roleColor(): string {
    return { student:'#3b82f6', parent:'#2563eb', instructor:'#2563eb', admin:'#2563eb' }[this.role];
  }

  get statA(): { label: string; value: string | number } {
    return {
      student:    { label:'Enrolled',      value: this.profile.enrolled ?? 0 },
      parent:     { label:'Children',       value: this.profile.children ?? 0 },
      instructor: { label:'Total Students', value: this.profile.totalStudents ?? 0 },
      admin:      { label:'Users Managed',  value: this.profile.usersManaged ?? 0 },
    }[this.role];
  }

  get statB(): { label: string; value: string | number } {
    return {
      student:    { label:'Progress',     value: (this.profile.progress ?? 0) + '%' },
      parent:     { label:'Active Plans', value: this.profile.activePlans ?? 0 },
      instructor: { label:'Courses',      value: this.profile.totalCourses ?? 0 },
      admin:      { label:'Access Level', value: this.profile.accessLevel ?? 'Admin' },
    }[this.role];
  }

  startEdit()  { this.editProfile = { ...this.profile }; this.editMode = true; }
  cancelEdit() { this.editMode = false; }

  saveEdit() {
    this.editProfile.initials =
      (this.editProfile.fullName?.[0] ?? '') + (this.editProfile.lastName?.[0] ?? '');
    this.profile = { ...this.editProfile };
    this.editMode = false;
    this.saveSuccess = true;
    setTimeout(() => this.saveSuccess = false, 3000);
  }

  openPasswordModal()  { this.passwordError = ''; this.showPasswordModal = true; }
  closePasswordModal() {
    this.showPasswordModal = false;
    this.currentPassword = ''; this.newPassword = ''; this.confirmPassword = ''; this.passwordError = '';
  }

  savePassword() {
    if (!this.currentPassword) { this.passwordError = 'Please enter your current password.'; return; }
    if (this.newPassword.length < 6) { this.passwordError = 'New password must be at least 6 characters.'; return; }
    if (this.newPassword !== this.confirmPassword) { this.passwordError = 'Passwords do not match.'; return; }
    this.closePasswordModal();
    this.saveSuccess = true;
    setTimeout(() => this.saveSuccess = false, 3000);
  }

  toggleTwoFA() { this.twoFAEnabled = !this.twoFAEnabled; }
  goBack()      { this.router.navigate([`/${this.role}/dashboard`]); }
}
