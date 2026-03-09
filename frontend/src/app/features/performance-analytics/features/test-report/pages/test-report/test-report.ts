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
    TimeAnalysis
  ],
  templateUrl: './test-report.html'
})
export class TestReport implements OnInit {

  constructor(public store: AnalyticsSignalStore) { }

  ngOnInit() {
    const testId = "123";

    this.store.loadTestReport(testId);

  }

}