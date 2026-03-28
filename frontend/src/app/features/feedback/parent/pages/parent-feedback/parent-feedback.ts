import { Component, Input, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';

import { FeedbackService } from '../../services/feedback.service';
import {
  ParentFeedbackCategory,
  ParentFeedbackPayload,
  FeedbackSeverity,
  FeedbackSubmitResponse,
} from '../../models/feedback';

// ─── Category meta displayed in the UI ───────────────────────────────────────

interface CategoryOption {
  value: ParentFeedbackCategory;
  label: string;
  icon: string;        // Tailwind / SVG icon class or emoji — kept as emoji for zero dependency
  description: string;
}

// ─── Component ────────────────────────────────────────────────────────────────

@Component({
  selector: 'app-parent-feedback',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './parent-feedback.html',
})
export class ParentFeedbackComponent implements OnInit {
  /**
   * The linked student's ID — must be passed in from the parent (pun intended)
   * shell component that knows which child the parent is viewing.
   */
  @Input() studentId!: number;

  // ── category metadata ──────────────────────────────────────────────────────

  readonly categories: CategoryOption[] = [
    {
      value: 'STUDENT_PERFORMANCE',
      label: 'Student Performance',
      icon: '📈',
      description: 'Rate and comment on your child\'s academic progress',
    },
    {
      value: 'COURSE',
      label: 'Course Quality',
      icon: '📚',
      description: 'Share your thoughts about the course content',
    },
    {
      value: 'APPLICATION',
      label: 'App / Technical Issue',
      icon: '⚙️',
      description: 'Report bugs, crashes, or payment problems',
    },
    {
      value: 'OTHER',
      label: 'Other / Suggestion',
      icon: '💡',
      description: 'Anything else you\'d like to share',
    },
  ];

  readonly severityOptions: { value: FeedbackSeverity; label: string; color: string }[] = [
    { value: 'LOW',      label: 'Low',      color: 'text-emerald-600' },
    { value: 'MEDIUM',   label: 'Medium',   color: 'text-amber-500'   },
    { value: 'HIGH',     label: 'High',     color: 'text-orange-500'  },
    { value: 'CRITICAL', label: 'Critical', color: 'text-red-600'     },
  ];

  // ── form state ─────────────────────────────────────────────────────────────

  selectedCategory: ParentFeedbackCategory | null = null;
  rating = 0;           // 1–5; 0 = not selected
  hoveredStar = 0;
  title = '';
  description = '';
  severity: FeedbackSeverity = 'LOW';
  attachedFiles: File[] = [];

  // ── UI state ───────────────────────────────────────────────────────────────

  isSubmitting = false;
  submitSuccess: FeedbackSubmitResponse | null = null;
  errorMessage = '';
  fieldErrors: Record<string, string> = {};

  constructor(private feedbackService: FeedbackService) {}

  ngOnInit(): void {}

  // ─── Category helpers ──────────────────────────────────────────────────────

  selectCategory(cat: ParentFeedbackCategory): void {
    this.selectedCategory = cat;
    this.resetFields();
  }

  get needsRating(): boolean {
    return (
      this.selectedCategory === 'STUDENT_PERFORMANCE' ||
      this.selectedCategory === 'COURSE'
    );
  }

  get needsTitle(): boolean {
    return (
      this.selectedCategory === 'APPLICATION' ||
      this.selectedCategory === 'OTHER'
    );
  }

  get needsSeverity(): boolean {
    return this.selectedCategory === 'APPLICATION';
  }

  get allowsAttachments(): boolean {
    return this.selectedCategory === 'APPLICATION';
  }

  // ─── Star rating ───────────────────────────────────────────────────────────

  setRating(value: number): void {
    this.rating = value;
    delete this.fieldErrors['rating'];
  }

  setHover(value: number): void {
    this.hoveredStar = value;
  }

  clearHover(): void {
    this.hoveredStar = 0;
  }

  starFilled(star: number): boolean {
    return star <= (this.hoveredStar || this.rating);
  }

  // ─── File handling ─────────────────────────────────────────────────────────

  onFileChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files) {
      const incoming = Array.from(input.files);
      // Deduplicate by name
      const existingNames = new Set(this.attachedFiles.map((f) => f.name));
      incoming.forEach((f) => {
        if (!existingNames.has(f.name)) this.attachedFiles.push(f);
      });
    }
    // Reset input so same file can be re-added after removal
    input.value = '';
  }

  removeFile(index: number): void {
    this.attachedFiles.splice(index, 1);
  }

  formatBytes(bytes: number): string {
    if (bytes < 1024) return `${bytes} B`;
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  }

  // ─── Validation ────────────────────────────────────────────────────────────

  private validate(): boolean {
    this.fieldErrors = {};

    if (!this.selectedCategory) {
      this.errorMessage = 'Please select a feedback category.';
      return false;
    }

    if (this.needsRating && this.rating === 0) {
      this.fieldErrors['rating'] = 'Please select a star rating.';
    }

    if (this.needsTitle && !this.title.trim()) {
      this.fieldErrors['title'] = 'Title is required.';
    }

    if (!this.description.trim()) {
      this.fieldErrors['description'] = 'Description is required.';
    }

    if (this.needsSeverity && !this.severity) {
      this.fieldErrors['severity'] = 'Please select a severity level.';
    }

    return Object.keys(this.fieldErrors).length === 0;
  }

  // ─── Submit ────────────────────────────────────────────────────────────────

  submit(): void {
    this.errorMessage = '';
    if (!this.validate()) return;

    const payload: ParentFeedbackPayload = {
      category: this.selectedCategory!,
      studentId: this.studentId,
      description: this.description.trim(),
    };

    if (this.needsRating)   payload.rating = this.rating;
    if (this.needsTitle)    payload.title  = this.title.trim();
    if (this.needsSeverity) payload.severity = this.severity;

    this.isSubmitting = true;

    this.feedbackService
      .submitParentFeedback(payload, this.allowsAttachments ? this.attachedFiles : [])
      .subscribe({
        next: (res) => {
          this.isSubmitting = false;
          this.submitSuccess = res;
        },
        error: (err: HttpErrorResponse) => {
          this.isSubmitting = false;
          if (err.status === 400) {
            this.errorMessage =
              err.error?.message || 'Validation failed. Please check your inputs.';
          } else if (err.status === 403) {
            this.errorMessage =
              err.error?.message || 'You are not authorized to submit this feedback.';
          } else {
            this.errorMessage =
              'Something went wrong. Please try again later.';
          }
        },
      });
  }

  // ─── Reset ─────────────────────────────────────────────────────────────────

  resetAll(): void {
    this.selectedCategory = null;
    this.submitSuccess = null;
    this.errorMessage = '';
    this.resetFields();
  }

  private resetFields(): void {
    this.rating = 0;
    this.hoveredStar = 0;
    this.title = '';
    this.description = '';
    this.severity = 'LOW';
    this.attachedFiles = [];
    this.fieldErrors = {};
    this.errorMessage = '';
  }
}