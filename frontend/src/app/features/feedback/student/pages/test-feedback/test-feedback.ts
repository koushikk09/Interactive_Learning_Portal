import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { FeedbackService } from '../../services/feedback';
import { StarRatingComponent } from '../star-rating/star-rating';
import { TestFeedbackRequest } from '../../models/feedback';

@Component({
  selector: 'app-test-feedback',
  standalone: true,
  imports: [CommonModule, FormsModule, StarRatingComponent],
  template: `
    <div class="min-h-screen flex items-center justify-center bg-black text-white">

      <!-- INVALID -->
      @if (invalidTestId) {
        <p class="text-red-400">Invalid Test ID</p>
      }

      <!-- SUCCESS -->
      @if (submitted) {
        <div class="text-center">
          <h2 class="text-2xl mb-4">Thank you!</h2>
          <button (click)="onDone()" class="bg-blue-500 px-4 py-2 rounded">
            Go to Dashboard
          </button>
        </div>
      }

      <!-- FORM -->
      @if (!submitted && !invalidTestId) {
        <div class="w-96">

          <h1 class="text-xl mb-4">Test Feedback (ID: {{ testId }})</h1>

          <!-- Rating -->
          <app-star-rating [(value)]="rating"></app-star-rating>

          @if (showErrors && rating === 0) {
            <p class="text-red-400 text-sm mt-2">Please select rating</p>
          }

          <!-- Description -->
          <textarea
            [(ngModel)]="description"
            class="w-full mt-4 p-2 bg-gray-900 border border-gray-700"
            placeholder="Write review..."
          ></textarea>

          <!-- Error -->
          @if (errorMsg) {
            <p class="text-red-400 mt-2">{{ errorMsg }}</p>
          }

          <!-- Buttons -->
          <div class="flex justify-between mt-4">
            <button (click)="onSkip()">Skip</button>

            <button (click)="submit()" [disabled]="loading">
              {{ loading ? 'Submitting...' : 'Submit' }}
            </button>
          </div>

        </div>
      }
    </div>
  `
})
export class TestFeedbackComponent implements OnInit {

  testId!: number;
  invalidTestId = false;

  rating = 0;
  description = '';
  loading = false;
  submitted = false;
  showErrors = false;
  errorMsg = '';

  constructor(
    private feedbackService: FeedbackService,
    private router: Router,
    private route: ActivatedRoute
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('testId');

    if (!id || isNaN(Number(id))) {
      this.invalidTestId = true;
      return;
    }

    this.testId = Number(id);
    console.log('✅ TEST ID:', this.testId);
  }

  submit(): void {
    this.showErrors = true;
    this.errorMsg = '';

    if (this.rating === 0) return;

    const body: TestFeedbackRequest = {
      rating: this.rating,
      ...(this.description.trim() && { description: this.description.trim() })
    };

    this.loading = true;

    this.feedbackService.submitTestFeedback(this.testId, body).subscribe({
      next: () => {
        this.loading = false;
        this.submitted = true;
      },
      error: (err) => {
        this.loading = false;
        this.errorMsg =
          err?.error?.message || 'Something went wrong';
      }
    });
  }

  onSkip(): void {
    this.onDone();
  }

  onDone(): void {
    this.router.navigate(['/student/dashboard']);
  }
}