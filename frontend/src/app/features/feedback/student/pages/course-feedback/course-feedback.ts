import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, ActivatedRoute } from '@angular/router';
import { FeedbackService } from '../../services/feedback';
import { StarRatingComponent } from '../star-rating/star-rating';
import { CourseFeedbackRequest } from '../../models/feedback';
import {ChangeDetectorRef} from "@angular/core";
@Component({
  selector: 'app-course-feedback',
  standalone: true,
  imports: [CommonModule, FormsModule, StarRatingComponent],
  template: `
    <link href="https://fonts.googleapis.com/css2?family=DM+Sans:wght@300;400;500;600&family=Syne:wght@700;800&display=swap" rel="stylesheet"/>

    <!-- ① Thank You Popup — at template root so fixed positioning is never clipped -->
    @if (submitted) {
      <div class="fixed inset-0 bg-black/60 backdrop-blur-sm flex items-center justify-center z-50 animate-fade-in">
        <div class="bg-[#13151e] border border-white/[0.08] rounded-2xl p-8 max-w-sm w-full mx-4 text-center shadow-2xl">
          <div class="w-16 h-16 mx-auto mb-5 rounded-full bg-teal-500/10 border border-teal-500/30 flex items-center justify-center">
            <svg class="w-8 h-8 text-teal-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M5 13l4 4L19 7"/>
            </svg>
          </div>
          <h2 class="font-['Syne',sans-serif] text-2xl font-bold text-white mb-2">Thanks for your review!</h2>
          <p class="text-slate-400 text-sm mb-1">Your feedback helps us improve the course experience.</p>
          @if (referenceName) {
            <p class="text-teal-400 text-sm font-medium mb-6">{{ referenceName }}</p>
          }
          <button
            (click)="onDone()"
            class="w-full px-6 py-2.5 bg-teal-600 hover:bg-teal-500 text-white text-sm font-semibold rounded-xl transition-colors"
          >
            Back to My Courses
          </button>
        </div>
      </div>
    }

    <!-- ② Page shell -->
    <div class="min-h-screen bg-[#0c0e14] flex items-center justify-center p-4 font-['DM_Sans',sans-serif]">

      @if (!submitted) {
        <div class="w-full max-w-lg">

          <!-- Back button -->
          <button
            (click)="onDone()"
            class="flex items-center gap-1.5 text-slate-500 hover:text-white text-sm mb-6 transition-colors group"
          >
            <svg class="w-4 h-4 group-hover:-translate-x-0.5 transition-transform" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15 19l-7-7 7-7"/>
            </svg>
            My Courses
          </button>

          <!-- Header -->
          <div class="mb-8">
            <span class="inline-block px-2 py-0.5 rounded text-xs font-medium bg-teal-500/15 text-teal-400 border border-teal-500/20 uppercase tracking-wider mb-3">
              Course Review
            </span>
            <h1 class="font-['Syne',sans-serif] text-3xl font-800 text-white">Rate this course</h1>
            @if (courseName) {
              <p class="mt-2 text-slate-300 font-medium">{{ courseName }}</p>
            }
          </div>

          <!-- Card -->
          <div class="bg-[#13151e] border border-white/[0.06] rounded-2xl p-6 space-y-6">

            <!-- Star rating -->
            <div>
              <p class="text-white font-medium mb-1">Overall, how would you rate this course?</p>
              <p class="text-slate-500 text-xs mb-4">1 = Poor experience, 5 = Excellent</p>
              <app-star-rating [(value)]="rating" />
              @if (showErrors && rating === 0) {
                <p class="mt-2 text-xs text-rose-400">A rating is required</p>
              }
            </div>

            <div class="h-px bg-white/[0.05]"></div>

            <!-- Quick-tag chips — single choice, sent as title -->
            <div>
              <p class="text-xs font-medium text-slate-400 uppercase tracking-wider mb-3">
                What did you like? <span class="text-slate-600">(optional)</span>
              </p>
              <div class="flex flex-wrap gap-2">
                @for (tag of quickTags; track tag) {
                  <button
                    type="button"
                    (click)="selectTag(tag)"
                    [class]="tagClass(tag)"
                  >
                    {{ tag }}
                  </button>
                }
              </div>
            </div>

            <!-- Written review -->
            <div>
              <label class="block text-xs font-medium text-slate-400 uppercase tracking-wider mb-3">
                Write a Review <span class="text-slate-600">(optional)</span>
              </label>
              <textarea
                [(ngModel)]="description"
                [maxlength]="2000"
                rows="4"
                placeholder="What did you enjoy? What could be improved? Would you recommend this course?"
                class="w-full bg-[#0c0e14] border border-white/[0.08] rounded-xl px-4 py-3 text-sm text-white placeholder-slate-600 resize-none focus:outline-none focus:border-teal-500/50 transition-colors"
              ></textarea>
              <div class="flex justify-end mt-1">
                <span class="text-xs text-slate-600">{{ description.length }}/2000</span>
              </div>
            </div>

            <!-- API Error -->
            @if (errorMsg) {
              <div class="flex items-start gap-3 p-3 bg-rose-500/10 border border-rose-500/20 rounded-xl">
                <svg class="w-4 h-4 text-rose-400 mt-0.5 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M12 9v4m0 4h.01M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z"/>
                </svg>
                <p class="text-sm text-rose-300">{{ errorMsg }}</p>
              </div>
            }

            <!-- Actions -->
            <div class="flex items-center justify-end gap-3 pt-2">
              <button
                type="button"
                (click)="onDone()"
                class="px-4 py-2.5 text-sm text-slate-400 hover:text-white transition-colors"
              >
                Cancel
              </button>
              <button
                type="button"
                (click)="submit()"
                [disabled]="loading"
                class="flex items-center gap-2 px-6 py-2.5 bg-teal-600 hover:bg-teal-500 disabled:opacity-50 disabled:cursor-not-allowed text-white text-sm font-medium rounded-xl transition-colors"
              >
                @if (loading) {
                  <svg class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24">
                    <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                    <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z"/>
                  </svg>
                }
                Submit Review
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
export class CourseFeedbackComponent implements OnInit {

  @Input() courseId!: number;
  @Input() courseName?: string;
  @Input() onComplete?: () => void;

  rating        = 0;
  description   = '';
  selectedTag   = '';          // single choice — empty string means none selected
  loading       = false;
  submitted     = false;
  showErrors    = false;
  errorMsg      = '';
  referenceName = '';

  readonly quickTags = [
    'Clear explanations',
    'Great instructor',
    'Well structured',
    'Good examples',
    'Engaging content',
    'Helpful resources',
  ];

  constructor(
    private feedbackService: FeedbackService,
    private router: Router,
    private route: ActivatedRoute,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    if (!this.courseId) {
      const id = this.route.snapshot.paramMap.get('courseId');
      if (!id || isNaN(Number(id))) {
        this.errorMsg = 'Invalid Course ID';
        return;
      }
      this.courseId = Number(id);
    }
  }

  /** Toggle: clicking the active tag deselects it; clicking any other selects it. */
  selectTag(tag: string): void {
    this.selectedTag = this.selectedTag === tag ? '' : tag;
  }

  tagClass(tag: string): string {
    const active = this.selectedTag === tag;
    return active
      ? 'px-3 py-1 rounded-full text-xs font-medium bg-teal-500/20 text-teal-300 border border-teal-500/40 transition-colors'
      : 'px-3 py-1 rounded-full text-xs font-medium bg-white/[0.04] text-slate-400 border border-white/[0.08] hover:border-teal-500/30 hover:text-teal-300 transition-colors';
  }

  submit(): void {
    this.showErrors = true;
    this.errorMsg   = '';
    if (this.rating === 0) return;

    const body: CourseFeedbackRequest = {
      rating: this.rating,
      ...(this.selectedTag               && { title: this.selectedTag }),
      ...(this.description.trim()        && { description: this.description.trim() }),
    };

    this.loading = true;
    this.feedbackService.submitCourseFeedback(this.courseId, body).subscribe({
      next: (res) => {
        this.loading       = false;
        this.submitted     = true;
        this.referenceName = res.referenceName;
        this.cdr.detectChanges(); // Ensure UI updates after async response
      },
      error: (err) => {
        this.loading  = false;
        this.errorMsg = err?.error?.message ?? 'Something went wrong. Please try again.';
      }
    });
  }

  onDone(): void {
    if (this.onComplete) {
      this.onComplete();
    } else {
      this.router.navigate(['/student/my-courses']);
    }
  }
}