import { Component } from '@angular/core';
import { AuthService } from '../../../core/services/auth.service';

type Role = 'STUDENT' | 'TEACHER' | 'ADMIN';

@Component({
  selector: 'app-signup',
  templateUrl: './signup.component.html',
  styleUrls: ['./signup.component.css']
})
export class SignupComponent {

  selectedRole: Role = 'STUDENT';

  constructor(private authService: AuthService) {}

  formData: any = {
    fullName: '',
    email: '',
    password: '',
    confirmPassword: '',

    // student
    parentName: '',
    parentEmail: '',
    dateOfBirth: '',
    gradeLevel: '',

    // teacher
    qualification: '',
    specialization: '',
    experienceYears: 0,
    bio: ''
  };

  selectRole(role: Role) {
    this.selectedRole = role;
  }

  register() {

    if (this.formData.password !== this.formData.confirmPassword) {
      alert('Passwords do not match');
      return;
    }

    if (this.selectedRole === 'STUDENT') {
      this.authService.registerStudent(this.formData)
        .subscribe(() => alert('Student Registered'));
    }

    if (this.selectedRole === 'TEACHER') {
      this.authService.registerTeacher(this.formData)
        .subscribe(() => alert('Teacher Registered (Pending Approval)'));
    }

    if (this.selectedRole === 'ADMIN') {
      this.authService.registerAdmin(this.formData)
        .subscribe(() => alert('Admin Registered'));
    }
  }
}