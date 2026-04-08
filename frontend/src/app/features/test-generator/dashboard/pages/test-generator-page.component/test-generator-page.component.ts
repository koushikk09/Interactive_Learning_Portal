import { Component, OnInit, effect, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { ScheduledTestsComponent } from '../../../scheduled-tests/components/student/scheduled-tests.component/scheduled-tests.component';
import { CustomTestsComponent } from '../../../custom-tests/components/custom-tests.component/custom-tests.component';
import { PracticeTestsComponent } from '../../../practice-tests/components/practice-tests.component/practice-tests.component';
import {
  ExamsService,
  StudentAttemptSummary,
  StudentRecentAttemptSummary,
} from '../../../scheduled-tests/services/exams.service';
import { catchError, finalize, map } from 'rxjs';

type TabType = 'scheduled' | 'custom' | 'practice';

const TAB_LABELS: Record<TabType, string> = {
  scheduled: 'Scheduled',
  custom: 'Custom',
  practice: 'Practice',
};

interface RecentTestCard {
  id: number;
  title: string;
  details: string;
  scoreLabel: string;
}

@Component({
  selector: 'app-test-generator-page',
  standalone: true,
  imports: [CommonModule, ScheduledTestsComponent, CustomTestsComponent, PracticeTestsComponent, RouterLink],
  templateUrl: './test-generator-page.component.html',
})
export class TestGeneratorPageComponent implements OnInit {
  private requestToken = 0;
  private readonly recentTestsCache = new Map<TabType, RecentTestCard[]>();

  selectedTab = signal<TabType>('scheduled');
  recentTests = signal<RecentTestCard[]>([]);
  recentTestsLoading = signal(false);
  recentTestsError = signal('');

  constructor(
    private readonly route: ActivatedRoute,
    private readonly examsService: ExamsService,
  ) {
    effect(() => {
      this.loadRecentTests(this.selectedTab());
    });
  }

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(params => {
      const tab = params.get('tab');

      if (tab === 'scheduled' || tab === 'custom' || tab === 'practice') {
        this.selectedTab.set(tab);
      }
    });
  }

  loadRecentTests(tab: TabType): void {
    const cached = this.recentTestsCache.get(tab);
    if (cached) {
      this.recentTests.set(cached);
      this.recentTestsLoading.set(false);
      this.recentTestsError.set('');
      return;
    }

    const token = ++this.requestToken;
    this.recentTestsLoading.set(true);
    this.recentTestsError.set('');

    this.getRecentAttemptsForTab(tab)
      .pipe(
        finalize(() => {
          if (token === this.requestToken) {
            this.recentTestsLoading.set(false);
          }
        }),
      )
      .subscribe({
        next: attempts => {
          if (token !== this.requestToken) {
            return;
          }

          const cards = this.buildRecentTestCards(attempts);
          this.recentTestsCache.set(tab, cards);
          this.recentTests.set(cards);
        },
        error: () => {
          if (token !== this.requestToken) {
            return;
          }

          this.recentTests.set([]);
          this.recentTestsError.set('Unable to load recent tests right now.');
        },
      });
  }

  private getRecentAttemptsForTab(tab: TabType) {
    switch (tab) {
      case 'custom':
        return this.examsService.getRecentCustomAttempts();
      case 'practice':
        return this.examsService.getRecentPracticeAttempts();
      default:
        return this.examsService.getRecentScheduledAttempts().pipe(
          catchError(error => {
            console.error('Failed to load recent scheduled attempts:', error);
            return this.examsService.getScheduledAttempts().pipe(
              map(attempts => this.toRecentScheduledAttemptFallback(attempts)),
            );
          }),
        );
    }
  }

  private toRecentScheduledAttemptFallback(
    attempts: StudentAttemptSummary[],
  ): StudentRecentAttemptSummary[] {
    return attempts
      .filter(attempt => (attempt.status ?? '').toUpperCase() === 'SUBMITTED')
      .map(attempt => ({
        attemptId: attempt.id,
        testId: attempt.testId,
        testName: `Scheduled Test #${attempt.testId}`,
        totalQuestions: attempt.totalQuestions,
        totalMarks: null,
        score: attempt.score,
        completedAt: attempt.completedAt,
        attemptNumber: attempt.attemptNumber,
      }));
  }

  private buildRecentTestCards(
    attempts: StudentRecentAttemptSummary[],
  ): RecentTestCard[] {
    return attempts.map(attempt => {
      const title = this.getCardTitle(attempt);
      const questionCount = attempt.totalQuestions ?? 0;
      const scoreLabel = this.getScoreLabel(attempt.score, attempt.totalMarks, questionCount);

      return {
        id: attempt.attemptId,
        title,
        details: `${questionCount} question${questionCount === 1 ? '' : 's'} | ${this.formatRelativeTime(
          attempt.completedAt,
        )}`,
        scoreLabel,
      };
    });
  }

  private getCardTitle(attempt: StudentRecentAttemptSummary): string {
    if (!attempt.testName) {
      return `Test #${attempt.testId}`;
    }

    return attempt.testName;
  }

  private getScorePercent(
    score: number | null,
    totalMarks: number | null | undefined,
    fallbackTotal: number,
  ): number | null {
    if (score == null) {
      return null;
    }

    const denominator = totalMarks ?? fallbackTotal;
    if (!denominator) {
      return null;
    }

    return Math.max(0, Math.min(100, Math.round((score / denominator) * 100)));
  }

  private getScoreLabel(
    score: number | null,
    totalMarks: number | null | undefined,
    fallbackTotal: number,
  ): string {
    const scorePercent = this.getScorePercent(score, totalMarks, fallbackTotal);
    return scorePercent == null ? '--' : `${scorePercent}%`;
  }

  private formatRelativeTime(value: string | null): string {
    if (!value) {
      return 'recently';
    }

    const parsed = new Date(value).getTime();
    if (Number.isNaN(parsed)) {
      return 'recently';
    }

    const diffMs = Date.now() - parsed;
    const diffMinutes = Math.max(Math.floor(diffMs / 60000), 0);

    if (diffMinutes < 1) {
      return 'just now';
    }

    if (diffMinutes < 60) {
      return `${diffMinutes} minute${diffMinutes === 1 ? '' : 's'} ago`;
    }

    const diffHours = Math.floor(diffMinutes / 60);
    if (diffHours < 24) {
      return `${diffHours} hour${diffHours === 1 ? '' : 's'} ago`;
    }

    const diffDays = Math.floor(diffHours / 24);
    if (diffDays < 7) {
      return `${diffDays} day${diffDays === 1 ? '' : 's'} ago`;
    }

    const diffWeeks = Math.floor(diffDays / 7);
    if (diffWeeks < 5) {
      return `${diffWeeks} week${diffWeeks === 1 ? '' : 's'} ago`;
    }

    return new Intl.DateTimeFormat('en-IN', {
      day: 'numeric',
      month: 'short',
      year: 'numeric',
    }).format(new Date(value));
  }

  getSelectedTabLabel(): string {
    return TAB_LABELS[this.selectedTab()];
  }
}
