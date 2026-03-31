import { Component, AfterViewInit, OnDestroy, ViewChild, ElementRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { GravityCanvasService } from '../../../../../services/gravity-canvas.service';
import { ChangeDetectorRef } from '@angular/core';

 import { AuthService } from '../../../auth.service';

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
  registerError='';
  isResending=false;

  constructor(
    private router: Router,
    private gravity: GravityCanvasService,
    private authService :AuthService,
    private cd: ChangeDetectorRef
  ) {}

  ngAfterViewInit() {
    this.gravity.init(this.canvasRef.nativeElement, this.panelRef.nativeElement);
  }

  ngOnDestroy() {
    this.gravity.destroy();
  }

  get emailValid() { return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(this.email); }
  get emailError() { return this.emailTouched && this.email.length > 0 && !this.emailValid; }

  register() {
    this.registerError='';
    this.emailTouched = true;
    if (!this.fullName.trim())    { alert('Please enter full name');         return; }
    if (!this.email.trim())       { alert('Please enter email address');     return; }
    if (!this.parentName.trim())  { alert('Please enter parent name');       return; }
    if (!this.parentEmail.trim()) { alert('Please enter parent email');      return; }
    if (!this.dob)                { alert('Please enter date of birth');     return; }
    if (!this.grade.trim())       { alert('Please enter grade level');       return; }
    if (!this.emailValid) { alert('Please enter a valid email address'); return; }


    const data = {
      fullName: this.fullName,
      email: this.email,
      parentName: this.parentName,
      parentEmail: this.parentEmail,
      dateOfBirth: this.dob,
      gradeLevel: this.grade
    };
    this.authService.registerStudent(data).subscribe({

      next: (res:any) => { 
      this.emailSent = true;
      this.registerError='';
      this.cd.detectChanges();
     },
      error: (err) => {
        console.log("ERROR RESPONSE:",err);
        this.emailSent=false;
        if(err.error=="ACCOUNT_EXISTS"){
          this.registerError="Account already exists .Please login.";
        }
        else if(err.error=="EMAIL_NOT_VERIFIED"){
          this.registerError="Verification email resent. Please check your inbox.";
          this.emailSent=true;
        }
        else if(err.status==400){
          this.registerError="Invalid details entered";
        }
        this.cd.detectChanges();
      }
    });


    // this.emailSent = true;
  }

  resend() {
    if(this.isResending) return;
    this.isResending=true;
  this.authService.resendVerification(this.email).subscribe({
    next: () => {
      alert("Verification email sent again!");
      this.isResending=false;
    },
    error: (err) => {
      console.log("RESEND ERROR:", err);
      alert(err.error?.message || "Failed to resend email");
      this.isResending=false;
    }
  });
}
  goBack()   { this.router.navigate(['/register']); }
  goToHome() { this.router.navigate(['/home']); }
}
