/**
 * Author: Renikunta Shivani
 * Description: Handles the teacher quiz page for creating, editing, and publishing live class quiz questions.
 */
import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { switchMap } from 'rxjs/operators';
import { AuthService } from '../../../services/auth.service';
import { Question, Quiz, QuizService } from '../../../services/quiz.service';

@Component({
  selector: 'app-teacher-quiz',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './teacher-quiz.component.html',
  styleUrls: ['./teacher-quiz.component.css'],
})
export class TeacherQuizComponent implements OnInit {
  // Teacher quiz page state for quiz creation, question editing, and publishing.
  teacherId = 0;
  teacherName = 'Teacher';
  classId = 0;
  status = '';

  createQuizForm = {
    title: '',
    durationMinutes: 10,
  };

  questionForm = {
    questionText: '',
    marks: 1,
    options: [
      { optionText: '', isCorrect: true },
      { optionText: '', isCorrect: false },
    ],
  };

  createdQuizId: number | null = null;
  existingQuizzes: Quiz[] = [];
  teacherQuestions: Question[] = [];

  /**
   * Purpose: Creates the teacher quiz component with the services needed for routing and quiz API calls.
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
   * Purpose: Validates the teacher session and loads any existing quiz for the current class.
   * Inputs: None.
   * Output: Does not return a value.
   */
  ngOnInit(): void {
    const user = this.session.getSession();
    if (!user || user.role !== 'teacher') {
      this.router.navigate(['/']);
      return;
    }
    this.teacherId = user.userId;
    this.teacherName = user.userName;
    this.classId = Number(this.route.snapshot.paramMap.get('classId') || 0);
    this.loadExistingQuiz();
  }

  /**
   * Purpose: Creates a new quiz shell or updates the current quiz details for the class.
   * Inputs: None.
   * Output: Does not return a value.
   */
  createQuiz(): void {
    if (this.classId <= 0) {
      this.status = 'Class id is required.';
      return;
    }

    this.quizApi
      .createQuiz({
        classId: this.classId,
        teacherId: this.teacherId,
        title: this.createQuizForm.title.trim(),
        durationMinutes: this.createQuizForm.durationMinutes,
      })
      .subscribe({
        next: (quiz) => {
          this.createdQuizId = quiz.quizId;
          this.createQuizForm.title = quiz.title || this.createQuizForm.title;
          this.createQuizForm.durationMinutes = quiz.durationMinutes || this.createQuizForm.durationMinutes;
          this.teacherQuestions = [];
          this.resetQuestionForm();
          this.loadExistingQuiz(false);
          this.status = `Quiz ready (ID: ${quiz.quizId}). Add questions now.`;
        },
        error: (error) => (this.status = this.getErrorMessage(error)),
      });
  }

  /**
   * Purpose: Adds another option row to the question creation form.
   * Inputs: None.
   * Output: Does not return a value.
   */
  addOption(): void {
    this.questionForm.options.push({ optionText: '', isCorrect: false });
  }

  /**
   * Purpose: Removes one option row from the question form.
   * Inputs: index - Option index to remove.
   * Output: Does not return a value.
   */
  removeOption(index: number): void {
    if (this.questionForm.options.length <= 2) {
      this.status = 'At least two options are required.';
      return;
    }
    this.questionForm.options.splice(index, 1);
  }

  /**
   * Purpose: Marks exactly one option as the correct answer in the question form.
   * Inputs: index - Option index to mark as correct.
   * Output: Does not return a value.
   */
  markCorrect(index: number): void {
    this.questionForm.options = this.questionForm.options.map((option, i) => ({
      ...option,
      isCorrect: i === index,
    }));
  }

