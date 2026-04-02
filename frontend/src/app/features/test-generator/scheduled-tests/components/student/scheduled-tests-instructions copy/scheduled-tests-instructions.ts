import { CommonModule } from '@angular/common';
import { Component, OnInit, signal } from '@angular/core';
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
export class ScheduledTestsInstructions implements OnInit {
  form: FormGroup;
  testId = signal(0);
  test = signal<StudentSmeTestSummary | null>(null);
  loading = signal(false);
  error = signal('');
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
        console.log('Loaded test details:', test);
        this.test.set(test);
        this.loading.set(false);
      },
      error: () => {
        this.test.set(null);
        this.loading.set(false);
        this.error.set('Unable to load test details right now.');
      },
    });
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

      // 👉 Load exam inside popup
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
