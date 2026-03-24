/**
 * @author srujana
 * @purpose Student dashboard main page component
 * This component renders the main student dashboard with all performance analytics widgets and charts
 */
import { Component, OnInit } from '@angular/core'
import { CommonModule } from '@angular/common'
import { AnalyticsChartCard } from '../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card'
import { AnalyticsSignalStore } from '../../../../store/analytics.signal-store'
import { SubjectFilter } from '../../../../shared/components/subject-filter/subject-filter'
import { MetricCardComponent } from '../../../../shared/components/metric-card/metric-card'
import { LineChart } from '../../../../shared/charts/line-chart/line-chart'
import { Leaderboard } from '../../../leaderboard/pages/leaderboard/leaderboard'
import { OverallSubjectBreakdownComponent } from '../../components/overall-subject-breakdown/overall-subject-breakdown/overall-subject-breakdown'
import { OverallDifficultyAnalysisComponent } from '../../components/overall-difficulty-analysis/overall-difficulty-analysis/overall-difficulty-analysis'
import { OverallAccuracyAnalysisComponent } from '../../components/overall-accuracy-analysis/overall-accuracy-analysis/overall-accuracy-analysis'
import { OverallTimeAnalysisComponent } from '../../components/overall-time-analysis/overall-time-analysis/overall-time-analysis'
import { OverallWeakStrongComponent } from '../../components/overall-weak-strong/overall-weak-strong/overall-weak-strong'
import { TestTrackingComponent } from '../../components/test-tracking/test-tracking/test-tracking'
import { SubjectOverallAnalytics } from '../../../../assets/mock-data/overall-analytics.mock'

@Component({
  selector: 'app-student-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    SubjectFilter,
    MetricCardComponent,
    LineChart,
    Leaderboard,
    OverallSubjectBreakdownComponent,
    OverallDifficultyAnalysisComponent,
    OverallAccuracyAnalysisComponent,
    OverallTimeAnalysisComponent,
    OverallWeakStrongComponent,
    TestTrackingComponent,
    AnalyticsChartCard,


  ],
  templateUrl: './student-dashboard.html',

})
export class StudentDashboard implements OnInit {

  constructor(public store: AnalyticsSignalStore) { }

  ngOnInit() {

    this.store.loadTestReport('mock-test')
    this.store.loadScoreTrend()

    // 🔥 THESE ARE REQUIRED
    this.store.loadOverallSubjectPerformance()
    this.store.loadOverallDifficulty()
    this.store.loadOverallAccuracy()
    this.store.loadOverallTimeAnalysis()
    this.store.loadOverallWeakStrong()
    this.store.loadTestTracking()
    this.store.initSubjectFromRoute()

  }

}