import { CommonModule } from '@angular/common';
import { Component, OnInit, signal } from '@angular/core';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormBuilder, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { ExamsService } from '../../../services/exams.service';
import { StudentSmeTestSummary, formatDateTime, friendlyStatus } from '../../../models/sme-test.models';

@Component({
  selector: 'app-scheduled-tests-instructions',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, RouterLink],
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

    const width = 1280;
    const height = 860;
    const left = Math.max((window.screen.width - width) / 2, 0);
    const top = Math.max((window.screen.height - height) / 2, 0);
    const features = `width=${width},height=${height},top=${top},left=${left},noopener,noreferrer`;

    this.examWindow = window.open('', '_blank', features);
    if (!this.examWindow) {
      alert('Popup blocked. Please allow popups for the exam window.');
      return;
    }

    this.loading.set(true);
    this.error.set('');

    this.examsService.launchStudentTest(this.testId()).subscribe({
      next: response => {
        const url = this.router.serializeUrl(
          this.router.createUrlTree(['/exam/practice-test', response.testId]),
        );
        this.examWindow?.location.replace(url);
        this.examWindow?.focus();
        this.loading.set(false);
      },
      error: () => {
        this.examWindow?.close();
        this.examWindow = null;
        this.loading.set(false);
        this.error.set('Unable to start the test right now.');
      },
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
