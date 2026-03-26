import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ScoreSummaryComponent } from '../../components/score-summary/score-summary';
import { AnalyticsSignalStore } from '../../../../store/analytics.signal-store';
import { SubjectFilter } from '../../../../shared/components/subject-filter/subject-filter';
import { AttemptAnalysis } from '../../components/attempt-analysis/attempt-analysis/attempt-analysis';
import { AnalyticsChartCard } from '../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card';
import { BarChart } from '../../../../shared/charts/bar-chart/bar-chart';
import { DonutChart } from '../../../../shared/charts/donut-chart/donut-chart';
import { Router, ActivatedRoute } from '@angular/router';
import { PerformanceOverviewComponent } from '../../components/performance-overview/performance-overview/performance-overview';



@Component({
  selector: 'app-test-report-page',
  standalone: true,
  imports: [
    CommonModule,
    ScoreSummaryComponent,
    PerformanceOverviewComponent,
    AttemptAnalysis,
 
    
    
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
  ngOnInit() {

    this.route.queryParams.subscribe(params => {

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