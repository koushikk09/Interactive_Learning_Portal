import { CommonModule } from '@angular/common';
import { ChangeDetectionStrategy, Component, DestroyRef, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { finalize, forkJoin, of, switchMap } from 'rxjs';
import { ProgressTrackerComponent } from '../../../components/admin/progress-tracker/progress-tracker';
import { QuestionCardComponent } from '../../../components/admin/question-card/question-card';
import { ExamsService } from '../../../services/exams.service';
import { scheduledTestsLink } from '../../../services/sme-route.helper';
import { SmeTestsService } from '../../../services/sme-tests.service';
import {
  SmeAuditLogView,
  SmeQuestionPreviewView,
  SmeTestView,
  formatDateTime,
  friendlyStatus,
  parseApiError,
} from '../../../models/sme-test.models';

interface PreviewGroup {
  key: string;
  title: string;
  items: SmeQuestionPreviewView[];
}

type ToastState = { tone: 'success' | 'error'; message: string } | null;

@Component({
  selector: 'app-test-preview-page',
  standalone: true,
  imports: [CommonModule, RouterLink, ProgressTrackerComponent, QuestionCardComponent],
  templateUrl: './test-preview.html',
  styles: [':host{display:block;height:100%}.page-shell{height:100%;overflow-y:auto;}'],
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class TestPreviewPage {
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);
  private readonly examsService = inject(ExamsService);
  private readonly testsService = inject(SmeTestsService);
  private readonly testId = Number(this.route.snapshot.paramMap.get('testId'));

  readonly loading = signal(true);
  readonly toast = signal<ToastState>(null);
  readonly test = signal<SmeTestView | null>(null);
  readonly progress = signal<any[]>([]);
  readonly pattern = signal<any>(null);
  readonly auditLogs = signal<SmeAuditLogView[]>([]);
  readonly previewGroups = signal<PreviewGroup[]>([]);
  scheduledTestsLink = scheduledTestsLink;

  constructor() {
    this.loadWorkspace();
  }

  formatDateTime = formatDateTime;
  friendlyStatus = friendlyStatus;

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
            preview: this.testsService.previewTest(test.testId),
            logs: this.testsService.getAuditLogs(test.testId),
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
          this.auditLogs.set(bundle.logs);
          this.previewGroups.set(this.groupPreviewQuestions(bundle.test, bundle.preview));
        },
        error: error => this.showToast('error', parseApiError(error)),
      });
  }

  private groupPreviewQuestions(test: SmeTestView, previewQuestions: SmeQuestionPreviewView[]): PreviewGroup[] {
    const metadata = new Map(
      (test.questions ?? []).map(question => [
        question.questionId,
        {
          subjectName: question.subjectName || 'Subject',
          sectionName: question.sectionName || 'General',
        },
      ]),
    );

    const groups = new Map<string, PreviewGroup>();

    previewQuestions.forEach(question => {
      const info = metadata.get(question.questionId) || {
        subjectName: question.subjectName || 'Subject',
        sectionName: 'General',
      };
      const title = `${info.subjectName} • ${info.sectionName}`;
      const key = `${info.subjectName}::${info.sectionName}`;

      if (!groups.has(key)) {
        groups.set(key, { key, title, items: [] });
      }

      groups.get(key)?.items.push(question);
    });

    return [...groups.values()];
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
