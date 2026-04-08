import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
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
export class ScheduledTestsComponent implements OnInit {
  exams: StudentSmeTestSummary[] = [];
  visibleExams: StudentSmeTestSummary[] = [];
  loading = false;
  error = '';
  private attemptedTestIds = new Set<number>();

  constructor(private readonly examsService: ExamsService) {}

  ngOnInit(): void {
    this.loadExams();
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
