import { Component, AfterViewInit, OnDestroy, ViewChild, ElementRef } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

import { GravityCanvasService } from '../../../../../services/gravity-canvas.service';
import { AuthService } from '../../../auth.service';

@Component({
  selector: 'app-admin-register',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-register.component.html',
  styleUrls: ['./admin-register.component.css']
})
export class AdminRegisterComponent implements AfterViewInit, OnDestroy {

  @ViewChild('gravityCanvas') canvasRef!: ElementRef<HTMLCanvasElement>;
  @ViewChild('rightPanel') panelRef!: ElementRef<HTMLDivElement>;

  fullName = '';
  email = '';

  emailTouched = false;
  emailSent = false;

  constructor(
    private router: Router,
    private gravity: GravityCanvasService,
    private authService: AuthService
  ) {}

  ngAfterViewInit() {
    this.gravity.init(this.canvasRef.nativeElement, this.panelRef.nativeElement);
  }

  ngOnDestroy() {
    this.gravity.destroy();
  }

  get emailValid() {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.email);
  }

  get emailError() {
    return this.emailTouched && this.email.length > 0 && !this.emailValid;
  }

  register() {

    this.emailTouched = true;

    if (!this.fullName.trim()) {
      alert('Please enter full name');
      return;
    }

    if (!this.email.trim()) {
      alert('Please enter email address');
      return;
    }

    if (!this.emailValid) {
      alert('Please enter a valid email address');
      return;
    }

    const data = {
      fullName: this.fullName,
      email: this.email
    };

    this.authService.registerAdmin(data).subscribe({

      next: () => {
        this.emailSent = true;
      },

      error: (err) => {
        alert('Registration failed: ' + (err.error?.message || 'Unknown error'));
      }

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
