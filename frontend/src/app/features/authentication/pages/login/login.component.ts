import { Component, AfterViewInit, OnDestroy, ViewChild, ElementRef } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { GravityCanvasService } from '../../../../services/gravity-canvas.service';
import { ChangeDetectorRef } from '@angular/core';
import { AuthService } from '../../auth.service';
import { ProfileService } from '../../../dashboards/profile/profile.service'
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements AfterViewInit, OnDestroy {

  @ViewChild('gravityCanvas') canvasRef!: ElementRef<HTMLCanvasElement>;
  @ViewChild('rightPanel') panelRef!: ElementRef<HTMLDivElement>;

  email = '';
  password = '';
  showPassword = false;

  isSending = false;
  showForgotModal = false;
  forgotEmail = '';
  forgotStep = 1;
  forgotError = '';
  showPopup=false;
  loginError = '';

  constructor(
    private router: Router,
    private gravity: GravityCanvasService,
    private authService: AuthService,
    private cd: ChangeDetectorRef,
    private profileService: ProfileService,  // ← ADD
    private http: HttpClient  
  ) {}

  ngAfterViewInit() {
    this.gravity.init(this.canvasRef.nativeElement, this.panelRef.nativeElement);
  }

  ngOnDestroy() {
    this.gravity.destroy();
  }

  togglePassword() {
    this.showPassword = !this.showPassword;
  }

  goToHome() {
    this.router.navigate(['/']);
  }

  goToRegister() {
    this.router.navigate(['/register']);
  }

  // LOGIN 
  login() {
    sessionStorage.clear();
    this.loginError = '';

    if (!this.email || !this.password) {
      this.loginError = 'Please enter email and password';
      return;
    }

    this.authService.login({ email: this.email, password: this.password }).subscribe({

      next: (response: any) => {

        console.log("BACKEND RESPONSE:", response);
        sessionStorage.setItem("token",response.token);
        sessionStorage.setItem("role",response.role);
         this.http.get<any>('http://localhost:8080/api/auth/me', {
        headers: { Authorization: `Bearer ${response.token}` }
      }).subscribe(profile => {
        console.log("Profile",profile);
        this.profileService.setProfile(profile);
        sessionStorage.setItem("userId",profile.id);
         if (profile.studentId) {
          sessionStorage.setItem("studentId", profile.studentId);
        }

        if (profile.parentId) {
          sessionStorage.setItem("parentId", profile.parentId);
        }

        if (profile.teacherId) {
          sessionStorage.setItem("teacherId", profile.teacherId);
        }

        if (profile.adminId) {
          sessionStorage.setItem("adminId", profile.adminId);
        }

        this.redirectByRole(response.role);
      });

      },

      error: (err) => {
        console.log("LOGIN ERROR:", err);
        // if(err.status===409){
        //   this.showPopup=true;
        //   this.cd.detectChanges;
        //   return;
        // }
        this.loginError = err.error?.message || 'Invalid email or password';
        this.cd.detectChanges();
      }

    });
  }
    redirectByRole(role: string) {

    switch (role) {

      case 'STUDENT':
        this.router.navigate(['/student/dashboard']);
        break;

      case 'TEACHER':
        this.router.navigate(['/instructor/dashboard']);
        break;

      case 'ADMIN':
        this.router.navigate(['/admin/dashboard']);
        break;

      case 'PARENT':
        this.router.navigate(['/parent/dashboard']);
        break;

      default:
        this.router.navigate(['/login']);
    }
  }

  //FORCE LOGIN
  forceLogin(){
    this.authService.forceLogin({
      email:this.email,
      password:this.password
    }).subscribe((response:any)=>{
      sessionStorage.setItem("token",response.token);
      this.showPopup=false;
      this.redirectByRole(response.role);
    });
  }
  //FORGOT PASSWORD 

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

    this.isSending = true;
    this.forgotError = '';

    this.authService.forgotPassword(this.forgotEmail).subscribe({

      next: () => {
        console.log("RESET LINK SENT");
        this.isSending = false;
        this.forgotStep = 2;
        this.cd.detectChanges();
      },

      error: () => {
        this.isSending = false;
        this.forgotError = "This email is not registered. Please sign up.";
        this.cd.detectChanges();
      }

    });

  }

}