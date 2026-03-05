import { Component, AfterViewInit, OnDestroy, ViewChild, ElementRef } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { GravityCanvasService } from '../../../../../services/gravity-canvas.service';

@Component({
  selector: 'app-instructor-register',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './instructor-register.component.html',
  styleUrls: ['./instructor-register.component.css']
})
export class InstructorRegisterComponent implements AfterViewInit, OnDestroy {

  @ViewChild('gravityCanvas') canvasRef!: ElementRef<HTMLCanvasElement>;
  @ViewChild('rightPanel')    panelRef!:  ElementRef<HTMLDivElement>;

  name = '';
  email = '';
  qualification = '';
  specialization = '';
  experience = '';
  bio = '';
  emailTouched = false;
  emailSent = false;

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

  onRegister() {
    this.emailTouched = true;
    if (!this.name.trim())           { alert('Please enter your full name');       return; }
    if (!this.email.trim())          { alert('Please enter your email address');   return; }
    if (!this.qualification.trim())  { alert('Please enter your qualification');   return; }
    if (!this.specialization.trim()) { alert('Please enter your specialization');  return; }
    if (!this.emailValid)            { alert('Email must end with @gmail.com');    return; }
    this.emailSent = true;
  }

  resend()     { alert('Verification email resent to ' + this.email); }
  changeRole() { this.router.navigate(['/register']); }
  goToHome()   { this.router.navigate(['/home']); }
}
