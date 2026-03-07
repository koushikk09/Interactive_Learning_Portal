import { Component, OnInit } from '@angular/core';
import { ScoreSummaryComponent } from '../../components/score-summary/score-summary';
import { SubjectBreakdownComponent} from '../../components/subject-breakdown/subject-breakdown';
import { DifficultyBreakdown } from '../../components/difficulty-breakdown/difficulty-breakdown';
import { WeakStrongAnalysisComponent } from '../../components/weak-strong-analysis/weak-strong-analysis';
import { AnalyticsSignalStore } from '../../../../store/analytics.signal-store';
import { SubjectFilter } from '../../../../shared/components/subject-filter/subject-filter';
import { AttemptAnalysis } from '../../components/attempt-analysis/attempt-analysis/attempt-analysis';
import { SubjectAccuracy } from '../../components/subject-accuracy/subject-accuracy/subject-accuracy';
import { AccuracyAnalysis } from '../../components/accuracy-analysis/accuracy-analysis/accuracy-analysis';





@Component({
  selector: 'app-test-report-page',
  standalone: true,
  imports: [
    ScoreSummaryComponent,
    SubjectBreakdownComponent,
    AttemptAnalysis,
    SubjectAccuracy,
    AccuracyAnalysis,
    DifficultyBreakdown,
    WeakStrongAnalysisComponent,
    SubjectFilter
  ],
  templateUrl: './test-report.html'
})
export class TestReport implements OnInit {

  constructor(public analyticsStore: AnalyticsSignalStore) {}

  ngOnInit() {
      const testId = "123";

    this.analyticsStore.loadTestReport(testId);

  }

}