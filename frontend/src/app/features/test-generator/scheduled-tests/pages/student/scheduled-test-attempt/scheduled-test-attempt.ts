import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit, computed, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Subscription } from 'rxjs';
import {
  ScheduledPaletteGroup,
  ScheduledPaletteItem,
  ScheduledQuestionStatus,
  ScheduledTestPaletteComponent,
} from '../../../components/student/scheduled-test-palette/scheduled-test-palette';
import { ScheduledTestAttemptSummaryComponent } from '../../../components/student/scheduled-test-attempt-summary/scheduled-test-attempt-summary';
import {
  ScheduledTestHeaderComponent,
  ScheduledTestHeaderSubject,
} from '../../../components/student/scheduled-test-header/scheduled-test-header';
import { ScheduledTestQuestionPanelComponent } from '../../../components/student/scheduled-test-question-panel/scheduled-test-question-panel';
import {
  ScheduledSubjectSummary,
  ScheduledSubmitTestPayload,
  ScheduledTestAttempt,
  ScheduledTestAttemptQuestion,
  ScheduledTestRunnerService,
} from '../../../services/scheduled-test-runner.service';

type AnswerMap = Record<number, number[]>;
type NumericalAnswerMap = Record<number, string>;
type FlagMap = Record<number, boolean>;

interface ScheduledDraftState {
  answers: AnswerMap;
  numericalAnswers: NumericalAnswerMap;
  review: FlagMap;
  visited: FlagMap;
  currentIndex: number;
}

interface ScheduledSectionTab {
  id: 'other' | 'nat';
  label: string;
  count: number;
  questionIndexes: number[];
  active: boolean;
  disabled: boolean;
}

const EMPTY_ATTEMPT_QUESTION: ScheduledTestAttemptQuestion = {
  id: 0,
  question: {
    id: 0,
    subjectId: null,
    subjectName: null,
    questionText: '',
    questionType: '',
    marks: null,
    numericalMin: null,
    numericalMax: null,
    options: [],
    correctAnswerText: null,
  },
  selectedOptionId: null,
  selectedOptionIds: [],
  correct: false,
  marksObtained: null,
  maxMarks: null,
};

