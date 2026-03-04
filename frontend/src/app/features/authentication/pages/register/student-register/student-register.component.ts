import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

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
  emailSent = false; // toggles check-email state

  constructor(private router: Router) {}

  get emailValid() { return this.email.endsWith('@gmail.com'); }
  get emailError() { return this.emailTouched && this.email.length > 0 && !this.emailValid; }

  register() {
    this.emailTouched = true;

    // Check required fields
    if (!this.fullName || !this.fullName.trim()) {
      alert('Please enter student\'s full name');
      return;
    }

    if (!this.email || !this.email.trim()) {
      alert('Please enter student\'s email address');
      return;
    }

    if (!this.parentName || !this.parentName.trim()) {
      alert('Please enter parent\'s name');
      return;
    }

    if (!this.parentEmail || !this.parentEmail.trim()) {
      alert('Please enter parent\'s email address');
      return;
    }

    if (!this.dob) {
      alert('Please enter date of birth');
      return;
    }

    if (!this.grade) {
      alert('Please select grade');
      return;
    }

    // Validate email format
    if (!this.emailValid) {
      alert('Student email must end with @gmail.com');
      return;
    }

    // Validate parent email if you want to check format
    // You can add similar validation for parent email if needed

    // TODO: Call backend API to register and send verification email
    console.log('Student registration:', {
      fullName: this.fullName,
      email: this.email,
      parentName: this.parentName,
      parentEmail: this.parentEmail,
      dob: this.dob,
      grade: this.grade
    });

    this.emailSent = true;
  }

  resend() {
    // TODO: Call backend resend API
    alert('Verification email resent to ' + this.email);
  }

  goBack()   { this.router.navigate(['/register']); }
  goToHome() { this.router.navigate(['/home']); }
}


