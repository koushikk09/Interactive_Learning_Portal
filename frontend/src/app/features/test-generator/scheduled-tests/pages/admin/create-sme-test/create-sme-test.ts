import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { Router, RouterLink } from '@angular/router';
import { finalize } from 'rxjs';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ExamSelectorComponent } from '../../../components/admin/exam-selector/exam-selector';
import { ExamsService } from '../../../services/exams.service';
import { SmeTestsService } from '../../../services/sme-tests.service';
import {
  SmeExamPattern,
  SmeExamSummary,
  SME_TIMEZONE_OPTIONS,
  friendlyExamCode,
  parseApiError,
} from '../../../models/sme-test.models';

type ToastState = { tone: 'success' | 'error'; message: string } | null;

@Component({
  selector: 'app-create-sme-test-page',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink, ExamSelectorComponent],
  templateUrl: './create-sme-test.html',
  styles: [':host{display:block;height:100%}.page-shell{height:100%;overflow-y:auto;}'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class CreateSmeTestPage {
  private readonly fb = inject(FormBuilder);
  private readonly examsService = inject(ExamsService);
  private readonly testsService = inject(SmeTestsService);
  private readonly router = inject(Router);
  private readonly destroyRef = inject(DestroyRef);

  readonly loading = signal(false);
  readonly patternLoading = signal(false);
  readonly creating = signal(false);
  readonly exams = signal<SmeExamSummary[]>([]);
  readonly pattern = signal<SmeExamPattern | null>(null);
  readonly toast = signal<ToastState>(null);
  readonly timezoneOptions = [...SME_TIMEZONE_OPTIONS];

  readonly form = this.fb.nonNullable.group({
    examCode: ['', Validators.required],
    testName: ['', [Validators.required, Validators.minLength(4)]],
    instructions: ['Attempt every section according to the official pattern.'],
    startAt: ['', Validators.required],
    endAt: ['', Validators.required],
    timezone: ['Asia/Calcutta', Validators.required],
  });

  constructor() {
    this.loadExams();
  }

  selectExam(examCode: string): void {
    this.form.patchValue({ examCode });
    if (!examCode) {
      this.pattern.set(null);
      return;
    }

    this.patternLoading.set(true);
    this.examsService
      .getExamPattern(examCode)
      .pipe(
        finalize(() => this.patternLoading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: pattern => {
          this.pattern.set(pattern);
          if (!this.form.getRawValue().testName.trim()) {
            this.form.patchValue({
              testName: `${pattern.examName || friendlyExamCode(pattern.examCode)} SME Mock ${new Date().getFullYear()}`,
            });
          }
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  createTest(): void {
    this.form.markAllAsTouched();
    if (this.form.invalid) {
      this.showToast('error', 'Select an exam, set the schedule window, and add a clear test name.');
      return;
    }

    const payload = this.form.getRawValue();
    this.creating.set(true);

    this.testsService
      .createTest(payload)
      .pipe(
        finalize(() => this.creating.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: test => {
          this.showToast('success', `${test.testName} created.`);
          this.router.navigate(['/admin/test-generator/scheduled-tests', test.testId, 'builder']);
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  fillRecommendedWindow(): void {
    const duration = this.pattern()?.durationMinutes ?? 180;
    const start = this.getNextNineAM();
    const end = new Date(start.getTime() + duration * 60000);

    this.form.patchValue({
      startAt: this.toDateTimeLocal(start),
      endAt: this.toDateTimeLocal(end),
      timezone: this.form.getRawValue().timezone || 'Asia/Calcutta',
    });
  }

  getDurationLabel(): string {
    const minutes = this.pattern()?.durationMinutes ?? 0;
    if (!minutes) {
      return '--';
    }

    const hours = Math.floor(minutes / 60);
    const remainder = minutes % 60;

    if (hours && remainder) {
      return `${hours}h ${remainder}m`;
    }

    if (hours) {
      return `${hours}h`;
    }

    return `${minutes}m`;
  }

  getWindowPreview(): string {
    const { startAt, endAt } = this.form.getRawValue();
    if (!startAt || !endAt) {
      return 'Pick a start and end time to see the test window.';
    }

    return `${this.formatPreviewDate(startAt)} to ${this.formatPreviewDate(endAt)}`;
  }

  private loadExams(): void {
    this.loading.set(true);
    this.examsService
      .getExams()
      .pipe(
        finalize(() => this.loading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: exams => this.exams.set(exams),
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  private getNextNineAM(): Date {
    const now = new Date();
    const candidate = new Date(now);
    candidate.setHours(9, 0, 0, 0);
    if (candidate <= now) {
      candidate.setDate(candidate.getDate() + 1);
    }
    return candidate;
  }

  private toDateTimeLocal(date: Date): string {
    const pad = (value: number) => value.toString().padStart(2, '0');
    return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())}T${pad(
      date.getHours(),
    )}:${pad(date.getMinutes())}`;
  }

  private formatPreviewDate(value: string): string {
    const parsed = new Date(value);
    if (Number.isNaN(parsed.getTime())) {
      return value;
    }

    return new Intl.DateTimeFormat('en-IN', {
      day: 'numeric',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    }).format(parsed);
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
