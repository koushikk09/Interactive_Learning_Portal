/**
 * @author srujana
 * @purpose Signal store for performance analytics state management
 * This file contains the main signal store managing all analytics data, computed values, and API interactions
 */
import { Injectable, signal, computed, } from '@angular/core'
import { AnalyticsApiService } from '../services/api/analytics-api.service'
import { LeaderboardApiService } from '../services/api/leaderboard-api'
import { LeaderboardResponse, LeaderboardEntry } from '../models/ui/leaderboard.model'
import { RawTestReport, SubjectPerformance, RawSubjectData } from '../models/ui/subject-performance.model'
import { SubjectAnalysis } from '../models/ui/subject-analysis.model'
import { TestReportResponse } from '../models/api/test-report.response.model'
import { StudentOverallAnalyticsResponse } from '../models/api/student-overall-analytics.response.model'
import { Router, ActivatedRoute } from '@angular/router';
import {
  OverallDifficulty,
  OverallWeakStrong,
  ScoreTrendResponse,
  TestTrackingResponse,
  OverallAnalyticsResponse,
  OverallAccuracyResponse,
  OverallTimeAnalysis,
  SubjectOverallAnalytics,
  CourseItem
} from '../assets/mock-data/overall-analytics.mock';

@Injectable({
  providedIn: 'root'
})
export class AnalyticsSignalStore {

  constructor(
    private api: AnalyticsApiService,
    private leaderboardApi: LeaderboardApiService,
    private router: Router,
    private route: ActivatedRoute
  ) { }
  /* MAIN STATE */

  private reportSignal = signal<TestReportResponse | null>(null)
  private subjectAnalysisSignal = signal<SubjectAnalysis | null>(null)

  loading = signal(false)
  error = signal<string | null>(null)

  private subjectIdMap: Record<string, number> = {}

  selectedSubject = signal<string>('ALL')

  private overallSubjectSignal = signal<OverallAnalyticsResponse | null>(null)

  overallSubjects = computed(() =>
    this.overallSubjectSignal()?.subjectPerformance ?? []
  )


  private scoreTrendSignal = signal<{
    trend: { testName: string; score: number }[]
    averageScore: number
  } | null>(null)




  private overallDifficultySignal = signal<{
    easy: number
    medium: number
    hard: number
  } | null>(null)


  private overallAccuracySignal = signal<OverallAccuracyResponse | null>(null)
  private overallTimeSignal = signal<OverallTimeAnalysis | null>(null)
  private overallWeakStrongSignal = signal<OverallWeakStrong | null>(null)

  private testTrackingSignal = signal<TestTrackingResponse | null>(null)
  private subjectOverallSignal = signal<SubjectOverallAnalytics | null>(null)
  subjectOverall = computed(() => this.subjectOverallSignal())

  /* Student profile & courses */
  studentName = signal<string>('--')
  courses = signal<CourseItem[]>([])
  selectedCourseId = signal<string>('')
  selectedCourseName = computed(() => {
    const id = this.selectedCourseId()
    const list = this.courses()
    const found = list.find(c => c.id === id)
    return found ? found.name : (list[0]?.name ?? '--')
  })

  /* Login-based streak */
  streak = signal<number>(0)

  /* Leaderboard & Rank */
  private leaderboardSignal = signal<LeaderboardResponse | null>(null)
  leaderboardEntries = computed(() => this.leaderboardSignal()?.entries ?? [])

  isOverallView = computed(() => this.selectedSubject() === 'ALL')
  /* ================================
       TEST INFO
    ================================= */

  testInfo = computed(() => {

    const report = this.reportSignal()

    if (!report) return null

    return {
      title: report.test.testName,
      examName: report.test.examName,
      courseName: report.test.courseName,
      completedAt: report.test.submittedAt,
      duration: report.test.durationMinutes
    }

  })



  /* ================================
     SUMMARY
  ================================= */

  summary = computed(() => this.reportSignal()?.summary)