@Component({
  selector: 'app-scheduled-test-attempt-page',
  standalone: true,
  imports: [
    CommonModule,
    ScheduledTestHeaderComponent,
    ScheduledTestQuestionPanelComponent,
    ScheduledTestAttemptSummaryComponent,
    ScheduledTestPaletteComponent,
  ],
  templateUrl: './scheduled-test-attempt.html',
  styleUrl: './scheduled-test-attempt.css',
})
export class ScheduledTestAttemptPage implements OnInit, OnDestroy {
  private routeSub?: Subscription;
  private timerHandle: ReturnType<typeof setInterval> | null = null;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly runnerService: ScheduledTestRunnerService,
  ) {}

  scheduledTestId = 0;
  runnerTestId = 0;

  loading = signal(true);
  error = signal('');
  submissionError = signal('');
  submitting = signal(false);

  title = signal('');
  examCode = signal('');
  candidateName = signal('');

  attempt = signal<ScheduledTestAttempt | null>(null);
  currentQuestionIndex = signal(0);
  remainingSeconds = signal(0);

  answers = signal<AnswerMap>({});
  numericalAnswers = signal<NumericalAnswerMap>({});
  reviewFlags = signal<FlagMap>({});
  visitedFlags = signal<FlagMap>({});
  subjectNameMap = signal<Record<number, string>>({});

  questions = computed(() => this.attempt()?.testAttemptQuestions ?? []);

  currentQuestion = computed(
    () => this.questions()[this.currentQuestionIndex()] ?? EMPTY_ATTEMPT_QUESTION,
  );
  currentSelections = computed(() => this.answers()[this.currentQuestion().id] ?? []);
  currentNumericalAnswer = computed(() => this.numericalAnswers()[this.currentQuestion().id] ?? '');
  currentMarkedForReview = computed(() => !!this.reviewFlags()[this.currentQuestion().id]);
  currentHasSelection = computed(() => {
    const selected = this.currentSelections();
    if (selected.length > 0) {
      return true;
    }

    return this.currentNumericalAnswer().trim().length > 0;
  });

  currentQuestionNumber = computed(() => this.currentQuestionIndex() + 1);

  totalQuestions = computed(() => this.questions().length);
  isFirstQuestion = computed(() => this.currentQuestionIndex() === 0);
  isLastQuestion = computed(() => this.currentQuestionIndex() >= this.totalQuestions() - 1);

  headerSubjects = computed<ScheduledTestHeaderSubject[]>(() => {
    const names = this.subjectNameMap();
    const counts = new Map<string, ScheduledTestHeaderSubject>();

    this.questions().forEach(question => {
      const subjectId = question.question.subjectId ?? null;
      const label =
        (subjectId != null ? names[subjectId] : null) ||
        question.question.subjectName ||
        this.examCode() ||
        'Assessment';
      const key = `${subjectId ?? 'na'}:${label}`;
      const existing = counts.get(key);

      if (existing) {
        existing.count += 1;
        return;
      }

      counts.set(key, {
        id: subjectId,
        label,
        count: 1,
      });
    });

    return Array.from(counts.values());
  });

  activeSubjectId = computed(() => this.currentQuestion().question.subjectId ?? null);

  currentSubjectQuestionIndexes = computed(() => {
    const subjectId = this.activeSubjectId();
    return this.questions()
      .map((question, index) => ({ question, index }))
      .filter(({ question }) => (question.question.subjectId ?? null) === subjectId)
      .map(({ index }) => index);
  });

  currentSubjectSections = computed(() => {
    const sections = new Map<'other' | 'nat', number[]>();
    const activeSubjectId = this.activeSubjectId();

    this.questions().forEach((question, index) => {
      if ((question.question.subjectId ?? null) !== activeSubjectId) {
        return;
      }

      const sectionId = this.sectionIdForQuestion(question);
      const existing = sections.get(sectionId) ?? [];
      existing.push(index);
      sections.set(sectionId, existing);
    });

    return (['other', 'nat'] as const)
      .map(sectionId => ({
        id: sectionId,
        label: this.sectionLabel(sectionId),
        count: (sections.get(sectionId) ?? []).length,
        questionIndexes: sections.get(sectionId) ?? [],
      }))
      .filter(section => section.count > 0);
  });

  activeSectionId = computed<'other' | 'nat' | null>(() => {
    const currentQuestion = this.currentQuestion();
    if (currentQuestion?.id) {
      return this.sectionIdForQuestion(currentQuestion);
    }

    return this.currentSubjectSections()[0]?.id ?? null;
  });

  sectionTabs = computed<ScheduledSectionTab[]>(() => {
    const activeSectionId = this.activeSectionId();

    return this.currentSubjectSections().map(section => ({
      ...section,
      active: activeSectionId === section.id,
      disabled: section.questionIndexes.length === 0,
    }));
  });

  paletteItems = computed<ScheduledPaletteItem[]>(() =>
    this.questions().map((question, index) => ({
      index,
      label: `${index + 1}`.padStart(2, '0'),
      status: this.getQuestionStatus(question),
      active: index === this.currentQuestionIndex(),
    })),
  );
  paletteGroups = computed<ScheduledPaletteGroup[]>(() => {
    const groups = new Map<string, ScheduledPaletteGroup>();

    this.questions().forEach((question, index) => {
      const subjectId = question.question.subjectId ?? null;
      const subjectLabel = this.questionSubjectLabel(question);
      const key = `${subjectId ?? 'na'}:${subjectLabel}`;
      const item: ScheduledPaletteItem = {
        index,
        label: `${index + 1}`.padStart(2, '0'),
        status: this.getQuestionStatus(question),
        active: index === this.currentQuestionIndex(),
      };

      const existing = groups.get(key);
      if (existing) {
        existing.items.push(item);
        existing.active = existing.active || item.active;
        return;
      }

      groups.set(key, {
        subjectId,
        subjectLabel,
        sectionLabel: null,
        active: item.active,
        items: [item],
      });
    });

    return Array.from(groups.values());
  });
  visiblePaletteGroups = computed<ScheduledPaletteGroup[]>(() => {
    const groups = this.paletteGroups();
    const activeSubjectId = this.activeSubjectId();
    const activeSection = this.currentSubjectSections().find(
      section => section.id === this.activeSectionId(),
    );
    const activeSectionIndexes = new Set(activeSection?.questionIndexes ?? []);

    const matchingGroups = groups
      .filter(group => (group.subjectId ?? null) === activeSubjectId)
      .map(group => ({
        ...group,
        sectionLabel: activeSection?.label ?? null,
        items: activeSection
          ? group.items.filter(item => activeSectionIndexes.has(item.index))
          : group.items,
      }))
      .filter(group => group.items.length > 0);

    return matchingGroups.length ? matchingGroups : groups;
  });

  formattedRemainingTime = computed(() => this.formatDuration(this.remainingSeconds()));
  answeredCount = computed(
    () =>
      this.paletteItems().filter(
        item => item.status === 'answered' || item.status === 'answeredMarked',
      ).length,
  );
  pendingCount = computed(
    () =>
      this.paletteItems().filter(
        item => item.status === 'notVisited' || item.status === 'notAnswered',
      ).length,
  );
  reviewCount = computed(
    () =>
      this.paletteItems().filter(
        item => item.status === 'markedReview' || item.status === 'answeredMarked',
      ).length,
  );

  ngOnInit(): void {
    this.routeSub = this.route.paramMap.subscribe(params => {
      this.scheduledTestId = Number(params.get('scheduledTestId'));
      this.runnerTestId = Number(params.get('runnerTestId'));
      console.log(`Loading scheduled test with ID: ${this.scheduledTestId}`);
      console.log(`Loading runner test with ID: ${this.runnerTestId}`);
      this.bootstrap();
    });
  }

  ngOnDestroy(): void {
    this.stopTimer();
    this.routeSub?.unsubscribe();
  }

  private bootstrap(): void {
    this.stopTimer();
    this.loading.set(true);
    this.error.set('');
    this.submissionError.set('');
    this.submitting.set(false);
    this.attempt.set(null);
    this.answers.set({});
    this.numericalAnswers.set({});
    this.reviewFlags.set({});
    this.visitedFlags.set({});
    this.currentQuestionIndex.set(0);

    const query = this.route.snapshot.queryParamMap;
    this.title.set(query.get('testName') ?? '');
    this.examCode.set(query.get('examCode') ?? '');
    this.candidateName.set(query.get('candidateName') ?? '');

    this.loadSubjectNames();
    this.loadFallbackTestDetails();
    this.loadOrCreateAttempt();
  }

  private loadSubjectNames(): void {
    this.runnerService.getSubjects().subscribe({
      next: (subjects) => {
        this.subjectNameMap.set(
          subjects.reduce<Record<number, string>>((acc, subject: ScheduledSubjectSummary) => {
            acc[subject.id] = subject.name;
            return acc;
          }, {}),
        );
      },
      error: () => {
        this.subjectNameMap.set({});
      },
    });
  }

  private loadFallbackTestDetails(): void {
    if (!this.runnerTestId || this.title()) {
      return;
    }

    this.runnerService.getTestDetails(this.runnerTestId).subscribe({
      next: detail => {
        if (!this.title()) {
          this.title.set(this.normalizeGenericTestTitle(detail.testName));
        }
      },
      error: () => {
        // Keep the UI usable even when the fallback metadata request fails.
      },
    });
  }

  private loadOrCreateAttempt(): void {
    const cachedAttemptId = this.readCachedAttemptId();
    if (cachedAttemptId) {
      this.runnerService.getAttempt(cachedAttemptId).subscribe({
        next: attempt => this.acceptAttempt(attempt),
        error: () => this.startNewAttempt(),
      });
      return;
    }

    this.startNewAttempt();
  }

  private startNewAttempt(): void {
   // console.log(`No cached attempt found. Starting a new attempt for test ID: ${this.runnerTestId}`);
    this.runnerService.startAttempt(this.runnerTestId).subscribe({
      next: attempt => this.acceptAttempt(attempt),
      error: error => {
        console.error('Failed to start scheduled test attempt:', error);
        this.error.set('Unable to start the scheduled test right now.');
        this.loading.set(false);
      },
    });
  }

  private acceptAttempt(attempt: ScheduledTestAttempt): void {
    if ((attempt.status ?? '').toUpperCase() === 'SUBMITTED') {
      this.navigateToResults(attempt);
      return;
    }
    console.log('Loaded attempt details:', attempt);
    this.attempt.set(attempt);
    this.error.set('');
    this.submissionError.set('');
    this.writeCachedAttemptId(attempt.id);
    this.restoreDraft(attempt);
    this.startTimer(attempt);
    this.loading.set(false);
  }

  private restoreDraft(attempt: ScheduledTestAttempt): void {
    const attemptQuestions = attempt.testAttemptQuestions ?? [];
    const persistedSelections = attemptQuestions.reduce<AnswerMap>((acc, question) => {
      const selected = question.selectedOptionIds?.length
        ? question.selectedOptionIds
        : question.selectedOptionId != null
          ? [question.selectedOptionId]
          : [];

      if (selected.length) {
        acc[question.id] = [...selected];
      }

      return acc;
    }, {});
    const persistedNumericalAnswers = attemptQuestions.reduce<NumericalAnswerMap>((acc, question) => {
      const numericalAnswer = question.numericalAnswer?.trim();
      if (numericalAnswer) {
        acc[question.id] = numericalAnswer;
      }

      return acc;
    }, {});

    const draft = this.readDraft(attempt.id);
    const maxIndex = Math.max(attemptQuestions.length - 1, 0);
    const restoredIndex = Math.min(Math.max(draft?.currentIndex ?? 0, 0), maxIndex);

    this.answers.set(draft?.answers ?? persistedSelections);
    this.numericalAnswers.set(draft?.numericalAnswers ?? persistedNumericalAnswers);
    this.reviewFlags.set(draft?.review ?? {});
    this.visitedFlags.set(draft?.visited ?? {});
    this.currentQuestionIndex.set(restoredIndex);
    this.markCurrentQuestionVisited();
    this.persistDraft();
  }

  private startTimer(attempt: ScheduledTestAttempt): void {
    this.stopTimer();

    const startedAt = attempt.startedAt ? new Date(attempt.startedAt) : null;
    const durationMinutes = attempt.durationMinutes ?? null;

    if (!startedAt || Number.isNaN(startedAt.getTime()) || !durationMinutes) {
      this.remainingSeconds.set(0);
      return;
    }

    const deadline = startedAt.getTime() + durationMinutes * 60 * 1000;

    const tick = () => {
      const seconds = Math.max(0, Math.floor((deadline - Date.now()) / 1000));
      this.remainingSeconds.set(seconds);

      if (seconds <= 0) {
        this.stopTimer();
        this.submitTest(true);
      }
    };

    tick();
    this.timerHandle = setInterval(tick, 1000);
  }

  private stopTimer(): void {
    if (!this.timerHandle) {
      return;
    }

    clearInterval(this.timerHandle);
    this.timerHandle = null;
  }

  selectOption(optionId: number): void {
    const question = this.currentQuestion();
    if (!question.id) {
      return;
    }

    const key = question.id;
    const selected = this.answers()[key] ?? [];

    const nextSelections = this.isMultiSelect(question)
      ? selected.includes(optionId)
        ? selected.filter(id => id !== optionId)
        : [...selected, optionId]
      : [optionId];

    this.answers.update(state => {
      const nextState = { ...state };

      if (nextSelections.length) {
        nextState[key] = nextSelections;
      } else {
        delete nextState[key];
      }

      return nextState;
    });

    this.markQuestionVisited(question.id);
    this.persistDraft();
  }

  clearResponse(): void {
    const question = this.currentQuestion();
    if (!question.id) {
      return;
    }

    this.answers.update(state => {
      const nextState = { ...state };
      delete nextState[question.id];
      return nextState;
    });
    this.numericalAnswers.update(state => {
      const nextState = { ...state };
      delete nextState[question.id];
      return nextState;
    });

    this.markQuestionVisited(question.id);
    this.persistDraft();
  }

  updateNumericalAnswer(value: string): void {
    const question = this.currentQuestion();
    if (!question.id || !this.isNumericalQuestion(question)) {
      return;
    }

    const normalized = value.trim();
    this.numericalAnswers.update(state => {
      const nextState = { ...state };
      if (normalized) {
        nextState[question.id] = normalized;
      } else {
        delete nextState[question.id];
      }
      return nextState;
    });

    this.markQuestionVisited(question.id);
    this.persistDraft();
  }

  saveAndNext(): void {
    this.goToQuestion(this.currentQuestionIndex() + 1);
  }

  toggleReview(): void {
    const question = this.currentQuestion();
    if (!question.id) {
      return;
    }

    this.reviewFlags.update(state => ({
      ...state,
      [question.id]: !state[question.id],
    }));

    this.markQuestionVisited(question.id);
    this.persistDraft();
  }

  markForReviewAndNext(): void {
    const question = this.currentQuestion();
    if (!question.id) {
      return;
    }

    this.reviewFlags.update(state => ({
      ...state,
      [question.id]: true,
    }));

    this.markQuestionVisited(question.id);
    this.persistDraft();
    this.goToQuestion(this.currentQuestionIndex() + 1);
  }

  goToQuestion(index: number): void {
    const total = this.totalQuestions();
    if (total === 0) {
      return;
    }

    const nextIndex = Math.max(0, Math.min(index, total - 1));
    this.currentQuestionIndex.set(nextIndex);
    this.markCurrentQuestionVisited();
    this.persistDraft();
  }

  jumpToSubject(subjectId: number | null): void {
    const targetIndex = this.questions().findIndex(question => (question.question.subjectId ?? null) === subjectId);
    if (targetIndex >= 0) {
      this.goToQuestion(targetIndex);
    }
  }

  jumpToSection(sectionId: 'other' | 'nat'): void {
    const tab = this.sectionTabs().find(section => section.id === sectionId);
    const targetIndex = tab?.questionIndexes?.[0];
    if (targetIndex != null) {
      this.goToQuestion(targetIndex);
    }
  }

  previousQuestion(): void {
    this.goToQuestion(this.currentQuestionIndex() - 1);
  }

  nextQuestion(): void {
    this.goToQuestion(this.currentQuestionIndex() + 1);
  }

  questionSubjectLabel(question: ScheduledTestAttemptQuestion): string {
    const subjectId = question.question.subjectId ?? null;
    return (subjectId != null ? this.subjectNameMap()[subjectId] : null) || question.question.subjectName || this.examCode() || 'Assessment';
  }

  questionTypeLabel(question: ScheduledTestAttemptQuestion): string {
    const type = (question.question.questionType ?? '').trim().toUpperCase();
    if (!type) {
      return 'Question';
    }

    return type.replace(/_/g, ' ');
  }

  submitTest(fromTimer = false): void {
    const activeAttempt = this.attempt();
    if (!activeAttempt?.id || this.submitting()) {
      return;
    }

    if (!fromTimer) {
      const reviewCount = this.reviewCount();
      const pendingCount = this.pendingCount();
      const warningLines: string[] = [];

      if (reviewCount > 0) {
        warningLines.push(
          `${reviewCount} question${reviewCount === 1 ? ' is' : 's are'} still marked for review.`,
        );
      }

      if (pendingCount > 0) {
        warningLines.push(
          `${pendingCount} question${pendingCount === 1 ? ' is' : 's are'} still unanswered or not visited.`,
        );
      }

      const message = warningLines.length
        ? `${warningLines.join('\n')}\n\nSubmit the scheduled test now?`
        : 'Submit the scheduled test now?';

      if (!window.confirm(message)) {
        return;
      }
    }

    this.submitting.set(true);
    this.submissionError.set('');

    const payload: ScheduledSubmitTestPayload = {
      answers: this.questions()
        .map(question => {
          const selected = this.answers()[question.id] ?? [];
          return {
            attemptQuestionId: question.id,
            selectedOptionId: selected[0] ?? null,
            selectedOptionIds: selected,
            numericalAnswer: this.isNumericalQuestion(question)
              ? (this.numericalAnswers()[question.id] ?? '').trim() || null
              : null,
          };
        })
        .filter(answer => answer.selectedOptionIds.length > 0 || !!answer.numericalAnswer),
    };
     console.log('Submitting test with payload:', payload);
    this.runnerService.submitTest(activeAttempt.id, payload).subscribe({
      next: submittedAttempt => {
        this.submitting.set(false);
        this.clearPersistedState(activeAttempt.id);
        this.navigateToResults(submittedAttempt);
      },
      error: error => {
        console.error('Failed to submit scheduled test:', error);
        this.submitting.set(false);
        this.submissionError.set(
          error?.error?.message || 'Unable to submit the scheduled test right now.',
        );
      },
    });
  }

  goBackToScheduledTests(): void {
    void this.router.navigate(['/student/test-generator'], {
      queryParams: { tab: 'scheduled' },
    });
  }

  private navigateToResults(attempt: ScheduledTestAttempt): void {
    void this.router.navigate(
      ['/exam/scheduled-tests', this.scheduledTestId, 'results', attempt.id],
      {
        queryParams: this.route.snapshot.queryParams,
        state: { attempt },
      },
    );
  }

  private getQuestionStatus(question: ScheduledTestAttemptQuestion): ScheduledQuestionStatus {
    const answered = this.hasResponse(question);
    const marked = !!this.reviewFlags()[question.id];
    const visited = !!this.visitedFlags()[question.id];

    if (marked && answered) {
      return 'answeredMarked';
    }

    if (marked) {
      return 'markedReview';
    }

    if (answered) {
      return 'answered';
    }

    if (visited) {
      return 'notAnswered';
    }

    return 'notVisited';
  }

  private isMultiSelect(question: ScheduledTestAttemptQuestion): boolean {
    const type = (question.question.questionType ?? '').trim().toUpperCase();
    return type === 'MSQ' || type === 'MULTI_SELECT' || type === 'MULTI_CORRECT';
  }

  private isNumericalQuestion(question: ScheduledTestAttemptQuestion): boolean {
    const type = (question.question.questionType ?? '').trim().toUpperCase();
    return type === 'NAT' || type === 'NUMERICAL';
  }

  private sectionIdForQuestion(question: ScheduledTestAttemptQuestion): 'other' | 'nat' {
    return this.isNumericalQuestion(question) ? 'nat' : 'other';
  }

  private sectionLabel(sectionId: 'other' | 'nat'): string {
    return sectionId === 'nat' ? 'Section B' : 'Section A';
  }

  private hasResponse(question: ScheduledTestAttemptQuestion): boolean {
    const selected = this.answers()[question.id] ?? [];
    if (selected.length > 0) {
      return true;
    }

    if (!this.isNumericalQuestion(question)) {
      return false;
    }

    return (this.numericalAnswers()[question.id] ?? '').trim().length > 0;
  }

  private markCurrentQuestionVisited(): void {
    const questionId = this.currentQuestion().id;
    if (questionId) {
      this.markQuestionVisited(questionId);
    }
  }

  private markQuestionVisited(questionId: number): void {
    this.visitedFlags.update(state => ({
      ...state,
      [questionId]: true,
    }));
  }

  private normalizeGenericTestTitle(value: string | null | undefined): string {
    const normalized = (value ?? '').trim();
    if (!normalized) {
      return '';
    }

    return normalized.replace(/^SME_SCHEDULED_\d+_/, '').trim() || normalized;
  }

  private formatDuration(totalSeconds: number): string {
    const safeSeconds = Math.max(0, totalSeconds);
    const hours = Math.floor(safeSeconds / 3600);
    const minutes = Math.floor((safeSeconds % 3600) / 60);
    const seconds = safeSeconds % 60;

    return [hours, minutes, seconds].map(value => value.toString().padStart(2, '0')).join(':');
  }

  private attemptCacheKey(): string {
    return `scheduled-test-attempt:${this.runnerTestId}`;
  }

  private draftCacheKey(attemptId: number): string {
    return `scheduled-test-draft:${attemptId}`;
  }

  private readCachedAttemptId(): number | null {
    const raw = sessionStorage.getItem(this.attemptCacheKey());
    const value = raw ? Number(raw) : NaN;
    return Number.isFinite(value) && value > 0 ? value : null;
  }

  private writeCachedAttemptId(attemptId: number): void {
    sessionStorage.setItem(this.attemptCacheKey(), String(attemptId));
  }

  private readDraft(attemptId: number): ScheduledDraftState | null {
    const raw = sessionStorage.getItem(this.draftCacheKey(attemptId));
    if (!raw) {
      return null;
    }

    try {
      return JSON.parse(raw) as ScheduledDraftState;
    } catch {
      return null;
    }
  }

  private persistDraft(): void {
    const activeAttempt = this.attempt();
    if (!activeAttempt?.id) {
      return;
    }

    const draft: ScheduledDraftState = {
      answers: this.answers(),
      numericalAnswers: this.numericalAnswers(),
      review: this.reviewFlags(),
      visited: this.visitedFlags(),
      currentIndex: this.currentQuestionIndex(),
    };

    sessionStorage.setItem(this.draftCacheKey(activeAttempt.id), JSON.stringify(draft));
  }

  private clearPersistedState(attemptId: number): void {
    sessionStorage.removeItem(this.attemptCacheKey());
    sessionStorage.removeItem(this.draftCacheKey(attemptId));
  }
}
