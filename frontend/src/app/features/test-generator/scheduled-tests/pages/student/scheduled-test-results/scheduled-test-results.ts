import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { LatexComponent } from '../../../../shared/components/latex.component/latex.component';
import {
  ScheduledTestAttempt,
  ScheduledTestAttemptQuestion,
  ScheduledTestRunnerOption,
  ScheduledTestRunnerService,
} from '../../../services/scheduled-test-runner.service';

@Component({
  selector: 'app-scheduled-test-results-page',
  standalone: true,
  imports: [CommonModule, LatexComponent],
  templateUrl: './scheduled-test-results.html',
  styleUrl: './scheduled-test-results.css',
})
export class ScheduledTestResultsPage implements OnInit {
  private readonly apiBaseUrl = 'http://localhost:8080';

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly runnerService: ScheduledTestRunnerService,
  ) {}

  scheduledTestId = 0;
  attemptId = 0;

  loading = signal(true);
  error = signal('');
  attempt = signal<ScheduledTestAttempt | null>(null);

  title = signal('');
  examCode = signal('');
  candidateName = signal('');

  questions = computed(() => this.attempt()?.testAttemptQuestions ?? []);

  totalQuestions = computed(() => this.attempt()?.totalQuestions ?? this.questions().length);

  answeredQuestions = computed(
    () =>
      this.questions().filter(
        question =>
          question.selectedOptionId != null || (question.selectedOptionIds?.length ?? 0) > 0,
      ).length,
  );

  correctAnswers = computed(() => this.questions().filter(question => question.correct).length);

  wrongAnswers = computed(
    () =>
      this.questions().filter(
        question =>
          (question.selectedOptionId != null || (question.selectedOptionIds?.length ?? 0) > 0) &&
          !question.correct,
      ).length,
  );

  unattemptedQuestions = computed(() =>
    Math.max(this.totalQuestions() - this.answeredQuestions(), 0),
  );

  obtainedMarks = computed(() => {
    const score = this.attempt()?.score;
    if (score != null) {
      return score;
    }

    return this.questions().reduce(
      (total, question) => total + (question.marksObtained ?? 0),
      0,
    );
  });

  totalMarks = computed(() => {
    const derivedMarks = this.questions().reduce((total, question) => {
      if (question.maxMarks != null) {
        return total + question.maxMarks;
      }

      return total + (question.question.marks ?? 1);
    }, 0);

    return derivedMarks || this.totalQuestions();
  });

  percentage = computed(() => {
    if (!this.totalMarks()) {
      return 0;
    }

    return Math.round((this.obtainedMarks() / this.totalMarks()) * 100);
  });

  donutBackground = computed(() => {
    if (!this.totalQuestions()) {
      return 'conic-gradient(#cbd5e1 0 100%)';
    }

    const correctEnd = (this.correctAnswers() / this.totalQuestions()) * 100;
    const wrongEnd = correctEnd + (this.wrongAnswers() / this.totalQuestions()) * 100;

    return `conic-gradient(
      #10b981 0% ${correctEnd}%,
      #f97316 ${correctEnd}% ${wrongEnd}%,
      #cbd5e1 ${wrongEnd}% 100%
    )`;
  });

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      this.scheduledTestId = Number(params.get('scheduledTestId'));
      this.attemptId = Number(params.get('attemptId'));
      this.title.set(this.route.snapshot.queryParamMap.get('testName') ?? '');
      this.examCode.set(this.route.snapshot.queryParamMap.get('examCode') ?? '');
      this.candidateName.set(this.route.snapshot.queryParamMap.get('candidateName') ?? '');

      const stateAttempt = history.state?.attempt as ScheduledTestAttempt | undefined;
      if (stateAttempt?.id === this.attemptId) {
        this.attempt.set(stateAttempt);
      }

      this.loadAttempt();
    });
  }

  loadAttempt(): void {
    this.loading.set(true);
    this.error.set('');

    this.runnerService.getAttempt(this.attemptId).subscribe({
      next: attempt => {
        this.attempt.set(attempt);
        this.loading.set(false);
      },
      error: error => {
        console.error('Failed to load scheduled test result:', error);
        this.error.set(error?.error?.message || 'Unable to load the result right now.');
        this.loading.set(false);
      },
    });
  }

  goBackToScheduledTests(): void {
    void this.router.navigate(['/student/test-generator'], {
      queryParams: { tab: 'scheduled' },
    });
  }

  getStatusLabel(question: ScheduledTestAttemptQuestion): string {
    if (question.selectedOptionId == null && !(question.selectedOptionIds?.length ?? 0)) {
      return 'Unanswered';
    }

    return question.correct ? 'Correct' : 'Incorrect';
  }

  getStatusClasses(question: ScheduledTestAttemptQuestion): string {
    const base = 'rounded-full px-3 py-1.5 text-xs font-semibold uppercase tracking-[0.18em]';

    if (question.selectedOptionId == null && !(question.selectedOptionIds?.length ?? 0)) {
      return `${base} bg-slate-200 text-slate-600`;
    }

    return question.correct
      ? `${base} bg-emerald-100 text-emerald-700`
      : `${base} bg-orange-100 text-orange-700`;
  }

  getQuestionText(questionText: string | null | undefined): string {
    if (!questionText) {
      return '';
    }

    return questionText.replace(/!\[image\]\((.*?)\)/gi, '').trim();
  }

  getQuestionImageUrl(questionText: string | null | undefined): string | null {
    if (!questionText) {
      return null;
    }

    const match = questionText.match(/!\[image\]\((.*?)\)/i);
    return this.resolveAssetUrl(match?.[1] ?? null);
  }

  resolveOptionImageUrl(option: ScheduledTestRunnerOption): string | null {
    return this.resolveAssetUrl(option.optionImageUrl);
  }

  getSelectedOptionIds(question: ScheduledTestAttemptQuestion): number[] {
    return question.selectedOptionIds?.length
      ? question.selectedOptionIds
      : question.selectedOptionId != null
        ? [question.selectedOptionId]
        : [];
  }

  getSelectedOptionText(question: ScheduledTestAttemptQuestion): string {
    if (this.isNumericalQuestion(question)) {
      return this.hasSubmittedResponse(question) ? 'Numerical response submitted' : 'Not answered';
    }

    const selectedIds = new Set(this.getSelectedOptionIds(question));
    const selectedTexts = (question.question.options ?? [])
      .filter(option => selectedIds.has(option.id))
      .map(option => option.optionText)
      .filter((value): value is string => !!value?.trim());

    return selectedTexts.length ? selectedTexts.join(', ') : 'Not answered';
  }

  getCorrectOptionText(question: ScheduledTestAttemptQuestion): string {
    if (this.isNumericalQuestion(question)) {
      const min = question.question.numericalMin;
      const max = question.question.numericalMax;

      if (min == null || max == null) {
        return 'Not available';
      }

      return min === max ? `${min}` : `${min} to ${max}`;
    }

    const correctIds = new Set(
    //question.question.correctOptionIds?.length
      //  ? question.question.correctOptionIds
      //  : question.question.correctOptionId != null
       //   ? [question.question.correctOptionId]
        //  : [],*\
    );

    const correctTexts = (question.question.options ?? [])
      .filter(option => correctIds.has(option.id))
      .map(option => option.optionText)
      .filter((value): value is string => !!value?.trim());

    return correctTexts.length ? correctTexts.join(', ') : 'Not available';

  }

  private hasSubmittedResponse(question: ScheduledTestAttemptQuestion): boolean {
    return question.selectedOptionId != null || (question.selectedOptionIds?.length ?? 0) > 0;
  }

  private isNumericalQuestion(question: ScheduledTestAttemptQuestion): boolean {
    const type = (question.question.questionType ?? '').trim().toUpperCase();
    return type === 'NAT' || type === 'NUMERICAL';
  }

  private resolveAssetUrl(value: string | null | undefined): string | null {
    if (!value) {
      return null;
    }

    const trimmed = value.trim();
    if (!trimmed) {
      return null;
    }

    if (
      trimmed.startsWith('http://') ||
      trimmed.startsWith('https://') ||
      trimmed.startsWith('data:') ||
      trimmed.startsWith('blob:')
    ) {
      return trimmed;
    }

    if (trimmed.startsWith('/')) {
      return `${this.apiBaseUrl}${trimmed}`;
    }

    return `${this.apiBaseUrl}/${trimmed}`;
  }
}
