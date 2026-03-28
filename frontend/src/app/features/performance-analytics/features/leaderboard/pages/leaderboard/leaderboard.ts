import { Component } from '@angular/core'
import { CommonModule } from '@angular/common'
import { AnalyticsSignalStore } from '../../../../store/analytics.signal-store'

@Component({
  selector: 'app-leaderboard',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './leaderboard.html',
})
export class Leaderboard {
  constructor(public store: AnalyticsSignalStore) {}
}