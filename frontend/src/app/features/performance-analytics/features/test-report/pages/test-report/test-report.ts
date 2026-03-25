/**
 * @author srujana
 * @purpose Test report main page component
 * This component renders the comprehensive test report page with detailed performance analysis and breakdown
 */
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ScoreSummaryComponent } from '../../components/score-summary/score-summary';
import { SubjectBreakdownComponent } from '../../components/subject-breakdown/subject-breakdown';
import { DifficultyBreakdown } from '../../components/difficulty-breakdown/difficulty-breakdown';
import { WeakStrongAnalysisComponent } from '../../components/weak-strong-analysis/weak-strong-analysis';
import { AnalyticsSignalStore } from '../../../../store/analytics.signal-store';
import { SubjectFilter } from '../../../../shared/components/subject-filter/subject-filter';
import { AttemptAnalysis } from '../../components/attempt-analysis/attempt-analysis/attempt-analysis';
import { AccuracyAnalysis } from '../../components/accuracy-analysis/accuracy-analysis/accuracy-analysis';
import { TimeAnalysis } from '../../components/time-analysis/time-analysis/time-analysis';
import { AnalyticsChartCard } from '../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card';
import { BarChart } from '../../../../shared/charts/bar-chart/bar-chart';
import { DonutChart } from '../../../../shared/charts/donut-chart/donut-chart';
import { AnalyticsProgressList } from '../../../../shared/components/analytics-progress-list/analytics-progress-list/analytics-progress-list';
import { Router, ActivatedRoute } from '@angular/router';




@Component({
  selector: 'app-test-report-page',
  standalone: true,
  imports: [
    CommonModule,
    ScoreSummaryComponent,
    SubjectBreakdownComponent,
    AttemptAnalysis,
    AccuracyAnalysis,
    DifficultyBreakdown,
    WeakStrongAnalysisComponent,
    SubjectFilter,
    AnalyticsChartCard,
    BarChart,
    DonutChart,
    AnalyticsProgressList

  ],
  templateUrl: './test-report.html'
})
export class TestReport implements OnInit {

  constructor(
    public store: AnalyticsSignalStore,
    private router: Router,
    private route: ActivatedRoute
  ) { }
  ngOnInit() {

    this.route.queryParams.subscribe(params => {

      const testId = params['testId'] || '520'
      const subject = params['subject'] || 'ALL'

      this.store.loadTestReport(testId)
      this.store.syncSubject(subject)

    })

  }

}