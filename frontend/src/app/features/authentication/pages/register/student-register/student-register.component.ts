import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../auth.service';

@Component({
  selector: 'app-student-register',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './student-register.component.html',
  styleUrls: ['./student-register.component.css']
})
export class StudentRegisterComponent {

  fullName = '';
  email = '';
  parentName = '';
  parentEmail = '';
  dob = '';
  grade = '';

  emailTouched = false;
  emailSent = false;

  constructor(
    private router: Router,
    private authService: AuthService
  ) {
    console.log('StudentRegisterComponent loaded');
  }

  get emailValid() {
    console.log('Checking email valid:', this.email);
    return this.email.endsWith('@gmail.com');
  }

  get emailError() {
    return this.emailTouched && this.email.length > 0 && !this.emailValid;
  }

  register() {
    console.log('Register method called!'); // ← Check if this appears in console
    console.log('Form values:', {
      fullName: this.fullName,
      email: this.email,
      parentName: this.parentName,
      parentEmail: this.parentEmail,
      dob: this.dob,
      grade: this.grade
    });

    this.emailTouched = true;

    // Check required fields
    if (!this.fullName || !this.fullName.trim()) {
      alert('Please enter full name');
      return;
    }

    if (!this.email || !this.email.trim()) {
      alert('Please enter email address');
      return;
    }

    if (!this.parentName || !this.parentName.trim()) {
      alert('Please enter parent name');
      return;
    }

    if (!this.parentEmail || !this.parentEmail.trim()) {
      alert('Please enter parent email');
      return;
    }

    if (!this.dob) {
      alert('Please enter date of birth');
      return;
    }

    if (!this.grade || !this.grade.trim()) {
      alert('Please enter grade level');
      return;
    }

    // Validate email format
    if (!this.emailValid) {
      alert('Email must end with @gmail.com');
      return;
    }

    // If all validation passes, show email sent screen
    console.log('All validation passed, showing email sent screen');

    // For testing without API, just show the email screen
    this.emailSent = true;

    // Uncomment this when API is ready
    /*
    const data = {
      fullName: this.fullName,
      email: this.email,
      parentName: this.parentName,
      parentEmail: this.parentEmail,
      dateOfBirth: this.dob,
      gradeLevel: this.grade
    };

    this.authService.registerStudent(data).subscribe({
      next: (res) => {
        console.log('Registration success', res);
        this.emailSent = true;
      },
      error: (err) => {
        console.error('Registration failed:', err);
        alert('Registration failed: ' + (err.error?.message || 'Unknown error'));
      }
    });
    */
  }

  resend() {
    alert('Verification email resent to ' + this.email);
  }

  goBack() {
    console.log('Going back to role selection');
    this.router.navigate(['/register']);
  }

  goToHome() {
    console.log('Going to home');
    this.router.navigate(['/home']);
  }
}
