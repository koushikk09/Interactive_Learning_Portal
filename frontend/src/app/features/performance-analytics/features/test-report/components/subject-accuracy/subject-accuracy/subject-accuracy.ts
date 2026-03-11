import { Component, computed } from '@angular/core';
import { BarChart } from '../../../../../shared/charts/bar-chart/bar-chart';
import { AnalyticsSignalStore } from '../../../../../store/analytics.signal-store';
import { AnalyticsChartCard } from '../../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card';
import { SubjectPerformance } from '../../../../../models/ui/subject-performance.model';



@Component({
  selector: 'app-subject-accuracy',
  standalone: true,
  imports: [BarChart, AnalyticsChartCard],
  templateUrl: './subject-accuracy.html'
})
export class SubjectAccuracy {

  constructor(public store: AnalyticsSignalStore) { }

  labels = computed(() =>
    this.store.subjects().map((s: SubjectPerformance) => s.subject)
  );

  datasets = computed(() => {

    const subjects = this.store.subjects();

    const accuracy = subjects.map((s: SubjectPerformance) => {

      const attempted = s.correct + s.wrong;

      if (attempted === 0) return 0;

      return ((s.correct / attempted) * 100).toFixed(1);

    });

    return [
      {
        label: 'Accuracy %',
        data: accuracy,
        backgroundColor: '#10b981',
        borderRadius: 4
      }
    ];

  });

}