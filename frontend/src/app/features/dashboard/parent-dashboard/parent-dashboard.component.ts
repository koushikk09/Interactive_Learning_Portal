import { Component } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-parent-dashboard',
  standalone: true,
  template: `
    <div style="padding:40px;text-align:center;">
      <h1>Parent Dashboard</h1>
      <button (click)="logout()">Logout</button>
    </div>
  `
})
export class ParentDashboardComponent {

  constructor(private router: Router) {}

  logout() {
    this.router.navigateByUrl('/login');
  }
}
