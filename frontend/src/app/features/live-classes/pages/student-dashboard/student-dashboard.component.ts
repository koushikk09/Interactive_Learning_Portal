import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnDestroy, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { FileText, LucideAngularModule, MessageCircle, Play, Star } from 'lucide-angular';
import { LiveSessionService, LiveClass, LookupItem } from '../../services/live-session.service';
import { AuthService } from '../../services/auth.service';

type DashboardTab = 'ONGOING' | 'UPCOMING' | 'COMPLETED';

@Component({
  selector: 'app-student-dashboard',
  standalone: true,
  imports: [CommonModule, DatePipe, FormsModule, LucideAngularModule],
  templateUrl: './student-dashboard.component.html',
  styleUrls: ['./student-dashboard.component.css'],
})
export class StudentDashboardComponent implements OnInit, OnDestroy {
  readonly PlayIcon = Play;
  readonly QuizIcon = MessageCircle;
  readonly RecordingIcon = Play;
  readonly NotesIcon = FileText;
  readonly ScoreIcon = Star;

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

  notice = '';
  private refreshTimer?: ReturnType<typeof setInterval>;
  private noticeTimer?: ReturnType<typeof setTimeout>;
  private teacherNameById = new Map<number, string>();
  private courseNameById = new Map<number, string>();
  private subjectNameById = new Map<number, string>();
  private readonly requestSerial: Record<DashboardTab, number> = {
    ONGOING: 0,
    UPCOMING: 0,
    COMPLETED: 0,
  };
  private readonly pageCache: Record<DashboardTab, Map<number, { items: LiveClass[]; at: number; rawCount: number }>> = {
    ONGOING: new Map(),
    UPCOMING: new Map(),
    COMPLETED: new Map(),
  };
  private readonly cacheTtlMs = 15000;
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
    this.refresh(true, true);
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

  refresh(showLoading = true, includeAll = false): void {
    this.loadTab(this.activeTab, this.pageIndex[this.activeTab], showLoading);
    if (!includeAll) return;
    (Object.keys(this.pageIndex) as DashboardTab[]).forEach((tab) => {
      if (tab === this.activeTab) return;
      this.loadTab(tab, this.pageIndex[tab], false);
    });
  }

  manualRefresh(): void {
    this.clearCache();
    this.pageIndex = { ONGOING: 0, UPCOMING: 0, COMPLETED: 0 };
    this.refresh(true, true);
  }

  setActiveTab(tab: DashboardTab): void {
    if (this.activeTab === tab) return;
    this.activeTab = tab;
    this.updatePageState(tab, undefined, false);
    const cached = this.readCachedPage(tab, this.pageIndex[tab] ?? 0);
    if (cached) {
      this.applyTabData(tab, cached.items, this.pageIndex[tab] ?? 0, cached.rawCount);
      return;
    }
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
    const cached = this.readCachedPage(tab, nextPage);
    if (cached) {
      this.pageIndex[tab] = nextPage;
      this.pageHasNext[tab] = cached.rawCount === this.pageSize;
      this.updatePageState(tab, cached.items.length, false);
      return;
    }
    this.loadTab(tab, nextPage, true);
  }

  nextPage(tab: DashboardTab): void {
    if (this.loading || !this.hasNext(tab)) return;
    const nextPage = (this.pageIndex[tab] ?? 0) + 1;
    const cached = this.readCachedPage(tab, nextPage);
    if (cached) {
      this.pageIndex[tab] = nextPage;
      this.pageHasNext[tab] = cached.rawCount === this.pageSize;
      this.updatePageState(tab, cached.items.length, false);
      return;
    }
    this.loadTab(tab, nextPage, true);
  }

  private loadTab(tab: DashboardTab, page: number, showLoading: boolean): void {
    const requestId = (this.requestSerial[tab] ?? 0) + 1;
    this.requestSerial[tab] = requestId;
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
        if (this.requestSerial[tab] !== requestId) return;
        const incoming = items ?? [];
        if (!incoming.length && page > 0) {
          this.pageHasNext[tab] = false;
          this.loading = false;
          return;
        }
        this.applyTabData(tab, incoming, page, incoming.length, showLoading);
      },
      error: () => {
        if (this.requestSerial[tab] === requestId) {
          if (showLoading) {
            this.loading = false;
          }
        }
      },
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

  private normalizeList(classes: LiveClass[] | null | undefined): LiveClass[] {
    return this.sorted(this.uniqueByKey(classes ?? []));
  }

  private matches(item: LiveClass, section: 'UPCOMING' | 'ONGOING' | 'COMPLETED' | 'RECORDED'): boolean {
    const q = this.searchText.trim().toLowerCase();
    const byText = !q || (item.title ?? '').toLowerCase().includes(q);
    const bySection = section === 'RECORDED' ? !!item.recordingUrl : true;
    const byFilter = !this.statusFilter || this.statusFilter === section;
    return byText && bySection && byFilter;
  }

