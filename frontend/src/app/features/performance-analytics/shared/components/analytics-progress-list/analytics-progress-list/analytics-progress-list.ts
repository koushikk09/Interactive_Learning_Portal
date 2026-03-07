import { Component, Input } from '@angular/core';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-analytics-progress-list',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './analytics-progress-list.html'
})
export class AnalyticsProgressList {

  @Input() title!: string;

  @Input() badgeText?: string;

  @Input() badgeColor: string = 'bg-gray-100 text-gray-600';

  @Input() items: {
    name: string;
    correct: number;
    total: number;
  }[] = [];

}