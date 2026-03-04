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

  // TODO: Call your backend API to send reset email
  console.log('Sending reset link to:', this.forgotEmail);

  // In real implementation, your backend would:
  // 1. Generate a unique token (e.g., jwt or random string)
  // 2. Save it in database with expiry (15-30 minutes)
  // 3. Send email with link like:
  //    https://yourapp.com/reset-password?token=xyz123&email=user@gmail.com

  // For demo, simulate API call
  setTimeout(() => {
    // Show success step in modal
    this.forgotStep = 2;

    // Store email for the success message
    // (already using this.forgotEmail)
  }, 1000);
}
}
