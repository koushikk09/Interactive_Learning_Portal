import {
  Component,
  OnInit,
  OnDestroy,
  ChangeDetectionStrategy,
  ChangeDetectorRef,
  signal,
  computed,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Subject, takeUntil, finalize } from 'rxjs';
import { FeedbackService } from '../../services/feedback.service';
import {
  AdminFeedbackResponse,
  FeedbackFilters,
  FeedbackType,
  FeedbackSource,
  FeedbackStatus,
  FeedbackSeverity,
} from '../../models/feedback';

@Component({
  selector: 'app-admin-feedback',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './admin-feedback.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class AdminFeedbackComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();

  // ── State ────────────────────────────────────────────────────────────────
  feedbacks = signal<AdminFeedbackResponse[]>([]);
  loading = signal(false);
  error = signal<string | null>(null);
  selectedFeedback = signal<AdminFeedbackResponse | null>(null);
  detailLoading = signal(false);
  statusUpdating = signal(false);
  showDetailPanel = signal(false);

  // ── Filters ──────────────────────────────────────────────────────────────
  filters: FeedbackFilters = {};
  searchQuery = '';

  // ── Enum options for dropdowns ────────────────────────────────────────────
  readonly typeOptions: { label: string; value: FeedbackType | '' }[] = [
    { label: 'All Types', value: '' },
    { label: 'Test', value: 'TEST' },
    { label: 'Course', value: 'COURSE' },
    { label: 'Application', value: 'APPLICATION' },
    { label: 'Parent', value: 'PARENT' },
  ];

  readonly sourceOptions: { label: string; value: FeedbackSource | '' }[] = [
    { label: 'All Sources', value: '' },
    { label: 'Student', value: 'STUDENT' },
    { label: 'Parent', value: 'PARENT' },
  ];

  readonly statusOptions: { label: string; value: FeedbackStatus | '' }[] = [
    { label: 'All Statuses', value: '' },
    { label: 'Open', value: 'OPEN' },
    { label: 'In Progress', value: 'IN_PROGRESS' },
    { label: 'Resolved', value: 'RESOLVED' },
    { label: 'Rejected', value: 'REJECTED' },
  ];

  readonly severityOptions: { label: string; value: FeedbackSeverity | '' }[] = [
    { label: 'All Severities', value: '' },
    { label: 'Low', value: 'LOW' },
    { label: 'Medium', value: 'MEDIUM' },
    { label: 'High', value: 'HIGH' },
    { label: 'Critical', value: 'CRITICAL' },
  ];

  readonly actionableStatuses: FeedbackStatus[] = [
    'OPEN',
    'IN_PROGRESS',
    'RESOLVED',
    'REJECTED',
  ];

  // ── Filter values (bound to dropdowns) ────────────────────────────────────
  selectedType: FeedbackType | '' = '';
  selectedSource: FeedbackSource | '' = '';
  selectedStatus: FeedbackStatus | '' = '';
  selectedSeverity: FeedbackSeverity | '' = '';

  // ── Computed filtered list ─────────────────────────────────────────────────
  filteredFeedbacks = computed(() => {
    const q = this.searchQuery.toLowerCase().trim();
    if (!q) return this.feedbacks();
    return this.feedbacks().filter(
      (f) =>
        f.referenceName?.toLowerCase().includes(q) ||
        f.title?.toLowerCase().includes(q) ||
        f.description?.toLowerCase().includes(q) ||
        String(f.id).includes(q)
    );
  });

  // ── Summary counts ────────────────────────────────────────────────────────
  summaryStats = computed(() => {
    const all = this.feedbacks();
    return {
      total: all.length,
      open: all.filter((f) => f.status === 'OPEN').length,
      inProgress: all.filter((f) => f.status === 'IN_PROGRESS').length,
      resolved: all.filter((f) => f.status === 'RESOLVED').length,
      critical: all.filter((f) => f.severity === 'CRITICAL').length,
    };
  });

  constructor(
    private feedbackService: FeedbackService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.loadFeedbacks();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  // ── Data loading ──────────────────────────────────────────────────────────
  loadFeedbacks(): void {
    this.loading.set(true);
    this.error.set(null);
    this.feedbackService
      .getAll(this.filters)
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.loading.set(false))
      )
      .subscribe({
        next: (data) => this.feedbacks.set(data),
        error: (err) =>
          this.error.set(err?.error?.message || 'Failed to load feedback'),
      });
  }

  // ── Filter handling ───────────────────────────────────────────────────────
  applyFilters(): void {
    this.filters = {
      ...(this.selectedType ? { type: this.selectedType } : {}),
      ...(this.selectedSource ? { source: this.selectedSource } : {}),
      ...(this.selectedStatus ? { status: this.selectedStatus } : {}),
      ...(this.selectedSeverity ? { severity: this.selectedSeverity } : {}),
    };
    this.loadFeedbacks();
  }

  clearFilters(): void {
    this.selectedType = '';
    this.selectedSource = '';
    this.selectedStatus = '';
    this.selectedSeverity = '';
    this.searchQuery = '';
    this.filters = {};
    this.loadFeedbacks();
  }

  onSearchChange(): void {
    // filteredFeedbacks computed signal updates automatically
    this.cdr.markForCheck();
  }

  // ── Detail panel ──────────────────────────────────────────────────────────
  openDetail(feedback: AdminFeedbackResponse): void {
    this.selectedFeedback.set(feedback);
    this.showDetailPanel.set(true);
  }

  closeDetail(): void {
    this.showDetailPanel.set(false);
    this.selectedFeedback.set(null);
  }

  // ── Status update ─────────────────────────────────────────────────────────
  updateStatus(id: number, status: FeedbackStatus): void {
    this.statusUpdating.set(true);
    this.feedbackService
      .updateStatus(id, { status })
      .pipe(
        takeUntil(this.destroy$),
        finalize(() => this.statusUpdating.set(false))
      )
      .subscribe({
        next: (updated) => {
          // Update in list
          this.feedbacks.update((list) =>
            list.map((f) => (f.id === updated.id ? updated : f))
          );
          // Update detail panel if open
          if (this.selectedFeedback()?.id === updated.id) {
            this.selectedFeedback.set(updated);
          }
        },
        error: (err) =>
          this.error.set(err?.error?.message || 'Failed to update status'),
      });
  }

  // ── UI helpers ────────────────────────────────────────────────────────────
  getStatusClasses(status: FeedbackStatus): string {
    const map: Record<FeedbackStatus, string> = {
      OPEN: 'bg-sky-100 text-sky-700 border border-sky-200',
      IN_PROGRESS: 'bg-amber-100 text-amber-700 border border-amber-200',
      RESOLVED: 'bg-emerald-100 text-emerald-700 border border-emerald-200',
      REJECTED: 'bg-rose-100 text-rose-700 border border-rose-200',
    };
    return map[status] ?? 'bg-slate-100 text-slate-600';
  }

  getSeverityClasses(severity: FeedbackSeverity): string {
    const map: Record<FeedbackSeverity, string> = {
      LOW: 'bg-slate-100 text-slate-500',
      MEDIUM: 'bg-yellow-100 text-yellow-700',
      HIGH: 'bg-orange-100 text-orange-700',
      CRITICAL: 'bg-red-100 text-red-700 font-semibold',
    };
    return map[severity] ?? '';
  }

  getTypeIcon(type: FeedbackType): string {
    const map: Record<FeedbackType, string> = {
      TEST: '📝',
      COURSE: '📚',
      APPLICATION: '⚙️',
      PARENT: '👨‍👩‍👧',
    };
    return map[type] ?? '💬';
  }

  formatDate(dateStr: string): string {
    if (!dateStr) return '—';
    return new Date(dateStr).toLocaleDateString('en-IN', {
      day: '2-digit',
      month: 'short',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  }

  getRatingStars(rating: number | null): string {
    if (!rating) return '';
    return '★'.repeat(rating) + '☆'.repeat(5 - rating);
  }

  trackById(_: number, item: AdminFeedbackResponse): number {
    return item.id;
  }

  isImageAttachment(fileType: string): boolean {
    return fileType?.startsWith('image/');
  }
}