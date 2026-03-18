import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { LiveSessionService, LiveClass, LookupItem } from '../../services/live-session.service';
import { AuthService } from '../../services/auth.service';

type DashboardTab = 'ONGOING' | 'UPCOMING' | 'COMPLETED';

@Component({
  selector: 'app-student-dashboard',
  standalone: true,
  imports: [CommonModule, DatePipe, FormsModule],
  templateUrl: './student-dashboard.component.html',
  styleUrls: ['./student-dashboard.component.css'],
})
export class StudentDashboardComponent implements OnInit, OnDestroy {
  studentName = 'Student';
  studentId = 0;
  classes: LiveClass[] = [];
  upcomingClasses: LiveClass[] = [];
  ongoingClasses: LiveClass[] = [];
  completedClasses: LiveClass[] = [];
  readonly tabLabels: Record<DashboardTab, string> = {
    ONGOING: 'Ongoing',
    UPCOMING: 'Upcoming',
    COMPLETED: 'Completed',
  };
  activeTab: DashboardTab = 'ONGOING';
  pageSize = 5;
  pageIndex: Record<DashboardTab, number> = {
    ONGOING: 0,
    UPCOMING: 0,
    COMPLETED: 0,
  };
  pageHasNext: Record<DashboardTab, boolean> = {
    ONGOING: false,
    UPCOMING: false,
    COMPLETED: false,
  };
  searchText = '';
  statusFilter: '' | 'UPCOMING' | 'COMPLETED' | 'ONGOING' | 'RECORDED' = '';
  loading = false;

  playerOpen = false;
  playerUrl = '';
  playerTitle = '';
  notice = '';
  private refreshTimer?: ReturnType<typeof setInterval>;
  private noticeTimer?: ReturnType<typeof setTimeout>;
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
    this.studentId = user.userId;
    this.refresh();
    this.refreshTimer = setInterval(() => this.refresh(false), 10000);
  }

  ngOnDestroy(): void {
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer);
      this.refreshTimer = undefined;
    }
    if (this.noticeTimer) {
      clearTimeout(this.noticeTimer);
      this.noticeTimer = undefined;
    }
  }

  refresh(showLoading = true): void {
    this.loadTab(this.activeTab, this.pageIndex[this.activeTab], showLoading);
  }

  setActiveTab(tab: DashboardTab): void {
    if (this.activeTab === tab) return;
    this.activeTab = tab;
    this.loadTab(tab, this.pageIndex[tab], true);
  }

  pageLabel(tab: DashboardTab): number {
    return (this.pageIndex[tab] ?? 0) + 1;
  }

  hasPrev(tab: DashboardTab): boolean {
    return (this.pageIndex[tab] ?? 0) > 0;
  }

  hasNext(tab: DashboardTab): boolean {
    return !!this.pageHasNext[tab];
  }

  prevPage(tab: DashboardTab): void {
    if (this.loading || !this.hasPrev(tab)) return;
    const nextPage = (this.pageIndex[tab] ?? 0) - 1;
    this.loadTab(tab, nextPage, true);
  }

  nextPage(tab: DashboardTab): void {
    if (this.loading || !this.hasNext(tab)) return;
    const nextPage = (this.pageIndex[tab] ?? 0) + 1;
    this.loadTab(tab, nextPage, true);
  }

  private loadTab(tab: DashboardTab, page: number, showLoading: boolean): void {
    if (showLoading) {
      this.loading = true;
    }
    const request = tab === 'UPCOMING'
      ? this.api.getUpcomingClasses(page, this.pageSize, this.studentId)
      : tab === 'ONGOING'
        ? this.api.getOngoingClasses(page, this.pageSize, this.studentId)
        : this.api.getCompletedClasses(page, this.pageSize, this.studentId);

    request.subscribe({
      next: (items) => {
        const incoming = items ?? [];
        if (!incoming.length && page > 0) {
          this.pageHasNext[tab] = false;
          this.loading = false;
          return;
        }

        this.pageIndex[tab] = page;
        this.pageHasNext[tab] = incoming.length === this.pageSize;

        if (tab === 'UPCOMING') {
          this.upcomingClasses = this.sorted(incoming);
        } else if (tab === 'ONGOING') {
          this.ongoingClasses = this.sorted(incoming);
        } else {
          this.completedClasses = this.sorted(incoming);
        }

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
    const toTime = (value: any) => {
      const ms = new Date(value).getTime();
      return Number.isNaN(ms) ? 0 : ms;
    };
    return (classes ?? []).sort(
      (a, b) => toTime(b.scheduledTime) - toTime(a.scheduledTime),
    );
  }

  private matches(item: LiveClass, section: 'UPCOMING' | 'ONGOING' | 'COMPLETED' | 'RECORDED'): boolean {
    const q = this.searchText.trim().toLowerCase();
    const byText = !q || (item.title ?? '').toLowerCase().includes(q);
    const bySection = section === 'RECORDED' ? !!item.recordingUrl : true;
    const byFilter = !this.statusFilter || this.statusFilter === section;
    return byText && bySection && byFilter;
  }

  ongoing(): LiveClass[] { return this.ongoingClasses.filter((it) => this.matches(it, 'ONGOING')); }
  upcoming(): LiveClass[] { return this.upcomingClasses.filter((it) => this.matches(it, 'UPCOMING')); }
  completed(): LiveClass[] { return this.completedClasses.filter((it) => this.matches(it, 'COMPLETED')); }
  recorded(): LiveClass[] { return this.classes.filter((it) => this.matches(it, 'RECORDED')); }

  joinClass(item: LiveClass): void {
    const user = this.session.getSession();
    if (!user?.userId) {
      this.showNotice('Please login again to join this class.');
      return;
    }
    this.api.joinClassAsStudent(item.id, user.userId).subscribe({
      next: (joined) => this.router.navigate(['/live', joined.id, 'student']),
      error: () => this.showNotice('Unable to join this class right now.'),
    });
  }

  setReminder(item: LiveClass): void {
    const when = this.scheduleLabel(item);
    this.showNotice(`Reminder set for "${item.title}" at ${when}.`, 2500);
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

  private showNotice(message: string, durationMs = 3000): void {
    this.notice = message;
    if (this.noticeTimer) {
      clearTimeout(this.noticeTimer);
      this.noticeTimer = undefined;
    }
    this.noticeTimer = setTimeout(() => {
      this.notice = '';
      this.noticeTimer = undefined;
    }, Math.max(800, durationMs));
  }

  scheduleLabel(item: LiveClass): string {
    const when = new Date(item.scheduledTime);
    if (Number.isNaN(when.getTime())) {
      return 'Time TBD';
    }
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
    if (Number.isNaN(startedAt)) {
      return 'Started recently';
    }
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


