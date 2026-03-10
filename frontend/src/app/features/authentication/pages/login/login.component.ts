import { Component, AfterViewInit, OnDestroy, ViewChild, ElementRef } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { GravityCanvasService } from '../../../../services/gravity-canvas.service';
import { ChangeDetectorRef } from '@angular/core';
// ── Fix this path to match where your auth.service.ts actually lives ──
// Based on your folder structure it should be one of these:
// import { AuthService } from '../../../../auth.service';
import { AuthService } from '../../auth.service';
// Check in VS Code where auth.service.ts is and count the folders up from login/

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements AfterViewInit, OnDestroy {

  @ViewChild('gravityCanvas') canvasRef!: ElementRef<HTMLCanvasElement>;
  @ViewChild('rightPanel')    panelRef!:  ElementRef<HTMLDivElement>;

  email = '';
  password = '';
  showPassword = false;
  isSending = false;
  showForgotModal = false;
  forgotEmail = '';
  forgotStep = 1;
  forgotError = '';
  loginError='';

  constructor(
    private router: Router,
    private gravity: GravityCanvasService,
    private authService: AuthService,
      private cd: ChangeDetectorRef
  ) {}

  ngAfterViewInit() {
    this.gravity.init(this.canvasRef.nativeElement, this.panelRef.nativeElement);
  }

  ngOnDestroy() {
    this.gravity.destroy();
  }

  togglePassword() { this.showPassword = !this.showPassword; }
  goToHome()       { this.router.navigate(['/']); }
  goToRegister()   { this.router.navigate(['/register']); }

  login() {
    this.loginError='';
    if (!this.email || !this.password) {
      alert('Please enter email and password');
      return;
    }

    
    this.authService.login({ email: this.email, password: this.password }).subscribe({
      next: (response: any) => {


        console.log("BACKEND RESPONSE:", response);

        //  Save JWT
        localStorage.setItem('token', response.token);

        //  Save role
        localStorage.setItem('role', response.role);

        //  Navigate based on role
        
        if(response.redirect){
          this.router.navigate([response.redirect]);
        }
        else{
          this.router.navigate(['/login']);

        localStorage.setItem('token', response.token);
        localStorage.setItem('role', response.role);
        switch (response.role) {
          case 'STUDENT':  this.router.navigate(['/student/dashboard']);    break;
          case 'TEACHER':  this.router.navigate(['/instructor/dashboard']); break;
          case 'ADMIN':    this.router.navigate(['/admin/dashboard']);      break;
          case 'PARENT':   this.router.navigate(['/parent/dashboard']);     break;
          default:         this.router.navigate(['/login']);
        }
      }
    },
      error: (err) => {
        console.log("ERROR COMING",)
         this.loginError = err.error?.message || 'Incorrect password, please enter correct password';
         this.cd.detectChanges();
      }
    
    });
    
  }

  openForgotModal() {
    this.showForgotModal = true;
    this.forgotEmail = '';
    this.forgotStep = 1;
    this.forgotError = '';
  }

  closeForgotModal() {
    this.showForgotModal = false;
  }

  sendResetLink() {

  if (!this.forgotEmail || this.isSending) return;

  this.isSending = true;   //  LOCK BUTTON
  this.forgotError = '';

  this.authService.forgotPassword(this.forgotEmail).subscribe({

    next: () => {

      console.log("success");
      this.isSending = false;
        this.forgotStep = 2;
      console.log(this.forgotStep);
      this.cd.detectChanges();

    },

    error: () => {
      this.isSending=false;
      this.forgotError="This email is not registered. Please sign up.";
       this.cd.detectChanges();
    }

  });

}
}
