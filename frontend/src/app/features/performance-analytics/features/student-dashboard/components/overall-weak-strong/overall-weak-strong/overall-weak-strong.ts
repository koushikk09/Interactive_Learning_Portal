import { Component } from '@angular/core'
import { CommonModule } from '@angular/common'
import { AnalyticsSignalStore } from '../../../../../store/analytics.signal-store'

@Component({
  selector: 'app-overall-weak-strong',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './overall-weak-strong.html'
})
export class OverallWeakStrongComponent {

  constructor(public store: AnalyticsSignalStore) { }

}