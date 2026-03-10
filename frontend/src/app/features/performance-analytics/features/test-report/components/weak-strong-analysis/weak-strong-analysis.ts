import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AnalyticsSignalStore } from '../../../../store/analytics.signal-store';
import { AnalyticsProgressList } from '../../../../shared/components/analytics-progress-list/analytics-progress-list/analytics-progress-list';

@Component({
  selector: 'app-weak-strong-analysis',
  standalone: true,
  imports: [AnalyticsProgressList, CommonModule],
  templateUrl: './weak-strong-analysis.html'
})
export class WeakStrongAnalysisComponent {
  constructor(public store: AnalyticsSignalStore) { }


}