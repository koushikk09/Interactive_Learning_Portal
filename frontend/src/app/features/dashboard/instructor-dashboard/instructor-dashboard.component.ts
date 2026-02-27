import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-instructor-dashboard',
  standalone: true,
  template: `
    <div style="padding:40px;text-align:center;">
      <h1>Instructor Dashboard</h1>
      <button (click)="logout()">Logout</button>
    </div>
  `
})
export class InstructorDashboardComponent {

  constructor(private router: Router) {}

  logout() {
    this.router.navigateByUrl('/login');
  }
}
