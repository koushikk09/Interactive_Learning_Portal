import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { NgIconComponent, provideIcons } from '@ng-icons/core';
import { heroArrowLeft, heroArrowPath, heroPlay, heroPaperAirplane } from '@ng-icons/heroicons/outline';
import { SessionService } from '../../../services/session.service';
import { Question, Quiz, QuizApiService, QuizResult } from '../../../services/quiz-api.service';

@Component({
  selector: 'app-student-quiz',
  standalone: true,
  imports: [CommonModule, FormsModule, NgIconComponent],
  templateUrl: './student-quiz.component.html',
  styleUrls: ['./student-quiz.component.css'],
  providers: [provideIcons({ heroArrowLeft, heroArrowPath, heroPlay, heroPaperAirplane })],
})
export class StudentQuizComponent implements OnInit, OnDestroy {
  studentName = 'Student';
  studentId = 0;
  classId = 0;
  status = '';

  quizzes: Quiz[] = [];
  selectedQuiz: Quiz | null = null;
  questions: Question[] = [];
  selectedAnswers: Record<number, number> = {};
  attemptId: number | null = null;
  quizResult: QuizResult | null = null;
  timeLeftSeconds = 0;
  private timerId: ReturnType<typeof setInterval> | null = null;
  private refreshTimerId: ReturnType<typeof setInterval> | null = null;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly session: SessionService,
    private readonly quizApi: QuizApiService,
  ) {}

  ngOnInit(): void {
    const user = this.session.getSession();
    if (!user || user.role !== 'student') {
      this.router.navigate(['/']);
      return;
    }

    this.studentName = user.userName;
    this.studentId = user.userId;
    this.classId = Number(this.route.snapshot.paramMap.get('classId') || 0);
    this.loadQuizzes();
    this.refreshTimerId = setInterval(() => {
      if (!this.attemptId) {
        this.loadQuizzes();
      }
    }, 5000);
  }

  ngOnDestroy(): void {
    this.clearTimer();
    if (this.refreshTimerId) {
      clearInterval(this.refreshTimerId);
      this.refreshTimerId = null;
    }
  }

  loadQuizzes(): void {
    if (this.classId <= 0) {
      this.status = 'Invalid class id for quiz.';
      return;
    }

    this.quizApi.getQuizzesByClass(this.classId).subscribe({
      next: (quizzes) => {
        this.quizzes = (quizzes ?? []).filter((quiz) => !!quiz.active);
        this.selectedQuiz = null;
        this.questions = [];
        this.attemptId = null;
        this.quizResult = null;
        this.status = this.quizzes.length
          ? 'Select and start your quiz.'
          : 'Quiz is not active yet. Please wait for teacher activation.';
      },
      error: (error) => (this.status = this.getErrorMessage(error)),
    });
  }

  chooseQuiz(quiz: Quiz): void {
    this.selectedQuiz = quiz;
    this.quizResult = null;
    this.status = `Selected: ${quiz.title}`;
  }

  startQuiz(): void {
    if (!this.selectedQuiz) {
      this.status = 'Select a quiz first.';
      return;
    }

    this.quizApi.startQuiz(this.selectedQuiz.quizId, this.studentId).subscribe({
      next: (attempt) => {
        this.attemptId = attempt.attemptId;
        this.selectedAnswers = {};
        this.quizResult = null;
        this.timeLeftSeconds = Math.max(0, (this.selectedQuiz?.durationMinutes ?? 0) * 60);
        this.startTimer();
        this.loadQuestions(this.selectedQuiz!.quizId);
      },
      error: (error) => (this.status = this.getErrorMessage(error)),
    });
  }

  submitQuiz(): void {
    if (!this.attemptId) {
      this.status = 'Start quiz first.';
      return;
    }

    const answers = Object.entries(this.selectedAnswers)
      .filter(([, selectedOptionId]) => Number(selectedOptionId) > 0)
      .map(([questionId, selectedOptionId]) => ({
        questionId: Number(questionId),
        selectedOptionId: Number(selectedOptionId),
      }));

    this.quizApi.submitQuiz(this.attemptId, answers).subscribe({
      next: (result) => {
        this.quizResult = result;
        this.status = `Submitted. Score: ${result.score}`;
        this.clearTimer();
      },
      error: (error) => (this.status = this.getErrorMessage(error)),
    });
  }

  goBack(): void {
    this.router.navigate(['/live/student']);
  }

  get timerLabel(): string {
    const minutes = Math.floor(this.timeLeftSeconds / 60).toString().padStart(2, '0');
    const seconds = (this.timeLeftSeconds % 60).toString().padStart(2, '0');
    return `${minutes}:${seconds}`;
  }

  private loadQuestions(quizId: number): void {
    this.quizApi.getQuestions(quizId).subscribe({
      next: (questions) => {
        this.questions = questions;
        this.status = 'Quiz started. Submit before timer ends.';
      },
      error: (error) => (this.status = this.getErrorMessage(error)),
    });
  }

  private startTimer(): void {
    this.clearTimer();
    this.timerId = setInterval(() => {
      this.timeLeftSeconds -= 1;
      if (this.timeLeftSeconds <= 0) {
        this.timeLeftSeconds = 0;
        this.clearTimer();
        this.submitQuiz();
      }
    }, 1000);
  }

  private clearTimer(): void {
    if (this.timerId) {
      clearInterval(this.timerId);
      this.timerId = null;
    }
  }

  private getErrorMessage(error: HttpErrorResponse): string {
    if (typeof error.error === 'string' && error.error.trim().length > 0) {
      return error.error;
    }
    if (error.error?.message) {
      return error.error.message;
    }
    if (error.error?.error) {
      return error.error.error;
    }
    return `Request failed (${error.status})`;
  }
}


