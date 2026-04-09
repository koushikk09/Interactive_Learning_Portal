import { Component, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { InstructorDashboardService } from './services/instructor-dashboard.service';
import { LineChart } from '../../performance-analytics/shared/charts/line-chart/line-chart';

@Component({
  selector: 'app-dashboard-instructor',
  standalone: true,
  imports: [CommonModule, RouterLink, LineChart],
  templateUrl: './instructor-dashboard.component.html',
  styleUrls: ['./instructor-dashboard.component.css']
})
export class DashboardInstructorComponent {
  /**
   * Dashboard service that manages all data and state
   * No logic in the component - everything comes from the service
   */
  protected dashboard = inject(InstructorDashboardService);
}