  scoreSummaryData = computed(() => {
    if (this.isSubjectView()) {
      const rep = this.reportSignal()
      const selected = this.selectedSubject()
      const rawSubject = rep?.subjects.find(s => (s.subjectName || (s as any).subject) === selected)
      if (rawSubject) {
        let acc = rawSubject.accuracy || 0
        if (acc <= 1 && acc > 0) acc = acc * 100
        return {
          score: rawSubject.score,
          total: rawSubject.maxScore,
          rank: undefined,
          totalStudents: undefined,
          timeTaken: Math.round(rawSubject.timeTakenSeconds / 60),
          accuracy: Math.round(acc),
          maxTime: rep?.summary.maxTime || 0
        }
      }
    }

    const summ = this.summary()
    if (summ) {
      let acc = summ.accuracy || 0
      if (acc <= 1 && acc > 0) acc = acc * 100
      return {
        ...summ,
        accuracy: Math.round(acc),
        maxTime: summ.maxTime
      }
    }
    return null
  })



  /* ================================
     SUBJECT LIST
  ================================= */

  subjects = computed<SubjectPerformance[]>(() => {
    const rawSubjects = this.reportSignal()?.subjects ?? []
    return rawSubjects.map(s => {
      // Try all possible field names backend might use
      const subjectName = s.subjectName 
        || (s as any).subject 
        || (s as any).name 
        || (s as any).subject_name
        || (s as any).title
        || 'Unknown'
      return {
        subject: subjectName,
        correct: s.correct,
        wrong: s.wrong,
        unattempted: s.unattempted,
        accuracy: s.accuracy,
        timeTaken: Math.round(s.timeTakenSeconds / 60),
        questions: s.questions
      }
    })
  })


  /* ================================
     SUBJECT FILTER
  ================================= */

