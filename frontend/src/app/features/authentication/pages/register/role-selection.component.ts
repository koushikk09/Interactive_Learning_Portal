import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';

@Component({
  selector: 'app-role-selection',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './role-selection.component.html',
  styleUrls: ['./role-selection.component.css']
})
export class RoleSelectionComponent {

  constructor(private router: Router) {}

  goToStudent() {
    this.router.navigate(['/register/student']);
  }

  goToInstructor() {
    this.router.navigate(['/register/instructor']);
  }

  goToAdmin() {
    this.router.navigate(['/register/admin']);
  }

  goToLogin() {
    this.router.navigate(['/login']);
  }

  goToHome() {
  this.router.navigate(['/home']);
}
}
