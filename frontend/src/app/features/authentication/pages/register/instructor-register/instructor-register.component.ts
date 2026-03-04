import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-instructor-register',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './instructor-register.component.html',
  styleUrls: ['./instructor-register.component.css']
})
export class InstructorRegisterComponent {

  name = '';
  email = '';
  qualification = '';
  specialization = '';
  experience = '';
  bio = '';

  emailTouched = false;
  emailSent = false; // toggles check-email state

  constructor(private router: Router) {}

  get emailValid() { return this.email.endsWith('@gmail.com'); }
  get emailError() { return this.emailTouched && this.email.length > 0 && !this.emailValid; }

  onRegister() {
    this.emailTouched = true;

    // Check required fields
    if (!this.name || !this.name.trim()) {
      alert('Please enter your full name');
      return;
    }

    if (!this.email || !this.email.trim()) {
      alert('Please enter your email address');
      return;
    }

    if (!this.qualification || !this.qualification.trim()) {
      alert('Please enter your qualification');
      return;
    }

    if (!this.specialization || !this.specialization.trim()) {
      alert('Please enter your specialization');
      return;
    }

    // Validate email format
    if (!this.emailValid) {
      alert('Email must end with @gmail.com');
      return;
    }

    // TODO: Call backend API to register and send verification email
    console.log('Instructor registration:', {
      name: this.name,
      email: this.email,
      qualification: this.qualification,
      specialization: this.specialization,
      experience: this.experience,
      bio: this.bio
    });

    this.emailSent = true;
  }

  resend() {
    // TODO: Call backend resend API
    alert('Verification email resent to ' + this.email);
  }

  changeRole() { this.router.navigate(['/register']); }
  goToHome()   { this.router.navigate(['/home']); }
}
