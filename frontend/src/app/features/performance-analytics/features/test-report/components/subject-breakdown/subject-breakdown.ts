import { Component, computed } from '@angular/core';
import { BarChart } from '../../../../shared/charts/bar-chart/bar-chart';
import { AnalyticsSignalStore } from '../../../../store/analytics.signal-store';
import { SubjectPerformance } from '../../../../models/ui/subject-performance.model';
import { AnalyticsChartCard } from '../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card';
import { CommonModule } from '@angular/common';
@Component({
  selector: 'app-subject-breakdown',
  standalone: true,
  imports: [BarChart, AnalyticsChartCard, CommonModule],
  templateUrl: './subject-breakdown.html'
})
export class SubjectBreakdownComponent {



  constructor(public store: AnalyticsSignalStore) { }



  labels = computed(() =>
    this.store.filteredSubjects().map((s: SubjectPerformance) => s.subject)
  );

  datasets = computed(() => {

    const subjects = this.store.filteredSubjects();

    if (!subjects.length) return [];

    return [

      {
        label: 'Correct',
        data: subjects.map((s: SubjectPerformance) => s.correct),
        backgroundColor: '#22c55e',
        borderRadius: 4,
        barPercentage: 0.6,
        categoryPercentage: 0.6
      },

      {
        label: 'Wrong',
        data: subjects.map((s: SubjectPerformance) => s.wrong),
        backgroundColor: '#ef4444',
        borderRadius: 4,
        barPercentage: 0.6,
        categoryPercentage: 0.6
      },

      {
        label: 'Unattempted',
        data: subjects.map((s: SubjectPerformance) => s.unattempted),
        backgroundColor: '#94a3b8',
        borderRadius: 4,
        barPercentage: 0.6,
        categoryPercentage: 0.6
      }

    ];

  });
}