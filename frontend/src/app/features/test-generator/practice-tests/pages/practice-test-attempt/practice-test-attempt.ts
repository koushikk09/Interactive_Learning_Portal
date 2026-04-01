import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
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
  private readonly apiBaseUrl = 'http://localhost:8080';
  private readonly optionLabels = 'ABCDEFGHIJKLMNOPQRSTUVWXYZ';
  private readonly selectionVersion = signal(0);
  private readonly submissionVersion = signal(0);

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private practiceTestsService: PracticeTestsService
  ) {}

  // Signal state
  questions = signal<Question[]>([]);
  currentQuestionIndex = signal(0);
  showHint = signal(false);
  showSolution = signal(false);
  isSubmitting = signal(false);

  selectedAnswers: Record<number, number[]> = {};
  answeredQuestions = new Set<number>();
  submittedQuestions = new Set<number>();

  testId = 0;
  response: any;

  // Computed values
  currentQuestion = computed(() =>
    this.questions()[this.currentQuestionIndex()] ?? EMPTY_QUESTION
  );

  totalQuestions = computed(() => this.questions().length);

  attemptedCount = computed(() => {
    this.selectionVersion();

    return Object.values(this.selectedAnswers).filter(answer => answer.length > 0).length;
  });

  progressPercent = computed(() => {
    const total = this.totalQuestions();
    return total ? (this.attemptedCount() / total) * 100 : 0;
  });

  isFirstQuestion = computed(() => this.currentQuestionIndex() === 0);

  isLastQuestion = computed(() =>
    this.currentQuestionIndex() === this.questions().length - 1
  );

  // ================= INIT =================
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
            (q.question.correctOptionId != null
              ? [q.question.correctOptionId]
              : []),
          options: (q.question.options ?? []).map((opt: any) => ({
            optionId: opt.id,
            optionText: opt.optionText,
          })),
        }))
      );

      this.currentQuestionIndex.set(0);
      this.selectedAnswers = {};
      this.answeredQuestions.clear();
      this.submittedQuestions.clear();
      this.selectionVersion.set(0);
      this.submissionVersion.set(0);
    });
  }

  // ================= HELPERS =================
  getQuestionText(questionText: string | null | undefined): string {
    if (!questionText) {
      return '';
    }

    return questionText.replace(/!\[image\]\((.*?)\)/gi, '').trim();
  }

  resolveImageUrl(url: string | null | undefined): string | null {
    if (!url) {
      return null;
    }

    const trimmed = url.trim();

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

  getQuestionImageUrl(questionText: string | null | undefined): string | null {
    if (!questionText) {
      return null;
    }

    const match = questionText.match(/!\[image\]\((.*?)\)/i);
    return this.resolveImageUrl(match?.[1] ?? null);
  }

  isMulti(): boolean {
    return (this.currentQuestion().questionType ?? '').toUpperCase() === 'MSQ';
  }

  getCorrectIds(): number[] {
    const q = this.currentQuestion();
    return q.correctOptionIds?.length
      ? q.correctOptionIds
      : q.correctOptionId != null
      ? [q.correctOptionId]
      : [];
  }

  getSelectedIds(): number[] {
    this.selectionVersion();
    return this.selectedAnswers[this.currentQuestion().questionId] ?? [];
  }

  getCorrectAnswers(): Option[] {
    const correctIds = new Set(this.getCorrectIds());
    return this.currentQuestion().options.filter(option => correctIds.has(option.optionId));
  }

  getSelectedAnswers(): Option[] {
    const selectedIds = new Set(this.getSelectedIds());
    return this.currentQuestion().options.filter(option => selectedIds.has(option.optionId));
  }

  hasCurrentSelections(): boolean {
    return this.getSelectedIds().length > 0;
  }

  isCurrentQuestionSubmitted(): boolean {
    this.submissionVersion();
    return this.submittedQuestions.has(this.currentQuestion().attemptQuestionId);
  }

  isCurrentSelectionCorrect(): boolean {
    const selectedIds = [...this.getSelectedIds()].sort((a, b) => a - b);
    const correctIds = [...this.getCorrectIds()].sort((a, b) => a - b);

    if (selectedIds.length !== correctIds.length) {
      return false;
    }

    return selectedIds.every((id, index) => id === correctIds[index]);
  }

  getOptionMarker(index: number, optionId: number): string {
    if (this.isAnswerRevealed()) {
      if (this.isCorrect(optionId)) {
        return 'OK';
      }

      if (this.isWrong(optionId)) {
        return 'X';
      }
    }

    return this.optionLabels[index] ?? `${index + 1}`;
  }

  getOptionClasses(optionId: number): string {
    const baseClasses =
      'flex w-full items-center gap-4 rounded-xl border px-5 py-4 text-left transition-all';

    if (this.isAnswerRevealed()) {
      if (this.isCorrect(optionId)) {
        return `${baseClasses} border-green-500 bg-green-50 text-green-700`;
      }

      if (this.isWrong(optionId)) {
        return `${baseClasses} border-red-400 bg-red-50 text-red-700`;
      }

      return `${baseClasses} border-gray-200 bg-white text-gray-500`;
    }

    if (this.isSelected(optionId)) {
      return `${baseClasses} border-blue-500 bg-blue-50 font-medium text-blue-700`;
    }

    return `${baseClasses} border-gray-200 bg-white text-gray-700 hover:border-blue-300 hover:bg-blue-50/40`;
  }

  // ================= ANSWER =================
  selectAnswer(optionId: number): void {
    if (this.isCurrentQuestionSubmitted()) {
      return;
    }

    const q = this.currentQuestion();
    const qId = q.questionId;

    const current = this.selectedAnswers[qId] ?? [];

    const updated = this.isMulti()
      ? current.includes(optionId)
        ? current.filter(id => id !== optionId)
        : [...current, optionId]
      : [optionId];

    if (updated.length > 0) {
      this.selectedAnswers[qId] = updated;
      this.answeredQuestions.add(this.currentQuestionIndex());
    } else {
      delete this.selectedAnswers[qId];
      this.answeredQuestions.delete(this.currentQuestionIndex());
    }

    this.selectionVersion.update(value => value + 1);
  }

  isSelected(optionId: number): boolean {
    return this.getSelectedIds().includes(optionId);
  }

  isCorrect(optionId: number): boolean {
    return this.getCorrectIds().includes(optionId);
  }

  isWrong(optionId: number): boolean {
    return this.isSelected(optionId) && !this.getCorrectIds().includes(optionId);
  }

  isAnswerRevealed(): boolean {
    return this.isCurrentQuestionSubmitted();
  }

  submitCurrentAnswer(): void {
    const question = this.currentQuestion();
    const selectedIds = this.getSelectedIds();

    if (!this.response?.id || question.attemptQuestionId === 0 || selectedIds.length === 0) {
      return;
    }

    const payload = {
      attemptQuestionId: question.attemptQuestionId,
      selectedOptionId: selectedIds[0] ?? null,
      selectedOptionIds: selectedIds,
    };

    this.practiceTestsService.submitAnswer(payload, this.response.id).subscribe({
      next: () => {
        this.submittedQuestions.add(question.attemptQuestionId);
        this.submissionVersion.update(value => value + 1);
      },
      error: err => {
        console.error(err);
      }
    });
  }

  // ================= NAV =================
  nextQuestion() {
    if (!this.isLastQuestion()) {
      this.currentQuestionIndex.update(i => i + 1);
      this.resetView();
    }
  }

  previousQuestion() {
    if (!this.isFirstQuestion()) {
      this.currentQuestionIndex.update(i => i - 1);
      this.resetView();
    }
  }

  goToQuestion(i: number) {
    this.currentQuestionIndex.set(i);
    this.resetView();
  }

  resetView() {
    this.showHint.set(false);
    this.showSolution.set(false);
  }

  toggleHint() {
    this.showHint.update(v => !v);
    if (this.showHint()) this.showSolution.set(false);
  }

  toggleSolution() {
    this.showSolution.update(v => !v);
    if (this.showSolution()) this.showHint.set(false);
  }

  // ================= SUBMIT =================
  submitTest() {
    if (this.isSubmitting() || !this.response?.id) return;

    this.isSubmitting.set(true);

    const answers = this.questions()
      .filter(q => (this.selectedAnswers[q.questionId] ?? []).length > 0)
      .map(q => ({
        attemptQuestionId: q.attemptQuestionId,
        selectedOptionId: this.selectedAnswers[q.questionId]?.[0] ?? null,
        selectedOptionIds: this.selectedAnswers[q.questionId] ?? [],
      }));

    this.practiceTestsService
      .submitTest({ answers }, this.response.id)
      .subscribe({
        next: res => {
          this.router.navigate(
            ['/exam/practice-test', this.testId, 'results', res.id],
            { state: { attempt: res } }
          );
        },
        error: err => {
          console.error(err);
          this.isSubmitting.set(false);
        }
      });
  }
}
