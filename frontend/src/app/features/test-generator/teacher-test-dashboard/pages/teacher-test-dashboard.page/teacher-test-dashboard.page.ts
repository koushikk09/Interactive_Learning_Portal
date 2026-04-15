import { Component, inject, OnInit } from '@angular/core'
import { RouterLink } from '@angular/router'
import { TeacherTestDashboardService } from '../../services/teacher-test-dashboard.service'
import { DashboardHeader } from '../../components/dashboard-header/dashboard-header'
import { DashboardStats } from '../../components/dashboard-stats/dashboard-stats'
import { ScheduledTests } from '../../components/scheduled-tests/scheduled-tests'
import { scheduledTestsLink } from '../../../scheduled-tests/services/sme-route.helper'

@Component({
  selector: 'app-teacher-test-dashboard',
  standalone: true,
  imports: [DashboardHeader, DashboardStats, ScheduledTests, RouterLink],

  templateUrl: './teacher-test-dashboard.page.html',
  styleUrl: './teacher-test-dashboard.page.css',
})
export class TeacherTestDashboardPage implements OnInit {

  service = inject(TeacherTestDashboardService)
  scheduledTestsLink = scheduledTestsLink

  ngOnInit(): void {
    this.service.loadTests().subscribe({
      error: (err) => {
        console.error('Failed to load tests:', err)
      }
    })
  }

  get tests() {
    return this.service.tests();
  }

  get loading() {
    return this.service.loading();
  }

  get error() {
    return this.service.error();
  }

  get totalTests(): number {
    return this.tests.length;
  }

  get upcomingCount(): number {
    return this.tests.filter(test => test.status === 'Upcoming').length;
  }

  get scheduledCount(): number {
    return this.tests.filter(test => test.status === 'Scheduled').length;
  }

  get totalQuestions(): number {
    return this.tests.reduce((sum, test) => sum + test.questions, 0);
  }

  get totalEnrolled(): number {
    return this.tests.reduce((sum, test) => sum + test.enrolled, 0);
  }

  get averageDuration(): number {
    if (!this.tests.length) {
      return 0;
    }

    return Math.round(
      this.tests.reduce((sum, test) => sum + test.duration, 0) / this.tests.length
    );
  }

}
