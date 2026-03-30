import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { OverallAdminContent } from '../../components/overall-admin-content/overall-admin-content';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, OverallAdminContent],
  templateUrl: './admin-dashboard.html',
  styleUrl: './admin-dashboard.css',
})
export class AdminDashboard {

}
