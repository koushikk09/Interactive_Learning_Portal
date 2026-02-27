import { Component } from '@angular/core';
import { Router } from '@angular/router';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';

@Component({
  selector: 'app-instructor-register',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './instructor-register.component.html',
  styleUrls: ['./instructor-register.component.css']
})
export class InstructorRegisterComponent {

  // form model
  instructor = {
    name: '',
    email: '',
    password: '',
    qualification: '',
    specialization: '',
    experience: '',
    bio: ''
  };

  constructor(private router: Router) {}

  onRegister() {
    // Basic validation (optional)
    if (!this.instructor.name ||
        !this.instructor.email ||
        !this.instructor.password) {
      alert('Please fill required fields');
      return;
    }

    // Navigate to OTP page
    this.router.navigate(['/register/instructor-otp']);
  }

  changeRole() {
    this.router.navigate(['/role-selection']);
  }
}
