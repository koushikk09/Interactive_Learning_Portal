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

  readonly form = this.fb.nonNullable.group({
    examCode: ['', Validators.required],
    testName: ['', [Validators.required, Validators.minLength(4)]],
    instructions: ['Attempt every section according to the official pattern.'],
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
      this.showToast('error', 'Choose an exam and add a meaningful test name first.');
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

  private showToast(tone: 'success' | 'error', message: string): void {
    this.toast.set({ tone, message });
    window.setTimeout(() => {
      if (this.toast()?.message === message) {
        this.toast.set(null);
      }
    }, 4000);
  }
}
