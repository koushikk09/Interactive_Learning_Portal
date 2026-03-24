/**
 * Author: Renikunta Shivani
 * Description: Handles the student quiz page for answering live class quiz questions and viewing results.
 */
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../../services/auth.service';
import { Question, Quiz, QuizResult, QuizService } from '../../../services/quiz.service';

@Component({
  selector: 'app-student-quiz',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './student-quiz.component.html',
  styleUrls: ['./student-quiz.component.css'],
})
export class StudentQuizComponent implements OnInit, OnDestroy {
  // Student quiz page state for quiz selection, timer, and result display.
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

  /**
   * Purpose: Creates the student quiz component with the services needed for routing and quiz API calls.
   * Inputs: route - Current route, router - Angular router, session - Live session auth service, quizApi - Quiz API service.
   * Output: Does not return a value.
   */
  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly session: AuthService,
    private readonly quizApi: QuizService,
  ) {}

  /**
   * Purpose: Validates the student session, loads the class id, and starts quiz auto-refresh.
   * Inputs: None.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Clears timers when the student leaves the quiz screen.
   * Inputs: None.
   * Output: Does not return a value.
   */
  ngOnDestroy(): void {
    this.clearTimer();
    if (this.refreshTimerId) {
      clearInterval(this.refreshTimerId);
      this.refreshTimerId = null;
    }
  }

  /**
   * Purpose: Loads active quizzes for the current live class.
   * Inputs: None.
   * Output: Does not return a value.
   */
  loadQuizzes(): void {
    // Guard against an invalid class id before requesting quizzes.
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

  /**
   * Purpose: Marks one quiz as selected in the quiz list UI.
   * Inputs: quiz - Quiz chosen by the student.
   * Output: Does not return a value.
   */
  chooseQuiz(quiz: Quiz): void {
    this.selectedQuiz = quiz;
    this.quizResult = null;
    this.status = `Selected: ${quiz.title}`;
  }

  /**
   * Purpose: Starts the selected quiz attempt for the student.
   * Inputs: None.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Submits the student's selected answers for scoring.
   * Inputs: None.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Returns the student to the live classes dashboard.
   * Inputs: None.
   * Output: Does not return a value.
   */
  goBack(): void {
    this.router.navigate(['/live/student']);
  }

  /**
   * Purpose: Formats the remaining quiz time for the timer display.
   * Inputs: None.
   * Output: Returns the timer text in MM:SS format.
   */
  get timerLabel(): string {
    const minutes = Math.floor(this.timeLeftSeconds / 60).toString().padStart(2, '0');
    const seconds = (this.timeLeftSeconds % 60).toString().padStart(2, '0');
    return `${minutes}:${seconds}`;
  }

  /**
   * Purpose: Loads quiz questions after the student starts an attempt.
   * Inputs: quizId - Quiz id to load.
   * Output: Does not return a value.
   */
  private loadQuestions(quizId: number): void {
    this.quizApi.getQuestions(quizId).subscribe({
      next: (questions) => {
        this.questions = questions;
        this.status = 'Quiz started. Submit before timer ends.';
      },
      error: (error) => (this.status = this.getErrorMessage(error)),
    });
  }

  /**
   * Purpose: Starts the countdown timer for the active quiz attempt.
   * Inputs: None.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Stops the active quiz countdown timer.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private clearTimer(): void {
    if (this.timerId) {
      clearInterval(this.timerId);
      this.timerId = null;
    }
  }

  /**
   * Purpose: Converts backend HTTP errors into a simple message for the quiz UI.
   * Inputs: error - HTTP error response from the quiz API.
   * Output: Returns a readable status message.
   */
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