  private paged(items: LiveClass[], tab: DashboardTab): LiveClass[] {
    this.updatePageState(tab, items.length, false);
    const start = (this.pageIndex[tab] ?? 0) * this.pageSize;
    return items.slice(start, start + this.pageSize);
  }

  private updatePageState(tab: DashboardTab, totalOverride?: number, updateHasNext = false): void {
    const total = totalOverride ?? (
      tab === 'UPCOMING'
        ? this.upcomingClasses.length
        : tab === 'ONGOING'
          ? this.ongoingClasses.length
          : this.completedClasses.length
    );
    const totalPages = Math.max(1, Math.ceil(total / this.pageSize));
    if (this.pageIndex[tab] >= totalPages) {
      this.pageIndex[tab] = totalPages - 1;
    }
    if (this.pageIndex[tab] < 0) {
      this.pageIndex[tab] = 0;
    }
    if (updateHasNext) {
      this.pageHasNext[tab] = this.pageIndex[tab] < totalPages - 1;
    }
  }

  upcoming(): LiveClass[] { return this.paged(this.upcomingClasses.filter((it) => this.matches(it, 'UPCOMING')), 'UPCOMING'); }
  completed(): LiveClass[] { return this.paged(this.completedClasses.filter((it) => this.matches(it, 'COMPLETED')), 'COMPLETED'); }
  recorded(): LiveClass[] { return this.paged(this.classes.filter((it) => this.matches(it, 'RECORDED')), 'COMPLETED'); }
  ongoing(): LiveClass[] { return this.paged(this.ongoingClasses.filter((it) => this.matches(it, 'ONGOING')), 'ONGOING'); }

  joinClass(item: LiveClass): void {
    const user = this.session.getSession();
    const classId = this.resolveClassId(item);
    if (!user?.userId || !classId) {
      this.showNotice('Please login again to join this class.');
      return;
    }

    this.api.joinClassAsStudent(classId, user.userId).subscribe({
      next: () => undefined,
      error: () => undefined,
    });

    this.openLiveRoom(classId, {
      skipAccess: '1',
      autojoin: '1',
    });
  }

  setReminder(item: LiveClass): void {
    const when = this.scheduleLabel(item);
    this.showNotice(`Reminder set for "${item.title}" at ${when}.`, 2500);
  }

  openRecording(item: LiveClass): void {
    const classId = this.resolveClassId(item);
    if (!classId) {
      this.showNotice('Recording details are not available yet.');
      return;
    }
    this.router.navigate(['/student/live-sessions/recording', classId], {
      state: {
        title: item.title,
        recordingUrl: item.recordingUrl,
        scheduledTime: item.scheduledTime,
        durationMinutes: item.durationMinutes,
        teacherId: item.teacherId,
      },
    });
  }

  openQuiz(item: LiveClass): void {
    this.router.navigate(['/live/student/quiz', item.id]);
  }

