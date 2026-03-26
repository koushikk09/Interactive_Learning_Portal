import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { CustomTestsService } from '../../../services/custom-tests-service';

interface Option {
  optionId: number;
  optionText: string;
}

interface Question {
  attemptQuestionId: number;
  questionId: number;
  questionText: string;
  options: Option[];
}

@Component({
  selector: 'app-custom-tests-attempt',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './custom-tests-attempt.html',
  styleUrls: ['./custom-tests-attempt.css']
})
export class CustomTestsAttempt implements OnInit, OnDestroy {

  constructor(
    private route: ActivatedRoute,
    private cdr: ChangeDetectorRef,
    private customTestsService: CustomTestsService
  ) {}

  testId!: number;

  questions: Question[] = [];

  currentQuestionIndex = 0;

  selectedAnswers: { [questionId: number]: number } = {};

  timeLeft: number = 0;

  private timerInterval?: any;

  response:any;

  get currentQuestion(): Question {
    return this.questions[this.currentQuestionIndex] ?? ({} as Question);
  }

  get totalQuestions(): number {
    return this.questions.length;
  }

  get attemptedCount(): number {
    return Object.keys(this.selectedAnswers).length;
  }

  get unattemptedCount(): number {
    return this.totalQuestions - this.attemptedCount;
  }

  get progressPercent(): number {
    if (this.totalQuestions === 0) return 0;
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

  loadTest(): void {

    this.customTestsService.getTest(this.testId).subscribe(res => {
     this.response=res;
      this.questions = res.testAttemptQuestions.map((q: any) => ({
        attemptQuestionId: q.id,
        questionId: q.question.id,
        questionText: q.question.questionText,
        options: q.question.options.map((opt: any) => ({
          optionId: opt.id,
          optionText: opt.optionText
        }))
      }));

      this.timeLeft = 25 * 60;

      this.startTimer();

      this.cdr.detectChanges();

    });

  }

  startTimer(): void {

    if (!this.timeLeft || this.timeLeft <= 0) return;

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

  selectAnswer(optionId: number): void {

    if (!this.currentQuestion || !this.currentQuestion.questionId) return;

    this.selectedAnswers[this.currentQuestion.questionId] = optionId;

  }

  getSelectedAnswer(): number | null {

    if (!this.currentQuestion || !this.currentQuestion.questionId) return null;

    return this.selectedAnswers[this.currentQuestion.questionId] || null;

  }

  isSelected(optionId: number): boolean {

    return this.getSelectedAnswer() === optionId;

  }

  goToQuestion(index: number): void {

    this.currentQuestionIndex = index;

  }

  previousQuestion(): void {

    if (!this.isFirstQuestion) {

      this.currentQuestionIndex--;

    }

  }

  nextQuestion(): void {

    if (!this.isLastQuestion) {

      this.currentQuestionIndex++;

    }

  }

  getQuestionStatus(index: number): 'attempted' | 'current' | 'unattempted' {

    if (index === this.currentQuestionIndex) return 'current';

    const qId = this.questions[index]?.questionId;

    if (qId && this.selectedAnswers[qId]) return 'attempted';

    return 'unattempted';

  }

submitTest(): void {

  this.stopTimer();

  const responses = this.questions
    .filter(q => this.selectedAnswers[q.questionId])
    .map(q => ({
      attemptQuestionId: q.attemptQuestionId,
      selectedOptionId: this.selectedAnswers[q.questionId]
    }));

  const payload = {
    testId: this.testId,
    responses: responses
  };

  console.log('Submitting test payload:', payload);

  this.customTestsService
    .submitTest(payload, this.response?.id)
    .subscribe({
      next: (res) => {

        console.log('Submit response:', res);

        alert(`Test submitted! You answered ${this.attemptedCount} out of ${this.totalQuestions} questions.`);

      },
      error: (err) => {

        console.error('Submit error:', err);

      }
    });

}
}