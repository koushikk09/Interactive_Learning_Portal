
import { Component } from '@angular/core';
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


export class ResetPasswordComponent {

  token = '';
  newPassword = '';
  confirmPassword = '';

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private authService: AuthService
  ) {
    this.token = this.route.snapshot.queryParamMap.get('token') || '';
  }

  reset() {

  const data = {
    token: this.token,
    newPassword: this.newPassword,
    confirmPassword: this.confirmPassword
  };

  this.authService.resetPassword(data).subscribe({

    next: () => {

      alert("Password reset successful.\nRedirecting to login...");

      setTimeout(() => {
        this.router.navigate(['/login']);
      }, 1500);

    },

    error: (err) => {
      alert(err.error?.message || "Reset failed");
    }

  });

}

}

