import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize, forkJoin, of, switchMap } from 'rxjs';
import {
  formatDateTime,
  INSTRUCTOR_QUESTION_TYPE_OPTIONS,
  InstructorLookupOption,
  InstructorQuestionView,
  InstructorSubjectTestView,
  parseApiError,
  toDateTimeLocal,
} from '../../../models/instructor-subject-test.models';
import { InstructorSubjectTestsService } from '../../../services/instructor-subject-tests.service';
import { InstructorQuestionBankComponent } from '../../../components/instructor/instructor-question-bank/instructor-question-bank';
import { SelectedQuestionsComponent } from '../../../components/instructor/selected-questions/selected-questions';

type ToastState = { tone: 'success' | 'error'; message: string } | null;

@Component({
  selector: 'app-create-instructor-test-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, InstructorQuestionBankComponent, SelectedQuestionsComponent],
  templateUrl: './create-instructor-test.html',
  styles: [':host{display:block;height:100%}.page-shell{height:100%;overflow-y:auto;}'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CreateInstructorTestPage {
  private readonly fb = inject(FormBuilder);
  private readonly testsService = inject(InstructorSubjectTestsService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly loading = signal(false);
  readonly saving = signal(false);
  readonly questionsLoading = signal(false);
  readonly exams = signal<InstructorLookupOption[]>([]);
  readonly subjects = signal<InstructorLookupOption[]>([]);
  readonly topics = signal<InstructorLookupOption[]>([]);
  readonly chapters = signal<InstructorLookupOption[]>([]);
  readonly availableQuestions = signal<InstructorQuestionView[]>([]);
  readonly selectedQuestions = signal<InstructorQuestionView[]>([]);
  readonly questionType = signal<string>('ALL');
  readonly topicId = signal<number | null>(null);
  readonly chapterId = signal<number | null>(null);
  readonly search = signal('');
  readonly toast = signal<ToastState>(null);
  readonly editingTestId = signal<number | null>(null);
  readonly questionTypes = [...INSTRUCTOR_QUESTION_TYPE_OPTIONS];
  readonly formatDateTime = formatDateTime;

  readonly selectedSubject = computed(() => {
    const subjectId = this.form.controls.subjectId.value;
    return subjectId && subjectId > 0 ? subjectId : null;
  });

  readonly selectedTopic = computed(() => {
    const topicId = this.topicId();
    return topicId && topicId > 0 ? topicId : null;
  });

  readonly selectedQuestionIds = computed(() => this.selectedQuestions().map(question => question.questionId));
  readonly totalMarks = computed(() => this.selectedQuestions().reduce((sum, question) => sum + (question.marks ?? 0), 0));

  readonly form = this.fb.nonNullable.group({
    testName: ['', [Validators.required, Validators.minLength(3)]],
    examId: [0, [Validators.required, Validators.min(1)]],
    subjectId: [0, [Validators.required, Validators.min(1)]],
    durationMinutes: [60, [Validators.required, Validators.min(1)]],
    startTime: ['', Validators.required],
    endTime: ['', Validators.required],
  });

  constructor() {
    this.bootstrap();
  }

  get isEditMode(): boolean {
    return this.editingTestId() != null;
  }

  setSearch(value: string): void {
    this.search.set(value);
  }

  setQuestionType(value: string): void {
    this.questionType.set(value);
  }

  clearFilters(): void {
    this.questionType.set('ALL');
    this.topicId.set(null);
    this.chapterId.set(null);
    this.search.set('');

    const subjectId = this.selectedSubject();
    if (subjectId != null) {
      this.loadTopics(subjectId);
    }

    this.loadQuestions();
  }

  setTopicId(value: string | null): void {
    const topicId = value ? Number(value) : null;
    this.topicId.set(topicId);
    this.chapterId.set(null);
    this.chapters.set([]);

    if (topicId) {
      this.loadChapters(topicId);
    }

    this.loadQuestions();
  }

  setChapterId(value: string | null): void {
    const chapterId = value ? Number(value) : null;
    this.chapterId.set(chapterId);
    this.loadQuestions();
  }

  onExamChange(value: string): void {
    const examId = Number(value);
    this.form.patchValue({ examId, subjectId: 0 });
    this.selectedQuestions.set([]);
    this.availableQuestions.set([]);
    this.subjects.set([]);
    this.topics.set([]);
    this.chapters.set([]);
    this.topicId.set(null);
    this.chapterId.set(null);

    if (!examId) {
      return;
    }

    this.testsService
      .listSubjects(examId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: subjects => this.subjects.set(subjects),
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  onSubjectChange(value: string): void {
    const subjectId = Number(value);
    this.form.patchValue({ subjectId });
    this.selectedQuestions.set([]);
    this.availableQuestions.set([]);
    this.topics.set([]);
    this.chapters.set([]);
    this.topicId.set(null);
    this.chapterId.set(null);

    if (!subjectId) {
      return;
    }

    this.loadTopics(subjectId);
    this.loadQuestions();
  }

  loadTopics(subjectId: number): void {
    this.testsService
      .listTopics(subjectId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: topics => this.topics.set(topics),
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  loadChapters(topicId: number): void {
    const subjectId = this.selectedSubject();
    if (!subjectId) {
      this.chapters.set([]);
      return;
    }

    this.testsService
      .listChapters(subjectId, topicId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: chapters => this.chapters.set(chapters),
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  loadQuestions(): void {
    const examId = this.form.controls.examId.value;
    const subjectId = this.form.controls.subjectId.value;

    if (!examId || !subjectId) {
      this.availableQuestions.set([]);
      return;
    }

    this.questionsLoading.set(true);
    this.testsService
      .listQuestions({
        examId,
        subjectId,
        topicId: this.topicId(),
        chapterId: this.chapterId(),
        questionType: this.questionType(),
        search: this.search(),
      })
      .pipe(
        finalize(() => this.questionsLoading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: questions => this.availableQuestions.set(questions),
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  toggleQuestion(question: InstructorQuestionView): void {
    this.selectedQuestions.update(current => {
      const exists = current.some(item => item.questionId === question.questionId);
      if (exists) {
        return current.filter(item => item.questionId !== question.questionId);
      }
      return [...current, question];
    });
  }

  removeQuestion(questionId: number): void {
    this.selectedQuestions.update(current => current.filter(question => question.questionId !== questionId));
  }

  saveTest(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) {
      this.showToast('error', 'Fill in the test details before saving.');
      return;
    }

    if (!this.selectedQuestions().length) {
      this.showToast('error', 'Select at least one question for the test.');
      return;
    }

    const payload = {
      testName: this.form.controls.testName.value.trim(),
      examId: this.form.controls.examId.value,
      subjectId: this.form.controls.subjectId.value,
      durationMinutes: this.form.controls.durationMinutes.value,
      startTime: this.form.controls.startTime.value,
      endTime: this.form.controls.endTime.value,
      questionIds: this.selectedQuestions().map(question => question.questionId),
    };

    this.saving.set(true);

    const request$ = this.isEditMode
      ? this.testsService
          .updateTest(this.editingTestId()!, {
            testName: payload.testName,
            examId: payload.examId,
            subjectId: payload.subjectId,
            durationMinutes: payload.durationMinutes,
            startTime: payload.startTime,
            endTime: payload.endTime,
          })
          .pipe(
            switchMap(() =>
              this.testsService.replaceQuestions(this.editingTestId()!, {
                questionIds: payload.questionIds,
              }),
            ),
          )
      : this.testsService.createTest(payload);

    request$
      .pipe(
        finalize(() => this.saving.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: test => {
          this.showToast('success', this.isEditMode ? 'Scheduled test updated.' : 'Scheduled test created.');
          void this.router.navigate(['/instructor/test-generator/scheduled-tests', test.testId, 'edit']);
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  private bootstrap(): void {
    this.loading.set(true);
    const testId = Number(this.route.snapshot.paramMap.get('testId'));
    const hasTestId = Number.isFinite(testId) && testId > 0;

    forkJoin({
      exams: this.testsService.listExams(),
      test: hasTestId ? this.testsService.getTest(testId) : of(null),
    })
      .pipe(
        finalize(() => this.loading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: ({ exams, test }) => {
          this.exams.set(exams);
          if (test) {
            this.applyExistingTest(test);
          } else if (exams.length) {
            this.form.patchValue({ examId: exams[0].id });
            this.onExamChange(String(exams[0].id));
          }
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  private applyExistingTest(test: InstructorSubjectTestView): void {
    this.editingTestId.set(test.testId);
    this.selectedQuestions.set(test.questions ?? []);
    this.form.patchValue({
      testName: test.testName,
      examId: test.examId,
      subjectId: test.subjectId,
      durationMinutes: test.durationMinutes || 60,
      startTime: toDateTimeLocal(test.startTime),
      endTime: toDateTimeLocal(test.endTime),
    });

    this.testsService
      .listSubjects(test.examId)
      .pipe(
        switchMap(subjects => {
          this.subjects.set(subjects);
          return this.testsService.listTopics(test.subjectId);
        }),
        switchMap(topics => {
          this.topics.set(topics);
          return this.testsService.listQuestions({
            examId: test.examId,
            subjectId: test.subjectId,
            topicId: this.topicId(),
            chapterId: this.chapterId(),
            questionType: this.questionType(),
            search: this.search(),
          });
        }),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: questions => this.availableQuestions.set(questions),
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  private showToast(tone: 'success' | 'error', message: string): void {
    this.toast.set({ tone, message });
    window.setTimeout(() => {
      if (this.toast()?.message === message) {
        this.toast.set(null);
      }
    }, 4000);
  }
}
