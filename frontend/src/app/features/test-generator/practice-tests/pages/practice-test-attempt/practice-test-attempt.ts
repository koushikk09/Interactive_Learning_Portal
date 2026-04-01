import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { LatexComponent } from '../../../shared/components/latex.component/latex.component';
import { PracticeTestsService } from '../../services/practice-tests-service';

interface Option {
  optionId: number;
  optionText: string;
}

interface Question {
  attemptQuestionId: number;
  questionId: number;
  questionText: string;
  questionType?: string;
  hint?: string;
  solution?: string;
  correctOptionId?: number | null;
  correctOptionIds?: number[];
  options: Option[];
}

const EMPTY_QUESTION: Question = {
  attemptQuestionId: 0,
  questionId: 0,
  questionText: '',
  questionType: '',
  hint: '',
  solution: '',
  correctOptionId: null,
  correctOptionIds: [],
  options: [],
};

@Component({
  selector: 'app-practice-test-attempt',
  standalone: true,
  imports: [CommonModule, LatexComponent],
  templateUrl: './practice-test-attempt.html',
  styleUrl: './practice-test-attempt.css',
})
export class PracticeTestAttempt implements OnInit {
  private readonly optionLetters = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('');

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly practiceTestsService: PracticeTestsService,
  ) {}

  questions = signal<Question[]>([]);
  currentQuestionIndex = signal(0);
  showHint = signal(false);
  showSolution = signal(false);
  isSubmitting = signal(false);

  selectedAnswers: Record<number, number[]> = {};
  submittedQuestions = new Set<number>();
  answeredQuestions = new Set<number>();

  testId = 0;
  response: any;

  currentQuestion = computed<Question>(() => {
    return this.questions()[this.currentQuestionIndex()] ?? EMPTY_QUESTION;
  });

  totalQuestions = computed(() => this.questions().length);

  attemptedCount = computed(() => this.answeredQuestions.size);

  progressPercent = computed(() => {
    const total = this.totalQuestions();
    if (!total) {
      return 0;
    }

    return (this.attemptedCount() / total) * 100;
  });

  isFirstQuestion = computed(() => this.currentQuestionIndex() === 0);

  isLastQuestion = computed(
    () => this.currentQuestionIndex() === this.questions().length - 1,
  );

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      this.testId = Number(params.get('testId'));
      this.loadTest();
    });
  }

  loadTest(): void {
    this.practiceTestsService.getTest(this.testId).subscribe(res => {
      this.response = res;
      this.questions.set(
        (res.testAttemptQuestions ?? []).map((q: any) => ({
          attemptQuestionId: q.id,
          questionId: q.question.id,
          questionText: q.question.questionText,
          questionType: q.question.questionType,
          hint: q.hint,
          solution: q.question.solution,
          correctOptionId: q.question.correctOptionId ?? null,
          correctOptionIds:
            q.question.correctOptionIds ??
            (q.question.correctOptionId != null ? [q.question.correctOptionId] : []),
          options: (q.question.options ?? []).map((opt: any) => ({
            optionId: opt.id,
            optionText: opt.optionText,
          })),
        })),
      );

      this.currentQuestionIndex.set(0);
      this.showHint.set(false);
      this.showSolution.set(false);
      this.isSubmitting.set(false);
      this.selectedAnswers = {};
      this.submittedQuestions.clear();
      this.answeredQuestions.clear();
    });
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
    const rawUrl = match?.[1];

    if (!rawUrl) {
      return null;
    }

    const trimmed = rawUrl.trim();
    if (
      trimmed.startsWith('http://') ||
      trimmed.startsWith('https://') ||
      trimmed.startsWith('data:') ||
      trimmed.startsWith('blob:')
    ) {
      return trimmed;
    }

    if (trimmed.startsWith('/')) {
      return `http://localhost:8080${trimmed}`;
    }

    return `http://localhost:8080/${trimmed}`;
  }

  private isMultiSelectQuestion(): boolean {
    return (this.currentQuestion().questionType ?? '').toUpperCase() === 'MSQ';
  }

  private getCorrectOptionIds(): number[] {
    const question = this.currentQuestion();

    if (question.correctOptionIds?.length) {
      return question.correctOptionIds;
    }

    return question.correctOptionId != null ? [question.correctOptionId] : [];
  }

  selectAnswer(optionId: number): void {
    if (this.isCurrentQuestionSubmitted()) {
      return;
    }

    const question = this.currentQuestion();
    const questionId = question.questionId;
    const currentSelections = this.selectedAnswers[questionId] ?? [];
    const nextSelections = this.isMultiSelectQuestion()
      ? currentSelections.includes(optionId)
        ? currentSelections.filter(id => id !== optionId)
        : [...currentSelections, optionId]
      : [optionId];

    if (nextSelections.length > 0) {
      this.selectedAnswers[questionId] = nextSelections;
      this.answeredQuestions.add(this.currentQuestionIndex());
    } else {
      delete this.selectedAnswers[questionId];
      this.answeredQuestions.delete(this.currentQuestionIndex());
    }
  }

  isCurrentQuestionSubmitted(): boolean {
    return this.submittedQuestions.has(this.currentQuestion().questionId);
  }

  hasCurrentSelections(): boolean {
    return (this.selectedAnswers[this.currentQuestion().questionId] ?? []).length > 0;
  }

  submitCurrentAnswer(): void {
    const question = this.currentQuestion();
    const selectedOptionIds = this.selectedAnswers[question.questionId] ?? [];

    if (
      this.isCurrentQuestionSubmitted() ||
      selectedOptionIds.length === 0 ||
      !this.response?.id ||
      !question.attemptQuestionId
    ) {
      return;
    }

    this.submittedQuestions.add(question.questionId);

    this.practiceTestsService
      .submitAnswer(
        {
          attemptQuestionId: question.attemptQuestionId,
          selectedOptionId: selectedOptionIds[0] ?? null,
          selectedOptionIds,
        },
        this.response.id,
      )
      .subscribe({
        next: () => {
          // Local UI state already reveals the answer immediately.
        },
        error: err => {
          console.error('Failed to save answer:', err);
          this.submittedQuestions.delete(question.questionId);
        },
      });
  }

  isSelected(optionId: number): boolean {
    return (this.selectedAnswers[this.currentQuestion().questionId] ?? []).includes(optionId);
  }

  isCorrect(optionId: number): boolean {
    return this.isCurrentQuestionSubmitted() && this.getCorrectOptionIds().includes(optionId);
  }

  isWrong(optionId: number): boolean {
    return (
      this.isCurrentQuestionSubmitted() &&
      this.isSelected(optionId) &&
      !this.getCorrectOptionIds().includes(optionId)
    );
  }

  isAnswerRevealed(): boolean {
    return this.isCurrentQuestionSubmitted();
  }

  getSelectedAnswers(): Option[] {
    const question = this.currentQuestion();
    const selectedOptionIds = this.selectedAnswers[question.questionId] ?? [];
    return question.options.filter(option => selectedOptionIds.includes(option.optionId));
  }

  getCorrectAnswers(): Option[] {
    const question = this.currentQuestion();
    const correctOptionIds = this.getCorrectOptionIds();
    return question.options.filter(option => correctOptionIds.includes(option.optionId));
  }

  isCurrentSelectionCorrect(): boolean {
    const question = this.currentQuestion();
    const selectedOptionIds = this.selectedAnswers[question.questionId] ?? [];
    const correctOptionIds = this.getCorrectOptionIds();

    if (!selectedOptionIds.length || !correctOptionIds.length) {
      return false;
    }

    if (!this.isMultiSelectQuestion()) {
      return selectedOptionIds.length === 1 && correctOptionIds[0] === selectedOptionIds[0];
    }

    if (selectedOptionIds.length !== correctOptionIds.length) {
      return false;
    }

    return selectedOptionIds.every(id => correctOptionIds.includes(id));
  }

  getOptionMarker(index: number, optionId: number): string {
    if (this.isMultiSelectQuestion()) {
      return this.isSelected(optionId) ? '☑' : '☐';
    }

    return this.optionLetters[index] ?? String(index + 1);
  }

  getOptionClasses(optionId: number): string {
    const base =
      'flex items-center gap-4 w-full px-4 sm:px-5 py-3 sm:py-4 rounded-xl border text-left transition-colors';

    if (this.isAnswerRevealed()) {
      if (this.isCorrect(optionId)) {
        return `${base} border-green-500 bg-green-50 text-green-700`;
      }

      if (this.isWrong(optionId)) {
        return `${base} border-red-500 bg-red-50 text-red-700`;
      }

      if (this.isSelected(optionId)) {
        return `${base} border-blue-500 bg-blue-50 text-blue-700`;
      }

      return `${base} border-gray-200 bg-white text-gray-700 hover:bg-blue-50`;
    }

    if (this.isSelected(optionId)) {
      return `${base} border-blue-500 bg-blue-50 text-blue-700`;
    }

    return `${base} border-gray-200 bg-white text-gray-700 hover:bg-blue-50`;
  }

  nextQuestion(): void {
    if (!this.isLastQuestion()) {
      this.currentQuestionIndex.update(index => index + 1);
      this.resetView();
    }
  }

  previousQuestion(): void {
    if (!this.isFirstQuestion()) {
      this.currentQuestionIndex.update(index => index - 1);
      this.resetView();
    }
  }

  goToQuestion(index: number): void {
    this.currentQuestionIndex.set(index);
    this.resetView();
  }

  resetView(): void {
    this.showHint.set(false);
    this.showSolution.set(false);
  }

  toggleHint(): void {
    this.showHint.update(value => !value);

    if (this.showHint()) {
      this.showSolution.set(false);
    }
  }

  toggleSolution(): void {
    this.showSolution.update(value => !value);

    if (this.showSolution()) {
      this.showHint.set(false);
    }
  }

  submitTest(): void {
    if (this.isSubmitting() || !this.response?.id) {
      return;
    }

    this.isSubmitting.set(true);

    const answers = this.questions()
      .filter(question => (this.selectedAnswers[question.questionId] ?? []).length > 0)
      .map(question => ({
        attemptQuestionId: question.attemptQuestionId,
        selectedOptionId: this.selectedAnswers[question.questionId]?.[0] ?? null,
        selectedOptionIds: this.selectedAnswers[question.questionId] ?? [],
      }));

    this.practiceTestsService.submitTest({ answers }, this.response.id).subscribe({
      next: res => {
        this.router.navigate(['/exam/practice-test', this.testId, 'results', res.id], {
          state: { attempt: res },
        });
      },
      error: err => {
        console.error('Submit Error:', err);
        this.isSubmitting.set(false);
      },
    });
  }
}
