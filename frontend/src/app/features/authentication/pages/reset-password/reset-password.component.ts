import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../auth.service';

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reset-password.component.html',
  styleUrls: ['./reset-password.component.css']
})
export class ResetPasswordComponent implements OnInit {

  token = '';
  email = '';
  newPassword = '';
  confirmPassword = '';

  // UI States
  passwordResetSuccess = false;
  showPasswordRules = false;
  passwordTouched = false;
  confirmTouched = false;

  // Password visibility
  showNewPassword = false;
  showConfirmPassword = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService
  ) {}

  ngOnInit() {
    this.token = this.route.snapshot.queryParamMap.get('token') || '';
    this.email = this.route.snapshot.queryParamMap.get('email') || '';

    // If no token, redirect to login
    if (!this.token) {
      this.router.navigate(['/login']);
    }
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

  validatePassword() {
    // This method is called on input to update validation state
  }

  toggleNewPassword() {
    this.showNewPassword = !this.showNewPassword;
  }

  toggleConfirmPassword() {
    this.showConfirmPassword = !this.showConfirmPassword;
  }

  reset() {
    this.passwordTouched = true;
    this.confirmTouched = true;

    if (!this.canSubmit) {
      return;
    }

    const data = {
      token: this.token,
      newPassword: this.newPassword,
      confirmPassword: this.confirmPassword
    };

    this.authService.resetPassword(data).subscribe({
      next: () => {
        this.passwordResetSuccess = true;

        setTimeout(() => {
          this.router.navigate(['/login']);
        }, 2000);
      },
      error: (err) => {
        alert(err.error?.message || "Reset failed. Please try again.");
      }
    });
  }

  goToLogin() {
    this.router.navigate(['/login']);
  }

  goToHome() {
    this.router.navigate(['/home']);
  }
}
