import { Component, AfterViewInit, OnDestroy, ViewChild, ElementRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { GravityCanvasService } from '../../../../../services/gravity-canvas.service';

// ── Remove AuthService entirely for now ──
// Uncomment and fix the path below once your API is ready:
// import { AuthService } from '../../../../../auth.service';

@Component({
  selector: 'app-student-register',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './student-register.component.html',
  styleUrls: ['./student-register.component.css']
})
export class StudentRegisterComponent implements AfterViewInit, OnDestroy {

  @ViewChild('gravityCanvas') canvasRef!: ElementRef<HTMLCanvasElement>;
  @ViewChild('rightPanel')    panelRef!:  ElementRef<HTMLDivElement>;

  fullName    = '';
  email       = '';
  parentName  = '';
  parentEmail = '';
  dob         = '';
  grade       = '';
  emailTouched = false;
  emailSent    = false;

  constructor(
    private router: Router,
    private gravity: GravityCanvasService
  ) {}

  ngAfterViewInit() {
    this.gravity.init(this.canvasRef.nativeElement, this.panelRef.nativeElement);
  }

  ngOnDestroy() {
    this.gravity.destroy();
  }

  get emailValid() { return this.email.endsWith('@gmail.com'); }
  get emailError() { return this.emailTouched && this.email.length > 0 && !this.emailValid; }

  register() {
    this.emailTouched = true;
    if (!this.fullName.trim())    { alert('Please enter full name');         return; }
    if (!this.email.trim())       { alert('Please enter email address');     return; }
    if (!this.parentName.trim())  { alert('Please enter parent name');       return; }
    if (!this.parentEmail.trim()) { alert('Please enter parent email');      return; }
    if (!this.dob)                { alert('Please enter date of birth');     return; }
    if (!this.grade.trim())       { alert('Please enter grade level');       return; }
    if (!this.emailValid)         { alert('Email must end with @gmail.com'); return; }

    // ── Uncomment when API is ready ──
    /*
    const data = {
      fullName: this.fullName,
      email: this.email,
      parentName: this.parentName,
      parentEmail: this.parentEmail,
      dateOfBirth: this.dob,
      gradeLevel: this.grade
    };
    this.authService.registerStudent(data).subscribe({
      next: () => { this.emailSent = true; },
      error: (err) => alert('Registration failed: ' + (err.error?.message || 'Unknown error'))
    });
    */

    this.emailSent = true;
  }

  resend()   { alert('Verification email resent to ' + this.email); }
  goBack()   { this.router.navigate(['/register']); }
  goToHome() { this.router.navigate(['/home']); }
}
