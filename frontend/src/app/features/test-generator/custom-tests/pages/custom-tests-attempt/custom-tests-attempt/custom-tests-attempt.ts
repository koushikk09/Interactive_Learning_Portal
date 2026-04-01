import { Component, OnInit, OnDestroy, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { CustomTestsService } from '../../../services/custom-tests-service';
import { LatexComponent } from '../../../../shared/components/latex.component/latex.component';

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
  imports: [CommonModule, LatexComponent],
  templateUrl: './custom-tests-attempt.html',
  styleUrls: ['./custom-tests-attempt.css']
})
export class CustomTestsAttempt implements OnInit, OnDestroy {

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private cdr: ChangeDetectorRef,
    private customTestsService: CustomTestsService
  ) { }

  testId!: number;

  questions: Question[] = [];

  currentQuestionIndex = 0;
  reviewMarked: { [questionId: number]: boolean } = {};
  selectedAnswers: { [questionId: number]: number } = {};

  timeLeft: number = 0;

  private timerInterval?: any;

  isFullscreen = false;

  response: any;

  get currentQuestion(): Question {
    return this.questions[this.currentQuestionIndex] ?? ({} as Question);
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

    return `${minutes.toString().padStart(2, '0')}:${seconds
      .toString()
      .padStart(2, '0')}`;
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

  /*  document.addEventListener('click', () => {
      this.enterFullscreen();
    }, { once: true });


    document.addEventListener("visibilitychange", () => {

      if (document.hidden) {

        alert("Tab switching is not allowed during the exam!");

      }

    });

    document.addEventListener('fullscreenchange', () => {

  if (!document.fullscreenElement) {

    alert("Exiting fullscreen is not allowed. Exam will be submitted.");

    this.submitTest();

  }

});
    window.addEventListener("beforeunload", (event) => {

      this.submitTest();

    });

  }
 enterFullscreen(): void {

  const elem = document.documentElement as any;

  if (!document.fullscreenElement) {

    if (elem.requestFullscreen) {
      elem.requestFullscreen();
    } else if (elem.webkitRequestFullscreen) { // Safari
      elem.webkitRequestFullscreen();
    } else if (elem.msRequestFullscreen) { // IE
      elem.msRequestFullscreen();
    }

  }*/
  setTimeout(() => {
    this.enterFullscreen();
  }, 500);

  // 🚫 Tab switch detection
  document.addEventListener("visibilitychange", this.handleVisibilityChange);

  // 🚫 Exit fullscreen detection
  document.addEventListener("fullscreenchange", this.handleFullscreenChange);

  // 🚫 Page refresh / close
  window.addEventListener("beforeunload", this.handleBeforeUnload)

}
handleVisibilityChange = () => {
  if (document.hidden) {
    alert("Tab switching detected. Exam will be submitted.");
    this.submitTest();
  }
};

handleFullscreenChange = () => {
  if (!document.fullscreenElement) {
    alert("Exiting fullscreen is not allowed. Exam will be submitted.");
    this.submitTest();
  }
};

handleBeforeUnload = (event: BeforeUnloadEvent) => {
  this.submitTest();
};
enterFullscreen(): void {
  const elem = document.documentElement as any;

  if (!document.fullscreenElement) {
    if (elem.requestFullscreen) {
      elem.requestFullscreen();
    } else if (elem.webkitRequestFullscreen) {
      elem.webkitRequestFullscreen();
    } else if (elem.msRequestFullscreen) {
      elem.msRequestFullscreen();
    }
  }
}

 ngOnDestroy(): void {
  this.stopTimer();

  document.removeEventListener("visibilitychange", this.handleVisibilityChange);
  document.removeEventListener("fullscreenchange", this.handleFullscreenChange);
  window.removeEventListener("beforeunload", this.handleBeforeUnload);
}

  loadTest(): void {

    this.customTestsService.getTest(this.testId).subscribe(res => {
      this.response = res;
      console.log('Test details response:', res);
      this.questions = res.testAttemptQuestions.map((q: any) => ({
        attemptQuestionId: q.id,
        questionId: q.question.id,
        questionText: q.question.questionText,
        options: q.question.options.map((opt: any) => ({
          optionId: opt.id,
          optionText: opt.optionText
        }))
      }));

      this.timeLeft = (res.durationMinutes || 25) * 60;

      this.startTimer();

      this.cdr.detectChanges();

    });
    ;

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

  toggleReview(): void {

    const qId = this.currentQuestion.questionId;

    if (!qId) return;

    this.reviewMarked[qId] = !this.reviewMarked[qId];

  }

  isMarkedForReview(): boolean {

    const qId = this.currentQuestion.questionId;

    return this.reviewMarked[qId] || false;

  }

  getQuestionStatus(index: number): 'attempted' | 'current' | 'review' | 'unattempted' {

    if (index === this.currentQuestionIndex) return 'current';

    const qId = this.questions[index]?.questionId;

    if (qId && this.reviewMarked[qId]) return 'review';

    if (qId && this.selectedAnswers[qId]) return 'attempted';

    return 'unattempted';
  }

  submitTest(): void {

    this.stopTimer();

    const answers = this.questions
      .filter(q => this.selectedAnswers[q.questionId])
      .map(q => ({
        attemptQuestionId: q.attemptQuestionId,
        selectedOptionId: this.selectedAnswers[q.questionId]
      }));

    const payload = {
      answers
    };

    console.log('Submitting test payload:', payload);

    this.customTestsService
      .submitTest(payload, this.response?.id)
      .subscribe({
        next: (res) => {

          console.log('Submit response:', res);

          this.router.navigate(
            ['/exam/custom-test', this.testId, 'results', res.id],
            { state: { attempt: res } }
          );

        },
        error: (err) => {

          console.error('Submit error:', err);

        }
      });

  }
}
