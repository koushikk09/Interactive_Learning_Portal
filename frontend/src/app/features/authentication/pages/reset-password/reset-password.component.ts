import { Component } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { AuthService } from '../../auth.service';
import { ChangeDetectorRef } from '@angular/core';
import { AdminRegisterComponent } from "../register/admin-register/admin-register.component";

@Component({
  selector: 'app-reset-password',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './reset-password.component.html',
  styleUrls: ['./reset-password.component.css']
})
export class ResetPasswordComponent {

  token = '';
  email = '';

  newPassword = '';
  confirmPassword = '';

  passwordResetSuccess = false;

  showNewPassword = false;
  showConfirmPassword = false;
  showPasswordRules = false;

  passwordTouched = false;
  confirmTouched = false;

  passwordRules = {
    hasUpper: false,
    hasLower: false,
    hasNumber: false,
    hasSpecial: false,
    hasLength: false
  };

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService,
    private cd: ChangeDetectorRef
  ) 
  {
    this.token = this.route.snapshot.queryParamMap.get('token') || '';
    this.email = this.route.snapshot.queryParamMap.get('email') || '';
  }

  //  VALIDATIONS

  validatePassword() {

    this.passwordRules.hasUpper = /[A-Z]/.test(this.newPassword);
    this.passwordRules.hasLower = /[a-z]/.test(this.newPassword);
    this.passwordRules.hasNumber = /[0-9]/.test(this.newPassword);
    this.passwordRules.hasSpecial = /[^A-Za-z0-9]/.test(this.newPassword);
    this.passwordRules.hasLength = this.newPassword.length >= 8;

  }

  get isPasswordValid() {
    return Object.values(this.passwordRules).every(Boolean);
  }

  get passwordsMatch() {
    return this.newPassword === this.confirmPassword;
  }

  get canSubmit() {
    return this.isPasswordValid && this.passwordsMatch;
  }

  //  UI FUNCTIONS

  toggleNewPassword() {
    this.showNewPassword = !this.showNewPassword;
  }

  toggleConfirmPassword() {
    this.showConfirmPassword = !this.showConfirmPassword;
  }

  goToLogin() {
    this.router.navigate(['/login']);
  }

  goToHome() {
    this.router.navigate(['/home']);
  }

  //  RESET CALL

  reset() {

    if (!this.canSubmit) return;

    const data = {
      token: this.token,
      newPassword: this.newPassword,
      confirmPassword: this.confirmPassword
    };

    this.authService.resetPassword(data).subscribe({

      next: (res: any) => {

        console.log("RESET RESPONSE:", res);

        this.passwordResetSuccess = true;
        this.cd.detectChanges();
        setTimeout(() => {
        this.router.navigate(['/login']);
      }, 4000);

        //this.goToLogin();
      },

      error: (err) => {

        console.log("RESET ERROR:", err);

        alert(err?.error?.message || err?.error || "Reset failed");
        this.cd.detectChanges();
      }

    });

  }
}