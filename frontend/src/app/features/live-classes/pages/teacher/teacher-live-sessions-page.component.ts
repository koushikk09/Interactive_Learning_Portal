// Purpose: Implements live classes UI, API integration, and realtime room features.
// Author: shivani
import { HttpErrorResponse } from '@angular/common/http';
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError, finalize } from 'rxjs/operators';
import { LiveClass, LiveClassSummaryResponse } from '../../models/live-class.models';
import { LiveClassApiService } from '../../services/live-class-api.service';
import { PollApiService } from '../../services/poll-api.service';
import { TeacherQuizApiService } from '../../services/teacher-quiz-api.service';
import { LiveShellComponent } from '../../components/live-shell/live-shell.component';

@Component({
  selector: 'app-teacher-live-sessions-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, LiveShellComponent],
  templateUrl: './teacher-live-sessions-page.component.html',
  styleUrl: './teacher-live-sessions-page.component.css'
})
export class TeacherLiveSessionsPageComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly router = inject(Router);
  private readonly liveClassApi = inject(LiveClassApiService);
  private readonly pollApi = inject(PollApiService);
  private readonly teacherQuizApi = inject(TeacherQuizApiService);

  protected ongoingClasses: LiveClass[] = [];
  protected upcomingClasses: LiveClass[] = [];
  protected completedClasses: LiveClassSummaryResponse[] = [];

  protected selectedClassId: number | null = null;
  protected createdQuizId: number | null = null;

  protected isLoading = false;
  protected isSaving = false;
  protected errorMessage = '';
  protected successMessage = '';

  protected readonly instantForm = this.fb.nonNullable.group({
    courseId: [1, [Validators.required, Validators.min(1)]],
    subjectId: [1, [Validators.required, Validators.min(1)]],
    teacherId: [10, [Validators.required, Validators.min(1)]],
    title: ['', [Validators.required]],
    durationMinutes: [60, [Validators.required, Validators.min(5)]],
    allowRecording: [true]
  });

  protected readonly scheduleForm = this.fb.nonNullable.group({
    courseId: [1, [Validators.required, Validators.min(1)]],
    subjectId: [1, [Validators.required, Validators.min(1)]],
    teacherId: [10, [Validators.required, Validators.min(1)]],
    title: ['', [Validators.required]],
    scheduledTime: ['', [Validators.required]],
    durationMinutes: [60, [Validators.required, Validators.min(5)]],
    allowRecording: [true]
  });

  protected readonly pollForm = this.fb.nonNullable.group({
    question: ['', [Validators.required]],
    optionsCsv: ['Easy,Medium,Hard', [Validators.required]]
  });

  protected readonly quizForm = this.fb.nonNullable.group({
    title: ['Live Quiz', [Validators.required]],
    durationMinutes: [10, [Validators.required, Validators.min(1)]],
    totalMarks: [0, [Validators.required, Validators.min(0)]]
  });

  protected readonly questionForm = this.fb.nonNullable.group({
    questionText: ['', [Validators.required]],
    questionType: ['MCQ', [Validators.required]],
    marks: [1, [Validators.required, Validators.min(1)]],
    option1: ['', [Validators.required]],
    option2: ['', [Validators.required]],
    option3: [''],
    option4: [''],
    correctOption: [1, [Validators.required]]
  });

  ngOnInit(): void {
    this.refresh();
  }

  protected refresh(showToast = false): void {
    this.errorMessage = '';
    this.successMessage = showToast ? 'Refreshing live sessions...' : '';
    this.isLoading = true;
    let hasPartialFailure = false;

    forkJoin({
      ongoing: this.liveClassApi.getOngoing().pipe(
        catchError(() => {
          hasPartialFailure = true;
          return of([] as LiveClass[]);
        })
      ),
      upcoming: this.liveClassApi.getUpcoming().pipe(
        catchError(() => {
          hasPartialFailure = true;
          return of([] as LiveClass[]);
        })
      ),
      completed: this.liveClassApi.getSessionSummaries('COMPLETED').pipe(
        catchError(() => {
          hasPartialFailure = true;
          return of([] as LiveClassSummaryResponse[]);
        })
      )
    })
      .pipe(finalize(() => (this.isLoading = false)))
      .subscribe({
        next: (result) => {
          this.ongoingClasses = result.ongoing;
          this.upcomingClasses = result.upcoming;
          this.completedClasses = result.completed;
          if (!hasPartialFailure && showToast) {
            this.successMessage = 'Live sessions refreshed.';
          }
          if (hasPartialFailure) {
            this.errorMessage = 'Some session data failed to refresh. Showing available results.';
          }

          if (!this.selectedClassId && this.ongoingClasses.length) {
            this.selectedClassId = this.ongoingClasses[0].id;
          }
        },
        error: () => {
          this.errorMessage = 'Failed to load live sessions. Check backend API availability.';
        }
      });
  }

  protected createInstantSession(): void {
    if (this.instantForm.invalid) {
      this.instantForm.markAllAsTouched();
      return;
    }

    this.isSaving = true;
    this.liveClassApi
      .createInstant(this.instantForm.getRawValue())
      .pipe(finalize(() => (this.isSaving = false)))
      .subscribe({
        next: () => {
          this.successMessage = 'Instant live class created.';
          this.instantForm.patchValue({ title: '' });
          this.refresh();
        },
        error: (error) => {
          this.errorMessage = this.extractErrorMessage(error, 'Could not create instant live class.');
        }
      });
  }

  protected scheduleSession(): void {
    if (this.scheduleForm.invalid) {
      this.scheduleForm.markAllAsTouched();
      return;
    }

    this.isSaving = true;
    const formValue = this.scheduleForm.getRawValue();
    const scheduledTime = this.toLocalDateTimeSeconds(formValue.scheduledTime);
    if (!scheduledTime) {
      this.isSaving = false;
      this.errorMessage = 'Scheduled time is invalid.';
      return;
    }

    const payload = {
      ...formValue,
      scheduledTime
    };

    this.liveClassApi
      .schedule(payload)
      .pipe(finalize(() => (this.isSaving = false)))
      .subscribe({
        next: () => {
          this.successMessage = 'Live class scheduled successfully.';
          this.scheduleForm.patchValue({ title: '', scheduledTime: '' });
          this.refresh();
        },
        error: (error) => {
          this.errorMessage = this.extractErrorMessage(error, 'Could not schedule live class.');
        }
      });
  }

  protected startClass(liveClassId: number): void {
    this.isSaving = true;
    this.liveClassApi
      .start(liveClassId)
      .pipe(finalize(() => (this.isSaving = false)))
      .subscribe({
        next: () => {
          this.successMessage = 'Live class started.';
          this.refresh();
        },
        error: (error) => {
          this.errorMessage = this.extractErrorMessage(error, 'Failed to start class.');
        }
      });
  }

  protected endClass(liveClassId: number): void {
    this.isSaving = true;
    this.liveClassApi
      .end(liveClassId)
      .pipe(finalize(() => (this.isSaving = false)))
      .subscribe({
        next: () => {
          this.successMessage = 'Live class ended.';
          this.refresh();
        },
        error: (error) => {
          this.errorMessage = this.extractErrorMessage(error, 'Failed to end class.');
        }
      });
  }

  protected selectClass(liveClassId: number): void {
    this.selectedClassId = liveClassId;
    this.createdQuizId = null;
  }

  protected selectPollForClass(liveClassId: number): void {
    this.selectClass(liveClassId);
    this.successMessage = `Selected class ${liveClassId} for poll.`;
    this.scrollToSection('poll-builder');
  }

  protected selectQuizForClass(liveClassId: number): void {
    this.selectClass(liveClassId);
    this.successMessage = `Selected class ${liveClassId} for quiz.`;
    this.scrollToSection('quiz-builder');
  }

  protected conductPoll(): void {
    if (!this.selectedClassId) {
      this.errorMessage = 'Select an ongoing class first to conduct a poll.';
      return;
    }

    if (this.pollForm.invalid) {
      this.pollForm.markAllAsTouched();
      return;
    }

    const options = this.pollForm
      .getRawValue()
      .optionsCsv.split(',')
      .map((option) => option.trim())
      .filter((option) => option.length > 0);

    if (options.length < 2) {
      this.errorMessage = 'Poll requires at least 2 options.';
      return;
    }

    this.isSaving = true;
    this.pollApi
      .create({
        liveClassId: this.selectedClassId,
        question: this.pollForm.getRawValue().question,
        options
      })
      .pipe(finalize(() => (this.isSaving = false)))
      .subscribe({
        next: () => {
          this.successMessage = 'Poll published for live class.';
          this.pollForm.patchValue({ question: '' });
        },
        error: () => {
          this.errorMessage = 'Could not create poll.';
        }
      });
  }

  protected createQuiz(): void {
    if (!this.selectedClassId) {
      this.errorMessage = 'Select an ongoing class first to create a quiz.';
      return;
    }

    if (this.quizForm.invalid) {
      this.quizForm.markAllAsTouched();
      return;
    }

    this.isSaving = true;
    this.teacherQuizApi
      .createQuiz({
        classId: this.selectedClassId,
        teacherId: this.selectedTeacherId,
        title: this.quizForm.getRawValue().title,
        totalMarks: this.quizForm.getRawValue().totalMarks,
        durationMinutes: this.quizForm.getRawValue().durationMinutes
      })
      .pipe(finalize(() => (this.isSaving = false)))
      .subscribe({
        next: (quiz) => {
          this.createdQuizId = quiz.quizId;
          this.successMessage = `Quiz created (ID: ${quiz.quizId}). Add questions and activate.`;
        },
        error: () => {
          this.errorMessage = 'Could not create quiz.';
        }
      });
  }

  protected addQuizQuestion(): void {
    if (!this.createdQuizId) {
      this.errorMessage = 'Create a quiz first.';
      return;
    }

    if (this.questionForm.invalid) {
      this.questionForm.markAllAsTouched();
      return;
    }

    const raw = this.questionForm.getRawValue();
    const options = [raw.option1, raw.option2, raw.option3, raw.option4]
      .filter((option) => option.trim().length)
      .map((option, index) => ({ optionText: option.trim(), isCorrect: index + 1 === raw.correctOption }));

    if (options.length < 2) {
      this.errorMessage = 'Each question needs at least 2 options.';
      return;
    }

    this.isSaving = true;
    this.teacherQuizApi
      .addQuestion(this.createdQuizId, {
        questionText: raw.questionText,
        questionType: raw.questionType,
        marks: raw.marks,
        options
      })
      .pipe(finalize(() => (this.isSaving = false)))
      .subscribe({
        next: () => {
          this.successMessage = 'Question added to quiz.';
          this.questionForm.patchValue({
            questionText: '',
            marks: 1,
            option1: '',
            option2: '',
            option3: '',
            option4: '',
            correctOption: 1
          });
        },
        error: () => {
          this.errorMessage = 'Could not add quiz question.';
        }
      });
  }

  protected activateQuiz(): void {
    if (!this.createdQuizId) {
      this.errorMessage = 'No quiz selected for activation.';
      return;
    }

    this.isSaving = true;
    this.teacherQuizApi
      .activateQuiz(this.createdQuizId)
      .pipe(finalize(() => (this.isSaving = false)))
      .subscribe({
        next: () => {
          this.successMessage = 'Quiz activated for students.';
        },
        error: () => {
          this.errorMessage = 'Could not activate quiz.';
        }
      });
  }

  protected markQuizClassEnded(): void {
    if (!this.createdQuizId) {
      this.errorMessage = 'No quiz selected to mark class ended.';
      return;
    }

    this.isSaving = true;
    this.teacherQuizApi
      .markLiveClassEnded(this.createdQuizId)
      .pipe(finalize(() => (this.isSaving = false)))
      .subscribe({
        next: () => {
          this.successMessage = 'Quiz marked as live-class ended.';
        },
        error: () => {
          this.errorMessage = 'Could not update quiz state.';
        }
      });
  }

  protected joinRoom(liveClass: LiveClass): void {
    this.router.navigate(['/instructor/live-sessions', liveClass.id, 'room'], {
      queryParams: {
        teacherId: liveClass.teacherId,
        userName: 'Alex Kumar'
      }
    });
  }

  protected openLobby(liveClass: LiveClass): void {
    this.joinRoom(liveClass);
  }

  protected trackByClassId(_: number, item: LiveClass): number {
    return item.id;
  }

  protected trackBySummaryId(_: number, item: LiveClassSummaryResponse): number {
    return item.liveClassId;
  }

  protected get selectedTeacherId(): number {
    return this.instantForm.getRawValue().teacherId || this.scheduleForm.getRawValue().teacherId;
  }

  protected formatDate(value: string): string {
    return new Date(value).toLocaleString();
  }

  protected startedLabel(value: string): string {
    const diffMs = Date.now() - new Date(value).getTime();
    const mins = Math.max(1, Math.round(diffMs / 60000));
    return `Started ${mins} mins ago`;
  }

  private scrollToSection(sectionId: string): void {
    const section = document.getElementById(sectionId);
    section?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  private toLocalDateTimeSeconds(value: string): string | null {
    if (!value) {
      return null;
    }

    const normalized = value.trim();
    if (!normalized) {
      return null;
    }

    return normalized.length === 16 ? `${normalized}:00` : normalized;
  }

  private extractErrorMessage(error: unknown, fallback: string): string {
    if (error instanceof HttpErrorResponse) {
      const serverMessage = typeof error.error === 'string'
        ? error.error
        : error.error?.message || error.message;
      return serverMessage || fallback;
    }

    return fallback;
  }
}

