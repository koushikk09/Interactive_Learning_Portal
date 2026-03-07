import { Injectable, signal, computed } from '@angular/core';
import { AnalyticsApiService } from '../services/api/analytics-api.service';
import { SubjectPerformance } from '../models/ui/subject-performance.model';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsSignalStore {

  constructor(private api: AnalyticsApiService) {}

  private reportSignal = signal<any | null>(null);

  loading = signal(false);
  error = signal<string | null>(null);

  // NEW: selected subject filter
  selectedSubject = signal<string>('ALL');

  /* SELECTORS */
  isSingleSubject = computed(() => {

  const subjects = this.subjects();

  return subjects.length === 1;

});
filteredSubjects = computed(() => {

  const selected = this.selectedSubject();
  const subjects = this.subjects();

  if (selected === 'ALL') return subjects;

  return subjects.filter(s => s.subject === selected);

});
attemptAnalysis = computed(() => {

  const subjects = this.subjects();

  if (subjects.length !== 1) return null;

  const subject = subjects[0];

  return {
    correct: subject.correct,
    wrong: subject.wrong,
    unattempted: subject.unattempted
  };

});

  testInfo = computed(() => this.reportSignal()?.test);

  summary = computed(() => this.reportSignal()?.summary);

  subjects = computed<SubjectPerformance[]>(() =>
    this.reportSignal()?.subjects ?? []
  );

  difficulty = computed(() => this.reportSignal()?.difficulty);

  weakChapters = computed(() => this.reportSignal()?.weakChapters ?? []);

  strongChapters = computed(() => this.reportSignal()?.strongChapters ?? []);

  // NEW: Subject list for filter buttons
  subjectList = computed(() => {

  const subjects = this.subjects().map(s => s.subject);

  if (subjects.length === 1) {
    return subjects;
  }

  return ['ALL', ...subjects];

});

  /* ACTION */

  selectSubject(subject: string) {
    this.selectedSubject.set(subject);
  }

  loadTestReport(testId: string) {

    this.loading.set(true);

    this.api.getTestReport(testId).subscribe({

      next: (data) => {

        this.reportSignal.set(data);

        this.loading.set(false);

      },

      error: () => {

        this.error.set("Failed to load analytics");

        this.loading.set(false);

      }

    });

  }

}