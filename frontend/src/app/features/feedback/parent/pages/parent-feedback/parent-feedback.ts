import { Component, OnInit, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';

import { FeedbackService } from '../../services/feedback.service';
import {
  ParentFeedbackCategory,
  ParentFeedbackPayload,
  FeedbackSeverity,
  FeedbackSubmitResponse,
} from '../../models/feedback';

interface CategoryOption {
  value: ParentFeedbackCategory;
  label: string;
  icon: string;
  description: string;
}

@Component({
  selector: 'app-parent-feedback',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './parent-feedback.html',
})
export class ParentFeedbackComponent implements OnInit {

  studentId!: number;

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

  readonly severityOptions = [
    { value: 'LOW', label: 'Low', color: 'text-emerald-600' },
    { value: 'MEDIUM', label: 'Medium', color: 'text-amber-500' },
    { value: 'HIGH', label: 'High', color: 'text-orange-500' },
    { value: 'CRITICAL', label: 'Critical', color: 'text-red-600' },
  ] as const;

  // ── form state ─────────────────────────────────────────────
  selectedCategory: ParentFeedbackCategory | null = null;
  rating = 0;
  hoveredStar = 0;
  title = '';
  description = '';
  severity: FeedbackSeverity = 'LOW';
  attachedFiles: File[] = [];

  // ── signals (UI state) ─────────────────────────────────────
  isSubmitting = false;
  showThankYouPopup = signal(false);
  submitResponse = signal<FeedbackSubmitResponse | null>(null);

  errorMessage = '';
  fieldErrors: Record<string, string> = {};

  constructor(
    private feedbackService: FeedbackService,
    private router: Router
  ) {}

  ngOnInit(): void {
    const id = sessionStorage.getItem('studentId');
    if (id) {
      this.studentId = Number(id);
    } else {
      this.errorMessage = 'Student information not found. Please log in again.';
    }
  }

  selectCategory(cat: ParentFeedbackCategory): void {
    this.selectedCategory = cat;
    this.resetFields();
  }

  get needsRating() {
    return this.selectedCategory === 'STUDENT_PERFORMANCE' || this.selectedCategory === 'COURSE';
  }

  get needsTitle() {
    return this.selectedCategory === 'APPLICATION' || this.selectedCategory === 'OTHER';
  }

  get needsSeverity() {
    return this.selectedCategory === 'APPLICATION';
  }

  get allowsAttachments() {
    return this.selectedCategory === 'APPLICATION';
  }

  setRating(value: number) {
    this.rating = value;
    delete this.fieldErrors['rating'];
  }

  setHover(value: number) {
    this.hoveredStar = value;
  }

  clearHover() {
    this.hoveredStar = 0;
  }

  starFilled(star: number): boolean {
    return star <= (this.hoveredStar || this.rating);
  }

  onFileChange(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files) {
      const incoming = Array.from(input.files);
      const existing = new Set(this.attachedFiles.map(f => f.name));
      incoming.forEach(f => {
        if (!existing.has(f.name)) this.attachedFiles.push(f);
      });
    }
    input.value = '';
  }

  removeFile(index: number) {
    this.attachedFiles.splice(index, 1);
  }

  formatBytes(bytes: number): string {
    if (bytes < 1024) return `${bytes} B`;
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  }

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

  submit(): void {
    this.errorMessage = '';
    if (!this.validate()) return;

    const payload: ParentFeedbackPayload = {
      category: this.selectedCategory!,
      studentId: this.studentId,
      description: this.description.trim(),
    };

    if (this.needsRating) payload.rating = this.rating;
    if (this.needsTitle) payload.title = this.title.trim();
    if (this.needsSeverity) payload.severity = this.severity;

    this.isSubmitting = true;

    this.feedbackService
      .submitParentFeedback(payload, this.allowsAttachments ? this.attachedFiles : [])
      .subscribe({
        next: (res) => {
           console.log('SUCCESS', res);
          this.isSubmitting = false;

          this.submitResponse.set(res);
          this.showThankYouPopup.set(true);

          // optional delay (increase if needed)
          setTimeout(() => {
            this.router.navigate(['/parent/dashboard']);
          }, 3000);
        },
        error: (err: HttpErrorResponse) => {
          this.isSubmitting = false;

          if (err.status === 400) {
            this.errorMessage = err.error?.message || 'Validation failed.';
          } else if (err.status === 403) {
            this.errorMessage = err.error?.message || 'Not authorized.';
          } else {
            this.errorMessage = 'Something went wrong.';
          }
        },
      });
  }

  goToDashboard(): void {
    this.router.navigate(['/parent/dashboard']);
  }

resetAll(): void {
  this.selectedCategory = null;
  this.showThankYouPopup.set(false);
  this.submitResponse.set(null);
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