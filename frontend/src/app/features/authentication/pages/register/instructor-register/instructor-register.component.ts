import { Component, AfterViewInit, OnDestroy, ViewChild, ElementRef } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { GravityCanvasService } from '../../../../../services/gravity-canvas.service';
import { AuthService } from '../../../auth.service';
import { ChangeDetectorRef } from '@angular/core';

@Component({
  selector: 'app-instructor-register',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './instructor-register.component.html',
  styleUrls: ['./instructor-register.component.css']
})
export class InstructorRegisterComponent implements AfterViewInit, OnDestroy {

  @ViewChild('gravityCanvas') canvasRef!: ElementRef<HTMLCanvasElement>;
  @ViewChild('rightPanel') panelRef!: ElementRef<HTMLDivElement>;

  name = '';
  email = '';
  qualification = '';
  specialization = '';
  experience = '';
  bio = '';
  registerError='';

  emailTouched = false;
  emailSent = false;

  constructor(
    private router: Router,
    private gravity: GravityCanvasService,
    private authService: AuthService,
    private cd:ChangeDetectorRef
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

  isSubmitting = false;
onRegister() {

  console.log("called");
  if (this.isSubmitting) return;   // stop double call

  this.isSubmitting = true;        

  this.emailTouched = true;

  if (!this.name.trim()) {
    alert('Please enter your full name');
    this.isSubmitting = false;
    return;
  }

  if (!this.email.trim()) {
    alert('Please enter your email address');
    this.isSubmitting = false;
    return;
  }

  if (!this.qualification.trim()) {
    alert('Please enter your qualification');
    this.isSubmitting = false;
    return;
  }

  if (!this.specialization.trim()) {
    alert('Please enter your specialization');
    this.isSubmitting = false;
    return;
  }

  if (!this.emailValid) {
    alert('Please enter valid email');
    this.isSubmitting = false;
    return;
  }

  const data = {
    fullName: this.name,
    email: this.email,
    qualification: this.qualification,
    specialization: this.specialization,
    experienceYears: this.experience,
    bio: this.bio
  };

  this.authService.registerInstructor(data).subscribe({

  next: (res: any) => {

  this.isSubmitting = false;
  this.registerError = '';
  this.emailSent = true;
  this.cd.detectChanges();
},

  error: (err) => {
    this.isSubmitting = false;
    console.log("ERROR RESPONSE:",err);
      this.emailSent=false;
      if(err.status===409 || err.status===403){
          this.registerError="Account already exists with this mail ,Please register throgh another mail.";
      }
      else if(err.status===400){
          this.registerError="Invalid details entered";
      }
      else if(err.status==0){
          this.registerError="Server not reachable";
      }
      else
          this.registerError="Something went wrong. Try again";

      this.name='';
      this.email='';
      this.qualification='';
      this.specialization='';
      this.experience='';
      this.bio='';
      this.emailTouched=false;
      this.cd.detectChanges();
      }

});
}
goToHome() {
  this.router.navigate(['/home']);
}
changeRole() {
  this.router.navigate(['/register']);
}
resend() {
   alert('Verification email resent to ' + this.email); }
}