import { Component, Input } from '@angular/core';
import { TestModel } from '../../models/test.model';

@Component({
  selector: 'app-dashboard-stats',
  standalone: true,   // ✅ VERY IMPORTANT
  imports: [],
  templateUrl: './dashboard-stats.html',
  styleUrl: './dashboard-stats.css',
})
export class DashboardStats {

  @Input({ required: true })
  tests!: TestModel[];

  @Input({ required: true })
  totalEnrolled!: number;

  @Input({ required: true })
  averageDuration!: number;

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

}
