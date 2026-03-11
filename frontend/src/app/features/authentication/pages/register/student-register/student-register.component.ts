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

        this.fullName='';
        this.email='';
        this.parentName='';
        this.parentEmail='';
        this.dob='';
        this.grade='';
        this.emailTouched=false;
        this.cd.detectChanges();
      }
    });


    // this.emailSent = true;
  }

  resend()   { alert('Verification email resent to ' + this.email); }
  goBack()   { this.router.navigate(['/register']); }
  goToHome() { this.router.navigate(['/home']); }
}
