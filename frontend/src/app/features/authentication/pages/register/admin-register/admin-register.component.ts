import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-admin-register',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-register.component.html',
  styleUrls: ['./admin-register.component.css']
})
export class AdminRegisterComponent {

  fullName = '';
  email = '';
  emailTouched = false;
  emailSent = false;

  constructor(private router: Router) {}

  get emailValid() {
    return this.email.endsWith('@gmail.com');
  }

  get emailError() {
    return this.emailTouched && this.email.length > 0 && !this.emailValid;
  }

  register() {
    this.emailTouched = true;

    // Check for full name
    if (!this.fullName || !this.fullName.trim()) {
      alert('Please enter your full name');
      return;
    }

    // Check for email
    if (!this.email || !this.email.trim()) {
      alert('Please enter your email address');
      return;
    }

    // Validate email format
    if (!this.emailValid) {
      alert('Email must end with @gmail.com');
      return;
    }

    // If you want to navigate to email-verified component instead of showing the inline email sent UI
    // Uncomment the line below and remove this.emailSent = true

    // this.router.navigate(['/email-verified'], {
    //   queryParams: { email: this.email }
    // });

    // For now, this shows your inline email sent UI
    this.emailSent = true;

    // Optional: Log the registration data
    console.log('Admin registration attempted:', {
      fullName: this.fullName,
      email: this.email
    });
  }

  resend() {
    alert('Verification email resent to ' + this.email);
  }

  changeRole() {
    this.router.navigate(['/register']);
  }

  goToHome() {
    this.router.navigate(['/home']);
  }
}
