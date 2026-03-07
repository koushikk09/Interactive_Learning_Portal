import { CommonModule } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { switchMap } from 'rxjs/operators';
import { NgIconComponent, provideIcons } from '@ng-icons/core';
import { heroArrowLeft, heroPlus, heroArrowPath, heroCheck, heroXMark, heroDocumentText, heroStop, heroPlay } from '@ng-icons/heroicons/outline';
import { SessionService } from '../../../services/session.service';
import { Question, Quiz, QuizApiService } from '../../../services/quiz-api.service';

@Component({
  selector: 'app-teacher-quiz',
  standalone: true,
  imports: [CommonModule, FormsModule, NgIconComponent],
  templateUrl: './teacher-quiz.component.html',
  styleUrls: ['./teacher-quiz.component.css'],
  providers: [provideIcons({ heroArrowLeft, heroPlus, heroArrowPath, heroCheck, heroXMark, heroDocumentText, heroStop, heroPlay })],
})
export class TeacherQuizComponent implements OnInit {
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

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly session: SessionService,
    private readonly quizApi: QuizApiService,
  ) {}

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

  addOption(): void {
    this.questionForm.options.push({ optionText: '', isCorrect: false });
  }

  removeOption(index: number): void {
    if (this.questionForm.options.length <= 2) {
      this.status = 'At least two options are required.';
      return;
    }
    this.questionForm.options.splice(index, 1);
  }

  markCorrect(index: number): void {
    this.questionForm.options = this.questionForm.options.map((option, i) => ({
      ...option,
      isCorrect: i === index,
    }));
  }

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

  goBack(): void {
    this.router.navigate(['/live/teacher']);
  }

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


