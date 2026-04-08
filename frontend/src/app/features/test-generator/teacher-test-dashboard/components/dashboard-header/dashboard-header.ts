import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-dashboard-header',
  imports: [],
  templateUrl: './dashboard-header.html',
  styleUrl: './dashboard-header.css',
})
export class DashboardHeader {

  @Input({ required: true })
  totalTests!: number;

  @Input({ required: true })
  upcomingCount!: number;

  @Input({ required: true })
  scheduledCount!: number;

  @Input({ required: true })
  totalQuestions!: number;

}
