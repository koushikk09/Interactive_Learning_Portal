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

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private practiceTestsService: PracticeTestsService
  ) {}

  // ✅ SIGNAL STATE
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

  // ✅ COMPUTED
  currentQuestion = computed(() =>
    this.questions()[this.currentQuestionIndex()] ?? EMPTY_QUESTION
  );

  totalQuestions = computed(() => this.questions().length);

  attemptedCount = computed(() => this.answeredQuestions.size);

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
    });
  }

  // ================= HELPERS =================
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

  // ================= ANSWER =================
  selectAnswer(optionId: number) {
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
  }

  isSelected(optionId: number) {
    return (this.selectedAnswers[this.currentQuestion().questionId] ?? []).includes(optionId);
  }

  isCorrect(optionId: number) {
    return this.getCorrectIds().includes(optionId);
  }

  isWrong(optionId: number) {
    return this.isSelected(optionId) && !this.getCorrectIds().includes(optionId);
  }

  isAnswerRevealed() {
    return (this.selectedAnswers[this.currentQuestion().questionId] ?? []).length > 0;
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