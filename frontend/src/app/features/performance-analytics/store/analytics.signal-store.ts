import { Injectable, signal, computed } from '@angular/core';
import { AnalyticsApiService } from '../services/api/analytics-api.service';
import { SubjectPerformance } from '../models/ui/subject-performance.model';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsSignalStore {

  constructor(private api: AnalyticsApiService) { }

  private reportSignal = signal<any | null>(null);
  private subjectAnalysisSignal = signal<any | null>(null)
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
  subjectAnalysis = computed(() => this.subjectAnalysisSignal())

  subjectPerformance = computed(() => {
    const data = this.subjectAnalysis()
    if (!data) return []

    return [
      data.performance.correct,
      data.performance.wrong,
      data.performance.unattempted
    ]
  });
  subjectAvgTime = computed(() => {

    const subject = this.subjectAnalysis()

    if (!subject) return 0

    const totalQuestions =
      subject.performance.correct +
      subject.performance.wrong +
      subject.performance.unattempted

    return Number((subject.timeSpent / totalQuestions).toFixed(2))

  })



  difficultyBreakdown = computed(() => {
    const data = this.subjectAnalysis()
    if (!data) return [0, 0, 0]

    return [
      data.difficultyBreakdown.easy,
      data.difficultyBreakdown.medium,
      data.difficultyBreakdown.hard
    ]
  })

  difficultyAccuracy = computed(() => {
    const data = this.subjectAnalysis()
    if (!data) return [0, 0, 0]

    return [
      data.difficultyAccuracy.easy,
      data.difficultyAccuracy.medium,
      data.difficultyAccuracy.hard
    ]
  })

  strongTopics = computed(() =>
    this.subjectAnalysis()?.strongTopics ?? []
  )

  weakTopics = computed(() =>
    this.subjectAnalysis()?.weakTopics ?? []
  )
  loadSubjectAnalysis(subject: string) {

    this.api.getSubjectAnalysis(subject).subscribe({
      next: data => this.subjectAnalysisSignal.set(data),
      error: () => console.error("Subject analysis failed")
    })

  }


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
  subjectTime = computed(() =>

    this.subjects().map(s => ({

      subject: s.subject,
      timeTaken: s.timeTaken

    }))

  );

  /* SUBJECT PERFORMANCE VALUES */
  subjectPerformanceValues = computed(() =>
    this.subjects().map(s => ({
      subject: s.subject,
      correct: s.correct,
      wrong: s.wrong,
      unattempted: s.unattempted
    }))
  );

  /* DIFFICULTY VALUES */
  difficultyValues = computed(() => {
    const d = this.difficulty();
    if (!d) return [];
    return [
      { label: 'Easy', value: d.easy },
      { label: 'Medium', value: d.medium },
      { label: 'Hard', value: d.hard }
    ];
  });

  /* SUBJECT ACCURACY VALUES */
  accuracyValues = computed(() =>
    this.subjects().map(s => {
      const total = s.correct + s.wrong + s.unattempted;
      const accuracy = Math.round((s.correct / total) * 100);
      return { subject: s.subject, accuracy };
    })
  );

  /* SUBJECT TIME VALUES */
  timeValues = computed(() =>
    this.subjects().map(s => ({
      subject: s.subject,
      time: s.timeTaken
    }))
  );

  /* STRONG / WEAK VALUES */
  strengthValues = computed(() => {
    const subjects = this.subjects();
    if (subjects.length <= 1) return [];
    const sorted = [...subjects].sort((a, b) => b.correct - a.correct);
    return [
      { label: 'Strong Subject', value: sorted[0].subject },
      { label: 'Weak Subject', value: sorted[sorted.length - 1].subject }
    ];
  });
  avgTimePerQuestionValues = computed(() =>
    this.subjects().map(s => ({
      subject: s.subject,
      avg: Number((s.timeTaken / s.questions).toFixed(2))
    }))
  );



  /* ACTION */

  selectSubject(subject: string) {

    this.selectedSubject.set(subject)

    // If user clicks ALL → show full test report
    if (subject === 'ALL') {
      return
    }

    // Otherwise load subject analysis
    this.loadSubjectAnalysis(subject)

  }
  isSubjectView = computed(() => {

    const subject = this.selectedSubject()

    return subject !== 'ALL'

  })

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