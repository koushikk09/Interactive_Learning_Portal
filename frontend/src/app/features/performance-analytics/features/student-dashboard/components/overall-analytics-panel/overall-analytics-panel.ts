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

@Component({
  selector: 'app-overall-analytics-panel',
  standalone: true,
  imports: [CommonModule, AnalyticsChartCard, BarChart, DonutChart],
  templateUrl: './overall-analytics-panel.html'
})
export class OverallAnalyticsPanelComponent {

  constructor(public store: AnalyticsSignalStore, private router: Router) {}

  /* ─── Subject Breakdown ─── */
  subjectLabels = computed(() => {
    if (this.store.isSubjectView()) {
      const subject = this.store.subjectOverall()?.subject
      return subject ? [subject] : []
    }
    return this.store.overallSubjects().map(s => s.subject)
  })

  subjectDatasets = computed(() => {
    if (this.store.isSubjectView()) {
      const data = this.store.subjectOverall()
      if (!data) return []
      return [
        { label: 'Correct', data: [data.performance.correct], backgroundColor: '#22c55e', borderRadius: 6 },
        { label: 'Wrong', data: [data.performance.wrong], backgroundColor: '#ef4444', borderRadius: 6 },
        { label: 'Unattempted', data: [data.performance.unattempted], backgroundColor: '#94a3b8', borderRadius: 6 }
      ]
    }
    const subjects = this.store.overallSubjects()
    if (!subjects.length) return []
    return [
      { label: 'Correct', data: subjects.map(s => s.avgCorrect), backgroundColor: '#22c55e', borderRadius: 6 },
      { label: 'Wrong', data: subjects.map(s => s.avgWrong), backgroundColor: '#ef4444', borderRadius: 6 },
      { label: 'Unattempted', data: subjects.map(s => s.avgUnattempted), backgroundColor: '#94a3b8', borderRadius: 6 }
    ]
  })

  /* ─── Difficulty ─── */
  difficultyLabels = computed(() => this.store.overallDifficultyLabels())
  difficultyValues = computed(() => {
    if (this.store.isSubjectView()) {
      const data = this.store.subjectOverall()?.difficulty
      if (!data) return []
      return [data.easy, data.medium, data.hard]
    }
    return this.store.overallDifficultyValues()
  })

  /* ─── Accuracy ─── */
  accSubjectLabels = computed(() => {
    if (this.store.isSubjectView()) {
      const subject = this.store.subjectOverall()?.subject
      return subject ? [subject] : []
    }
    return this.store.overallSubjectAccuracy().map(s => s.subject)
  })
  accSubjectDataset = computed(() => {
    if (this.store.isSubjectView()) {
      const accuracy = this.store.subjectOverall()?.accuracyAnalysis.subjectAccuracy
      return accuracy ? [{ label: 'Accuracy %', data: [accuracy], backgroundColor: '#6366f1' }] : []
    }
    return [{
      label: 'Accuracy %',
      data: this.store.overallSubjectAccuracy().map(s => s.accuracy),
      backgroundColor: '#6366f1'
    }]
  })

  accDifficultyLabels = computed(() =>
    this.store.overallDifficultyAccuracy().map(d => d.level)
  )
  accDifficultyDataset = computed(() => {
    if (this.store.isSubjectView()) {
      const data = this.store.subjectOverall()?.accuracyAnalysis.difficultyAccuracy
      if (!data) return []
      return [{
        label: 'Accuracy %',
        data: data.map(d => d.accuracy),
        backgroundColor: '#22c55e'
      }]
    }
    return [{
      label: 'Accuracy %',
      data: this.store.overallDifficultyAccuracy().map(d => d.accuracy),
      backgroundColor: '#22c55e'
    }]
  })

  /* ─── Time ─── */
  timeLabels = computed(() => {
    if (this.store.isSubjectView()) {
      const subject = this.store.subjectOverall()?.subject
      return subject ? [subject] : []
    }
    return this.store.overallSubjectTime().map((s: OverallTimeAnalysis['subjectTime'][0]) => s.subject)
  })
  timeDataset = computed(() => {
    if (this.store.isSubjectView()) {
      const data = this.store.subjectOverall()?.timeAnalysis.avgTimePerQuestion
      return data ? [{
        label: 'Time (min)',
        data: [data],
        backgroundColor: '#6366f1',
        borderRadius: 6,
        barPercentage: 0.5,
        categoryPercentage: 0.5
      }] : []
    }
    const data = this.store.overallSubjectTime()
    if (!data.length) return []
    return [{
      label: 'Time (min)',
      data: data.map(s => s.avgTime),
      backgroundColor: ['#6366f1', '#10b981', '#f59e0b'],
      borderRadius: 6,
      barPercentage: 0.5,
      categoryPercentage: 0.5
    }]
  })

  /* ─── Test Tracking ─── */
  filterStatus = signal<'ALL' | 'ATTEMPTED' | 'MISSED'>('ALL')

  filteredTests = computed(() => {
    const status = this.filterStatus()
    let tests = this.store.testTracking()
    if (this.store.isSubjectView()) {
      tests = this.store.subjectOverall()?.testTracking ?? []
    }
    if (status === 'ALL') return tests
    return tests.filter(t => t.status === status)
  })

  setFilter(status: 'ALL' | 'ATTEMPTED' | 'MISSED') {
    this.filterStatus.set(status)
  }

  goToReport(testId: number) {
    this.router.navigate(['/analytics/test-report'], { queryParams: { testId } })
  }
}
