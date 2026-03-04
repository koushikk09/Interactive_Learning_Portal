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
    // Add a small delay for animation effect
    const card = document.querySelector('.role-card.student');
    card?.classList.add('clicked');

    setTimeout(() => {
      this.router.navigate(['/register/student']);
    }, 200);
  }

  goToInstructor() {
    const card = document.querySelector('.role-card.instructor');
    card?.classList.add('clicked');

    setTimeout(() => {
      this.router.navigate(['/register/instructor']);
    }, 200);
  }

  goToAdmin() {
    const card = document.querySelector('.role-card.admin');
    card?.classList.add('clicked');

    setTimeout(() => {
      this.router.navigate(['/register/admin']);
    }, 200);
  }

  goToLogin() {
    this.router.navigate(['/login']);
  }

  goToHome() {
    this.router.navigate(['/home']);
  }
}
