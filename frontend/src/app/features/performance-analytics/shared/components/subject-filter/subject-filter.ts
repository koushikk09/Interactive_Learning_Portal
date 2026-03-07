import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AnalyticsSignalStore } from '../../../store/analytics.signal-store';

@Component({
  selector: 'app-subject-filter',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './subject-filter.html'
})
export class SubjectFilter {

  constructor(public store: AnalyticsSignalStore) {}

}