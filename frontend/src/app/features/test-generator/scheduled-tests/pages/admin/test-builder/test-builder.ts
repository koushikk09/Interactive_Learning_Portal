import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { catchError, finalize, forkJoin, map, of, switchMap } from 'rxjs';
import { ProgressTrackerComponent } from '../../../components/admin/progress-tracker/progress-tracker';
import { SelectedQuestionsComponent } from '../../../components/admin//selected-questions/selected-questions';
import { SubjectSectionsComponent } from '../../../components/admin/subject-sections/subject-sections';
import { SuggestionPanelComponent } from '../../../components/admin/suggestion-panel/suggestion-panel';
import { QuestionCardComponent } from '../../../components/admin/question-card/question-card';
import { ExamsService } from '../../../services/exams.service';
import { QuestionsService } from '../../../services/questions.service';
import { SmeTestsService } from '../../../services/sme-tests.service';
import {
  LookupOption,
  SectionSelection,
  SectionValidationRequest,
  SmeQuestionPreviewView,
  SmeQuestionSearchResponse,
  SmeSuggestRequest,
  SmeSuggestionSection,
  SmeTestSubjectProgress,
  SmeTestView,
  formatDateTime,
  formatSectionLabel,
  friendlyStatus,
  parseApiError,
  percentage,
  sectionKey,
} from '../../../models/sme-test.models';

type ToastState = { tone: 'success' | 'error'; message: string } | null;

