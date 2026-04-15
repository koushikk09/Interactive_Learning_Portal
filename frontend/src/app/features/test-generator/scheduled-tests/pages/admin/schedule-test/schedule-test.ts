import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize, forkJoin, of, switchMap } from 'rxjs';
import { ProgressTrackerComponent } from '../../../components/admin/progress-tracker/progress-tracker';
import { ExamsService } from '../../../services/exams.service';
import { scheduledTestsLink } from '../../../services/sme-route.helper';
import { SmeTestsService } from '../../../services/sme-tests.service';
import {
  SME_TIMEZONE_OPTIONS,
  SmeTestView,
  formatDateTime,
  friendlyStatus,
  parseApiError,
  toDateTimeLocal,
} from '../../../models/sme-test.models';

type ToastState = { tone: 'success' | 'error'; message: string } | null;

@Component({
  selector: 'app-schedule-test-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, ProgressTrackerComponent],
  templateUrl: './schedule-test.html',
  styles: [':host{display:block;height:100%}.page-shell{height:100%;overflow-y:auto;}'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class ScheduleTestPage {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);
  private readonly examsService = inject(ExamsService);
  private readonly testsService = inject(SmeTestsService);
  private readonly testId = Number(this.route.snapshot.paramMap.get('testId'));

  readonly loading = signal(true);
  readonly saving = signal(false);
  readonly validating = signal(false);
  readonly toast = signal<ToastState>(null);
  readonly validationMessage = signal<string | null>(null);
  readonly test = signal<SmeTestView | null>(null);
  readonly progress = signal<any[]>([]);
  readonly pattern = signal<any>(null);
  readonly timezoneOptions = [...SME_TIMEZONE_OPTIONS];
  scheduledTestsLink = scheduledTestsLink;

  readonly form = this.fb.nonNullable.group({
    startAt: ['', Validators.required],
    endAt: ['', Validators.required],
    timezone: ['Asia/Calcutta', Validators.required],
  });

  constructor() {
    this.loadWorkspace();
  }

  formatDateTime = formatDateTime;
  friendlyStatus = friendlyStatus;

  submitSchedule(): void {
    const current = this.test();
    if (!current) {
      return;
    }

    this.form.markAllAsTouched();
    if (this.form.invalid) {
      this.showToast('error', 'Add start time, end time, and timezone before publishing.');
      return;
    }

    this.saving.set(true);

    const payload = {
      ...this.form.getRawValue(),
      version: current.version,
    };

    const request$ =
      current.status === 'DRAFT'
        ? this.testsService.publishTest(current.testId, payload)
        : this.testsService.updatePublishSchedule(current.testId, payload);

    request$
      .pipe(
        finalize(() => this.saving.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: updated => {
          this.test.set(updated);
          this.progress.set(updated.subjects ?? []);
          this.showToast('success', current.status === 'DRAFT' ? 'Test published successfully.' : 'Schedule updated successfully.');
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  runValidation(): void {
    const current = this.test();
    if (!current) {
      return;
    }

    this.validating.set(true);
    this.testsService
      .validateTest(current.testId)
      .pipe(
        finalize(() => this.validating.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: response => {
          this.validationMessage.set(
            response.valid ? 'The exam is ready for publish.' : response.errors.join(' • '),
          );
          this.showToast(response.valid ? 'success' : 'error', response.valid ? 'Validation passed.' : 'Validation found issues.');
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  unpublish(): void {
    const current = this.test();
    if (!current || current.status === 'DRAFT') {
      return;
    }

    if (!window.confirm(`Unpublish "${current.testName}"?`)) {
      return;
    }

    this.saving.set(true);
    this.testsService
      .unpublish(current.testId, current.version)
      .pipe(
        finalize(() => this.saving.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: updated => {
          this.test.set(updated);
          this.progress.set(updated.subjects ?? []);
          this.showToast('success', 'Test moved back to draft mode.');
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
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
          this.form.patchValue(
            {
              startAt: toDateTimeLocal(bundle.test.schedule?.startAt),
              endAt: toDateTimeLocal(bundle.test.schedule?.endAt),
              timezone: bundle.test.schedule?.timezone || 'Asia/Calcutta',
            },
            { emitEvent: false },
          );
        },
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