  /**
   * Purpose: Validates the question form and saves a question into the current quiz.
   * Inputs: None.
   * Output: Does not return a value.
   */
  addQuestion(): void {
    const questionText = this.questionForm.questionText.trim();
    const validOptions = this.questionForm.options.map((option) => ({
      optionText: option.optionText.trim(),
      isCorrect: option.isCorrect,
    }));

    if (!questionText) {
      this.status = 'Question text is required.';
      return;
    }
    if (this.questionForm.marks <= 0) {
      this.status = 'Marks must be greater than 0.';
      return;
    }
    if (validOptions.length < 2 || validOptions.some((option) => !option.optionText)) {
      this.status = 'Enter at least two options with text.';
      return;
    }
    if (validOptions.filter((option) => option.isCorrect).length !== 1) {
      this.status = 'Exactly one option must be marked correct.';
      return;
    }

    const payload = {
      questionText,
      questionType: 'MCQ',
      marks: this.questionForm.marks,
      options: validOptions,
    };

    if (!this.createdQuizId) {
      this.quizApi
        .createQuiz({
          classId: this.classId,
          teacherId: this.teacherId,
          title: this.createQuizForm.title.trim() || `Class ${this.classId} Quiz`,
          durationMinutes: this.createQuizForm.durationMinutes,
        })
        .pipe(switchMap((quiz) => {
          this.createdQuizId = quiz.quizId;
          return this.quizApi.addQuestion(quiz.quizId, payload);
        }))
        .subscribe({
          next: () => {
            this.status = 'Question added.';
            this.resetQuestionForm();
            this.refreshTeacherQuestions();
            this.loadExistingQuiz(false);
          },
          error: (error) => (this.status = this.getErrorMessage(error)),
        });
      return;
    }

    this.quizApi.addQuestion(this.createdQuizId, payload).subscribe({
      next: () => {
        this.status = 'Question added. Add next question.';
        this.resetQuestionForm();
        this.refreshTeacherQuestions();
      },
      error: (error) => (this.status = this.getErrorMessage(error)),
    });
  }

  /**
   * Purpose: Reloads all saved questions for the current quiz.
   * Inputs: None.
   * Output: Does not return a value.
   */
  refreshTeacherQuestions(): void {
    if (!this.createdQuizId) {
      this.status = 'Create quiz first.';
      return;
    }
    this.quizApi.getTeacherQuestions(this.createdQuizId).subscribe({
      next: (questions) => {
        this.teacherQuestions = questions;
        this.status = `${questions.length} question(s) loaded.`;
      },
      error: (error) => {
        const message = this.getErrorMessage(error);
        if (message.toLowerCase().includes('quiz has no questions')) {
          this.teacherQuestions = [];
          this.status = 'No questions added yet.';
          return;
        }
        this.status = message;
      },
    });
  }

  /**
   * Purpose: Marks the linked live class as ended before quiz publishing.
   * Inputs: None.
   * Output: Does not return a value.
   */
  markLiveClassEnded(): void {
    if (!this.createdQuizId) {
      this.status = 'Create quiz first.';
      return;
    }
    this.quizApi.markLiveClassEnded(this.createdQuizId).subscribe({
      next: (message) => (this.status = message),
      error: (error) => (this.status = this.getErrorMessage(error)),
    });
  }

  /**
   * Purpose: Activates the quiz so students can start attempting it.
   * Inputs: None.
   * Output: Does not return a value.
   */
  activateQuiz(): void {
    if (!this.createdQuizId) {
      this.status = 'Create quiz first.';
      return;
    }
    this.quizApi
      .markLiveClassEnded(this.createdQuizId)
      .pipe(switchMap(() => this.quizApi.activateQuiz(this.createdQuizId as number)))
      .subscribe({
        next: (message) => {
          this.status = `${message}. Students can attempt now.`;
          this.loadExistingQuiz(false);
        },
        error: (error) => (this.status = this.getErrorMessage(error)),
      });
  }

  /**
   * Purpose: Returns the teacher to the live classes dashboard.
   * Inputs: None.
   * Output: Does not return a value.
   */
  goBack(): void {
    this.router.navigate(['/instructor', 'live-sessions']);
  }

  /**
   * Purpose: Resets the question form after saving or creating a quiz.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private resetQuestionForm(): void {
    this.questionForm = {
      questionText: '',
      marks: 1,
      options: [
        { optionText: '', isCorrect: true },
        { optionText: '', isCorrect: false },
      ],
    };
  }

  /**
   * Purpose: Loads the latest quiz already created for the current live class.
   * Inputs: showStatus - Controls whether a status message should be shown.
   * Output: Does not return a value.
   */
  private loadExistingQuiz(showStatus = true): void {
    if (this.classId <= 0) return;
    this.quizApi.getQuizzesByClass(this.classId).subscribe({
      next: (quizzes) => {
        const sorted = [...(quizzes ?? [])].sort((a, b) => b.quizId - a.quizId);
        this.existingQuizzes = sorted;
        const latest = sorted[0];
        if (latest) {
          this.createdQuizId = latest.quizId;
          this.createQuizForm.title = latest.title || this.createQuizForm.title;
          this.createQuizForm.durationMinutes = latest.durationMinutes || this.createQuizForm.durationMinutes;
          if (showStatus) {
            this.status = `Loaded existing quiz ID: ${latest.quizId}`;
          }
        }
      },
      error: () => {
        if (showStatus) {
          this.status = 'Unable to load existing quiz for this class.';
        }
      },
    });
  }

  /**
   * Purpose: Converts backend quiz errors into a readable message for the teacher UI.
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