  openNotes(): void {
    this.router.navigate(['/student/notes']);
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

  private openLiveRoom(classId: number, queryParams: Record<string, string>): void {
    this.router.navigate(['/live', classId, 'student'], { queryParams }).catch(() => {
      this.showNotice('Unable to open this live class right now.');
    });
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

  durationLabel(item: LiveClass): string {
    const total = Number(item.recordingDurationMinutes ?? item.durationMinutes ?? 0);
    if (!Number.isFinite(total) || total <= 0) return 'Duration: --';
    const hours = Math.floor(total / 60);
    const minutes = total % 60;
    if (hours > 0 && minutes > 0) return `Duration: ${hours}h ${minutes}m`;
    if (hours > 0) return `Duration: ${hours}h`;
    return `Duration: ${minutes}m`;
  }

  studentCount(item: LiveClass): number {
    const count = Number(item.totalAttended);
    return Number.isFinite(count) && count >= 0 ? count : 0;
  }

  teacherLabel(teacherId: number): string {
    const override = this.teacherLabelOverrides[teacherId];
    if (override && override.trim()) return override.trim();
    return this.teacherNameById.get(teacherId) ?? `Teacher ${teacherId}`;
  }

  quizScoreLabel(item: LiveClass): string {
    const score = this.quizScoreValue(item);
    if (score === null) return 'Score: --';
    return `Score: ${score}%`;
  }

  private loadLookupsForVisibleIds(): void {
    const teacherIds = this.uniqueIds(this.classes.map((it) => it.teacherId))
      .filter((id) => !this.teacherNameById.has(id));
    const courseIds = this.uniqueIds(this.classes.map((it) => it.courseId))
      .filter((id) => !this.courseNameById.has(id));
    const subjectIds = this.uniqueIds(this.classes.map((it) => it.subjectId))
      .filter((id) => !this.subjectNameById.has(id));

    if (!teacherIds.length && !courseIds.length && !subjectIds.length) {
      return;
    }

    this.api.getLiveClassLookups({ teacherIds, courseIds, subjectIds }).subscribe({
      next: (lookups) => {
        this.mergeIntoMap(this.teacherNameById, lookups.teachers ?? []);
        this.mergeIntoMap(this.courseNameById, lookups.courses ?? []);
        this.mergeIntoMap(this.subjectNameById, lookups.subjects ?? []);
      },
      error: () => undefined,
    });
  }

  private uniqueIds(ids: number[]): number[] {
    return Array.from(new Set((ids ?? []).filter((id) => Number.isFinite(id) && id > 0)));
  }

  private classKey(item: LiveClass): string {
    const numericId = Number(item.id);
    if (Number.isFinite(numericId) && numericId > 0) {
      return `id:${numericId}`;
    }
    return `t:${(item.title || '').trim().toLowerCase()}|s:${String(item.scheduledTime || '').trim()}|teacher:${item.teacherId}|subject:${item.subjectId}|course:${item.courseId}`;
  }

  private uniqueByKey(items: LiveClass[]): LiveClass[] {
    const seen = new Set<string>();
    const result: LiveClass[] = [];
    for (const item of items ?? []) {
      const key = this.classKey(item);
      if (seen.has(key)) continue;
      seen.add(key);
      result.push(item);
    }
    return result;
  }

  private mergeByKey(existing: LiveClass[], incoming: LiveClass[]): LiveClass[] {
    const map = new Map<string, LiveClass>();
    for (const item of existing ?? []) {
      map.set(this.classKey(item), item);
    }
    for (const item of incoming ?? []) {
      const key = this.classKey(item);
      const prev = map.get(key);
      map.set(key, prev ? { ...prev, ...item } : item);
    }
    return Array.from(map.values());
  }

  private mergeIntoMap(target: Map<number, string>, items: LookupItem[]): void {
    for (const item of items ?? []) {
      if (item?.id != null && item?.name != null) {
        target.set(item.id, item.name);
      }
    }
  }

  private applyTabData(
    tab: DashboardTab,
    items: LiveClass[],
    page: number,
    rawCount = items.length,
    setLoading = true,
  ): void {
    const sorted = this.normalizeList(items);
    const current = tab === 'UPCOMING'
      ? this.upcomingClasses
      : tab === 'ONGOING'
        ? this.ongoingClasses
        : this.completedClasses;
    const merged = this.normalizeList(this.mergeByKey(current, sorted));
    this.pageIndex[tab] = page;
    this.pageHasNext[tab] = rawCount === this.pageSize;

    if (tab === 'UPCOMING') {
      this.upcomingClasses = merged;
    } else if (tab === 'ONGOING') {
      this.ongoingClasses = merged;
    } else {
      this.completedClasses = merged;
    }

    this.classes = this.normalizeList([
      ...this.upcomingClasses,
      ...this.ongoingClasses,
      ...this.completedClasses,
    ]);
    this.updatePageState(tab, undefined, false);
    this.cachePage(tab, page, sorted, rawCount);
    this.loadLookupsForVisibleIds();
    if (setLoading) {
      this.loading = false;
    }
  }

  private cachePage(tab: DashboardTab, page: number, items: LiveClass[], rawCount: number): void {
    this.pageCache[tab].set(page, { items, at: Date.now(), rawCount });
  }

  private readCachedPage(tab: DashboardTab, page: number): { items: LiveClass[]; rawCount: number } | null {
    const entry = this.pageCache[tab].get(page);
    if (!entry) return null;
    if ((Date.now() - entry.at) > this.cacheTtlMs) {
      this.pageCache[tab].delete(page);
      return null;
    }
    return { items: entry.items, rawCount: entry.rawCount };
  }

  private clearCache(tab?: DashboardTab): void {
    if (tab) {
      this.pageCache[tab].clear();
      return;
    }
    (Object.keys(this.pageCache) as DashboardTab[]).forEach((key) => {
      this.pageCache[key].clear();
    });
  }

  private quizScoreValue(item: LiveClass): number | null {
    const raw: any = item as any;
    const candidates = [
      raw?.quizScore,
      raw?.quizScorePercentage,
      raw?.quizScorePercent,
      raw?.score,
      raw?.quiz_score,
      raw?.quiz_score_percentage,
      raw?.quiz_score_percent,
    ];
    for (const candidate of candidates) {
      if (candidate === null || candidate === undefined || candidate === '') continue;
      const num = Number(candidate);
      if (!Number.isFinite(num)) continue;
      const normalized = num >= 0 && num <= 1 ? num * 100 : num;
      const clamped = Math.max(0, Math.min(100, normalized));
      return Math.round(clamped);
    }
    return null;
  }

  private resolveClassId(item: LiveClass): number {
    const raw: any = item as any;
    const candidate = Number(
      item?.id
        ?? raw?.liveClassId
        ?? raw?.live_class_id
        ?? raw?.classId
        ?? raw?.class_id
    );
    return Number.isFinite(candidate) && candidate > 0 ? candidate : 0;
  }
}


