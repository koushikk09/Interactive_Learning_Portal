import { Component, Input } from '@angular/core';

@Component({
  selector: 'app-analytics-chart-card',
  imports: [],
  standalone: true,
  templateUrl: './analytics-chart-card.html',
  styleUrl: './analytics-chart-card.css',
})
export class AnalyticsChartCard {
  @Input() title: string = '';
  @Input() badgeText?: string;
  @Input() badgeClasses?: string;
  @Input() dynamicHeight: boolean = false;
}
