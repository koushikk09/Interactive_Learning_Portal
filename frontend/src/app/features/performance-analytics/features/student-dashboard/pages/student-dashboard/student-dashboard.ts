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
    // Load student enrollments (course dropdown + default course)
    this.store.loadStudentEnrollments()

    // Load overall analytics with default course (5) and last 5 tests
    this.store.loadStudentOverallAnalytics(5, 5)

    // Legacy: Keep test report for backward compatibility
    this.store.loadTestReport('mock-test')
    this.store.initStateFromRoute()

    // Legacy APIs (will be replaced by new API data)
    this.store.loadStudentProfile()
    this.store.loadLoginStreak()
    this.store.loadCourses()
  }

  toggleCourseDropdown() {
    this.showCourseDropdown.update(v => !v)
  }

  selectCourse(id: string) {
    this.store.selectCourse(id)
    this.showCourseDropdown.set(false)
  }

  // Helper methods for template
  getMaxScore(trend: { score: number }[]): number {
    if (!trend?.length) return 0
    return Math.max(...trend.map(t => t.score))
  }

  getMinScore(trend: { score: number }[]): number {
    if (!trend?.length) return 0
    return Math.min(...trend.map(t => t.score))
  }

}