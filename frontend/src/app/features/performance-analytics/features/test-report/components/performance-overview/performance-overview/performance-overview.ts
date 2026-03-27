/**
 * --------------------------------------------------------
 * Author: Srujana
 * Component: PerformanceOverviewComponent
 * --------------------------------------------------------
 * Purpose:
 * This component combines:
 * 1. Subject-wise Performance (Bar Chart)
 * 2. Difficulty Distribution (Donut Chart)
 *
 * Why this exists:
 * - Reduces multiple component rendering
 * - Optimizes performance (single change detection cycle)
 * - Groups related analytics (distribution-based insights)
 *
 * Optimization Techniques Used:
 * - Angular Signals (computed)
 * - Shared Store Access (no duplicate API calls)
 * - Reduced component tree
 * --------------------------------------------------------
 */

import { Component, computed, ChangeDetectionStrategy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { AnalyticsSignalStore } from '../../../../../store/analytics.signal-store';
import { BarChart } from '../../../../../shared/charts/bar-chart/bar-chart';
import { AnalyticsChartCard } from '../../../../../shared/charts/analytics-chart-card/analytics-chart-card/analytics-chart-card';
import { DonutChart } from '../../../../../shared/charts/donut-chart/donut-chart';
import { SubjectPerformance } from '../../../../../models/ui/subject-performance.model';



@Component({
  selector: 'app-performance-overview',
  standalone: true,
  imports: [
    CommonModule,
    AnalyticsChartCard,
    BarChart,
    DonutChart
  ],
  templateUrl: './performance-overview.html',
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class PerformanceOverviewComponent {

  constructor(public store: AnalyticsSignalStore) {}

  /* ========================================================
     SUBJECT PERFORMANCE
  ======================================================== */

  subjectLabels = computed(() =>
    this.store.filteredSubjects().map((s: SubjectPerformance) => s.subject)
  );

  subjectDatasets = computed(() => {
    const subjects = this.store.filteredSubjects();

    if (!subjects.length) return [];

    return [
      { label: 'Correct', data: subjects.map(s => s.correct), backgroundColor: '#22c55e' },
      { label: 'Wrong', data: subjects.map(s => s.wrong), backgroundColor: '#ef4444' },
      { label: 'Unattempted', data: subjects.map(s => s.unattempted), backgroundColor: '#94a3b8' }
    ];
  });

  /* ========================================================
     DIFFICULTY DISTRIBUTION
  ======================================================== */

  difficultyLabels = ['Easy', 'Medium', 'Hard'];

  difficultyValues = computed(() => {
    const diff = this.store.difficulty();
    if (!diff) return [0, 0, 0];

    return [diff.easy || 0, diff.medium || 0, diff.hard || 0];
  });

  /* ========================================================
     ACCURACY ANALYSIS
  ======================================================== */

  accuracyLabels = computed(() =>
    this.store.subjects().map((s: SubjectPerformance) => s.subject)
  );

  subjectAccuracy = computed(() =>
    this.store.subjects().map((s: SubjectPerformance) => {
      const total = s.correct + s.wrong + s.unattempted;
      return total === 0 ? 0 : Math.round((s.correct / total) * 100);
    })
  );

  difficultyAccuracy = computed(() => {
    const accuracyData = this.store.difficultyAccuracyData();
    if (!accuracyData.length) return [0, 0, 0];

    // Find accuracy for each labeled difficulty
    return this.difficultyLabels.map(label => {
      const match = accuracyData.find(d => d.difficulty.toUpperCase() === label.toUpperCase());
      return match ? Math.round(match.accuracy * 100) : 0;
    });
  });

  /* ========================================================
     TIME ANALYSIS
  ======================================================== */

  timeLabels = computed(() =>
    this.store.subjects().map((s: SubjectPerformance) => s.subject)
  );

  timeValues = computed(() =>
    this.store.subjects().map((s: SubjectPerformance) => s.timeTaken ?? 0)
  );

  timeValuesWithAvg = computed(() => {
    const times = this.store.timeValues();
    const avgs = this.store.avgTimePerQuestionValues();
    return times.map(t => {
      const avgMatch = avgs.find(a => a.subject === t.subject);
      return { ...t, avgTime: avgMatch ? avgMatch.avg : 0 };
    });
  });

  timeDataset = computed(() => [
    {
      label: 'Time (minutes)',
      data: this.timeValues(),
      backgroundColor: ['#6366f1', '#22c55e', '#f59e0b']
    }
  ]);
  /* ========================================================
   WEAK & STRONG TOPICS (SIMPLIFIED VIEW)
======================================================== */

/**
 * Weak Topics
 * --------------------------------------------------------
 * Only returns topic names (no progress/ratio)
 */
weakTopics = computed(() =>
  this.store.weakTopicsReport()?.map(t => t.topic) || []
);

/**
 * Strong Topics
 * --------------------------------------------------------
 * Only returns topic names (no progress/ratio)
 */
strongTopics = computed(() =>
  this.store.strongTopicsReport()?.map(t => t.topic) || []
);

}