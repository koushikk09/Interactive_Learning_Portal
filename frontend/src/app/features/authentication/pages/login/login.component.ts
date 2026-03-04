import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../auth.service';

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

  showForgotModal = false;
  forgotEmail = '';
  forgotStep = 1;
  forgotError = '';

  constructor(
    private router: Router,
    private authService: AuthService
  ) {}

  togglePassword() {
    this.showPassword = !this.showPassword;
  }

  goToHome() {
    this.router.navigate(['/']);
  }

  goToRegister() {
    this.router.navigate(['/register/student']);
  }

  // ✅ FINAL LOGIN METHOD
  login() {

    console.log("LOGIN CLICKED");

    if (!this.email || !this.password) {
      alert("Please enter email and password");
      return;
    }

    this.authService.login({
      email: this.email,
      password: this.password
    }).subscribe({
      next: (response: any) => {

        console.log("BACKEND RESPONSE:", response);

        // ✅ Save JWT
        localStorage.setItem('token', response.token);

        // ✅ Save role
        localStorage.setItem('role', response.role);

        // ✅ Navigate based on role
        switch (response.role) {

          case 'STUDENT':
            this.router.navigate(['/student/dashboard']);
            break;

          case 'TEACHER':
            this.router.navigate(['/instructor/dashboard']);
            break;

          case 'ADMIN':
            this.router.navigate(['/admin/dashboard']);
            break;

          case 'PARENT':
            this.router.navigate(['/parent/dashboard']);
            break;

          default:
            this.router.navigate(['/login']);
        }
      },
      error: (err) => {
        console.error("LOGIN FAILED:", err);
        alert("Invalid email or password");
      }
    });
  }

  openForgotModal() {
    this.showForgotModal = true;
    this.forgotEmail = '';
    this.forgotStep = 1;
    this.forgotError = '';
  }

  closeForgotModal() {
    this.showForgotModal = false;
  }

  sendResetLink() {

    if (!this.forgotEmail) {
      this.forgotError = 'Please enter your email address.';
      return;
    }

    this.authService.forgotPassword(this.forgotEmail)
      .subscribe({
        next: () => {
          this.forgotStep = 2;
        },
        error: () => {
          this.forgotError = 'Failed to send reset link.';
        }
      });
  }
}
