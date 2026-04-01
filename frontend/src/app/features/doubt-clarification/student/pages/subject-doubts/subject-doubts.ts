// src/app/features/doubt-clarification/student/pages/subject-doubts/subject-doubts.ts
// author: Pavan Kumar Jonnada
// Fully optimised: single init fetch, doubt-thread cache, local unread decrement,
// OnPush change detection, takeUntil cleanup, no redundant API calls.

import {
  Component,
  OnInit,
  OnDestroy,
  ChangeDetectorRef,
  ChangeDetectionStrategy,
  HostListener,
  ElementRef,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import {
  FormBuilder,
  FormGroup,
  ReactiveFormsModule,
  Validators,
  FormsModule,
} from '@angular/forms';
import { Subject as RxSubject } from 'rxjs';
import { takeUntil } from 'rxjs/operators';

import {
  Doubt,
  DoubtStatus,
  DoubtResponse,
  SubjectDropdownEntry,
} from '../../models/doubt';
import { DoubtApiService } from '../../services/doubt-api';
import { AuthService } from '../../../../authentication/auth.service';

@Component({
  selector: 'app-subject-doubts',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, FormsModule],
  templateUrl: './subject-doubts.html',
  changeDetection: ChangeDetectionStrategy.OnPush,
})
export class SubjectDoubtsComponent implements OnInit, OnDestroy {

  private destroy$ = new RxSubject<void>();

  // ── Auth ───────────────────────────────────────────────────────────────────
  isLoggedIn = false;
  userRole: string | null = null;

  // ── Subject dropdown ───────────────────────────────────────────────────────
  subjectDropdown: SubjectDropdownEntry[] = [];
  selectedSubjectName: string | null = null;
  isSubjectDropdownOpen = false;
  isSubjectsLoading = true;
  hasNoPurchases = false;

  // ── Doubts list ────────────────────────────────────────────────────────────
  allDoubts: Doubt[] = [];
  filteredDoubts: Doubt[] = [];
  isLoading = false;

  // ── Selected doubt + thread ────────────────────────────────────────────────
  selectedDoubt: Doubt | null = null;
  responses: DoubtResponse[] = [];
  isLoadingResponses = false;

  /**
   * In-session cache: doubtId → fully loaded Doubt (with responses).
   * Cleared on subject switch. Invalidated on reply / resolve.
   */
  private doubtCache = new Map<number, Doubt>();

  // ── Filters ────────────────────────────────────────────────────────────────
  filters: (DoubtStatus | 'ALL')[] = ['ALL', 'OPEN', 'RESPONDED', 'RESOLVED'];
  selectedFilter: DoubtStatus | 'ALL' = 'ALL';

  // ── Ask doubt form ─────────────────────────────────────────────────────────
  showAskModal = false;
  doubtForm!: FormGroup;
  selectedFile: File | null = null;
  isSubmittingDoubt = false;
  submitError = '';

  // ── Reply ──────────────────────────────────────────────────────────────────
  replyText = '';
  replyFile: File | null = null;
  isSubmittingReply = false;

  greeting = '';
  studentName = 'Student';

