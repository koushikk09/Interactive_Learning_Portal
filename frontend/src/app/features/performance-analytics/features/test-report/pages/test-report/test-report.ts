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

  private currentAttemptId: string | null = null;

  ngOnInit() {
    // Get attemptId from route params (path variable)
    // Get subjectId from query params (optional filter)
    const attemptId = this.route.snapshot.paramMap.get('attemptId') || 
                      this.route.snapshot.queryParams['attemptId'];

    if (!attemptId) {
      console.error('No attemptId provided in route');
      return;
    }

    this.currentAttemptId = attemptId;
    this.loadReportData();
  }

  private loadReportData() {
    if (!this.currentAttemptId) return;

    this.route.queryParams.subscribe((params: Params) => {
      const subjectId = params['subjectId'] || undefined;
      const subject = params['subject'] || 'ALL';

      // Load test report with attemptId and optional subjectId
      this.store.loadTestReport(this.currentAttemptId!, subjectId);
      
      // Sync subject for UI state
      this.store.syncSubject(subject);

      // Load subject-specific analysis if subject is selected
      if (subject !== 'ALL') {
        this.store.loadSubjectAnalysis(subject);
      }
    });
  }

  reloadReport() {
    this.loadReportData();
  }

}