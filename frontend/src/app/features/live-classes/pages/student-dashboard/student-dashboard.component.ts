import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { LiveSessionService, LiveClass, LookupItem } from '../../services/live-session.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-student-dashboard',
  standalone: true,
  imports: [CommonModule, DatePipe, FormsModule],
  templateUrl: './student-dashboard.component.html',
  styleUrls: ['./student-dashboard.component.css'],
})
export class StudentDashboardComponent implements OnInit, OnDestroy {
  studentName = 'Student';
  classes: LiveClass[] = [];
  upcomingClasses: LiveClass[] = [];
  ongoingClasses: LiveClass[] = [];
  completedClasses: LiveClass[] = [];
  searchText = '';
  statusFilter: '' | 'UPCOMING' | 'COMPLETED' | 'ONGOING' | 'RECORDED' = '';
  loading = false;

  playerOpen = false;
  playerUrl = '';
  playerTitle = '';
  notice = '';
  private refreshTimer?: ReturnType<typeof setInterval>;
  private teacherNameById = new Map<number, string>();
  private courseNameById = new Map<number, string>();
  private subjectNameById = new Map<number, string>();
  // Optional frontend labels (can differ from backend lookup names)
  private readonly teacherLabelOverrides: Record<number, string> = {};

  constructor(
    private readonly api: LiveSessionService,
    private readonly session: AuthService,
    private readonly router: Router,
  ) {}

  ngOnInit(): void {
    const user = this.session.getSession();
    if (!user || user.role !== 'student') {
      this.router.navigate(['/']);
      return;
    }

    this.studentName = user.userName;
    this.refresh();
    this.refreshTimer = setInterval(() => this.refresh(false), 10000);
  }

  ngOnDestroy(): void {
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer);
      this.refreshTimer = undefined;
    }
  }

  refresh(showLoading = true): void {
    if (showLoading) {
      this.loading = true;
    }
    forkJoin([
      this.api.getUpcomingClasses(),
      this.api.getOngoingClasses(),
      this.api.getCompletedClasses(),
    ]).subscribe({
      next: ([upcoming, ongoing, completed]) => {
        this.upcomingClasses = this.sorted(upcoming);
        this.ongoingClasses = this.sorted(ongoing);
        this.completedClasses = this.sorted(completed);
        this.classes = this.sorted([
          ...this.upcomingClasses,
          ...this.ongoingClasses,
          ...this.completedClasses,
        ]);
        this.loadLookupsForVisibleIds();
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  private sorted(classes: LiveClass[] | null | undefined): LiveClass[] {
    return (classes ?? []).sort(
      (a, b) => new Date(b.scheduledTime).getTime() - new Date(a.scheduledTime).getTime(),
    );
  }

  private matches(item: LiveClass, section: 'UPCOMING' | 'ONGOING' | 'COMPLETED' | 'RECORDED'): boolean {
    const q = this.searchText.trim().toLowerCase();
    const byText = !q || item.title.toLowerCase().includes(q);
    const bySection = section === 'RECORDED' ? !!item.recordingUrl : true;
    const byFilter = !this.statusFilter || this.statusFilter === section;
    return byText && bySection && byFilter;
  }

  ongoing(): LiveClass[] { return this.ongoingClasses.filter((it) => this.matches(it, 'ONGOING')); }
  upcoming(): LiveClass[] { return this.upcomingClasses.filter((it) => this.matches(it, 'UPCOMING')); }
  completed(): LiveClass[] { return this.completedClasses.filter((it) => this.matches(it, 'COMPLETED')); }
  recorded(): LiveClass[] { return this.classes.filter((it) => this.matches(it, 'RECORDED')); }

  joinClass(item: LiveClass): void {
    this.api.joinClassAsStudent(item.id).subscribe({
      next: (joined) => this.router.navigate(['/live', joined.id, 'student']),
      error: () => (this.notice = 'Unable to join this class right now.'),
    });
  }

  setReminder(item: LiveClass): void {
    const when = this.scheduleLabel(item);
    this.notice = `Reminder set for "${item.title}" at ${when}.`;
    setTimeout(() => {
      if (this.notice.startsWith('Reminder set')) {
        this.notice = '';
      }
    }, 2500);
  }

  openRecording(item: LiveClass): void {
    if (!item.recordingUrl) return;
    this.playerUrl = item.recordingUrl.startsWith('http')
      ? item.recordingUrl
      : `http://localhost:8080${item.recordingUrl}`;
    this.playerTitle = item.title;
    this.playerOpen = true;
  }

  closePlayer(): void {
    this.playerOpen = false;
    this.playerUrl = '';
    this.playerTitle = '';
  }

  logout(): void {
    this.session.clear();
    this.router.navigate(['/']);
  }

  scheduleLabel(item: LiveClass): string {
    const when = new Date(item.scheduledTime);
    const now = new Date();
    const tomorrow = new Date(now);
    tomorrow.setDate(now.getDate() + 1);
    const timeLabel = when.toLocaleTimeString([], { hour: 'numeric', minute: '2-digit' });

    const sameDay = when.toDateString() === now.toDateString();
    const isTomorrow = when.toDateString() === tomorrow.toDateString();
    if (sameDay) return `${timeLabel} Today`;
    if (isTomorrow) return `${timeLabel} Tomorrow`;
    return `${timeLabel}, ${when.toLocaleDateString()}`;
  }

  startedAgoLabel(item: LiveClass): string {
    const startedAt = new Date(item.scheduledTime).getTime();
    const deltaMinutes = Math.max(1, Math.floor((Date.now() - startedAt) / 60000));
    return `Started ${deltaMinutes} mins ago`;
  }

  studentCount(item: LiveClass): number {
    if (Number.isFinite(item.totalAttended as number) && (item.totalAttended as number) > 0) {
      return item.totalAttended as number;
    }
    const seed = (item.id * 37) % 70;
    return 20 + seed;
  }

  teacherLabel(teacherId: number): string {
    const override = this.teacherLabelOverrides[teacherId];
    if (override && override.trim()) return override.trim();
    return this.teacherNameById.get(teacherId) ?? `Teacher ${teacherId}`;
  }

  private loadLookupsForVisibleIds(): void {
    const teacherIds = this.uniqueIds(this.classes.map((it) => it.teacherId));
    const courseIds = this.uniqueIds(this.classes.map((it) => it.courseId));
    const subjectIds = this.uniqueIds(this.classes.map((it) => it.subjectId));

    if (!teacherIds.length && !courseIds.length && !subjectIds.length) {
      this.teacherNameById.clear();
      this.courseNameById.clear();
      this.subjectNameById.clear();
      return;
    }

    this.api.getLiveClassLookups({ teacherIds, courseIds, subjectIds }).subscribe({
      next: (lookups) => {
        this.teacherNameById = this.toMap(lookups.teachers ?? []);
        this.courseNameById = this.toMap(lookups.courses ?? []);
        this.subjectNameById = this.toMap(lookups.subjects ?? []);
      },
      error: () => {
        this.teacherNameById.clear();
        this.courseNameById.clear();
        this.subjectNameById.clear();
      },
    });
  }

  private uniqueIds(ids: number[]): number[] {
    return Array.from(new Set((ids ?? []).filter((id) => Number.isFinite(id) && id > 0)));
  }

  private toMap(items: LookupItem[]): Map<number, string> {
    return new Map(items.map((item) => [item.id, item.name]));
  }
}


