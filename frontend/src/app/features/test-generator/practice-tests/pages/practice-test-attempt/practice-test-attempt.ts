import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { PracticeTestsService } from '../../services/practice-tests-service';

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
  imports: [CommonModule],
  templateUrl: './practice-test-attempt.html',
  styleUrl: './practice-test-attempt.css',
})
export class PracticeTestAttempt implements OnInit, OnDestroy {

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private cdr: ChangeDetectorRef,
    private practiceTestsService: PracticeTestsService
  ) {}

  questions: Question[] = [];
  currentQuestionIndex = 0;

  selectedAnswers: { [questionId: number]: number } = {};

  showHint = false;
  showSolution = false;

  answeredQuestions = new Set<number>();

  timeLeft = 25 * 60;
  timerInterval: any;
  isSubmitting = false;

  testId!: number;
  response: any;

  get currentQuestion(): Question {
    return this.questions[this.currentQuestionIndex] ?? ({} as Question);
  }

  get totalQuestions(): number {
    return this.questions.length;
  }

  get attemptedCount(): number {
    return this.answeredQuestions.size;
  }

  get progressPercent(): number {
    if (!this.totalQuestions) return 0;
    return (this.attemptedCount / this.totalQuestions) * 100;
  }

  get formattedTime(): string {

    const minutes = Math.floor(this.timeLeft / 60);
    const seconds = this.timeLeft % 60;

    return `${minutes.toString().padStart(2,'0')}:${seconds
      .toString()
      .padStart(2,'0')}`;
  }

  get isFirstQuestion(): boolean {
    return this.currentQuestionIndex === 0;
  }

  get isLastQuestion(): boolean {
    return this.currentQuestionIndex === this.questions.length - 1;
  }

  ngOnInit(): void {

    this.route.paramMap.subscribe(params => {

      this.testId = Number(params.get('testId'));

      this.loadTest();

    });

  }

  ngOnDestroy(): void {
    this.stopTimer();
  }

  startTimer(): void {

    this.timerInterval = setInterval(() => {

      if (this.timeLeft > 0) {

        this.timeLeft--;
        this.cdr.detectChanges();

      } else {

        this.stopTimer();
        this.submitTest();

      }

    }, 1000);

  }

  stopTimer(): void {

    if (this.timerInterval) {

      clearInterval(this.timerInterval);

    }

  }

  loadTest(): void {

    this.practiceTestsService.getTest(this.testId).subscribe(res => {

      this.response = res;
      console.log("Test Attempt Response:", res);

      this.questions = res.testAttemptQuestions.map((q: any) => ({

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

      }));

      this.startTimer();

      this.cdr.detectChanges();

    });

  }

  selectAnswer(optionId: number) {

    const qId = this.currentQuestion.questionId;

    this.selectedAnswers[qId] = optionId;

    this.answeredQuestions.add(this.currentQuestionIndex);

  }

  isSelected(optionId: number) {

    return this.selectedAnswers[this.currentQuestion.questionId] === optionId;

  }

  isCorrect(optionId: number) {

    return (
      this.selectedAnswers[this.currentQuestion.questionId] &&
      optionId === this.currentQuestion.correctOptionId
    );

  }

  isWrong(optionId: number) {

    return (
      this.isSelected(optionId) &&
      optionId !== this.currentQuestion.correctOptionId
    );

  }

  isAnswerRevealed(): boolean {
    return this.selectedAnswers[this.currentQuestion.questionId] != null;
  }

  getSelectedAnswer(): Option | null {
    const selectedOptionId = this.selectedAnswers[this.currentQuestion.questionId];

    return this.currentQuestion.options.find(option => option.optionId === selectedOptionId) ?? null;
  }

  getCorrectAnswer(): Option | null {
    return this.currentQuestion.options.find(
      option => option.optionId === this.currentQuestion.correctOptionId
    ) ?? null;
  }

  isCurrentSelectionCorrect(): boolean {
    const selectedOptionId = this.selectedAnswers[this.currentQuestion.questionId];

    return selectedOptionId != null && selectedOptionId === this.currentQuestion.correctOptionId;
  }

  nextQuestion() {

    if (!this.isLastQuestion) {

      this.currentQuestionIndex++;
      this.resetView();

    }

  }

  previousQuestion() {

    if (!this.isFirstQuestion) {

      this.currentQuestionIndex--;
      this.resetView();

    }

  }

  goToQuestion(index: number) {

    this.currentQuestionIndex = index;

    this.resetView();

  }

  resetView() {

    this.showHint = false;
    this.showSolution = false;

  }

  toggleHint() {

    this.showHint = !this.showHint;

    if (this.showHint) {
      this.showSolution = false;
    }

  }

  toggleSolution() {

    this.showSolution = !this.showSolution;

    if (this.showSolution) {
      this.showHint = false;
    }

  }

  submitTest(): void {

    if (this.isSubmitting || !this.response?.id) {
      return;
    }

    this.stopTimer();
    this.isSubmitting = true;

    const answers = this.questions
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
          this.isSubmitting = false;

        }

      });

  }

}
