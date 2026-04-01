import { Component, OnInit, signal, computed } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { PracticeTestsService } from '../../services/practice-tests-service';
import { LatexComponent } from '../../../shared/components/latex.component/latex.component';

interface Option {
  optionId: number;
  optionText: string;
}

interface Question {
  attemptQuestionId: number;
  questionId: number;
  questionText: string;
  hint?: string;
  solution?: string;
  correctOptionId?: number;
  options: Option[];
}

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

  // Signals
  questions = signal<Question[]>([]);
  currentQuestionIndex = signal(0);

  showHint = signal(false);
  showSolution = signal(false);

  isSubmitting = signal(false);

  selectedAnswers: { [questionId: number]: number } = {};
  answeredQuestions = new Set<number>();

  testId!: number;
  response: any;

  // Computed Signals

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

  get totalQuestions(): number {
    return this.questions.length;
  }

  totalQuestions = computed(() => this.questions().length);

  attemptedCount = computed(() => this.answeredQuestions.size);

  progressPercent = computed(() => {
    if (!this.totalQuestions()) return 0;
    return (this.attemptedCount() / this.totalQuestions()) * 100;
  });

  isFirstQuestion = computed(() => this.currentQuestionIndex() === 0);

  isLastQuestion = computed(
    () => this.currentQuestionIndex() === this.questions().length - 1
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
      console.log("Test Attempt Response:", res);

      this.questions.set(
        res.testAttemptQuestions.map((q: any) => ({
          attemptQuestionId: q.id,
          questionId: q.question.id,
          questionText: q.question.questionText,
          hint: q.hint,
          solution: q.question.solution,
          correctOptionId: q.question.correctOptionId,

          options: q.question.options.map((opt: any) => ({
            optionId: opt.id,
            optionText: opt.optionText
          }))
        }))
      );

    });

  }

  selectAnswer(optionId: number) {

    const question = this.currentQuestion();
    const qId = question.questionId;

    this.selectedAnswers[qId] = optionId;
    this.answeredQuestions.add(this.currentQuestionIndex());

  }

  isSelected(optionId: number) {

    return this.selectedAnswers[this.currentQuestion().questionId] === optionId;

  }

  isCorrect(optionId: number) {

    const question = this.currentQuestion();

    return (
      this.selectedAnswers[question.questionId] &&
      optionId === question.correctOptionId
    );

  }

  isWrong(optionId: number) {

    const question = this.currentQuestion();

    return (
      this.isSelected(optionId) &&
      optionId !== question.correctOptionId
    );

  }

  isAnswerRevealed(): boolean {

    return this.selectedAnswers[this.currentQuestion().questionId] != null;

  }

  getSelectedAnswer(): Option | null {

    const question = this.currentQuestion();

    const selectedOptionId = this.selectedAnswers[question.questionId];

    return question.options.find(
      option => option.optionId === selectedOptionId
    ) ?? null;

  }

  getCorrectAnswer(): Option | null {

    const question = this.currentQuestion();

    return question.options.find(
      option => option.optionId === question.correctOptionId
    ) ?? null;

  }

  isCurrentSelectionCorrect(): boolean {

    const question = this.currentQuestion();
    const selectedOptionId = this.selectedAnswers[question.questionId];

    return (
      selectedOptionId != null &&
      selectedOptionId === question.correctOptionId
    );

  }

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

  goToQuestion(index: number) {

    this.currentQuestionIndex.set(index);
    this.resetView();

  }

  resetView() {

    this.showHint.set(false);
    this.showSolution.set(false);

  }

  toggleHint() {

    this.showHint.update(v => !v);

    if (this.showHint()) {
      this.showSolution.set(false);
    }

  }

  toggleSolution() {

    this.showSolution.update(v => !v);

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
      .filter(q => this.selectedAnswers[q.questionId])
      .map(q => ({
        attemptQuestionId: q.attemptQuestionId,
        selectedOptionId: this.selectedAnswers[q.questionId]
      }));

    const payload = { answers };

    this.practiceTestsService
      .submitTest(payload, this.response?.id)
      .subscribe({

        next: (res) => {

          this.router.navigate(
            ['/exam/practice-test', this.testId, 'results', res.id],
            { state: { attempt: res } }
          );

        },

        error: (err) => {

          console.error("Submit Error:", err);
          this.isSubmitting.set(false);

        }

      });

  }

}