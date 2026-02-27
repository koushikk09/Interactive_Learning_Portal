import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

@Component({
  selector: 'app-student-register',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './student-register.component.html',
  styleUrls: ['./student-register.component.css']
})
export class StudentRegisterComponent {

  fullName = '';
  email = '';
  password = '';
  parentName = '';
  parentEmail = '';
  dob = '';
  grade = '';

  constructor(private router: Router) {}

  register() {

  if (!this.fullName || !this.email || !this.password) {
    alert('Please fill required fields');
    return;
  }

  // Scroll to top
  window.scrollTo({ top: 0, behavior: 'smooth' });

  // Navigate to Student OTP
  this.router.navigate(['/register/student-otp'], {
    state: {
      fullName: this.fullName,
      email: this.email
    }
  });

}

  goBack() {
    this.router.navigate(['/register']);
  }
}
