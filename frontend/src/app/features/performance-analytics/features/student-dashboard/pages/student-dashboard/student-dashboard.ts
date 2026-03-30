/**
 * @author srujana
 * @purpose Student dashboard main page component
 * This component renders the main student dashboard with all performance analytics widgets and charts
 */
import { Component, OnInit, signal, Input, HostBinding } from '@angular/core'
import { CommonModule } from '@angular/common'
import { AnalyticsChartCard } from '../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card'
import { AnalyticsSignalStore } from '../../../../store/analytics.signal-store'
import { SubjectFilter } from '../../../../shared/components/subject-filter/subject-filter'
import { MetricCardComponent } from '../../../../shared/components/metric-card/metric-card'
import { LineChart } from '../../../../shared/charts/line-chart/line-chart'
import { Leaderboard } from '../../../leaderboard/pages/leaderboard/leaderboard'
import { OverallAnalyticsPanelComponent } from '../../components/overall-analytics-panel/overall-analytics-panel'

@Component({
  selector: 'app-student-dashboard',
  standalone: true,
  imports: [
    CommonModule,
    SubjectFilter,
    MetricCardComponent,
    LineChart,
    Leaderboard,
    OverallAnalyticsPanelComponent,
    AnalyticsChartCard,
  ],
  templateUrl: './student-dashboard.html',
})
export class StudentDashboard implements OnInit {

  @Input() childId: string | null = null;
  @Input() hideHeader: boolean = false;

  @HostBinding('class.standalone') get isStandalone() {
    return !this.hideHeader;
  }

  showCourseDropdown = signal(false)

  constructor(public store: AnalyticsSignalStore) { }

  ngOnInit() {
    this.store.loadTestReport('mock-test')
    this.store.initStateFromRoute()

    // Profile & Streak
    this.store.loadStudentProfile()
    this.store.loadLoginStreak()

    // Load courses will auto-select the first course and trigger all analytics loads (leaderboard, trends, subjects, etc.)
    // Only fetch courses if they aren't already loaded by the parent component handling course selection
    if (!this.childId) {
      this.store.loadCourses()
    }
  }

  toggleCourseDropdown() {
    this.showCourseDropdown.update(v => !v)
  }

  selectCourse(id: string) {
    this.store.selectCourse(id)
    this.showCourseDropdown.set(false)
  }

}