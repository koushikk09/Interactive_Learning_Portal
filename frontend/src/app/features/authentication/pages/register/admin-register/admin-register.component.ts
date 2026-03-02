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
  password = '';

  showPasswordRules = false;
  emailTouched = false;
  emailSent = false;  // toggles check-email state

  constructor(private router: Router) {}

  get emailValid() { return this.email.endsWith('@gmail.com'); }
  get emailError() { return this.emailTouched && this.email.length > 0 && !this.emailValid; }

  get rules() {
    return {
      hasUpper:   /[A-Z]/.test(this.password),
      hasLower:   /[a-z]/.test(this.password),
      hasNumber:  /[0-9]/.test(this.password),
      hasSpecial: /[!@#$%^&*(),.?":{}|<>]/.test(this.password),
      hasLength:  this.password.length >= 8
    };
  }

  get passwordValid() {
    const r = this.rules;
    return r.hasUpper && r.hasLower && r.hasNumber && r.hasSpecial && r.hasLength;
  }

  register() {
    this.emailTouched = true;
    if (!this.fullName || !this.email || !this.password) {
      alert('Please fill all required fields');
      return;
    }
    if (!this.emailValid) {
      alert('Email must end with @gmail.com');
      return;
    }
    if (!this.passwordValid) {
      alert('Please follow all password rules');
      return;
    }
    // TODO: Call backend API to register and send verification email
    this.emailSent = true;
  }

  resend() {
    // TODO: Call backend resend API
    alert('Verification email resent to ' + this.email);
  }

  changeRole() { this.router.navigate(['/register']); }
  goToHome()   { this.router.navigate(['/home']); }
}
