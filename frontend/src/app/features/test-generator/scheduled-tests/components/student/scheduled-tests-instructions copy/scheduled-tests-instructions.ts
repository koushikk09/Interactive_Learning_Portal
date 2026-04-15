import { CommonModule } from '@angular/common';
import { Component, OnDestroy, OnInit, computed, signal } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ProfileService } from '../../../../../dashboards/profile/profile.service';
import { ExamsService } from '../../../services/exams.service';
import { StudentSmeTestSummary, formatDateTime, friendlyStatus } from '../../../models/sme-test.models';

@Component({
  selector: 'app-scheduled-tests-instructions',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './scheduled-tests-instructions.html',
  styleUrl: './scheduled-tests-instructions.css',
})
export class ScheduledTestsInstructions implements OnInit, OnDestroy {
  form: FormGroup;
  testId = signal(0);
  test = signal<StudentSmeTestSummary | null>(null);
  loading = signal(false);
  error = signal('');
  currentTime = signal(Date.now());
  countdown = computed(() => {
    const test = this.test();
    const startAt = this.parseDate(test?.startAt);
    if (startAt == null) {
      return '';
    }

    const now = this.currentTime();
    if (now >= startAt) {
      return '';
    }

    const totalSeconds = Math.max(0, Math.floor((startAt - now) / 1000));
    const hours = Math.floor(totalSeconds / 3600);
    const minutes = Math.floor((totalSeconds % 3600) / 60);
    const seconds = totalSeconds % 60;

    return `${hours > 0 ? `${hours}h ` : ''}${minutes.toString().padStart(2, '0')}m ${seconds
      .toString()
      .padStart(2, '0')}s`;
  });
  private countdownTimer: number | null = null;
  examWindow: Window | null = null;

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private route: ActivatedRoute,
    private examsService: ExamsService,
    private profileService: ProfileService,
  ) {
    this.form = this.fb.group({
      accepted: [false, Validators.requiredTrue],
    });
  }

  ngOnInit(): void {
    this.route.paramMap.subscribe(params => {
      this.testId.set(Number(params.get('testId')));
      this.loadTest();
    });
    this.startCountdownTimer();
  }

  loadTest(): void {
    const id = this.testId();
    if (!id) {
      this.error.set('Test not found.');
      return;
    }

    this.loading.set(true);
    this.error.set('');

    this.examsService.getStudentTest(id).subscribe({
      next: test => {
        this.test.set(test);
        this.loading.set(false);
      },
      error: () => {
        this.test.set(null);
        this.loading.set(false);
        this.error.set('Unable to load test details right now.');
        this.clearCountdownTimer();
      },
    });
}

ngOnDestroy(): void {
  this.clearCountdownTimer();
}

  private startCountdownTimer(): void {
    this.clearCountdownTimer();
    this.countdownTimer = window.setInterval(() => {
      this.currentTime.set(Date.now());
    }, 1000);
  }

  private clearCountdownTimer(): void {
    if (this.countdownTimer != null) {
      window.clearInterval(this.countdownTimer);
      this.countdownTimer = null;
    }
  }

  get startButtonLabel(): string {
    if (!this.isTestStarted()) {
      return `Starts in ${this.countdown() || 'calculating...'}`;
    }
    return this.loading() ? 'Starting...' : 'Start Test';
  }

  private parseDate(value: string | null | undefined): number | null {
    if (!value) {
      return null;
    }

    const parsed = new Date(value).getTime();
    return Number.isNaN(parsed) ? null : parsed;
  }

  isTestStarted(): boolean {
    const test = this.test();
    const startAt = this.parseDate(test?.startAt);
    return startAt == null || this.currentTime() >= startAt;
  }

  startExam(): void {

  if (this.form.invalid || this.loading() || !this.testId()) {
    return;
  }

  // 👉 Popup size
  const width = 2000;
  const height = 1200;

  const left = (window.screen.width / 2) - (width / 2);
  const top = (window.screen.height / 2) - (height / 2);

  const features = `
    width=${width},
    height=${height},
    top=${top},
    left=${left},
    menubar=no,
    toolbar=no,
    location=no,
    status=no,
    resizable=yes,
    scrollbars=yes
  `;

  // ✅ Open empty popup first
  const examWindow = window.open('', 'ExamWindow', features);

  if (!examWindow) {
    alert('Popup blocked! Please allow popups.');
    return;
  }

  this.loading.set(true);
  this.error.set('');

  this.examsService.launchStudentTest(this.testId()).subscribe({

    next: (response) => {

      const url = this.router.serializeUrl(
        this.router.createUrlTree(
          ['/exam/scheduled-tests', this.testId(), 'attempt', response.testId],
          {
            queryParams: {
              testName: this.test()?.testName || response.testName || '',
              examCode: this.test()?.examCode || '',
              candidateName: this.profileService.getProfile()?.fullName || '',
            },
          }
        )
      );

      examWindow.location.href = url;
      examWindow.focus();

      this.loading.set(false);
    },

    error: () => {

      examWindow.close();

      this.loading.set(false);
      this.error.set('Unable to start the test right now.');
    }

  });
}
  goBack(): void {
    this.router.navigate(['/student/test-generator'], {
      queryParams: { tab: 'scheduled' },
    });
  }

  friendlyStatus = friendlyStatus;
  formatDateTime = formatDateTime;
}
