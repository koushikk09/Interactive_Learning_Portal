import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { Router, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize } from 'rxjs';
import {
  formatDateTime,
  friendlyStatusLabel,
  InstructorSubjectTestView,
  parseApiError,
} from '../../../models/instructor-subject-test.models';
import { InstructorSubjectTestsService } from '../../../services/instructor-subject-tests.service';

type ToastState = { tone: 'success' | 'error'; message: string } | null;

@Component({
  selector: 'app-instructor-tests-list-page',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './instructor-tests-list.html',
  styles: [':host{display:block;height:100%}.page-shell{height:100%;overflow-y:auto;}'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class InstructorTestsListPage {
  private readonly testsService = inject(InstructorSubjectTestsService);
  private readonly destroyRef = inject(DestroyRef);
  private readonly router = inject(Router);

  readonly loading = signal(false);
  readonly deletingId = signal<number | null>(null);
  readonly tests = signal<InstructorSubjectTestView[]>([]);
  readonly toast = signal<ToastState>(null);
  readonly formatDateTime = formatDateTime;
  readonly friendlyStatusLabel = friendlyStatusLabel;

  constructor() {
    this.loadTests();
  }

  loadTests(): void {
    this.loading.set(true);
    this.testsService
      .listTests()
      .pipe(
        finalize(() => this.loading.set(false)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: tests => this.tests.set(tests),
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  openEdit(testId: number): void {
    void this.router.navigate(['/instructor/test-generator/scheduled-tests', testId, 'edit']);
  }

  deleteTest(testId: number): void {
    const confirmed = window.confirm('Delete this scheduled test?');
    if (!confirmed) {
      return;
    }

    this.deletingId.set(testId);
    this.testsService
      .deleteTest(testId)
      .pipe(
        finalize(() => this.deletingId.set(null)),
        takeUntilDestroyed(this.destroyRef),
      )
      .subscribe({
        next: () => {
          this.tests.update(list => list.filter(test => test.testId !== testId));
          this.showToast('success', 'Scheduled test deleted.');
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  trackByTest(_: number, test: InstructorSubjectTestView): number {
    return test.testId;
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
