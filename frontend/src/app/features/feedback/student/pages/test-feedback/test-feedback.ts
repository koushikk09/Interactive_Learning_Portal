import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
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
    <link href="https://fonts.googleapis.com/css2?family=DM+Sans:wght@300;400;500;600&family=Syne:wght@700;800&display=swap" rel="stylesheet"/>

    <!-- ① Thank You Popup — at template root so fixed positioning is never clipped by a flex/transform ancestor -->
    @if (submitted) {
      <div class="fixed inset-0 bg-black/60 backdrop-blur-sm flex items-center justify-center z-50 animate-fade-in">
        <div class="bg-[#13151e] border border-white/[0.08] rounded-2xl p-8 max-w-sm w-full mx-4 text-center shadow-2xl">
          <div class="w-16 h-16 mx-auto mb-5 rounded-full bg-amber-500/10 border border-amber-500/30 flex items-center justify-center">
            <svg class="w-8 h-8 text-amber-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>
            </svg>
          </div>
          <h2 class="font-['Syne',sans-serif] text-2xl font-bold text-white mb-2">Thanks for your feedback!</h2>
          <p class="text-slate-400 text-sm mb-6">Your response helps us improve the test experience.</p>
          <button
            (click)="onDone()"
            class="w-full px-6 py-2.5 bg-amber-500 hover:bg-amber-400 text-black text-sm font-semibold rounded-xl transition-colors"
          >
            Back to Dashboard
          </button>
        </div>
      </div>
    }

    <!-- ② Page shell -->
    <div class="min-h-screen bg-[#0c0e14] flex items-center justify-center p-4 font-['DM_Sans',sans-serif]">

      <!-- Invalid ID -->
      @if (invalidTestId) {
        <div class="text-center">
          <p class="text-rose-400 text-sm">Invalid Test ID. Please go back and try again.</p>
          <button
            (click)="onDone()"
            class="mt-4 px-5 py-2.5 bg-violet-600 hover:bg-violet-500 text-white text-sm font-medium rounded-xl transition-colors"
          >
            Go to Dashboard
          </button>
        </div>
      }

      <!-- Form -->
      @if (!submitted && !invalidTestId) {
        <div class="w-full max-w-lg">

          <div class="mb-8">
            <div class="flex items-center gap-2 mb-3">
              <span class="px-2 py-0.5 rounded text-xs font-medium bg-amber-500/15 text-amber-400 border border-amber-500/20 uppercase tracking-wider">
                Test Review
              </span>
            </div>
            <h1 class="font-['Syne',sans-serif] text-3xl font-800 text-white">Rate this Test</h1>
            <p class="mt-1 text-slate-400 text-sm">Share your experience with this test.</p>
          </div>

          <div class="bg-[#13151e] border border-white/[0.06] rounded-2xl p-6 space-y-6">

            <div>
              <p class="text-white font-medium mb-1">How would you rate this test overall?</p>
              <p class="text-slate-500 text-xs mb-4">1 = Poor experience, 5 = Excellent</p>
              <app-star-rating [(value)]="rating" />
              @if (showErrors && rating === 0) {
                <p class="mt-2 text-xs text-rose-400">A rating is required</p>
              }
            </div>

            <div class="h-px bg-white/[0.05]"></div>

            <div>
              <label class="block text-xs font-medium text-slate-400 uppercase tracking-wider mb-3">
                Comments <span class="text-slate-600">(optional)</span>
              </label>
              <textarea
                [(ngModel)]="description"
                [maxlength]="2000"
                rows="4"
                placeholder="Was the difficulty level appropriate? Were the questions clear?"
                class="w-full bg-[#0c0e14] border border-white/[0.08] rounded-xl px-4 py-3 text-sm text-white placeholder-slate-600 resize-none focus:outline-none focus:border-amber-500/50 transition-colors"
              ></textarea>
              <div class="flex justify-end mt-1">
                <span class="text-xs text-slate-600">{{ description.length }}/2000</span>
              </div>
            </div>

            @if (errorMsg) {
              <div class="flex items-start gap-3 p-3 bg-rose-500/10 border border-rose-500/20 rounded-xl">
                <svg class="w-4 h-4 text-rose-400 mt-0.5 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v4m0 4h.01M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z"/>
                </svg>
                <p class="text-sm text-rose-300">{{ errorMsg }}</p>
              </div>
            }

            <div class="flex items-center justify-end gap-3 pt-2">
              <button
                type="button"
                (click)="onDone()"
                class="px-4 py-2.5 text-sm text-slate-400 hover:text-white transition-colors"
              >
                Skip
              </button>
              <button
                type="button"
                (click)="submit()"
                [disabled]="loading"
                class="flex items-center gap-2 px-6 py-2.5 bg-amber-500 hover:bg-amber-400 disabled:opacity-50 disabled:cursor-not-allowed text-black text-sm font-semibold rounded-xl transition-colors"
              >
                @if (loading) {
                  <svg class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24">
                    <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                    <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z"/>
                  </svg>
                }
                Submit Feedback
              </button>
            </div>

          </div>
        </div>
      }
    </div>
  `,
  styles: [`
    @keyframes fade-in {
      from { opacity: 0; transform: translateY(8px); }
      to   { opacity: 1; transform: translateY(0); }
    }
    .animate-fade-in { animation: fade-in 0.4s ease-out; }
  `]
})
export class TestFeedbackComponent implements OnInit {

  testId!: number;
  invalidTestId = false;

  rating      = 0;
  description = '';
  loading     = false;
  submitted   = false;
  showErrors  = false;
  errorMsg    = '';

  constructor(
    private feedbackService: FeedbackService,
    private router: Router,
    private route: ActivatedRoute,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    const id = this.route.snapshot.paramMap.get('testId');
    if (!id || isNaN(Number(id))) {
      this.invalidTestId = true;
      return;
    }
    this.testId = Number(id);
  }

  submit(): void {
    this.showErrors = true;
    this.errorMsg   = '';
    if (this.rating === 0) return;

    const body: TestFeedbackRequest = {
      rating: this.rating,
      ...(this.description.trim() && { description: this.description.trim() })
    };

    this.loading = true;
    this.feedbackService.submitTestFeedback(this.testId, body).subscribe({
      next: () => {
        this.loading   = false;
        this.submitted = true;
        this.cdr.detectChanges(); // Ensure UI updates after async response
      },
      error: (err) => {
        this.loading  = false;
        this.errorMsg = err?.error?.message ?? 'Something went wrong. Please try again.';
      }
    });
  }

  onDone(): void {
    this.router.navigate(['/student/dashboard']);
  }
}