@Component({
  selector: 'app-test-builder-page',
  standalone: true,
  imports: [
    CommonModule,
    ReactiveFormsModule,
    RouterLink,
    ProgressTrackerComponent,
    SubjectSectionsComponent,
    SuggestionPanelComponent,
    QuestionCardComponent,
    SelectedQuestionsComponent,
  ],
  templateUrl: './test-builder.html',
  styles: [':host{display:block;height:100%}.page-shell{height:100%;overflow-y:auto;}'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TestBuilderPage {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly examsService = inject(ExamsService);
  private readonly questionsService = inject(QuestionsService);
  private readonly testsService = inject(SmeTestsService);
  private readonly testId = Number(this.route.snapshot.paramMap.get('testId'));

  readonly loading = signal(true);
  readonly saveBusy = signal(false);
  readonly bankLoading = signal(false);
  readonly mutationBusy = signal(false);
  readonly suggestionBusy = signal(false);
  readonly suggestionApplyBusy = signal(false);
  readonly previewLoading = signal(false);
  readonly toast = signal<ToastState>(null);
  readonly validationMessage = signal<string | null>(null);
  readonly test = signal<SmeTestView | null>(null);
  readonly progress = signal<SmeTestSubjectProgress[]>([]);
  readonly previewQuestion = signal<SmeQuestionPreviewView | null>(null);
  readonly previewCache = signal<Record<number, SmeQuestionPreviewView>>({});
  readonly topics = signal<LookupOption[]>([]);
  readonly chapters = signal<LookupOption[]>([]);
  readonly suggestionSections = signal<SmeSuggestionSection[]>([]);
  readonly activeSelection = signal<SectionSelection | null>(null);
  readonly removingQuestionIds = signal<number[]>([]);
  readonly bank = signal<SmeQuestionSearchResponse>({
    page: 0,
    size: 12,
    total: 0,
    items: [],
  });
  readonly pattern = signal<any>(null);

  readonly detailsForm = this.fb.nonNullable.group({
    testName: [''],
    instructions: [''],
  });

  readonly filtersForm = this.fb.nonNullable.group({
    topicId: [null as number | null],
    chapterId: [null as number | null],
    difficulty: [''],
    patternOnly: [true],
  });

  constructor() {
    this.loadWorkspace();
  }

  formatDateTime = formatDateTime;
  formatSectionLabel = formatSectionLabel;
  friendlyStatus = friendlyStatus;
  percentage = percentage;

  currentSectionKey(): string {
    const selection = this.activeSelection();
    return selection ? sectionKey(selection.subjectId, selection.sectionName, selection.questionType) : '';
  }

  availableSubjects(): LookupOption[] {
    return (this.pattern()?.subjects ?? []).map((subject: any) => ({
      id: subject.subjectId,
      name: subject.subjectName,
    }));
  }

  currentSectionProgress() {
    const selection = this.activeSelection();
    if (!selection) {
      return null;
    }

    return this.progress()
      .find(subject => subject.subjectId === selection.subjectId)
      ?.sections.find(section => sectionKey(selection.subjectId, section.sectionName, section.questionType) === this.currentSectionKey()) || null;
  }

  remainingInActiveSection(): number {
    const section = this.currentSectionProgress();
    if (!section) {
      return 0;
    }
    return Math.max((section.requiredCount ?? 0) - (section.addedCount ?? 0), 0);
  }

  isSelected(questionId: number): boolean {
    return !!this.test()?.questions?.some(question => question.questionId === questionId);
  }

  bankPageNumbers(): number[] {
    const totalPages = Math.max(Math.ceil(this.bank().total / Math.max(this.bank().size, 1)), 1);
    return Array.from({ length: totalPages }, (_, index) => index);
  }

  sectionSelectionChanged(selection: SectionSelection): void {
    const previous = this.activeSelection();
    this.activeSelection.set(selection);

    if (!previous || previous.subjectId !== selection.subjectId) {
      this.filtersForm.patchValue(
        {
          topicId: null,
          chapterId: null,
        },
        { emitEvent: false },
      );
      this.chapters.set([]);
      this.loadTopics(selection.subjectId);
    }

    this.loadQuestionBank(0);
  }

  onTopicChange(value: string): void {
    const topicId = value ? Number(value) : null;
    this.filtersForm.patchValue(
      {
        topicId,
        chapterId: null,
      },
      { emitEvent: false },
    );

    if (topicId) {
      this.loadChapters(topicId);
    } else {
      this.chapters.set([]);
    }

    this.loadQuestionBank(0);
  }

  onChapterChange(value: string): void {
    this.filtersForm.patchValue({ chapterId: value ? Number(value) : null }, { emitEvent: false });
    this.loadQuestionBank(0);
  }

  onDifficultyChange(value: string): void {
    this.filtersForm.patchValue({ difficulty: value }, { emitEvent: false });
    this.loadQuestionBank(0);
  }

  onPatternOnlyToggle(): void {
    this.loadQuestionBank(0);
  }

  openPreviewDialog(questionId: number): void {
    const cached = this.previewCache()[questionId];
    if (cached) {
      this.previewQuestion.set(cached);
      return;
    }

    this.previewLoading.set(true);
    this.questionsService
      .getQuestionPreview(questionId)
      .pipe(
        finalize(() => this.previewLoading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: preview => {
          this.mergePreviewCache([preview]);
          this.previewQuestion.set(preview);
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  closePreviewDialog(): void {
    this.previewQuestion.set(null);
  }

  saveDetails(): void {
    const current = this.test();
    if (!current) {
      return;
    }

    this.saveBusy.set(true);
    this.testsService
      .updateTest(current.testId, {
        ...this.detailsForm.getRawValue(),
        version: current.version,
      })
      .pipe(
        finalize(() => this.saveBusy.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: updated => this.handleUpdatedTest(updated, 'Draft details saved.'),
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  addQuestion(questionId: number): void {
    const current = this.test();
    const selection = this.activeSelection();
    if (!current || !selection || this.isSelected(questionId)) {
      return;
    }

    this.mutationBusy.set(true);
    this.testsService
      .addQuestions(current.testId, {
        version: current.version,
        questions: [{ questionId, sectionName: selection.sectionName }],
      })
      .pipe(
        finalize(() => this.mutationBusy.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: updated => this.handleUpdatedTest(updated, 'Question added to the active section.'),
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  removeQuestion(questionId: number): void {
    const current = this.test();
    if (!current) {
      return;
    }

    this.removingQuestionIds.update(ids => [...ids, questionId]);
    this.testsService
      .removeQuestions(current.testId, {
        questionIds: [questionId],
        version: current.version,
      })
      .pipe(
        finalize(() => this.removingQuestionIds.update(ids => ids.filter(id => id !== questionId))),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: updated => this.handleUpdatedTest(updated, 'Question removed.'),
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  reorderQuestions(questionIds: number[]): void {
    const current = this.test();
    if (!current) {
      return;
    }

    this.mutationBusy.set(true);
    this.testsService
      .reorderQuestions(current.testId, {
        questionIds,
        version: current.version,
      })
      .pipe(
        finalize(() => this.mutationBusy.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: updated => this.handleUpdatedTest(updated, 'Question order updated.'),
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  resetQuestions(): void {
    const current = this.test();
    if (!current || !window.confirm('Reset every selected question in this draft?')) {
      return;
    }

    this.mutationBusy.set(true);
    this.testsService
      .resetQuestions(current.testId, current.version)
      .pipe(
        finalize(() => this.mutationBusy.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: updated => this.handleUpdatedTest(updated, 'All selected questions were cleared.'),
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  validateTest(): void {
    const current = this.test();
    if (!current) {
      return;
    }

    this.testsService
      .validateTest(current.testId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: response => {
          const message = response.valid
            ? 'The full test matches the official pattern.'
            : response.errors.join(' • ');
          this.validationMessage.set(message);
          this.showToast(response.valid ? 'success' : 'error', response.valid ? 'Validation passed.' : 'Validation found issues.');
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  validateSingleSection(request: SectionValidationRequest): void {
    const current = this.test();
    if (!current) {
      return;
    }

    this.testsService
      .validateSection(current.testId, request.subjectId, request.sectionName)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: response => {
          const message = response.valid ? 'Selected section is aligned.' : response.errors.join(' • ');
          this.validationMessage.set(message);
          this.showToast(response.valid ? 'success' : 'error', response.valid ? 'Section validation passed.' : 'Section validation found issues.');
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  requestSuggestions(request: SmeSuggestRequest): void {
    const current = this.test();
    if (!current) {
      return;
    }

    this.suggestionBusy.set(true);
    this.testsService
      .suggestQuestions(current.testId, request)
      .pipe(
        switchMap(response => this.hydrateSuggestions(response.sections ?? [])),
        finalize(() => this.suggestionBusy.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: sections => {
          this.suggestionSections.set(sections);
          this.showToast('success', 'Suggestion shortlist refreshed.');
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  autoFillSuggestions(request: SmeSuggestRequest): void {
    const current = this.test();
    if (!current) {
      return;
    }

    this.suggestionApplyBusy.set(true);
    this.testsService
      .suggestQuestions(current.testId, request)
      .pipe(
        finalize(() => this.suggestionApplyBusy.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: () => {
          this.showToast('success', 'Backend auto-fill completed.');
          this.loadWorkspace(true, this.bank().page);
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  applySuggestionSection(section: SmeSuggestionSection): void {
    this.applySuggestionSections([section]);
  }

  applyAllSuggestions(sections: SmeSuggestionSection[]): void {
    this.applySuggestionSections(sections);
  }

  openFullBank(): void {
    this.router.navigate(['/admin/test-generator/scheduled-tests', this.testId, 'question-bank']);
  }

  private applySuggestionSections(sections: SmeSuggestionSection[]): void {
    const current = this.test();
    if (!current) {
      return;
    }

    const existingIds = new Set(current.questions.map(question => question.questionId));
    const payloadQuestions = sections
      .flatMap(section => section.questionIds.map(questionId => ({ questionId, sectionName: section.sectionName })))
      .filter(item => !existingIds.has(item.questionId));

    if (!payloadQuestions.length) {
      this.showToast('success', 'Suggested questions are already present in the draft.');
      return;
    }

    this.suggestionApplyBusy.set(true);
    this.testsService
      .addQuestions(current.testId, {
        version: current.version,
        questions: payloadQuestions,
      })
      .pipe(
        finalize(() => this.suggestionApplyBusy.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: updated => this.handleUpdatedTest(updated, 'Suggestions applied to the draft.'),
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  private loadWorkspace(preserveSelection = false, bankPage = 0): void {
    this.loading.set(true);
    this.testsService
      .getTest(this.testId)
      .pipe(
        switchMap(test =>
          forkJoin({
            test: of(test),
            pattern: this.examsService.getExamPattern(test.examCode),
            progress: this.testsService.getProgress(test.testId),
          }),
        ),
        finalize(() => this.loading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: bundle => {
          this.test.set(bundle.test);
          this.pattern.set(bundle.pattern);
          this.progress.set(bundle.progress.subjects ?? bundle.test.subjects ?? []);
          this.detailsForm.patchValue(
            {
              testName: bundle.test.testName,
              instructions: bundle.test.instructions || '',
            },
            { emitEvent: false },
          );
          this.syncActiveSelection(preserveSelection);
          const selection = this.activeSelection();
          if (selection) {
            this.loadTopics(selection.subjectId);
          }
          this.loadQuestionBank(bankPage);
          this.preloadSelectedPreviews();
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  loadQuestionBank(page: number): void {
    const current = this.test();
    const selection = this.activeSelection();
    if (!current || !selection) {
      return;
    }

    this.bankLoading.set(true);
    const filters = this.filtersForm.getRawValue();

    this.questionsService
      .searchQuestions({
        examCode: current.examCode,
        subjectId: selection.subjectId,
        questionType: selection.questionType,
        topicId: filters.topicId,
        chapterId: filters.chapterId,
        difficulty: filters.difficulty || null,
        patternOnly: filters.patternOnly,
        page,
        size: this.bank().size || 12,
      })
      .pipe(
        finalize(() => this.bankLoading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: response => this.bank.set(response),
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  private loadTopics(subjectId: number): void {
    this.topics.set([]);
    this.questionsService
      .getTopicsBySubject(subjectId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: topics => this.topics.set(topics),
        error: () => this.topics.set([]),
      });
  }

  private loadChapters(topicId: number): void {
    this.questionsService
      .getChaptersByTopic(topicId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: chapters => this.chapters.set(chapters),
        error: () => this.chapters.set([]),
      });
  }

  private syncActiveSelection(preserveSelection: boolean): void {
    const subjects = this.progress();
    const current = this.activeSelection();

    if (preserveSelection && current) {
      const match = subjects
        .find(subject => subject.subjectId === current.subjectId)
        ?.sections.find(section => sectionKey(current.subjectId, section.sectionName, section.questionType) === sectionKey(current.subjectId, current.sectionName, current.questionType));

      if (match) {
        this.activeSelection.set(current);
        return;
      }
    }

    const subject = subjects[0];
    const section = subject?.sections?.[0];
    if (!subject || !section) {
      this.activeSelection.set(null);
      return;
    }

    this.activeSelection.set({
      subjectId: subject.subjectId,
      subjectName: subject.subjectName,
      sectionName: section.sectionName,
      questionType: section.questionType,
    });
  }

  private preloadSelectedPreviews(): void {
    const ids = this.test()
      ?.questions?.slice(0, 8)
      .map(question => question.questionId) ?? [];

    if (!ids.length) {
      return;
    }

    this.questionsService
      .getQuestionPreviews(ids)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: previews => this.mergePreviewCache(previews),
        error: () => undefined,
      });
  }

  private hydrateSuggestions(sections: SmeSuggestionSection[]) {
    if (!sections.length) {
      return of([] as SmeSuggestionSection[]);
    }

    return forkJoin(
      sections.map(section =>
        this.questionsService.getQuestionPreviews(section.questionIds).pipe(
          map(questions => ({ ...section, questions })),
          catchError(() => of({ ...section, questions: [] })),
        ),
      ),
    ).pipe(
      map(enrichedSections => {
        this.mergePreviewCache(enrichedSections.flatMap(section => section.questions ?? []));
        return enrichedSections;
      }),
    );
  }

  private mergePreviewCache(previews: SmeQuestionPreviewView[]): void {
    this.previewCache.update(existing => {
      const next = { ...existing };
      previews.forEach(preview => {
        next[preview.questionId] = preview;
      });
      return next;
    });
  }

  private handleUpdatedTest(updated: SmeTestView, successMessage: string): void {
    this.test.set(updated);
    this.progress.set(updated.subjects ?? []);
    this.syncActiveSelection(true);
    this.loadQuestionBank(this.bank().page);
    this.preloadSelectedPreviews();
    this.showToast('success', successMessage);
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
