import { Component, OnInit, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ScoreSummaryComponent } from '../../components/score-summary/score-summary';
import { AnalyticsSignalStore } from '../../../../store/analytics.signal-store';
import { SubjectFilter } from '../../../../shared/components/subject-filter/subject-filter';

import { AnalyticsChartCard } from '../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card';
import { BarChart } from '../../../../shared/charts/bar-chart/bar-chart';
import { DonutChart } from '../../../../shared/charts/donut-chart/donut-chart';
import { Router, ActivatedRoute, Params } from '@angular/router';
import { PerformanceOverviewComponent } from '../../components/performance-overview/performance-overview/performance-overview';


@Component({
  selector: 'app-test-report-page',
  standalone: true,
  imports: [
    CommonModule,
    ScoreSummaryComponent,
    PerformanceOverviewComponent,

 
    
    
    SubjectFilter,
    AnalyticsChartCard,
    BarChart,
    DonutChart

  ],
  templateUrl: './test-report.html'
})
export class TestReport implements OnInit {

  constructor(
    public store: AnalyticsSignalStore,
    private router: Router,
    private route: ActivatedRoute
  ) { }

  timeValuesWithAvg = computed(() => {
    const times = this.store.timeValues();
    const avgs = this.store.avgTimePerQuestionValues();
    return times.map((t: { subject: string; time: number }) => {
      const avgMatch = avgs.find((a: { subject: string; avg: number }) => a.subject === t.subject);
      return { ...t, avgTime: avgMatch ? avgMatch.avg : 0 };
    });
  });

  ngOnInit() {

    this.route.queryParams.subscribe((params: Params) => {

      const testId = params['testId'] || '520'
      const subject = params['subject'] || 'ALL'

      this.store.loadTestReport(testId)
      this.store.syncSubject(subject)

      // Load subject-specific data if a subject is selected
      if (subject !== 'ALL') {
        this.store.loadSubjectAnalysis(subject)
      }

    })

  }

}