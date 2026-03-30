/**
 * @author srujana
 * @purpose Student dashboard main page component
 * This component renders the main student dashboard with all performance analytics widgets and charts
 * Can be used standalone (student view) or with childId input (parent view for specific child)
 */
import { Component, OnInit, Input, OnChanges, SimpleChanges, signal } from '@angular/core'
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
export class StudentDashboard implements OnInit, OnChanges {

  @Input() childId?: string
  @Input() hideHeader?: boolean

  showCourseDropdown = signal(false)

  constructor(public store: AnalyticsSignalStore) { }

  ngOnInit() {
    if (this.childId) {
      // Parent view: load child-specific data
      this.store.loadTestReport(`mock-test-${this.childId}`)
      this.store.initStateFromRoute()
      this.store.loadStudentProfile(this.childId)
      this.store.loadLoginStreak(this.childId)
      this.store.loadCourses(this.childId)
    } else {
      // Student view: load own data
      this.store.loadTestReport('mock-test')
      this.store.initStateFromRoute()
      this.store.loadStudentProfile()
      this.store.loadLoginStreak()
      this.store.loadCourses()
    }
  }

  /**
   * Detect when childId input changes (parent updating selected child)
   */
  ngOnChanges(changes: SimpleChanges) {
    if (changes['childId'] && !changes['childId'].firstChange) {
      // childId changed after initialization - reload data for new child
      if (this.childId) {
        this.store.loadTestReport(`mock-test-${this.childId}`)
        this.store.loadStudentProfile(this.childId)
        this.store.loadLoginStreak(this.childId)
        this.store.loadCourses(this.childId)
      }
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