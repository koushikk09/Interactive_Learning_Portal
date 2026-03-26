// src/app/features/doubt-clarification/student/pages/subject-doubts/subject-doubts.ts
//author : Pavan Kuamr Jonnada
// This component allows students to view their doubts for a selected subject, filter them by status, and view the full thread of responses. It also includes a form to ask new doubts with optional attachments. The component interacts with the DoubtApiService to fetch and manage doubts and responses.
import {
  Component,
  OnInit,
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
  changeDetection: ChangeDetectionStrategy.Default,
})
export class SubjectDoubtsComponent implements OnInit {

  // ── Auth state ─────────────────────────────────────────────────────────────
  isLoggedIn = false;
  userRole: string | null = null;

  // ── Subject dropdown (deduplicated by name) ────────────────────────────────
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

  @HostListener('document:click', ['$event'])
  onDocumentClick(event: MouseEvent) {
    if (!this.elRef.nativeElement.contains(event.target)) {
      this.isSubjectDropdownOpen = false;
      this.cdr.detectChanges();
    }
  }

  toggleSubjectDropdown() {
    this.isSubjectDropdownOpen = !this.isSubjectDropdownOpen;
  }

  onSubjectClick(name: string) {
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

  // ── Auth check ─────────────────────────────────────────────────────────────

  checkAuthAndLoad() {
    const token = sessionStorage.getItem('token');
    this.isLoggedIn = !!token;
    this.userRole = this.authService.getUserRole();

    if (!this.isLoggedIn) {
      this.router.navigate(['/login']);
      return;
    }

    if (this.userRole !== 'STUDENT') {
      // Redirect non-students away
      this.router.navigate(['/home']);
      return;
    }

    // Resolve student display name from token
    const userId = this.authService.getUserId();
    // studentName will be filled if backend returns it in doubt responses;
    // for the header greeting we use a sensible default
    this.studentName = 'Student';

    this.loadSubjectDropdown();
  }

  setGreeting() {
    const h = new Date().getHours();
    this.greeting =
      h < 12 ? 'Good Morning' : h < 17 ? 'Good Afternoon' : 'Good Evening';
  }

  // ── Subjects ───────────────────────────────────────────────────────────────

  loadSubjectDropdown() {
    this.isSubjectsLoading = true;
    this.doubtApi.getSubjectDropdown().subscribe({
      next: (entries) => {
        this.subjectDropdown = entries;
        this.isSubjectsLoading = false;
        this.hasNoPurchases = entries.length === 0;

        if (entries.length > 0) {
          this.selectSubjectName(entries[0].subjectName);
        } else {
          // No purchased courses — load all doubts (will be empty) so UI shows empty state
          this.loadAllDoubts();
        }
        this.cdr.detectChanges();
      },
      error: () => {
        this.isSubjectsLoading = false;
        this.loadAllDoubts();
        this.cdr.detectChanges();
      },
    });
  }

  selectSubjectName(name: string) {
    if (!name) return;
    this.selectedSubjectName = name;
    this.selectedDoubt = null;
    this.responses = [];
    this.selectedFilter = 'ALL';
    this.isLoading = true;
    this.cdr.detectChanges();

    this.doubtApi.getMyDoubtsBySubjectName(name).subscribe({
      next: (doubts) => {
        this.allDoubts = doubts;
        this.applyFilter();
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.isLoading = false;
        this.cdr.detectChanges();
      },
    });
  }

  loadAllDoubts() {
    this.isLoading = true;
    this.doubtApi.getMyDoubts().subscribe({
      next: (doubts) => {
        this.allDoubts = doubts;
        this.applyFilter();
        this.isLoading = false;
        this.cdr.detectChanges();
      },
      error: () => {
        this.isLoading = false;
        this.cdr.detectChanges();
      },
    });
  }

  // ── Filters ────────────────────────────────────────────────────────────────

  applyFilter() {
    const list =
      this.selectedFilter === 'ALL'
        ? this.allDoubts
        : this.allDoubts.filter((d) => d.status === this.selectedFilter);
    this.filteredDoubts = [...list].sort(
      (a, b) =>
        new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
    );
  }

  onFilterChange(f: DoubtStatus | 'ALL') {
    this.selectedFilter = f;
    this.applyFilter();
  }

  countFor(f: DoubtStatus | 'ALL'): number {
    if (f === 'ALL') return this.allDoubts.length;
    return this.allDoubts.filter((d) => d.status === f).length;
  }

  // ── Select Doubt ───────────────────────────────────────────────────────────

  selectDoubt(doubt: Doubt) {
    this.showAskModal = false;
    this.selectedDoubt = doubt;
    this.responses = [];
    this.isLoadingResponses = true;
    this.cdr.detectChanges();

    // Use GET /api/doubts/{id} which:
    //  - returns full thread with all responses + attachments
    //  - auto-marks unread teacher responses as read (badge decrements)
    this.doubtApi.getDoubtById(doubt.id).subscribe({
      next: (fullDoubt) => {
        this.selectedDoubt = fullDoubt;
        this.responses = fullDoubt.responses ?? [];
        this.isLoadingResponses = false;
        // Refresh dropdown to reflect updated unread counts
        this.refreshUnreadCounts();
        this.cdr.detectChanges();
      },
      error: () => {
        this.isLoadingResponses = false;
        this.cdr.detectChanges();
      },
    });
  }

  /** Re-fetches subject dropdown to get fresh unread counts after opening a doubt */
  refreshUnreadCounts() {
    this.doubtApi.getSubjectDropdown().subscribe({
      next: (entries) => {
        this.subjectDropdown = entries;
        this.cdr.detectChanges();
      },
    });
  }

  closeDoubt() {
    this.selectedDoubt = null;
    this.responses = [];
    this.replyText = '';
  }

  // ── Ask Doubt ──────────────────────────────────────────────────────────────

  openAskModal() {
    if (this.hasNoPurchases) return; // Guard: no purchased courses
    this.showAskModal = true;
    this.selectedDoubt = null;
    this.doubtForm.reset();
    this.selectedFile = null;
    this.submitError = '';
  }

  closeAskModal() {
    this.showAskModal = false;
    this.submitError = '';
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files?.length) this.selectedFile = input.files[0];
  }

