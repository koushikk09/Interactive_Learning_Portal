/**
 * @author srujana
 * @purpose Merged overall analytics panel component for student dashboard
 * Combines: Subject Breakdown, Difficulty Analysis, Accuracy Analysis,
 *           Time Analysis, Weak/Strong Chapters, and Test Tracking
 */
import { Component, computed, signal } from '@angular/core'
import { CommonModule } from '@angular/common'
import { Router } from '@angular/router'
import { AnalyticsSignalStore } from '../../../../store/analytics.signal-store'
import { AnalyticsChartCard } from '../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card'
import { BarChart } from '../../../../shared/charts/bar-chart/bar-chart'
import { DonutChart } from '../../../../shared/charts/donut-chart/donut-chart'
import { OverallTimeAnalysis } from '../../../../assets/mock-data/overall-analytics.mock'

// Helper for template
const Math = window.Math;

@Component({
  selector: 'app-overall-analytics-panel',
  standalone: true,
  imports: [CommonModule, AnalyticsChartCard, BarChart, DonutChart],
  templateUrl: './overall-analytics-panel.html'
})
export class OverallAnalyticsPanelComponent {

  constructor(public store: AnalyticsSignalStore, private router: Router) {}

  /* ─── Subject Breakdown (NEW API) ─── */
  subjectLabels = computed(() => {
    const subjects = this.store.studentDashboardSubjects()
    return subjects?.map(s => s.subject) ?? []
  })

  subjectDatasets = computed(() => {
    const subjects = this.store.studentDashboardSubjects()
    if (!subjects?.length) return []
    return [
      { label: 'Correct', data: subjects.map(s => s.avgCorrect), backgroundColor: '#22c55e', borderRadius: 6 },
      { label: 'Wrong', data: subjects.map(s => s.avgWrong), backgroundColor: '#ef4444', borderRadius: 6 },
      { label: 'Unattempted', data: subjects.map(s => s.avgUnattempted), backgroundColor: '#94a3b8', borderRadius: 6 }
    ]
  })

  /* ─── Difficulty (NEW API) ─── */
  difficultyLabels = computed(() => ['Easy', 'Medium', 'Hard'])
  difficultyValues = computed(() => {
    const dist = this.store.studentDashboardDifficulty()
    if (!dist) return []
    return [dist.easy.total, dist.medium.total, dist.hard.total]
  })

  /* ─── Accuracy (NEW API) ─── */
  accSubjectLabels = computed(() => {
    const acc = this.store.studentDashboardSubjectAccuracy()
    return acc?.map(s => s.subject) ?? []
  })
  accSubjectDataset = computed(() => {
    const subjects = this.store.studentDashboardSubjectAccuracy()
    if (!subjects?.length) return []
    return [{
      label: 'Accuracy %',
      data: subjects.map(s => s.accuracy),
      backgroundColor: '#6366f1'
    }]
  })

  accDifficultyLabels = computed(() => ['Easy', 'Medium', 'Hard'])
  accDifficultyDataset = computed(() => {
    const dist = this.store.studentDashboardDifficulty()
    if (!dist) return []
    return [{
      label: 'Accuracy %',
      data: [dist.easy.accuracy, dist.medium.accuracy, dist.hard.accuracy],
      backgroundColor: '#22c55e'
    }]
  })

  /* ─── Time (NEW API) ─── */
  timeLabels = computed(() => {
    const subjects = this.store.studentDashboardSubjects()
    return subjects?.map(s => s.subject) ?? []
  })
  timeDataset = computed(() => {
    const subjects = this.store.studentDashboardSubjects()
    if (!subjects?.length) return []
    return [{
      label: 'Time (min)',
      data: subjects.map(s => s.avgTime),
      backgroundColor: ['#6366f1', '#10b981', '#f59e0b'],
      borderRadius: 6,
      barPercentage: 0.5,
      categoryPercentage: 0.5
    }]
  })

  /* ─── Test Tracking (NEW API) ─── */
  filterStatus = signal<'ALL' | 'ATTEMPTED' | 'MISSED'>('ALL')

  filteredTests = computed(() => {
    const status = this.filterStatus()
    const tests = this.store.studentDashboardTestTracking()?.tests ?? []
    if (status === 'ALL') return tests
    return tests.filter(t => t.status === status)
  })

  setFilter(status: 'ALL' | 'ATTEMPTED' | 'MISSED') {
    this.filterStatus.set(status)
  }

  goToReport(testId: number) {
    this.router.navigate(['/analytics/test-report'], { queryParams: { testId } })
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
