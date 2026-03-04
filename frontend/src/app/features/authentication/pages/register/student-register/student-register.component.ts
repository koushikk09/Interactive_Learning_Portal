import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../auth.service';   // ✅ add this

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
    private authService: AuthService   // ✅ inject service
  ) {}

  get emailValid() { return this.email.endsWith('@gmail.com'); }
  get emailError() { return this.emailTouched && this.email.length > 0 && !this.emailValid; }

  register() {

    this.emailTouched = true;

    if (!this.fullName || !this.email || !this.parentName || !this.parentEmail || !this.dob || !this.grade) {
      alert('Please fill all fields');
      return;
    }

    if (!this.emailValid) {
      alert('Student email must end with @gmail.com');
      return;
    }

    const data = {
      fullName: this.fullName,
      email: this.email,
      parentName: this.parentName,
      parentEmail: this.parentEmail,
      dateOfBirth: this.dob,
      gradeLevel: this.grade
    };

    // ✅ CALL BACKEND API
    this.authService.registerStudent(data).subscribe({
      next: (res) => {
        console.log('Registration success', res);
        this.emailSent = true;   // show "check email" screen
      },
      error: (err) => {
        console.error(err);
        alert('Registration failed');
      }
    });
  }

  resend() {
    alert('Verification email resent to ' + this.email);
  }

  goBack()   { this.router.navigate(['/register']); }
  goToHome() { this.router.navigate(['/home']); }
}
