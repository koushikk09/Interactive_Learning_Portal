import { Injectable, signal, computed } from '@angular/core'
import { AnalyticsApiService } from '../services/api/analytics-api.service'
import { RawTestReport, SubjectPerformance, RawSubjectData } from '../models/ui/subject-performance.model'
import { SubjectAnalysis } from '../models/ui/subject-analysis.model'
import { Router, ActivatedRoute } from '@angular/router';


@Injectable({
  providedIn: 'root'
})
export class AnalyticsSignalStore {

  constructor(
    private api: AnalyticsApiService,
    private router: Router,
    private route: ActivatedRoute
  ) { }
  /* MAIN STATE */

  private reportSignal = signal<RawTestReport | null>(null)
  private subjectAnalysisSignal = signal<SubjectAnalysis | null>(null)

  loading = signal(false)
  error = signal<string | null>(null)

  selectedSubject = signal<string>('ALL')



  /* ================================
     TEST INFO
  ================================= */

  testInfo = computed(() => {

    const report = this.reportSignal()

    if (!report) return null

    return {
      title: report.test.testName,
      completedAt: report.test.submittedAt
    }

  })



  /* ================================
     SUMMARY
  ================================= */

  summary = computed(() => this.reportSignal()?.summary)



  /* ================================
     SUBJECT LIST
  ================================= */

  subjects = computed<SubjectPerformance[]>(() => {
    const rawSubjects = this.reportSignal()?.subjects ?? []
    return rawSubjects.map(s => ({
      subject: s.subjectName,
      correct: s.correct,
      wrong: s.incorrect,
      unattempted: s.unattempted,
      accuracy: s.accuracy,
      timeTaken: Math.round(s.timeTakenSeconds / 60),
      questions: s.questions
    }))
  })



  /* ================================
     SUBJECT FILTER
  ================================= */

  subjectList = computed(() => {

    const subjects = this.subjects().map(s => s.subject)

    if (subjects.length === 1) return subjects

    return ['ALL', ...subjects]

  })



  filteredSubjects = computed(() => {

    const selected = this.selectedSubject()
    const subjects = this.subjects()

    if (selected === 'ALL') return subjects

    return subjects.filter(s => s.subject === selected)

  })



  isSubjectView = computed(() => this.selectedSubject() !== 'ALL')



  isSingleSubject = computed(() => this.subjects().length === 1)



  /* ================================
     SUBJECT PERFORMANCE
  ================================= */

  subjectPerformanceValues = computed(() =>
    this.subjects().map(s => ({
      subject: s.subject,
      correct: s.correct,
      wrong: s.wrong,
      unattempted: s.unattempted
    }))
  )



  /* ================================
     SUBJECT ACCURACY
  ================================= */

  accuracyValues = computed(() =>
    this.subjects().map(s => ({

      subject: s.subject,

      accuracy: Math.round(s.accuracy * 100)

    }))
  )



  /* ================================
     TIME ANALYSIS
  ================================= */

  timeValues = computed(() =>
    this.subjects().map(s => ({
      subject: s.subject,
      time: s.timeTaken
    }))
  )



  avgTimePerQuestionValues = computed(() => {
    const rawSubjects = this.reportSignal()?.subjects ?? []
    return rawSubjects.map(s => ({
      subject: s.subjectName,
      avg: Number((s.avgTimePerQuestionSeconds / 60).toFixed(2))
    }))
  })



  /* ================================
     DIFFICULTY DISTRIBUTION
  ================================= */

  difficulty = computed(() =>
    this.reportSignal()?.difficultyDistribution
  )



  difficultyValues = computed(() => {
    const d = this.difficulty()
    if (!d) return []
    return [
      { label: 'Easy', value: d.easy },
      { label: 'Medium', value: d.medium },
      { label: 'Hard', value: d.hard }
    ]
  })

  difficultyDistributionValues = computed(() =>
    this.difficultyValues().map(v => v.value)
  )




  /* ================================
     TOPIC ANALYSIS (TEST REPORT)
  ================================ */

  weakTopicsReport = computed(() => {
    const selected = this.selectedSubject()
    if (selected !== 'ALL') {
      return this.subjectAnalysis()?.weakTopics ?? []
    }

    const report = this.reportSignal()
    return report?.weakTopics ?? []
  })

  strongTopicsReport = computed(() => {
    const selected = this.selectedSubject()
    if (selected !== 'ALL') {
      return this.subjectAnalysis()?.strongTopics ?? []
    }

    const report = this.reportSignal()
    return report?.strongTopics ?? []
  })


  /* ================================
     STRONG / WEAK SUBJECT
  ================================= */

  strengthValues = computed(() => {

    const subjects = this.subjects()

    if (subjects.length <= 1) return []

    const sorted = [...subjects].sort((a, b) => b.correct - a.correct)

    return [
      { label: 'Strong Subject', value: sorted[0].subject },
      { label: 'Weak Subject', value: sorted[sorted.length - 1].subject }
    ]

  })

  /* ================================
     ATTEMPT ANALYSIS
  ================================= */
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



  /* ================================
     SUBJECT ANALYSIS
  ================================= */

  subjectAnalysis = computed(() => this.subjectAnalysisSignal())



  subjectPerformance = computed(() => {

    const data = this.subjectAnalysis()

    if (!data) return []

    return [
      data.performance.correct,
      data.performance.wrong,
      data.performance.unattempted
    ]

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



  subjectAvgTime = computed(() => {

    const subject = this.subjectAnalysis()

    if (!subject) return 0

    const totalQuestions =
      subject.performance.correct +
      subject.performance.wrong +
      subject.performance.unattempted

    return Number((subject.timeSpent / totalQuestions).toFixed(2))

  })



  strongTopics = computed(() =>
    this.subjectAnalysis()?.strongTopics ?? []
  )



  weakTopics = computed(() =>
    this.subjectAnalysis()?.weakTopics ?? []
  )



  /* ================================
     ACTIONS
  ================================= */

  selectSubject(subject: string) {
    if (subject === 'ALL') {
      this.router.navigate([], {
        relativeTo: this.route,
        queryParams: {}
      })
    } else {
      this.router.navigate([], {
        relativeTo: this.route,
        queryParams: { subject },
        queryParamsHandling: 'merge'
      })
    }
  }

  syncSubject(subject: string) {
    this.selectedSubject.set(subject)

    if (subject === 'ALL') {
      this.subjectAnalysisSignal.set(null)
      return
    }

    this.loadSubjectAnalysis(subject)
  }



  loadTestReport(testId: string) {

    this.loading.set(true)

    this.api.getTestReport(testId).subscribe({

      next: (data) => {

        this.reportSignal.set(data)

        this.loading.set(false)

      },

      error: () => {

        this.error.set('Failed to load analytics')

        this.loading.set(false)

      }

    })

  }



  loadSubjectAnalysis(subject: string) {

    this.api.getSubjectAnalysis(subject).subscribe({

      next: (data) => {

        this.subjectAnalysisSignal.set(data)

      },

      error: () => console.error('Subject analysis failed')

    })

  }

}