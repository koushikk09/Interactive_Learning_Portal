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

  constructor(private router: Router) {}

  login() {
    if (!this.email || !this.password) {
      alert('Enter email and password');
      return;
    }

    console.log('Login success');
  }

  goToRegister() {
    this.router.navigate(['/register']);
  }

  roles = ['Student', 'Parent', 'Instructor', 'Admin'];
selectedRole = 'Student';

selectRole(role: string) {
  this.selectedRole = role;
}
}