  removeFile() { this.selectedFile = null; }

  onReplyFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files?.length) this.replyFile = input.files[0];
  }

  removeReplyFile() { this.replyFile = null; }

  submitDoubt() {
    if (this.doubtForm.invalid || !this.selectedSubjectName) return;
    this.isSubmittingDoubt = true;
    this.submitError = '';

    // Resolve subjectId from the dropdown — take the first subjectId for the selected name.
    // The backend checks purchase access on this subjectId.
    const entry = this.subjectDropdown.find(
      (s) => s.subjectName === this.selectedSubjectName
    );
    const subjectId = entry?.subjectIds?.[0] ?? 0;

    // Do NOT send studentId — backend resolves it from the JWT token
    const payload = {
      subjectId,
      title: this.doubtForm.value.title as string,
      questionText: this.doubtForm.value.questionText as string,
    };

    this.doubtApi.createDoubt(payload).subscribe({
      next: (newDoubt) => {
        this.isSubmittingDoubt = false;

        if (this.selectedFile) {
          // Upload attachment after doubt is created
          this.doubtApi
            .addAttachmentToDoubt(newDoubt.id, this.selectedFile)
            .subscribe({
              next: (att) => {
                newDoubt.attachments = [att];
                this.cdr.detectChanges();
              },
            });
        }

        this.allDoubts = [newDoubt, ...this.allDoubts];
        this.applyFilter();
        this.closeAskModal();
        this.cdr.detectChanges();
      },
      error: (err) => {
        this.isSubmittingDoubt = false;
        // 400 = no active subscription for this subject
        this.submitError =
          err.status === 400
            ? 'You do not have an active subscription for this subject.'
            : 'Failed to submit doubt. Please try again.';
        this.cdr.detectChanges();
      },
    });
  }

  // ── Reply (student follow-up) ──────────────────────────────────────────────

  submitReply() {
    if (!this.replyText.trim() || !this.selectedDoubt) return;
    this.isSubmittingReply = true;

    // Do NOT send responderId or responderRole — backend resolves from JWT
    this.doubtApi
      .createResponse({
        doubtId: this.selectedDoubt.id,
        responseText: this.replyText.trim(),
      })
      .subscribe({
        next: (res) => {
          this.replyText = '';
          const attach$ = this.replyFile
            ? this.doubtApi.addAttachmentToResponse(res.id, this.replyFile)
            : null;
          const done = (r: DoubtResponse) => {
            this.responses = [...this.responses, r];
            this.replyFile = null;
            this.isSubmittingReply = false;
            this.cdr.detectChanges();
          };
          if (attach$) {
            attach$.subscribe({ next: (att) => { res.attachments = [att]; done(res); }, error: () => done(res) });
          } else { done(res); }
        },
        error: () => {
          this.isSubmittingReply = false;
          this.cdr.detectChanges();
        },
      });
  }

  markHelpful(responseId: number, helpful: boolean) {
    this.doubtApi.markHelpful(responseId, helpful).subscribe({
      next: (updated) => {
        this.responses = this.responses.map((r) =>
          r.id === updated.id ? updated : r
        );
        this.cdr.detectChanges();
      },
    });
  }

  resolveDoubt() {
    if (!this.selectedDoubt) return;
    this.doubtApi.resolveDoubt(this.selectedDoubt.id).subscribe({
      next: (updated) => {
        this.selectedDoubt = { ...this.selectedDoubt!, ...updated };
        this.allDoubts = this.allDoubts.map((d) =>
          d.id === updated.id ? { ...d, ...updated } : d
        );
        this.applyFilter();
        this.cdr.detectChanges();
      },
    });
  }

  // ── Helpers ────────────────────────────────────────────────────────────────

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
    return name
      .trim()
      .split(' ')
      .map((w) => w[0])
      .join('')
      .substring(0, 2)
      .toUpperCase();
  }

  statusLabel(s: DoubtStatus | 'ALL'): string {
    return (
      { ALL: 'All', OPEN: 'Open', RESPONDED: 'Responded', RESOLVED: 'Resolved' }[s] ?? s
    );
  }

  fileUrl(url: string): string {
    return this.doubtApi.fileUrl(url);
  }

  get totalUnread(): number {
    return this.subjectDropdown.reduce(
      (sum, s) => sum + (s.unreadCount ?? 0),
      0
    );
  }
}