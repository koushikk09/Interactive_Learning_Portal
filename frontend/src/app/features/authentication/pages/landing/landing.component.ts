import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-landing',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './landing.component.html',
  styleUrls: ['./landing.component.css']
})
export class LandingComponent {

  constructor(private router: Router) {}

  goToStudentRegister() {
    this.router.navigate(['/register/student']);
  }

  goToInstructorRegister() {
    this.router.navigate(['/register/instructor']);
  }

  goToAdminRegister() {
    this.router.navigate(['/register/admin']);
  }

  goToLogin() {
    this.router.navigate(['/login']);
  }
}
