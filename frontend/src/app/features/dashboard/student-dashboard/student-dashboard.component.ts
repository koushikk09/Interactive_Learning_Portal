import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-student-dashboard',
  standalone: true,
  template: `
    <div style="padding:40px;text-align:center;">
      <h1>Student Dashboard</h1>
      <button (click)="logout()">Logout</button>
    </div>
  `
})
export class StudentDashboardComponent {

  constructor(private router: Router) {}

  logout() {
    this.router.navigateByUrl('/login');
  }
}
