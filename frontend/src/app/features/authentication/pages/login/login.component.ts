import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent {

  email = '';
  password = '';
  showPassword = false;
  roles = ['Student', 'Parent', 'Instructor', 'Admin'];
  selectedRole = 'Student';

  constructor(private router: Router) {}

  selectRole(role: string) { this.selectedRole = role; }
  togglePassword() { this.showPassword = !this.showPassword; }
  goToHome() { this.router.navigate(['/home']); }
  goToRegister() { this.router.navigate(['/register']); }

  login() {
    if (!this.email || !this.password) {
      alert('Enter email and password');
      return;
    }
    console.log('Login:', this.selectedRole, this.email);
  }
}
