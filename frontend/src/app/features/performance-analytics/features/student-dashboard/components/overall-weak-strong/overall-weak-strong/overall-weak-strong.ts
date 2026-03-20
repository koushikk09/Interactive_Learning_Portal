import { Component } from '@angular/core'
import { CommonModule } from '@angular/common'
import { AnalyticsChartCard } from '../../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card'
import { AnalyticsSignalStore } from '../../../../../store/analytics.signal-store'

@Component({
  selector: 'app-overall-weak-strong',
  standalone: true,
  imports: [CommonModule, AnalyticsChartCard],
  templateUrl: './overall-weak-strong.html'
})
export class OverallWeakStrongComponent {

  constructor(public store: AnalyticsSignalStore) { }

}