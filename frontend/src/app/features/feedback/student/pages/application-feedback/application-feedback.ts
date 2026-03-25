import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { FeedbackService } from '../../services/feedback';
import {
  ApplicationFeedbackRequest,
  FeedbackCategory,
  FeedbackSeverity
} from '../../models/feedback';
import { ChangeDetectorRef } from '@angular/core';
interface CategoryOption {
  value: FeedbackCategory;
  label: string;
  icon: string;
}

interface SeverityOption {
  value: FeedbackSeverity;
  label: string;
  desc: string;
  color: string;
}

@Component({
  selector: 'app-application-feedback',
  standalone: true,
  imports: [CommonModule, FormsModule],
  template: `
    <link href="https://fonts.googleapis.com/css2?family=DM+Sans:wght@300;400;500;600&family=Syne:wght@700;800&display=swap" rel="stylesheet"/>

    <!-- ① Thank You Popup — at template root so fixed positioning is never clipped -->
    @if (submitted) {
      <div class="fixed inset-0 bg-black/60 backdrop-blur-sm flex items-center justify-center z-50 animate-fade-in">
        <div class="bg-[#13151e] border border-white/[0.08] rounded-2xl p-8 max-w-sm w-full mx-4 text-center shadow-2xl">
          <div class="w-16 h-16 mx-auto mb-5 rounded-full bg-violet-500/10 border border-violet-500/30 flex items-center justify-center">
            <svg class="w-8 h-8 text-violet-400" fill="none" stroke="currentColor" viewBox="0 0 24 24">
              <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/>
            </svg>
          </div>
          <h2 class="font-['Syne',sans-serif] text-2xl font-bold text-white mb-2">Report Received!</h2>
          <p class="text-slate-400 text-sm mb-1">Thanks for letting us know. We'll look into this and get back to you.</p>
          <p class="text-xs text-slate-600 mb-6">Report ID: #{{ submittedId }}</p>
          <button
            (click)="onDone()"
            class="w-full px-6 py-2.5 bg-violet-600 hover:bg-violet-500 text-white text-sm font-semibold rounded-xl transition-colors"
          >
            Back to Dashboard
          </button>
        </div>
      </div>
    }

    <!-- ② Page shell -->
    <div class="min-h-screen bg-[#0c0e14] flex items-center justify-center p-4 font-['DM_Sans',sans-serif]">

      @if (!submitted) {
        <div class="w-full max-w-lg">

          <!-- Header -->
          <div class="mb-8">
            <div class="flex items-center gap-2 mb-3">
              <span class="px-2 py-0.5 rounded text-xs font-medium bg-violet-500/15 text-violet-400 border border-violet-500/20 uppercase tracking-wider">
                Report an Issue
              </span>
            </div>
            <h1 class="font-['Syne',sans-serif] text-3xl font-800 text-white">Application Feedback</h1>
            <p class="mt-1 text-slate-400 text-sm">Let us know what's wrong or what can be better.</p>
          </div>

          <div class="bg-[#13151e] border border-white/[0.06] rounded-2xl p-6 space-y-6">

            <!-- Category -->
            <div>
              <label class="block text-xs font-medium text-slate-400 uppercase tracking-wider mb-3">
                Category <span class="text-rose-400">*</span>
              </label>
              <div class="grid grid-cols-2 gap-2">
                @for (cat of categories; track cat.value) {
                  <button
                    type="button"
                    (click)="category = cat.value"
                    [class]="categoryClass(cat.value)"
                  >
                    <span class="text-xl mb-1">{{ cat.icon }}</span>
                    <span class="text-xs font-medium">{{ cat.label }}</span>
                  </button>
                }
              </div>
              @if (showErrors && !category) {
                <p class="mt-2 text-xs text-rose-400">Please select a category</p>
              }
            </div>

            <div class="h-px bg-white/[0.05]"></div>

            <!-- Subject — mandatory -->
            <div>
              <label class="block text-xs font-medium text-slate-400 uppercase tracking-wider mb-3">
                Subject <span class="text-rose-400">*</span>
              </label>
              <input
                type="text"
                [(ngModel)]="title"
                [maxlength]="255"
                placeholder="Brief one-line summary"
                [class]="subjectInputClass()"
              />
              @if (showErrors && !title.trim()) {
                <p class="mt-1.5 text-xs text-rose-400">Subject is required</p>
              }
            </div>

            <!-- Description -->
            <div>
              <label class="block text-xs font-medium text-slate-400 uppercase tracking-wider mb-3">
                Description <span class="text-rose-400">*</span>
              </label>
              <textarea
                [(ngModel)]="description"
                [maxlength]="3000"
                rows="5"
                placeholder="Describe the issue in detail. Include steps to reproduce if it's a bug."
                class="w-full bg-[#0c0e14] border border-white/[0.08] rounded-xl px-4 py-3 text-sm text-white placeholder-slate-600 resize-none focus:outline-none focus:border-violet-500/50 transition-colors"
              ></textarea>
              <div class="flex items-center justify-between mt-1">
                @if (showErrors && !description.trim()) {
                  <p class="text-xs text-rose-400">Description is required</p>
                } @else {
                  <span></span>
                }
                <span class="text-xs text-slate-600">{{ description.length }}/3000</span>
              </div>
            </div>

            <div class="h-px bg-white/[0.05]"></div>

            <!-- Severity -->
            <div>
              <label class="block text-xs font-medium text-slate-400 uppercase tracking-wider mb-3">
                Severity
              </label>
              <div class="grid grid-cols-4 gap-2">
                @for (sev of severities; track sev.value) {
                  <button
                    type="button"
                    (click)="severity = sev.value"
                    [class]="severityClass(sev)"
                  >
                    <span class="text-xs font-semibold">{{ sev.label }}</span>
                    <span class="text-[10px] text-slate-500 leading-tight">{{ sev.desc }}</span>
                  </button>
                }
              </div>
            </div>

            <!-- File Upload -->
            <div>
              <label class="block text-xs font-medium text-slate-400 uppercase tracking-wider mb-3">
                Attachments <span class="text-slate-600">(optional)</span>
              </label>
              <div
                (click)="fileInput.click()"
                (dragover)="$event.preventDefault()"
                (drop)="onDrop($event)"
                class="border border-dashed border-white/[0.12] rounded-xl p-4 text-center cursor-pointer hover:border-violet-500/40 transition-colors group"
              >
                <svg class="w-6 h-6 text-slate-600 group-hover:text-violet-400 mx-auto mb-2 transition-colors" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                  <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M4 16l4.586-4.586a2 2 0 012.828 0L16 16m-2-2l1.586-1.586a2 2 0 012.828 0L20 14m-6-6h.01M6 20h12a2 2 0 002-2V6a2 2 0 00-2-2H6a2 2 0 00-2 2v12a2 2 0 002 2z"/>
                </svg>
                <p class="text-xs text-slate-500">Click to upload or drag &amp; drop</p>
                <p class="text-[10px] text-slate-600 mt-0.5">PNG, JPG, PDF — up to 10 MB each (max 5 files)</p>
                <input
                  #fileInput
                  type="file"
                  multiple
                  accept="image/*,.pdf"
                  (change)="onFileSelect($event)"
                  class="hidden"
                />
              </div>

              @if (files.length > 0) {
                <div class="mt-2 space-y-1.5">
                  @for (file of files; track file.name; let i = $index) {
                    <div class="flex items-center justify-between py-1.5 px-3 bg-white/[0.03] rounded-lg">
                      <div class="flex items-center gap-2 min-w-0">
                        <svg class="w-4 h-4 text-slate-500 shrink-0" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M15.172 7l-6.586 6.586a2 2 0 102.828 2.828l6.414-6.586a4 4 0 00-5.656-5.656l-6.415 6.585a6 6 0 108.486 8.486L20.5 13"/>
                        </svg>
                        <span class="text-xs text-slate-300 truncate">{{ file.name }}</span>
                        <span class="text-[10px] text-slate-600 shrink-0">{{ (file.size / 1024).toFixed(0) }} KB</span>
                      </div>
                      <button
                        type="button"
                        (click)="removeFile(i)"
                        class="text-slate-600 hover:text-rose-400 transition-colors ml-2"
                        aria-label="Remove file"
                      >
                        <svg class="w-3.5 h-3.5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
                          <path stroke-linecap="round" stroke-linejoin="round" stroke-width="2" d="M6 18L18 6M6 6l12 12"/>
                        </svg>
                      </button>
                    </div>
                  }
                </div>
              }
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
                class="flex items-center gap-2 px-6 py-2.5 bg-violet-600 hover:bg-violet-500 disabled:opacity-50 disabled:cursor-not-allowed text-white text-sm font-medium rounded-xl transition-colors"
              >
                @if (loading) {
                  <svg class="w-4 h-4 animate-spin" fill="none" viewBox="0 0 24 24">
                    <circle class="opacity-25" cx="12" cy="12" r="10" stroke="currentColor" stroke-width="4"/>
                    <path class="opacity-75" fill="currentColor" d="M4 12a8 8 0 018-8v8H4z"/>
                  </svg>
                }
                Submit Report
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
export class ApplicationFeedbackComponent {

  category: FeedbackCategory | '' = '';
  title       = '';
  description = '';
  severity: FeedbackSeverity = 'LOW';
  files: File[] = [];

  loading     = false;
  submitted   = false;
  showErrors  = false;
  errorMsg    = '';
  submittedId: number | null = null;

  readonly categories: CategoryOption[] = [
    { value: 'PAYMENT',              label: 'Payment',       icon: '💳' },
    { value: 'COURSE_ISSUES',        label: 'Course Issues', icon: '📚' },
    { value: 'APPLICATION_FEEDBACK', label: 'App Feedback',  icon: '🐛' },
    { value: 'OTHERS',               label: 'Others',        icon: '💬' },
  ];

  readonly severities: SeverityOption[] = [
    { value: 'LOW',      label: 'Low',      desc: 'Minor',    color: 'emerald' },
    { value: 'MEDIUM',   label: 'Medium',   desc: 'Moderate', color: 'amber'   },
    { value: 'HIGH',     label: 'High',     desc: 'Urgent',   color: 'orange'  },
    { value: 'CRITICAL', label: 'Critical', desc: 'Blocker',  color: 'rose'    },
  ];

  constructor(
    private feedbackService: FeedbackService,
    private router: Router, private cdr: ChangeDetectorRef
  ) {}

  categoryClass(value: FeedbackCategory): string {
    const active = this.category === value;
    const base = 'flex flex-col items-center justify-center gap-1 py-3 px-2 rounded-xl border text-center transition-colors';
    return active
      ? `${base} bg-violet-500/15 border-violet-500/40 text-white`
      : `${base} bg-white/[0.02] border-white/[0.08] text-slate-400 hover:border-violet-500/20 hover:text-slate-200`;
  }

  subjectInputClass(): string {
    const hasError = this.showErrors && !this.title.trim();
    return [
      'w-full bg-[#0c0e14] border rounded-xl px-4 py-3 text-sm text-white placeholder-slate-600 focus:outline-none transition-colors',
      hasError ? 'border-rose-500/60 focus:border-rose-500' : 'border-white/[0.08] focus:border-violet-500/50'
    ].join(' ');
  }

  severityClass(sev: SeverityOption): string {
    const active = this.severity === sev.value;
    const colorMap: Record<string, string> = {
      emerald: 'bg-emerald-500/15 border-emerald-500/40 text-emerald-300',
      amber:   'bg-amber-500/15   border-amber-500/40   text-amber-300',
      orange:  'bg-orange-500/15  border-orange-500/40  text-orange-300',
      rose:    'bg-rose-500/15    border-rose-500/40    text-rose-300',
    };
    const base = 'flex flex-col items-center py-2 px-1 rounded-lg border text-center transition-colors';
    return active
      ? `${base} ${colorMap[sev.color]}`
      : `${base} bg-white/[0.02] border-white/[0.08] text-slate-500 hover:text-slate-300`;
  }

  onFileSelect(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files) this.addFiles(Array.from(input.files));
  }

  onDrop(event: DragEvent): void {
    event.preventDefault();
    if (event.dataTransfer?.files) this.addFiles(Array.from(event.dataTransfer.files));
  }

  addFiles(incoming: File[]): void {
    const valid = incoming.filter(f => f.size <= 10 * 1024 * 1024);
    this.files  = [...this.files, ...valid].slice(0, 5);
  }

  removeFile(index: number): void {
    this.files.splice(index, 1);
  }

  submit(): void {
    this.showErrors = true;
    this.errorMsg   = '';

    if (!this.category || !this.title.trim() || !this.description.trim()) return;

    const body: ApplicationFeedbackRequest = {
      category:    this.category as FeedbackCategory,
      title:       this.title.trim(),
      description: this.description.trim(),
      severity:    this.severity,
    };

    this.loading = true;
    this.feedbackService.submitApplicationFeedback(body, this.files).subscribe({
      next: (res) => {
        console.log("Testing next handler with response:", res);
        this.loading     = false;
        this.submitted   = true;
        this.submittedId = res.id;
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