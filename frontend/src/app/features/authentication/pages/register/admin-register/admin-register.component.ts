import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-admin-register',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-register.component.html',
  styleUrls: ['./admin-register.component.css']
})
export class AdminRegisterComponent {

  fullName = '';
  email = '';
  password = '';
  adminId = '';
  department = '';

  constructor(private router: Router) {}

  register() {
    if (!this.fullName || !this.email || !this.password) {
      alert('Please fill required fields');
      return;
    }

    window.scrollTo({ top: 0, behavior: 'smooth' });

    this.router.navigate(['/register/admin-otp']);
  }

  changeRole() {
    this.router.navigate(['/register']);
  }

}