  // ── Close dropdown on outside click ───────────────────────────────────────
  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent) {
    if (this.isSubjectDropdownOpen && !this.elRef.nativeElement.contains(event.target)) {
      this.isSubjectDropdownOpen = false;
      this.cdr.markForCheck();
    }
  }

  // IMPORTANT: stopPropagation so the HostListener above does NOT
  // immediately close the dropdown that this click just opened.
  toggleSubjectDropdown(event: MouseEvent): void {
    event.stopPropagation();
    this.isSubjectDropdownOpen = !this.isSubjectDropdownOpen;
    this.cdr.markForCheck();
  }

  onSubjectClick(event: MouseEvent, name: string): void {
    event.stopPropagation();
    this.isSubjectDropdownOpen = false;
    this.selectSubjectName(name);
  }

  constructor(
    private fb: FormBuilder,
    private router: Router,
    private doubtApi: DoubtApiService,
    private authService: AuthService,
    private cdr: ChangeDetectorRef,
    private elRef: ElementRef
  ) {}

  ngOnInit(): void {
    this.setGreeting();
    this.checkAuthAndLoad();
    this.doubtForm = this.fb.group({
      title: ['', [Validators.required, Validators.minLength(5)]],
      questionText: ['', [Validators.required, Validators.minLength(10)]],
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  // ── Auth ───────────────────────────────────────────────────────────────────

  private checkAuthAndLoad(): void {
    const token = sessionStorage.getItem('token');
    this.isLoggedIn = !!token;
    this.userRole = this.authService.getUserRole();

    if (!this.isLoggedIn) { this.router.navigate(['/login']); return; }
    if (this.userRole !== 'STUDENT') { this.router.navigate(['/home']); return; }

    this.bootstrapData();
  }

  setGreeting(): void {
    const h = new Date().getHours();
    this.greeting = h < 12 ? 'Good Morning' : h < 17 ? 'Good Afternoon' : 'Good Evening';
  }

  // ── Bootstrap: one dropdown call → one doubts call (sequential, minimal) ──
  //
  // Previous code path:
  //   1. getSubjectDropdown()           ← 1st dropdown call
  //   2. selectSubjectName(entries[0])  ← triggered getMyDoubtsBySubjectName()
  //   3. getDoubtById() on click        ← triggered refreshUnreadCounts()
  //   4. getSubjectDropdown()           ← 2nd dropdown call  ← THE BUG
  //
  // New code path:
  //   1. getSubjectDropdown()           ← 1 call ever on init
  //   2. getMyDoubtsBySubjectName()     ← immediately after
  //   Unread badge updated locally; getSubjectDropdown() never called again.
  //
  private bootstrapData(): void {
    this.isSubjectsLoading = true;
    this.isLoading = true;
    this.cdr.markForCheck();

    this.doubtApi.getSubjectDropdown()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (entries) => {
          this.subjectDropdown = entries;
          this.isSubjectsLoading = false;
          this.hasNoPurchases = entries.length === 0;

          if (entries.length === 0) {
            this.isLoading = false;
            this.cdr.markForCheck();
            return;
          }

          // Set name immediately so the button label renders without waiting
          const firstName = entries[0].subjectName;
          this.selectedSubjectName = firstName;
          this.cdr.markForCheck();

          // Fetch doubts for first subject
          this.doubtApi.getMyDoubtsBySubjectName(firstName)
            .pipe(takeUntil(this.destroy$))
            .subscribe({
              next: (doubts) => {
                this.allDoubts = doubts;
                this.applyFilter();
                this.isLoading = false;
                this.cdr.markForCheck();
              },
              error: () => {
                this.isLoading = false;
                this.cdr.markForCheck();
              },
            });
        },
        error: () => {
          this.isSubjectsLoading = false;
          this.isLoading = false;
          this.cdr.markForCheck();
        },
      });
  }

  // ── Subject selection ──────────────────────────────────────────────────────

  selectSubjectName(name: string): void {
    if (!name || name === this.selectedSubjectName) return; // Guard: skip same-subject clicks

    this.selectedSubjectName = name;
    this.selectedDoubt = null;
    this.responses = [];
    this.selectedFilter = 'ALL';
    this.isLoading = true;
    this.doubtCache.clear(); // Clear thread cache when switching subject
    this.cdr.markForCheck();

    this.doubtApi.getMyDoubtsBySubjectName(name)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (doubts) => {
          this.allDoubts = doubts;
          this.applyFilter();
          this.isLoading = false;
          this.cdr.markForCheck();
        },
        error: () => {
          this.isLoading = false;
          this.cdr.markForCheck();
        },
      });
  }

  // ── Filters ────────────────────────────────────────────────────────────────

  applyFilter(): void {
    const list = this.selectedFilter === 'ALL'
      ? this.allDoubts
      : this.allDoubts.filter((d) => d.status === this.selectedFilter);
    this.filteredDoubts = [...list].sort(
      (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
    );
  }

  onFilterChange(f: DoubtStatus | 'ALL'): void {
    this.selectedFilter = f;
    this.applyFilter();
  }

  countFor(f: DoubtStatus | 'ALL'): number {
    if (f === 'ALL') return this.allDoubts.length;
    return this.allDoubts.filter((d) => d.status === f).length;
  }

  // ── Select Doubt ───────────────────────────────────────────────────────────

  selectDoubt(doubt: Doubt): void {
    if (this.selectedDoubt?.id === doubt.id && !this.showAskModal) return;

    this.showAskModal = false;
    this.selectedDoubt = doubt;
    this.responses = [];

    // Cache hit → instant display, zero network
    const cached = this.doubtCache.get(doubt.id);
    if (cached) {
      this.selectedDoubt = cached;
      this.responses = cached.responses ?? [];
      this.cdr.markForCheck();
      return;
    }

    // Cache miss → fetch once and store
    this.isLoadingResponses = true;
    this.cdr.markForCheck();

    this.doubtApi.getDoubtById(doubt.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (fullDoubt) => {
          this.selectedDoubt = fullDoubt;
          this.responses = fullDoubt.responses ?? [];
          this.isLoadingResponses = false;
          this.doubtCache.set(doubt.id, fullDoubt);
          // Decrement unread badge locally — no extra network call needed
          this.decrementUnreadLocally(this.responses);
          this.cdr.markForCheck();
        },
        error: () => {
          this.isLoadingResponses = false;
          this.cdr.markForCheck();
        },
      });
  }

  /**
   * Updates the badge count in-memory after opening a doubt.
   * The backend marks responses as read on GET /{id}, so we just
   * subtract locally without re-fetching the entire dropdown.
   */
  private decrementUnreadLocally(responses: DoubtResponse[]): void {
    if (!this.selectedSubjectName) return;
    const unreadCount = responses.filter(
      (r) => r.responderRole === 'TEACHER' && !r.isRead
    ).length;
    if (unreadCount === 0) return;

    this.subjectDropdown = this.subjectDropdown.map((s) =>
      s.subjectName === this.selectedSubjectName
        ? { ...s, unreadCount: Math.max(0, (s.unreadCount ?? 0) - unreadCount) }
        : s
    );
  }

  closeDoubt(): void {
    this.selectedDoubt = null;
    this.responses = [];
    this.replyText = '';
  }

  // ── Ask Doubt ──────────────────────────────────────────────────────────────

  openAskModal(): void {
    if (this.hasNoPurchases) return;
    this.showAskModal = true;
    this.selectedDoubt = null;
    this.doubtForm.reset();
    this.selectedFile = null;
    this.submitError = '';
  }

  closeAskModal(): void {
    this.showAskModal = false;
    this.submitError = '';
  }

  onFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files?.length) this.selectedFile = input.files[0];
  }

  removeFile(): void { this.selectedFile = null; }

  onReplyFileSelected(event: Event): void {
    const input = event.target as HTMLInputElement;
    if (input.files?.length) this.replyFile = input.files[0];
  }

  removeReplyFile(): void { this.replyFile = null; }

  submitDoubt(): void {
    if (this.doubtForm.invalid || !this.selectedSubjectName) return;
    this.isSubmittingDoubt = true;
    this.submitError = '';

    const entry = this.subjectDropdown.find((s) => s.subjectName === this.selectedSubjectName);
    const subjectId = entry?.subjectIds?.[0] ?? 0;

    this.doubtApi.createDoubt({
      subjectId,
      title: this.doubtForm.value.title as string,
      questionText: this.doubtForm.value.questionText as string,
    })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (newDoubt) => {
          this.isSubmittingDoubt = false;

          const finish = (d: Doubt) => {
            this.allDoubts = [d, ...this.allDoubts];
            this.doubtCache.set(d.id, { ...d, responses: [] });
            this.applyFilter();
            this.closeAskModal();
            this.cdr.markForCheck();
          };

          if (this.selectedFile) {
            this.doubtApi.addAttachmentToDoubt(newDoubt.id, this.selectedFile)
              .pipe(takeUntil(this.destroy$))
              .subscribe({
                next: (att) => finish({ ...newDoubt, attachments: [att] }),
                error: ()  => finish(newDoubt),
              });
          } else {
            finish(newDoubt);
          }
        },
        error: (err) => {
          this.isSubmittingDoubt = false;
          this.submitError = err.status === 400
            ? 'You do not have an active subscription for this subject.'
            : 'Failed to submit doubt. Please try again.';
          this.cdr.markForCheck();
        },
      });
  }

  // ── Reply ──────────────────────────────────────────────────────────────────

  submitReply(): void {
    if (!this.replyText.trim() || !this.selectedDoubt) return;
    this.isSubmittingReply = true;

    this.doubtApi.createResponse({
      doubtId: this.selectedDoubt.id,
      responseText: this.replyText.trim(),
    })
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (res) => {
          this.replyText = '';

          const done = (r: DoubtResponse) => {
            this.responses = [...this.responses, r];
            this.replyFile = null;
            this.isSubmittingReply = false;
            if (this.selectedDoubt) {
              const updated = { ...this.selectedDoubt, responses: this.responses };
              this.doubtCache.set(this.selectedDoubt.id, updated);
              this.selectedDoubt = updated;
            }
            this.cdr.markForCheck();
          };

          if (this.replyFile) {
            this.doubtApi.addAttachmentToResponse(res.id, this.replyFile)
              .pipe(takeUntil(this.destroy$))
              .subscribe({
                next: (att) => done({ ...res, attachments: [att] }),
                error: ()  => done(res),
              });
          } else {
            done(res);
          }
        },
        error: () => {
          this.isSubmittingReply = false;
          this.cdr.markForCheck();
        },
      });
  }

  markHelpful(responseId: number, helpful: boolean): void {
    this.doubtApi.markHelpful(responseId, helpful)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (updated) => {
          this.responses = this.responses.map((r) => r.id === updated.id ? updated : r);
          if (this.selectedDoubt) {
            this.doubtCache.set(this.selectedDoubt.id, {
              ...this.selectedDoubt, responses: this.responses,
            });
          }
          this.cdr.markForCheck();
        },
      });
  }

  resolveDoubt(): void {
    if (!this.selectedDoubt) return;
    this.doubtApi.resolveDoubt(this.selectedDoubt.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (updated) => {
          this.selectedDoubt = { ...this.selectedDoubt!, ...updated };
          this.allDoubts = this.allDoubts.map((d) =>
            d.id === updated.id ? { ...d, ...updated } : d
          );
          const cached = this.doubtCache.get(updated.id);
          if (cached) this.doubtCache.set(updated.id, { ...cached, ...updated });
          this.applyFilter();
          this.cdr.markForCheck();
        },
      });
  }

  // ── Computed ───────────────────────────────────────────────────────────────

  get totalUnread(): number {
    return this.subjectDropdown.reduce((sum, s) => sum + (s.unreadCount ?? 0), 0);
  }

  // ── Pure helpers ───────────────────────────────────────────────────────────

  timeAgo(dateStr: string): string {
    if (!dateStr) return '';
    const diff = Date.now() - new Date(dateStr).getTime();
    const mins = Math.floor(diff / 60000);
    if (mins < 1) return 'just now';
    if (mins < 60) return `${mins}m ago`;
    const hrs = Math.floor(mins / 60);
    if (hrs < 24) return `${hrs}h ago`;
    return `${Math.floor(hrs / 24)}d ago`;
  }

  getInitials(name: string): string {
    if (!name) return '?';
    return name.trim().split(' ').map((w) => w[0]).join('').substring(0, 2).toUpperCase();
  }

  statusLabel(s: DoubtStatus | 'ALL'): string {
    return ({ ALL: 'All', OPEN: 'Open', RESPONDED: 'Responded', RESOLVED: 'Resolved' }[s] ?? s);
  }

  fileUrl(url: string): string {
    return this.doubtApi.fileUrl(url);
  }
}