  subjectList = computed(() => {
    const report = this.reportSignal()
    
    if (report?.subjects?.length) {
      // Derive subject names directly from subjects array
      // This is more reliable than availableSubjects which may be incomplete
      const subjectNames = report.subjects
        .map(s => s.subjectName 
          || (s as any).subject 
          || (s as any).name 
          || (s as any).subject_name
          || (s as any).title
        )
        .filter((name): name is string => !!name && name !== 'Unknown')
      
      if (subjectNames.length > 0) {
        return ['ALL', ...subjectNames]
      }
    }

    // Fallback to availableSubjects if it has valid data
    if (report && report.availableSubjects && report.availableSubjects.length > 1) {
      return report.availableSubjects!
    }

    // Fallback to subjectIdMap
    const mapKeys = Object.keys(this.subjectIdMap)
    if (mapKeys.length > 0) {
      return ['ALL', ...mapKeys]
    }

    // Fallback to overall analytics subjects
    const overallSubjects = this.overallSubjects()
      .map(s => s.subject)
      .filter(s => s && s !== 'Unknown')

    if (overallSubjects.length) {
      return overallSubjects.length === 1
        ? overallSubjects
        : ['ALL', ...overallSubjects]
    }

    // Last resort - use computed subjects (may contain 'Unknown')
    const reportSubjects = this.subjects()
      .map(s => s.subject)
      .filter(s => s && s !== 'Unknown')

    if (reportSubjects.length === 0) {
      return ['ALL']
    }

    return ['ALL', ...reportSubjects]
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
      subject: s.subjectName || (s as any).subject || 'Unknown',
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

  difficultyAccuracyData = computed(() => {
    return this.reportSignal()?.accuracyAnalysis?.difficultyAccuracy ?? []
  })




  /* ================================
     TOPIC ANALYSIS (TEST REPORT)
  ================================ */

  weakTopicsReport = computed(() => {
    const report = this.reportSignal()
    if (report) {
      let topics = report.weakTopics ?? []
      const selected = this.selectedSubject()
      if (selected !== 'ALL') {
        topics = topics.filter(t => t.subjectName === selected)
      }
      return topics
    }
    const selected = this.selectedSubject()
    if (selected !== 'ALL') {
      return this.subjectAnalysis()?.weakTopics ?? []
    }
    return []
  })

  strongTopicsReport = computed(() => {
    const report = this.reportSignal()
    if (report) {
      let topics = report.strongTopics ?? []
      const selected = this.selectedSubject()
      if (selected !== 'ALL') {
        topics = topics.filter(t => t.subjectName === selected)
      }
      return topics
    }
    const selected = this.selectedSubject()
    if (selected !== 'ALL') {
      return this.subjectAnalysis()?.strongTopics ?? []
    }
    return []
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
    if (this.reportSignal()) {
      const subs = this.filteredSubjects()
      if (subs.length === 1) {
        return [subs[0].correct, subs[0].wrong, subs[0].unattempted]
      }
      const summary = this.summary()
      if (summary) {
        return [summary.correct, summary.incorrect, summary.unattempted]
      }
    }

    const data = this.subjectAnalysis()

    if (!data) return []

    return [
      data.performance.correct,
      data.performance.wrong,
      data.performance.unattempted
    ]

  })



  difficultyBreakdown = computed(() => {
    if (this.reportSignal()) {
      const diff = this.difficulty()
      if (diff) return [diff.easy, diff.medium, diff.hard]
    }

    const data = this.subjectAnalysis()

    if (!data) return [0, 0, 0]

    return [
      data.difficultyBreakdown.easy,
      data.difficultyBreakdown.medium,
      data.difficultyBreakdown.hard
    ]

  })



  difficultyAccuracy = computed(() => {
    if (this.reportSignal()) {
      const diffAcc = this.difficultyAccuracyData()
      if (diffAcc && diffAcc.length > 0) {
        const easy = diffAcc.find(d => d.difficulty.toUpperCase() === 'EASY')?.accuracy || 0
        const medium = diffAcc.find(d => d.difficulty.toUpperCase() === 'MEDIUM')?.accuracy || 0
        const hard = diffAcc.find(d => d.difficulty.toUpperCase() === 'HARD')?.accuracy || 0
        return [Math.round(easy * 100), Math.round(medium * 100), Math.round(hard * 100)]
      }
    }

    const data = this.subjectAnalysis()

    if (!data) return [0, 0, 0]

    return [
      data.difficultyAccuracy.easy,
      data.difficultyAccuracy.medium,
      data.difficultyAccuracy.hard
    ]

  })



  selectedSubjectTimeSpent = computed(() => {
    if (this.reportSignal()) {
      const subs = this.filteredSubjects()
      if (subs.length === 1) return subs[0].timeTaken
    }
    return this.subjectAnalysis()?.timeSpent ?? 0
  })

  subjectAvgTime = computed(() => {

    if (this.reportSignal()) {
      const subs = this.filteredSubjects()
      if (subs.length === 1) {
         const totalQuestions = subs[0].correct + subs[0].wrong + subs[0].unattempted
         return totalQuestions > 0 ? Number((subs[0].timeTaken / totalQuestions).toFixed(2)) : 0
      }
    }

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
     STUDENT OVERALL METRICS
  ================================ */

  overallRank = computed(() => {

    const data = this.leaderboardSignal()

    if (!data) return '--'

    const me = data.entries.find(e => e.isCurrentUser)

    if (!me) return '--'

    return `${me.rank} / ${data.totalStudents}`

  })


  avgScore = computed(() => {

    const report = this.reportSignal()

    if (!report) return '--'

    return `${report.summary.score} / ${report.summary.total}`

  })


  overallAccuracy = computed(() => {

    const report = this.reportSignal()

    if (!report) return '--'

    return `${(report.summary.accuracy * 100).toFixed(1)}%`

  })


  overallDifficulty = computed(() =>
    this.overallDifficultySignal()
  )

  overallDifficultyLabels = computed(() => ['Easy', 'Medium', 'Hard'])

  overallDifficultyValues = computed(() => {

    const d = this.overallDifficulty()

    if (!d) return []

    return [d.easy, d.medium, d.hard]

  })


  /**
   * Streak will later come from backend.
   * For now we mock it.
   */

  streakDisplay = computed(() => {
    const s = this.streak()
    if (!s) return '--'
    return `${s} Days`
  })





  overallSubjectAccuracy = computed(() =>
    this.overallAccuracySignal()?.subjectAccuracy ?? []
  )

  overallDifficultyAccuracy = computed(() =>
    this.overallAccuracySignal()?.difficultyAccuracy ?? []
  )

  overallSubjectTime = computed(() =>
    this.overallTimeSignal()?.subjectTime ?? []
  )



  overallWeakChapters = computed(() =>
    this.overallWeakStrongSignal()?.weakChapters ?? []
  )

  overallStrongChapters = computed(() =>
    this.overallWeakStrongSignal()?.strongChapters ?? []
  )

  testTracking = computed(() =>
    this.testTrackingSignal()?.tests ?? []
  )

  testsAttempted = computed(() =>
    this.testTrackingSignal()?.attempted ?? 0
  )

  testsMissed = computed(() =>
    this.testTrackingSignal()?.missed ?? 0
  )
  attemptedTests = computed(() =>
    this.testTrackingSignal()?.tests.filter(t => t.status === 'ATTEMPTED') ?? []
  )

  missedTests = computed(() =>
    this.testTrackingSignal()?.tests.filter(t => t.status === 'MISSED') ?? []
  )



  initStateFromRoute() {
    this.route.queryParams.subscribe(params => {
      const subject = params['subject'] || 'ALL'
      const courseId = params['courseId'] || ''

      // 1. Handle Course Change
      if (courseId && courseId !== this.selectedCourseId()) {
        this.selectedCourseId.set(courseId)
        this.loadAllCourseData(courseId)
      }

      // 2. Handle Subject Change
      if (subject !== this.selectedSubject()) {
        this.selectedSubject.set(subject)
        if (subject === 'ALL') {
          this.subjectOverallSignal.set(null)
          this.subjectAnalysisSignal.set(null)
        } else {
          this.loadSubjectOverallAnalytics(subject)
          this.loadSubjectAnalysis(subject)
        }
      }
    })
  }

  loadAllCourseData(courseId: string) {
    this.loadLeaderboard(courseId)
    this.loadScoreTrend()
    this.loadOverallSubjectPerformance()
    this.loadOverallDifficulty()
    this.loadOverallAccuracy()
    this.loadOverallTimeAnalysis()
    this.loadOverallWeakStrong()
    this.loadTestTracking()
  }


  //overall subject specific drilldown
  subjectMetrics = computed(() => {

    const data = this.subjectOverall()

    if (!data) return null

    return data.metrics

  })


  subjectScoreTrendLabels = computed(() =>
    this.subjectOverall()?.scoreTrend.map(t => t.testName) ?? []
  )

  subjectScoreTrendValues = computed(() =>
    this.subjectOverall()?.scoreTrend.map(t => t.score) ?? []
  )

  subjectScoreTrendHighest = computed(() => {
    const vals = this.subjectScoreTrendValues()
    return vals.length ? Math.max(...vals) : '--'
  })

  subjectScoreTrendLowest = computed(() => {
    const vals = this.subjectScoreTrendValues()
    return vals.length ? Math.min(...vals) : '--'
  })

  subjectScoreTrendAverage = computed(() => {
    return this.subjectOverall()?.metrics.avgScore ?? '--'
  })


  subjectPerformanceChart = computed(() => {

    const data = this.subjectOverall()

    if (!data) return []

    return [
      {
        label: 'Correct',
        data: [data.performance.correct],
        backgroundColor: '#22c55e'
      },
      {
        label: 'Wrong',
        data: [data.performance.wrong],
        backgroundColor: '#ef4444'
      },
      {
        label: 'Unattempted',
        data: [data.performance.unattempted],
        backgroundColor: '#94a3b8'
      }
    ]

  })
  /* ================================
     STUDENT DASHBOARD STATE (New API)
  ================================= */
  private studentOverallAnalyticsSignal = signal<StudentOverallAnalyticsResponse | null>(null)

  // Computed signals for student dashboard
  studentDashboardMetrics = computed(() => this.studentOverallAnalyticsSignal()?.metrics)
  studentDashboardScoreTrend = computed(() => this.studentOverallAnalyticsSignal()?.scoreTrend)
  studentDashboardLeaderboard = computed(() => this.studentOverallAnalyticsSignal()?.leaderboard)
  studentDashboardSubjects = computed(() => this.studentOverallAnalyticsSignal()?.subjectPerformance)
  studentDashboardSubjectAccuracy = computed(() => this.studentOverallAnalyticsSignal()?.subjectAccuracy)
  studentDashboardDifficulty = computed(() => this.studentOverallAnalyticsSignal()?.difficultyDistribution)
  studentDashboardStrongChapters = computed(() => this.studentOverallAnalyticsSignal()?.strongChapters)
  studentDashboardWeakChapters = computed(() => this.studentOverallAnalyticsSignal()?.weakChapters)
  studentDashboardTestTracking = computed(() => this.studentOverallAnalyticsSignal()?.testTracking)
  studentDashboardDataContext = computed(() => this.studentOverallAnalyticsSignal()?.dataContext)

  /* ================================
     ACTIONS
  ================================= */

  selectSubject(subject: string) {
    let subjectId: number | null = null;
    if (subject !== 'ALL') {
      subjectId = this.subjectIdMap[subject];
      if (!subjectId) {
        const rep = this.reportSignal();
        if (rep) {
          const subData = rep.subjects.find(s => (s.subjectName || (s as any).subject) === subject);
          if (subData) subjectId = subData.subjectId;
        }
      }
      if (!subjectId) {
        // Fallback removed because OverallSubjectPerformance doesn't have subjectId
      }
    }

    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { 
        subject: subject === 'ALL' ? null : subject,
        subjectId: subjectId
      },
      queryParamsHandling: 'merge'
    })
  }

  syncSubject(subject: string) {

    this.selectedSubject.set(subject)

    if (subject === 'ALL') {
      this.subjectOverallSignal.set(null)
      this.subjectAnalysisSignal.set(null)
      return
    }

    this.loadSubjectOverallAnalytics(subject)
    this.loadSubjectAnalysis(subject)

  }



  loadTestReport(attemptId: string | number, subjectId?: string | number) {
    // Validate attemptId
    if (!attemptId || attemptId === 'undefined' || attemptId === 'null') {
      this.error.set('Invalid attempt ID provided')
      this.loading.set(false)
      return
    }

    this.loading.set(true)
    this.error.set(null)

    this.api.getTestReport(attemptId, subjectId).subscribe({
      next: (data) => {
        // Build subject ID map for navigation
        if (data.subjects) {
          data.subjects.forEach((s) => {
            const subjectName = s.subjectName || (s as any).subject
            if (subjectName && s.subjectId) {
              this.subjectIdMap[subjectName] = s.subjectId
            }
          })
        }
        this.reportSignal.set(data)
        this.loading.set(false)
      },
      error: (err) => {
        this.error.set(err.message || 'Failed to load test report')
        this.loading.set(false)
        console.error('Test report load failed:', err)
      }
    })
  }
  //score trend
  loadScoreTrend() {

    this.api.getScoreTrend(this.selectedCourseId()).subscribe({

      next: (data: ScoreTrendResponse) => {
        this.scoreTrendSignal.set(data)
      },

      error: () => console.error('Failed to load score trend')

    })

  }
  scoreTrendLabels = computed(() =>
    this.scoreTrendSignal()?.trend.map(t => t.testName) ?? []
  )

  scoreTrendValues = computed(() =>
    this.scoreTrendSignal()?.trend.map(t => t.score) ?? []
  )

  scoreTrendAverage = computed(() =>
    this.scoreTrendSignal()?.averageScore ?? '--'
  )

  scoreTrendHighest = computed(() => {
    const vals = this.scoreTrendValues()
    return vals.length ? Math.max(...vals) : '--'
  })

  scoreTrendLowest = computed(() => {
    const vals = this.scoreTrendValues()
    return vals.length ? Math.min(...vals) : '--'
  })
  //overall subject performance 
  loadOverallSubjectPerformance() {

    this.api.getOverallSubjectPerformance(this.selectedCourseId()).subscribe({

      next: (data: OverallAnalyticsResponse) => {
        this.overallSubjectSignal.set(data)
      },

      error: () => console.error('Failed to load overall subject analytics')

    })

  }


  loadOverallDifficulty() {

    this.api.getOverallDifficulty(this.selectedCourseId()).subscribe({

      next: (data) => {
        this.overallDifficultySignal.set(data)
      },

      error: () => console.error('Failed to load overall difficulty')

    })

  }

  loadSubjectAnalysis(subject: string) {

    this.api.getSubjectAnalysis(subject).subscribe({

      next: (data: SubjectAnalysis) => {

        this.subjectAnalysisSignal.set(data)

      },

      error: () => console.error('Subject analysis failed')

    })

  }
  loadOverallAccuracy() {
    this.api.getOverallAccuracy(this.selectedCourseId()).subscribe({
      next: (data) => this.overallAccuracySignal.set(data),
      error: () => console.error('Accuracy load failed')
    })
  }

  loadOverallTimeAnalysis() {
    this.api.getOverallTimeAnalysis(this.selectedCourseId()).subscribe({
      next: (data) => this.overallTimeSignal.set(data),
      error: () => console.error('Time load failed')
    })
  }


  loadOverallWeakStrong() {

    this.api.getOverallWeakStrong(this.selectedCourseId()).subscribe({
      next: (data) => this.overallWeakStrongSignal.set(data),
      error: () => console.error('Weak/Strong failed')
    })

  }

  loadTestTracking() {

    this.api.getTestTracking(this.selectedCourseId()).subscribe({
      next: (data) => this.testTrackingSignal.set(data),
      error: () => console.error('Test tracking failed')
    })

  }


  loadSubjectOverallAnalytics(subject: string) {

    this.api.getSubjectOverallAnalytics(subject).subscribe({

      next: (data) => {
        this.subjectOverallSignal.set(data)
      },

      error: () => console.error('Subject overall failed')

    })

  }

  loadLoginStreak() {
    this.api.getLoginStreak().subscribe({
      next: (data) => this.streak.set(data.streak),
      error: () => console.error('Login streak load failed')
    })
  }

  loadStudentProfile() {
    this.api.getStudentProfile().subscribe({
      next: (data) => this.studentName.set(data.name),
      error: () => console.error('Student profile load failed')
    })
  }

  loadCourses() {
    this.api.getCourses().subscribe({
      next: (data) => {
        this.courses.set(data.courses)
        if (data.courses.length) {
          const urlId = this.route.snapshot.queryParams['courseId']
          const exists = data.courses.some(c => c.id === urlId)
          if (exists) {
            this.selectCourse(urlId)
          } else {
            this.selectCourse(data.courses[0].id)
          }
        }
      },
      error: () => console.error('Courses load failed')
    })
  }

  selectCourse(id: string) {
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { courseId: id },
      queryParamsHandling: 'merge'
    })
  }

