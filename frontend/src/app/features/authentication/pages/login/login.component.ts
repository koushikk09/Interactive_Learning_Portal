import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {

  email = '';
  password = '';
  showPassword = false;
  roles = ['Student', 'Parent', 'Instructor', 'Admin'];
  selectedRole = 'Student';

  // Forgot password
  showForgotModal = false;
  forgotEmail = '';
  forgotStep = 1; // 1 = enter email, 2 = success
  forgotError = '';

  constructor(private router: Router) {}

  selectRole(role: string) { this.selectedRole = role; }
  togglePassword() { this.showPassword = !this.showPassword; }
  goToHome() { this.router.navigate(['/home']); }
  goToRegister() { this.router.navigate(['/register']); }

login() {
  if (!this.email || !this.email.endsWith('@gmail.com')) {
    alert('Please enter a valid @gmail.com email address.');
    return;
  }

  if (!this.password) {
    alert('Please enter your password.');
    return;
  }

  if (this.selectedRole === 'Student') {
    this.router.navigate(['/student/dashboard']);
  } else if (this.selectedRole === 'Instructor') {
    this.router.navigate(['/instructor/dashboard']);
  } else if (this.selectedRole === 'Admin') {
    this.router.navigate(['/admin/dashboard']);
  } else if (this.selectedRole === 'Parent') {
    this.router.navigate(['/parent/dashboard']); // ✅ typo fixed
  }
}
  openForgotModal() {
    this.showForgotModal = true;
    this.forgotEmail = '';
    this.forgotStep = 1;
    this.forgotError = '';
  }

  closeForgotModal() {
    this.showForgotModal = false;
    this.forgotEmail = '';
    this.forgotStep = 1;
    this.forgotError = '';
  }

  sendResetLink() {
    if (!this.forgotEmail) {
      this.forgotError = 'Please enter your email address.';
      return;
    }
    if (!this.forgotEmail.endsWith('@gmail.com')) {
      this.forgotError = 'Please enter a valid @gmail.com email.';
      return;
    }
    this.forgotError = '';
    // Simulate sending email (connect to backend later)
    this.forgotStep = 2;
  }
}
