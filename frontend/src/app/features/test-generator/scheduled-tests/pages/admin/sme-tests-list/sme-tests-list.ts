import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { finalize } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ExamSelectorComponent } from '../../../components/admin/exam-selector/exam-selector';
import { ExamsService } from '../../../services/exams.service';
import { SmeTestsService } from '../../../services/sme-tests.service';
import {
  SME_TEST_STATUS_OPTIONS,
  SmeExamSummary,
  SmeTestView,
  UiPageResult,
  formatDateTime,
  friendlyStatus,
  parseApiError,
  percentage,
} from '../../../models/sme-test.models';

type ToastState = { tone: 'success' | 'error'; message: string } | null;

@Component({
  selector: 'app-sme-tests-list-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, ExamSelectorComponent],
  templateUrl: './sme-tests-list.html',
  styles: [':host{display:block;height:100%}.page-shell{height:100%;overflow-y:auto;}'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SmeTestsListPage {
  private readonly fb = inject(FormBuilder);
  private readonly examsService = inject(ExamsService);
  private readonly testsService = inject(SmeTestsService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly statusOptions = [...SME_TEST_STATUS_OPTIONS];
  readonly loading = signal(false);
  readonly examsLoading = signal(false);
  readonly actionBusyId = signal<number | null>(null);
  readonly validationMessage = signal<string | null>(null);
  readonly toast = signal<ToastState>(null);
  readonly exams = signal<SmeExamSummary[]>([]);
  readonly result = signal<UiPageResult<SmeTestView>>({
    items: [],
    page: 0,
    size: 9,
    total: 0,
    totalPages: 0,
  });

  readonly filterForm = this.fb.nonNullable.group({
    status: 'ALL',
    examCode: '',
  });

  constructor() {
    this.loadExams();
    this.loadTests(0);
  }

  metricCount(status: string): number {
    return this.result().items.filter(test => test.status === status).length;
  }

  totalRequired(test: SmeTestView): number {
    return (test.subjects ?? []).reduce(
      (sum, subject) => sum + subject.sections.reduce((sectionSum, section) => sectionSum + (section.requiredCount ?? 0), 0),
      0,
    );
  }

  totalAdded(test: SmeTestView): number {
    return (test.subjects ?? []).reduce(
      (sum, subject) => sum + subject.sections.reduce((sectionSum, section) => sectionSum + (section.addedCount ?? 0), 0),
      0,
    );
  }

  completion(test: SmeTestView): number {
    return percentage(this.totalAdded(test), this.totalRequired(test));
  }

  selectExam(examCode: string): void {
    this.filterForm.patchValue({ examCode });
    this.loadTests(0);
  }

  applyFilters(): void {
    this.loadTests(0);
  }

  clearFilters(): void {
    this.filterForm.reset({ status: 'ALL', examCode: '' });
    this.loadTests(0);
  }

  loadTests(page: number): void {
    this.loading.set(true);
    this.validationMessage.set(null);

    const { status, examCode } = this.filterForm.getRawValue();

    this.testsService
      .listTests({
        page,
        size: this.result().size,
        status,
        examCode,
      })
      .pipe(
        finalize(() => this.loading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: response => this.result.set(response),
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  openCreate(): void {
    this.router.navigate(['/admin/test-generator/scheduled-tests/create']);
  }

  openBuilder(testId: number): void {
    this.router.navigate(['/admin/test-generator/scheduled-tests', testId, 'builder']);
  }

  openSchedule(testId: number): void {
    this.router.navigate(['/admin/test-generator/scheduled-tests', testId, 'schedule']);
  }

  openPreview(testId: number): void {
    this.router.navigate(['/admin/test-generator/scheduled-tests', testId, 'preview']);
  }

  cloneTest(test: SmeTestView): void {
    this.actionBusyId.set(test.testId);
    this.testsService
      .cloneTest(test.testId)
      .pipe(
        finalize(() => this.actionBusyId.set(null)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: cloned => {
          this.showToast('success', `Created ${cloned.testName}.`);
          this.openBuilder(cloned.testId);
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  validateTest(test: SmeTestView): void {
    this.actionBusyId.set(test.testId);
    this.testsService
      .validateTest(test.testId)
      .pipe(
        finalize(() => this.actionBusyId.set(null)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: response => {
          this.validationMessage.set(
            response.valid
              ? `${test.testName} is fully aligned with the pattern.`
              : response.errors.join(' • '),
          );
          this.showToast(response.valid ? 'success' : 'error', response.valid ? 'Validation passed.' : 'Validation found pattern gaps.');
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  deleteTest(test: SmeTestView): void {
    if (!window.confirm(`Delete "${test.testName}"? This keeps the rest of the workflow untouched but removes the draft from active lists.`)) {
      return;
    }

    this.actionBusyId.set(test.testId);
    this.testsService
      .deleteTest(test.testId, test.version)
      .pipe(
        finalize(() => this.actionBusyId.set(null)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: () => {
          this.showToast('success', `${test.testName} deleted.`);
          this.loadTests(this.result().page);
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  formatDateTime = formatDateTime;
  friendlyStatus = friendlyStatus;

  isBusy(testId: number): boolean {
    return this.actionBusyId() === testId;
  }

  pageNumbers(): number[] {
    return Array.from({ length: Math.max(this.result().totalPages, 1) }, (_, index) => index);
  }

  trackByTest(_: number, test: SmeTestView): number {
    return test.testId;
  }

  private loadExams(): void {
    this.examsLoading.set(true);
    this.examsService
      .getExams()
      .pipe(
        finalize(() => this.examsLoading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: exams => this.exams.set(exams),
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
