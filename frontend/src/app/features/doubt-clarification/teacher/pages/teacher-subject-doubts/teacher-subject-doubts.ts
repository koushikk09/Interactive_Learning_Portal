// src/app/features/doubt-clarification/teacher/pages/teacher-subject-doubts/teacher-subject-doubts.ts
//author : Pavan Kuamr Jonnada  
// This component allows teachers to view and respond to doubts for a selected subject. It includes authentication checks, subject selection, doubt filtering by status, and response submission with optional attachments.
import {
  Component,
  OnInit,
  ChangeDetectorRef,
  ChangeDetectionStrategy,
} from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import {
  Doubt,
  DoubtStatus,
  DoubtResponse,
} from '../../models/teacher-doubt';
import { TeacherDoubtApiService } from '../../services/teacher-doubt-api';
import { AuthService } from '../../../../authentication/auth.service';

@Component({
  selector: 'app-teacher-subject-doubts',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './teacher-subject-doubts.html',
  changeDetection: ChangeDetectionStrategy.Default,
})
export class TeacherSubjectDoubtsComponent implements OnInit {

  // ── Auth state ─────────────────────────────────────────────────────────────
  isLoggedIn = false;
  userRole: string | null = null;

  subjectNames: string[] = [];
  selectedSubjectName: string | null = null;
  isSubjectsLoading = true;

  allDoubts: Doubt[] = [];
  filteredDoubts: Doubt[] = [];
  isDoubtsLoading = false;

  statuses: (DoubtStatus | 'ALL')[] = ['ALL', 'OPEN', 'RESPONDED', 'RESOLVED'];
  selectedStatus: DoubtStatus | 'ALL' = 'ALL';

  selectedDoubt: Doubt | null = null;
  responses: DoubtResponse[] = [];
  responseText = '';
  isSubmitting = false;
  isLoadingResponses = false;
  selectedFile: File | null = null;

  constructor(
    private router: Router,
    private api: TeacherDoubtApiService,
    private authService: AuthService,
    private cdr: ChangeDetectorRef
  ) {}

  ngOnInit(): void {
    this.checkAuthAndLoad();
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

    if (this.userRole !== 'TEACHER') {
      this.router.navigate(['/home']);
      return;
    }

    this.loadSubjects();
  }

  // ── Subjects ───────────────────────────────────────────────────────────────

  loadSubjects() {
    this.isSubjectsLoading = true;
    this.api.getTeacherSubjects().subscribe({
      next: (names) => {
        this.subjectNames = names;
        this.isSubjectsLoading = false;
        if (names.length > 0) this.selectSubject(names[0]);
        this.cdr.detectChanges();
      },
      error: () => { this.isSubjectsLoading = false; this.cdr.detectChanges(); },
    });
  }

  selectSubject(name: string) {
    this.selectedSubjectName = name;
    this.selectedDoubt = null;
    this.responses = [];
    this.selectedStatus = 'ALL';
    this.loadAllDoubts();
  }

  // ── Doubts ─────────────────────────────────────────────────────────────────

  loadAllDoubts() {
    if (!this.selectedSubjectName) return;
    this.isDoubtsLoading = true;
    this.selectedDoubt = null;
    // Fetch all — filter client-side so counts stay correct
    this.api.getDoubtsBySubjectName(this.selectedSubjectName, 'ALL').subscribe({
      next: (doubts) => {
        this.allDoubts = doubts;
        this.applyFilter();
        this.isDoubtsLoading = false;
        this.cdr.detectChanges();
      },
      error: () => { this.isDoubtsLoading = false; this.cdr.detectChanges(); },
    });
  }

  applyFilter() {
    const sorted = [...this.allDoubts].sort(
      (a, b) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
    );
    this.filteredDoubts = this.selectedStatus === 'ALL'
      ? sorted
      : sorted.filter((d) => d.status === this.selectedStatus);
  }

  changeFilter(status: DoubtStatus | 'ALL') {
    this.selectedStatus = status;
    this.selectedDoubt = null;
    this.responses = [];
    this.applyFilter();
    this.cdr.detectChanges();
  }

  countFor(status: DoubtStatus | 'ALL'): number {
    if (status === 'ALL') return this.allDoubts.length;
    return this.allDoubts.filter((d) => d.status === status).length;
  }

  // ── Doubt Detail ───────────────────────────────────────────────────────────

  selectDoubt(doubt: Doubt) {
    this.selectedDoubt = doubt;
    this.responseText = '';
    this.selectedFile = null;
    this.responses = [];
    this.isLoadingResponses = true;
    this.cdr.detectChanges();

    // Use GET /api/doubts/{id} for full thread with responses + attachments
    this.api.getDoubtById(doubt.id).subscribe({
      next: (fullDoubt) => {
        this.selectedDoubt = fullDoubt;
        this.responses = fullDoubt.responses ?? [];
        this.isLoadingResponses = false;
        this.cdr.detectChanges();
      },
      error: () => { this.isLoadingResponses = false; this.cdr.detectChanges(); },
    });
  }

  // ── Submit Response ────────────────────────────────────────────────────────

  submitResponse() {
    if (!this.responseText.trim() || !this.selectedDoubt) return;
    this.isSubmitting = true;

    // Do NOT send responderId or responderRole — backend resolves from JWT
    this.api.createResponse({
      doubtId: this.selectedDoubt.id,
      responseText: this.responseText.trim(),
    }).subscribe({
      next: (res) => {
        this.responseText = '';
        const attach$ = this.selectedFile
          ? this.api.addAttachmentToResponse(res.id, this.selectedFile) : null;
        const done = (r: DoubtResponse) => {
          this.responses = [...this.responses, r];
          this.selectedFile = null;
          this.isSubmitting = false;
          // Refresh doubt list to show status change (OPEN → RESPONDED)
          this.loadAllDoubts();
          // Update selectedDoubt status optimistically
          if (this.selectedDoubt) {
            this.selectedDoubt = { ...this.selectedDoubt, status: 'RESPONDED' };
          }
          this.cdr.detectChanges();
        };
        if (attach$) {
          attach$.subscribe({ next: (att) => { res.attachments = [att]; done(res); }, error: () => done(res) });
        } else { done(res); }
      },
      error: () => { this.isSubmitting = false; this.cdr.detectChanges(); },
    });
  }

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    if (input.files?.length) this.selectedFile = input.files[0];
  }

  removeFile() { this.selectedFile = null; }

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
    return name.trim().split(' ').map((w) => w[0]).join('').substring(0, 2).toUpperCase();
  }

  statusLabel(s: DoubtStatus | 'ALL'): string {
    return ({ ALL: 'All', OPEN: 'Open', RESPONDED: 'Responded', RESOLVED: 'Resolved' }[s] ?? s);
  }

  fileUrl(url: string): string {
    return this.api.fileUrl(url);
  }
}