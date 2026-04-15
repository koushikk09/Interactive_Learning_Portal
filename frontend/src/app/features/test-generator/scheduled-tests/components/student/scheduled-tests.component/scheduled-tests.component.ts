import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit, computed, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import { ExamsService, StudentRecentAttemptSummary } from '../../../services/exams.service';
import { StudentSmeTestSummary, formatDateTime, friendlyStatus } from '../../../models/sme-test.models';

@Component({
  selector: 'app-scheduled-tests',
  standalone: true,
  imports: [CommonModule, RouterLink],
  templateUrl: './scheduled-tests.component.html',
})
export class ScheduledTestsComponent implements OnInit, OnDestroy {
  exams: StudentSmeTestSummary[] = [];
  visibleExams: StudentSmeTestSummary[] = [];
  loading = false;
  error = '';
  currentTime = signal(Date.now());
  private countdownTimer: number | null = null;
  private attemptedTestIds = new Set<number>();

  constructor(private readonly examsService: ExamsService) {}

  ngOnInit(): void {
    this.loadExams();
    this.startCurrentTimeTimer();
  }

  ngOnDestroy(): void {
    this.clearCurrentTimeTimer();
  }

  loadExams(): void {
    this.loading = true;
    this.error = '';

    forkJoin({
      exams: this.examsService.getStudentExams(),
      attempts: this.examsService.getRecentScheduledAttempts().pipe(
        catchError(error => {
          console.error('Failed to load recent scheduled attempts:', error);
          return of([] as StudentRecentAttemptSummary[]);
        }),
      ),
    }).subscribe({
      next: ({ exams, attempts }) => {
        this.exams = exams;
        this.attemptedTestIds = new Set(
          attempts
            .map((attempt: StudentRecentAttemptSummary) => this.parseSubmittedSmeTestId(attempt))
            .filter((testId): testId is number => testId != null),
        );
        this.visibleExams = this.sortVisibleExams(
          this.exams.filter(test => this.shouldShowAtTop(test)),
        );
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.error = 'Unable to load scheduled tests right now.';
        this.exams = [];
        this.visibleExams = [];
      },
    });
  }

  formatDateTime = formatDateTime;
  friendlyStatus = friendlyStatus;

  get hasVisibleExams(): boolean {
    return this.visibleExams.length > 0;
  }

  getJoinLink(test: StudentSmeTestSummary): Array<string | number> {
    return ['/exam/scheduled-tests/instructions', test.testId];
  }

  private shouldShowAtTop(test: StudentSmeTestSummary): boolean {
    if (!test || this.attemptedTestIds.has(test.testId)) {
      return false;
    }

    const now = Date.now();
    const startAt = this.parseDate(test.startAt);
    const endAt = this.parseDate(test.endAt);

    if (endAt != null && now > endAt) {
      return false;
    }

    if (startAt != null && now < startAt) {
      return true;
    }

    if (startAt != null && endAt != null) {
      return now >= startAt && now <= endAt;
    }

    if (startAt != null) {
      return now >= startAt;
    }

    return true;
  }

  private sortVisibleExams(tests: StudentSmeTestSummary[]): StudentSmeTestSummary[] {
    return [...tests].sort((left, right) => {
      const leftRank = this.getTestRank(left);
      const rightRank = this.getTestRank(right);

      if (leftRank !== rightRank) {
        return leftRank - rightRank;
      }

      const leftDate = this.parseDate(left.startAt) ?? Number.MAX_SAFE_INTEGER;
      const rightDate = this.parseDate(right.startAt) ?? Number.MAX_SAFE_INTEGER;

      if (leftDate !== rightDate) {
        return leftDate - rightDate;
      }

      return left.testId - right.testId;
    });
  }

  private getTestRank(test: StudentSmeTestSummary): number {
    const now = Date.now();
    const startAt = this.parseDate(test.startAt);
    const endAt = this.parseDate(test.endAt);

    if (startAt != null && now < startAt) {
      return 1;
    }

    if (endAt == null || now <= endAt) {
      return 0;
    }

    return 2;
  }

  private parseDate(value: string | null | undefined): number | null {
    if (!value) {
      return null;
    }

    const parsed = new Date(value).getTime();
    return Number.isNaN(parsed) ? null : parsed;
  }

  isFutureTest(test: StudentSmeTestSummary): boolean {
    const startAt = this.parseDate(test.startAt);
    return startAt != null && this.currentTime() < startAt;
  }

  formatStartsIn(test: StudentSmeTestSummary): string {
    const startAt = this.parseDate(test.startAt);
    if (startAt == null) {
      return 'Unknown';
    }

    const diffSeconds = Math.max(0, Math.floor((startAt - this.currentTime()) / 1000));
    const hours = Math.floor(diffSeconds / 3600);
    const minutes = Math.floor((diffSeconds % 3600) / 60);
    const seconds = diffSeconds % 60;

    return `${hours > 0 ? `${hours}h ` : ''}${minutes.toString().padStart(2, '0')}m ${seconds
      .toString()
      .padStart(2, '0')}s`;
  }

  private startCurrentTimeTimer(): void {
    this.clearCurrentTimeTimer();
    this.countdownTimer = window.setInterval(() => {
      this.currentTime.set(Date.now());
    }, 1000);
  }

  private clearCurrentTimeTimer(): void {
    if (this.countdownTimer != null) {
      window.clearInterval(this.countdownTimer);
      this.countdownTimer = null;
    }
  }

  private parseSubmittedSmeTestId(attempt: StudentRecentAttemptSummary): number | null {
    const title = attempt.testName?.trim();
    if (!title) {
      return null;
    }

    const match = title.match(/^SME_SCHEDULED_(\d+)_/i);
    if (!match) {
      return null;
    }

    const parsed = Number(match[1]);
    return Number.isFinite(parsed) && parsed > 0 ? parsed : null;
  }
}
