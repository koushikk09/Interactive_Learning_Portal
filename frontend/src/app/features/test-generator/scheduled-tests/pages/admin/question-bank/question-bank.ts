import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize, forkJoin, of, switchMap, timeout, catchError, throwError } from 'rxjs';
import { QuestionCardComponent } from '../../../components/admin/question-card/question-card';
import { SelectedQuestionsComponent } from '../../../components/admin/selected-questions/selected-questions';
import { SubjectSectionsComponent } from '../../../components/admin/subject-sections/subject-sections';
import { ExamsService } from '../../../services/exams.service';
import { QuestionsService } from '../../../services/questions.service';
import { scheduledTestsLink } from '../../../services/sme-route.helper';
import { SmeTestsService } from '../../../services/sme-tests.service';
import {
  LookupOption,
  SectionSelection,
  SmeQuestionPreviewView,
  SmeQuestionSearchResponse,
  SmeTestView,
  formatSectionLabel,
  parseApiError,
  sectionKey,
} from '../../../models/sme-test.models';

type ToastState = { tone: 'success' | 'error'; message: string } | null;

@Component({
  selector: 'app-question-bank-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, SubjectSectionsComponent, QuestionCardComponent, SelectedQuestionsComponent],
  templateUrl: './question-bank.html',
  styles: [':host{display:block;height:100%}.page-shell{height:100%;overflow-y:auto;}'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class QuestionBankPage {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  private readonly examsService = inject(ExamsService);
  private readonly questionsService = inject(QuestionsService);
  private readonly testsService = inject(SmeTestsService);
  private readonly testId = Number(this.route.snapshot.paramMap.get('testId'));

  readonly loading = signal(true);
  readonly bankLoading = signal(false);
  readonly previewLoading = signal(false);
  readonly mutationBusy = signal(false);
  readonly toast = signal<ToastState>(null);
  readonly test = signal<SmeTestView | null>(null);
  readonly pattern = signal<any>(null);
  readonly progress = signal<any[]>([]);
  readonly topics = signal<LookupOption[]>([]);
  readonly chapters = signal<LookupOption[]>([]);
  readonly previewQuestion = signal<SmeQuestionPreviewView | null>(null);
  readonly previewCache = signal<Record<number, SmeQuestionPreviewView>>({});
  readonly activeSelection = signal<SectionSelection | null>(null);
  scheduledTestsLink = scheduledTestsLink;
  readonly bank = signal<SmeQuestionSearchResponse>({
    page: 0,
    size: 5,
    total: 0,
    items: [],
  });

  readonly filtersForm = this.fb.nonNullable.group({
    topicId: [null as number | null],
    chapterId: [null as number | null],
    difficulty: [''],
  });

  constructor() {
    this.loadWorkspace();
  }

  formatSectionLabel = formatSectionLabel;

  currentSectionKey(): string {
    const selection = this.activeSelection();
    return selection ? sectionKey(selection.subjectId, selection.sectionName, selection.questionType) : '';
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
    // Note: loadQuestionBank is now only called when Apply Filters button is clicked
  }

  onChapterChange(value: string): void {
    this.filtersForm.patchValue({ chapterId: value ? Number(value) : null }, { emitEvent: false });
    // Note: loadQuestionBank is now only called when Apply Filters button is clicked
  }

  onDifficultyChange(value: string): void {
    this.filtersForm.patchValue({ difficulty: value }, { emitEvent: false });
    // Note: loadQuestionBank is now only called when Apply Filters button is clicked
  }

  applyFilters(): void {
    this.loadQuestionBank(0);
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
        next: updated => {
          this.test.set(updated);
          this.progress.set(updated.subjects ?? []);
          this.showToast('success', 'Question added.');
          this.loadQuestionBank(this.bank().page);
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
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
          this.previewCache.update(existing => ({ ...existing, [preview.questionId]: preview }));
          this.previewQuestion.set(preview);
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  closePreviewDialog(): void {
    this.previewQuestion.set(null);
  }

  private loadWorkspace(): void {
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
          const subject = this.progress()[0];
          const section = subject?.sections?.[0];
          if (subject && section) {
            this.activeSelection.set({
              subjectId: subject.subjectId,
              subjectName: subject.subjectName,
              sectionName: section.sectionName,
              questionType: section.questionType,
            });
            // Only load topics initially, questions will be loaded when Apply Filters is clicked
            this.loadTopics(subject.subjectId);
          }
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
        page,
        size: this.bank().size || 5,
      })
      .pipe(
        timeout(10000), // 10 second timeout
        catchError(error => {
          if (error.name === 'TimeoutError') {
            this.showToast('error', 'Question bank loading timed out. Please try again.');
          }
          return throwError(() => error);
        }),
        finalize(() => this.bankLoading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: response => {
          this.bank.set(response);
          // Only apply fallbacks if API returned empty topics/chapters
          if (!this.topics().length || !this.chapters().length) {
            this.applyLookupFallbacks(response.items ?? [], filters.topicId);
          }
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  private loadTopics(subjectId: number): void {
    this.topics.set([]);
    this.questionsService
      .getTopicsBySubject(subjectId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: topics => {
          this.topics.set(this.normalizeLookupOptions(topics, 'Topic'));
          if (!this.topics().length) {
            this.applyLookupFallbacks(this.bank().items ?? [], this.filtersForm.getRawValue().topicId);
          }
        },
        error: () => this.applyLookupFallbacks(this.bank().items ?? [], this.filtersForm.getRawValue().topicId),
      });
  }

  private loadChapters(topicId: number): void {
    this.chapters.set([]);
    this.questionsService
      .getChaptersByTopic(topicId)
      .pipe(takeUntilDestroyed(this.destroyRef))
      .subscribe({
        next: chapters => {
          this.chapters.set(this.normalizeLookupOptions(chapters, 'Chapter'));
          if (!this.chapters().length) {
            this.applyLookupFallbacks(this.bank().items ?? [], topicId);
          }
        },
        error: () => this.applyLookupFallbacks(this.bank().items ?? [], topicId),
      });
  }

  private applyLookupFallbacks(items: SmeQuestionPreviewView[], selectedTopicId: number | null | undefined): void {
    if (!this.topics().length) {
      this.topics.set(this.buildTopicOptions(items));
    }

    if (!this.chapters().length) {
      this.chapters.set(this.buildChapterOptions(items, selectedTopicId));
    }
  }

  private buildTopicOptions(items: SmeQuestionPreviewView[]): LookupOption[] {
    const map = new Map<number, LookupOption>();

    for (const item of items) {
      const topicId = item.topicId ?? null;
      if (topicId == null || map.has(topicId)) {
        continue;
      }
      map.set(topicId, {
        id: topicId,
        name: item.topicName?.trim() || item.topicName || `Topic ${topicId}`,
      });
    }

    return Array.from(map.values()).sort((a, b) => a.name.localeCompare(b.name));
  }

  private buildChapterOptions(items: SmeQuestionPreviewView[], selectedTopicId: number | null | undefined): LookupOption[] {
    const map = new Map<number, LookupOption>();

    for (const item of items) {
      const chapterId = item.chapterId ?? null;
      if (chapterId == null || map.has(chapterId)) {
        continue;
      }
      if (selectedTopicId != null && item.topicId !== selectedTopicId) {
        continue;
      }
      map.set(chapterId, {
        id: chapterId,
        name: item.chapterName?.trim() || item.chapterName || `Chapter ${chapterId}`,
      });
    }

    return Array.from(map.values()).sort((a, b) => a.name.localeCompare(b.name));
  }

  private normalizeLookupOptions(options: LookupOption[], prefix: 'Topic' | 'Chapter'): LookupOption[] {
    return (options ?? [])
      .filter(option => option != null && option.id != null)
      .map(option => ({
        ...option,
        name: option.name?.trim() || `${prefix} ${option.id}`,
      }))
      .sort((a, b) => a.name.localeCompare(b.name));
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
