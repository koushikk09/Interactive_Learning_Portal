import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reset-password.component.html',
  styleUrls: ['./reset-password.component.css']
})
export class ResetPasswordComponent implements OnInit {

  newPassword = '';
  confirmPassword = '';
  token = '';
  email = '';

  // Validation states
  passwordTouched = false;
  confirmTouched = false;
  showPasswordRules = true;
  passwordResetSuccess = false;

  // Password visibility
  showNewPassword = false;
  showConfirmPassword = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router
  ) {}

  ngOnInit() {
    // Get token and email from URL query params
    this.route.queryParams.subscribe(params => {
      this.token = params['token'] || '';
      this.email = params['email'] || '';

      // If no token/email, redirect to login
      if (!this.token || !this.email) {
        this.router.navigate(['/login']);
      }
    });
  }

  // Password validation rules
  get passwordRules() {
    return {
      hasUpper: /[A-Z]/.test(this.newPassword),
      hasLower: /[a-z]/.test(this.newPassword),
      hasNumber: /[0-9]/.test(this.newPassword),
      hasSpecial: /[!@#$%^&*(),.?":{}|<>]/.test(this.newPassword),
      hasLength: this.newPassword.length >= 8
    };
  }

  get isPasswordValid(): boolean {
    const rules = this.passwordRules;
    return rules.hasUpper && rules.hasLower && rules.hasNumber &&
           rules.hasSpecial && rules.hasLength;
  }

  get passwordsMatch(): boolean {
    return this.newPassword === this.confirmPassword && this.confirmPassword.length > 0;
  }

  get canSubmit(): boolean {
    return this.isPasswordValid && this.passwordsMatch;
  }

  toggleNewPassword() {
    this.showNewPassword = !this.showNewPassword;
  }

  toggleConfirmPassword() {
    this.showConfirmPassword = !this.showConfirmPassword;
  }

  onSubmit() {
    this.passwordTouched = true;
    this.confirmTouched = true;

    if (!this.canSubmit) {
      return;
    }

    // TODO: Call backend API to reset password
    console.log('Password reset for:', this.email);
    console.log('New password:', this.newPassword);
    console.log('Token:', this.token);

    // Simulate API call
    setTimeout(() => {
      this.passwordResetSuccess = true;
    }, 1000);
  }

  goToLogin() {
    this.router.navigate(['/login']);
  }

  goToHome() {
    this.router.navigate(['/home']);
  }
}