  loadLeaderboard(courseId: string) {
    this.leaderboardApi.getLeaderboard(courseId).subscribe({
      next: (data) => this.leaderboardSignal.set(data),
      error: () => console.error('Leaderboard load failed')
    })
  }

  /* ================================
     STUDENT DASHBOARD ACTIONS (New API)
  ================================= */

  /**
   * Load student enrollments for course dropdown
   * GET /api/analytics/student/enrollments
   */
  loadStudentEnrollments() {
    this.loading.set(true)
    this.api.getStudentEnrollments().subscribe({
      next: (data) => {
        this.studentName.set(data.studentName)
        const courseItems: CourseItem[] = data.courses.map(c => ({
          id: c.courseId.toString(),
          name: c.courseName
        }))
        this.courses.set(courseItems)
        // Auto-select default course
        const defaultCourse = courseItems.find(c => c.id === data.defaultCourseId.toString())
        if (defaultCourse) {
          this.selectedCourseId.set(defaultCourse.id)
        }
        this.loading.set(false)
      },
      error: (err) => {
        this.error.set('Failed to load enrollments')
        this.loading.set(false)
        console.error('Enrollments load failed:', err)
      }
    })
  }

  /**
   * Load student overall analytics
   * GET /api/analytics/student/overall?courseId={courseId}&last={last}&subjectId={subjectId}
   */
  loadStudentOverallAnalytics(
    courseId: string | number,
    last: number = 5,
    subjectId?: string | number
  ) {
    this.loading.set(true)
    this.api.getStudentOverallAnalytics(courseId, last, subjectId).subscribe({
      next: (data) => {
        this.studentOverallAnalyticsSignal.set(data)
        this.studentName.set(data.studentName)
        this.streak.set(data.metrics.streak)
        this.loading.set(false)
      },
      error: (err) => {
        this.error.set('Failed to load student analytics')
        this.loading.set(false)
        console.error('Student analytics load failed:', err)
      }
    })
  }
}