import { Component, inject } from '@angular/core'
import { TeacherTestDashboardService } from '../../services/teacher-test-dashboard.service'
import { DashboardHeader } from '../../components/dashboard-header/dashboard-header'
import { DashboardStats } from '../../components/dashboard-stats/dashboard-stats'
import { ScheduledTests } from '../../components/scheduled-tests/scheduled-tests'

@Component({
  selector: 'app-teacher-test-dashboard',
  standalone: true,
  imports: [DashboardHeader, DashboardStats, ScheduledTests],

  templateUrl: './teacher-test-dashboard.page.html',
  styleUrl: './teacher-test-dashboard.page.css',
})
export class TeacherTestDashboardPage {

  service = inject(TeacherTestDashboardService)

}