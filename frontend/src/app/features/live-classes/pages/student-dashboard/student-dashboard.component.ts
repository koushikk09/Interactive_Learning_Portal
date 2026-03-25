/**
 * Author: Renikunta Shivani
 * Description: Shows the student live classes dashboard with ongoing, upcoming, and completed session actions.
 */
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
  // Icon references used in the student live classes dashboard actions.
  readonly PlayIcon = Play;
  readonly QuizIcon = MessageCircle;
  readonly RecordingIcon = Play;
  readonly NotesIcon = FileText;
  readonly ScoreIcon = Star;

  // Student dashboard data, filters, and pagination state.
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

  // UI feedback, lookup names, and local cache state used across dashboard tabs.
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

  /**
   * Purpose: Creates the student dashboard component with the services needed for data loading and navigation.
   * Inputs: api - Live class API service. session - Live session auth service. router - Angular router.
   * Output: Does not return a value.
   */
  constructor(
    private readonly api: LiveSessionService,
    private readonly session: AuthService,
    private readonly router: Router,
  ) {}

  /**
   * Purpose: Validates the student session, loads the initial dashboard data, and starts auto-refresh.
   * Inputs: None.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Clears timers when the student leaves the dashboard page.
   * Inputs: None.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Loads dashboard data for the active tab and optionally for all tabs.
   * Inputs: showLoading - Controls the loading state. includeAll - Decides whether all tabs should refresh.
   * Output: Does not return a value.
   */
  refresh(showLoading = true, includeAll = false): void {
    this.loadTab(this.activeTab, this.pageIndex[this.activeTab], showLoading);
    if (!includeAll) return;
    (Object.keys(this.pageIndex) as DashboardTab[]).forEach((tab) => {
      if (tab === this.activeTab) return;
      this.loadTab(tab, this.pageIndex[tab], false);
    });
  }

  /**
   * Purpose: Clears cached data and forces a fresh dashboard reload from the first page.
   * Inputs: None.
   * Output: Does not return a value.
   */
  manualRefresh(): void {
    this.clearCache();
    this.pageIndex = { ONGOING: 0, UPCOMING: 0, COMPLETED: 0 };
    this.refresh(true, true);
  }

  /**
   * Purpose: Switches the student dashboard between ongoing, upcoming, and completed tabs.
   * Inputs: tab - Tab selected by the student.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Returns the visible page label for the selected tab pagination.
   * Inputs: tab - Dashboard tab name.
   * Output: Returns the current page number for display.
   */
  pageLabel(tab: DashboardTab): number {
    return (this.pageIndex[tab] ?? 0) + 1;
  }

  /**
   * Purpose: Checks whether the previous page button should be enabled.
   * Inputs: tab - Dashboard tab name.
   * Output: Returns true when a previous page exists.
   */
  hasPrev(tab: DashboardTab): boolean {
    return (this.pageIndex[tab] ?? 0) > 0;
  }

  /**
   * Purpose: Checks whether the next page button should be enabled.
   * Inputs: tab - Dashboard tab name.
   * Output: Returns true when a next page exists.
   */
  hasNext(tab: DashboardTab): boolean {
    return !!this.pageHasNext[tab];
  }

  /**
   * Purpose: Moves the selected tab to the previous page of sessions.
   * Inputs: tab - Dashboard tab name.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Moves the selected tab to the next page of sessions.
   * Inputs: tab - Dashboard tab name.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Loads one tab page from the backend and applies the response to the dashboard state.
   * Inputs: tab - Dashboard tab name. page - Page index. showLoading - Controls loading feedback.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Sorts live classes by scheduled time in descending order.
   * Inputs: classes - Live class list to sort.
   * Output: Returns the sorted class list.
   */
  private sorted(classes: LiveClass[] | null | undefined): LiveClass[] {
    const toTime = (value: any) => {
      const ms = new Date(value).getTime();
      return Number.isNaN(ms) ? 0 : ms;
    };
    return (classes ?? []).sort(
      (a, b) => toTime(b.scheduledTime) - toTime(a.scheduledTime),
    );
  }

  /**
   * Purpose: Removes duplicates and sorts the resulting live class list.
   * Inputs: classes - Live class list to normalize.
   * Output: Returns the cleaned and sorted class list.
   */
  private normalizeList(classes: LiveClass[] | null | undefined): LiveClass[] {
    return this.sorted(this.uniqueByKey(classes ?? []));
  }

  /**
   * Purpose: Checks whether a session matches the current search and status filters.
   * Inputs: item - Live class item. section - Section being displayed.
   * Output: Returns true when the item should stay visible.
   */
  private matches(item: LiveClass, section: 'UPCOMING' | 'ONGOING' | 'COMPLETED' | 'RECORDED'): boolean {
    const q = this.searchText.trim().toLowerCase();
    const byText = !q || (item.title ?? '').toLowerCase().includes(q);
    const bySection = section === 'RECORDED' ? !!item.recordingUrl : true;
    const byFilter = !this.statusFilter || this.statusFilter === section;
    return byText && bySection && byFilter;
  }

  /**
   * Purpose: Returns only the items for the current page of a tab.
   * Inputs: items - Full class list. tab - Dashboard tab name.
   * Output: Returns the paged class list.
   */
  private paged(items: LiveClass[], tab: DashboardTab): LiveClass[] {
    this.updatePageState(tab, items.length, false);
    const start = (this.pageIndex[tab] ?? 0) * this.pageSize;
    return items.slice(start, start + this.pageSize);
  }

  /**
   * Purpose: Keeps pagination values valid after filtering or loading data.
   * Inputs: tab - Dashboard tab name. totalOverride - Optional total item count. updateHasNext - Whether next-page state should be refreshed.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Returns filtered upcoming sessions for the student dashboard.
   * Inputs: None.
   * Output: Returns the paged upcoming class list.
   */
  upcoming(): LiveClass[] { return this.paged(this.upcomingClasses.filter((it) => this.matches(it, 'UPCOMING')), 'UPCOMING'); }

  /**
   * Purpose: Returns filtered completed sessions for the student dashboard.
   * Inputs: None.
   * Output: Returns the paged completed class list.
   */
  completed(): LiveClass[] { return this.paged(this.completedClasses.filter((it) => this.matches(it, 'COMPLETED')), 'COMPLETED'); }

  /**
   * Purpose: Returns recorded sessions that match the current filters.
   * Inputs: None.
   * Output: Returns the paged recorded class list.
   */
  recorded(): LiveClass[] { return this.paged(this.classes.filter((it) => this.matches(it, 'RECORDED')), 'COMPLETED'); }

  /**
   * Purpose: Returns filtered ongoing sessions for the student dashboard.
   * Inputs: None.
   * Output: Returns the paged ongoing class list.
   */
  ongoing(): LiveClass[] { return this.paged(this.ongoingClasses.filter((it) => this.matches(it, 'ONGOING')), 'ONGOING'); }

  /**
   * Purpose: Joins a live class and opens the live room for the student.
   * Inputs: item - Live class selected from the dashboard.
   * Output: Does not return a value.
   */
  joinClass(item: LiveClass): void {
    const user = this.session.getSession();
    const classId = this.resolveClassId(item);
    // Guard against missing session data before attempting to join the room.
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

  /**
   * Purpose: Shows a reminder confirmation message for an upcoming class.
   * Inputs: item - Live class selected from the upcoming list.
   * Output: Does not return a value.
   */
  setReminder(item: LiveClass): void {
    const when = this.scheduleLabel(item);
    this.showNotice(`Reminder set for "${item.title}" at ${when}.`, 2500);
  }

  /**
   * Purpose: Opens the recording player page for a completed class.
   * Inputs: item - Live class selected from the completed list.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Opens the quiz page for a completed live class.
   * Inputs: item - Live class selected from the completed list.
   * Output: Does not return a value.
   */
  openQuiz(item: LiveClass): void {
    this.router.navigate(['/live/student/quiz', item.id]);
  }

  /**
   * Purpose: Opens the notes page from the student dashboard.
   * Inputs: None.
   * Output: Does not return a value.
   */
  openNotes(): void {
    this.router.navigate(['/student/notes']);
  }

  /**
   * Purpose: Clears the live session and returns the student to the root page.
   * Inputs: None.
   * Output: Does not return a value.
   */
  logout(): void {
    this.session.clear();
    this.router.navigate(['/']);
  }

  /**
   * Purpose: Shows a temporary notice message on the student dashboard.
   * Inputs: message - Notice text. durationMs - Optional timeout duration.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Opens the live room route with the required student query parameters.
   * Inputs: classId - Live class id. queryParams - Extra room query values.
   * Output: Does not return a value.
   */
  private openLiveRoom(classId: number, queryParams: Record<string, string>): void {
    this.router.navigate(['/live', classId, 'student'], { queryParams }).catch(() => {
      this.showNotice('Unable to open this live class right now.');
    });
  }

  /**
   * Purpose: Formats the scheduled time label for upcoming classes.
   * Inputs: item - Live class item.
   * Output: Returns a readable schedule label.
   */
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

  /**
   * Purpose: Formats how long ago an ongoing class started.
   * Inputs: item - Live class item.
   * Output: Returns a readable started-ago label.
   */
  startedAgoLabel(item: LiveClass): string {
    const startedAt = new Date(item.scheduledTime).getTime();
    if (Number.isNaN(startedAt)) {
      return 'Started recently';
    }
    const deltaMinutes = Math.max(1, Math.floor((Date.now() - startedAt) / 60000));
    return `Started ${deltaMinutes} mins ago`;
  }

  /**
   * Purpose: Formats the recorded or planned duration of a class.
   * Inputs: item - Live class item.
   * Output: Returns a readable duration label.
   */
  durationLabel(item: LiveClass): string {
    const total = Number(item.recordingDurationMinutes ?? item.durationMinutes ?? 0);
    if (!Number.isFinite(total) || total <= 0) return 'Duration: --';
    const hours = Math.floor(total / 60);
    const minutes = total % 60;
    if (hours > 0 && minutes > 0) return `Duration: ${hours}h ${minutes}m`;
    if (hours > 0) return `Duration: ${hours}h`;
    return `Duration: ${minutes}m`;
  }

  /**
   * Purpose: Safely resolves the attended student count from dashboard data.
   * Inputs: item - Live class item.
   * Output: Returns the attended student count.
   */
  studentCount(item: LiveClass): number {
    const count = Number(item.totalAttended);
    return Number.isFinite(count) && count >= 0 ? count : 0;
  }

  /**
   * Purpose: Resolves the teacher label shown in the session cards.
   * Inputs: teacherId - Teacher id from the class item.
   * Output: Returns the teacher name label.
   */
  teacherLabel(teacherId: number): string {
    const override = this.teacherLabelOverrides[teacherId];
    if (override && override.trim()) return override.trim();
    return this.teacherNameById.get(teacherId) ?? `Teacher ${teacherId}`;
  }

  /**
   * Purpose: Formats the quiz score badge shown on completed sessions.
   * Inputs: item - Live class item.
   * Output: Returns a readable quiz score label.
   */
  quizScoreLabel(item: LiveClass): string {
    const score = this.quizScoreValue(item);
    if (score === null) return 'Score: --';
    return `Score: ${score}%`;
  }

  /**
   * Purpose: Loads lookup names only for ids visible in the current dashboard data.
   * Inputs: None.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Removes invalid and duplicate ids from a lookup request list.
   * Inputs: ids - Raw id array.
   * Output: Returns unique positive numeric ids.
   */
  private uniqueIds(ids: number[]): number[] {
    return Array.from(new Set((ids ?? []).filter((id) => Number.isFinite(id) && id > 0)));
  }

  /**
   * Purpose: Builds a stable unique key for each class item.
   * Inputs: item - Live class item.
   * Output: Returns a unique key string.
   */
  private classKey(item: LiveClass): string {
    const numericId = Number(item.id);
    if (Number.isFinite(numericId) && numericId > 0) {
      return `id:${numericId}`;
    }
    return `t:${(item.title || '').trim().toLowerCase()}|s:${String(item.scheduledTime || '').trim()}|teacher:${item.teacherId}|subject:${item.subjectId}|course:${item.courseId}`;
  }

  /**
   * Purpose: Removes duplicate class items using the generated class key.
   * Inputs: items - Live class list.
   * Output: Returns a list with unique class items.
   */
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

  /**
   * Purpose: Merges incoming class data into existing dashboard data without losing updates.
   * Inputs: existing - Current class list. incoming - Newly loaded class list.
   * Output: Returns the merged class list.
   */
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

  /**
   * Purpose: Stores lookup id and name pairs into a map for quick label lookup.
   * Inputs: target - Map to update. items - Lookup items to store.
   * Output: Does not return a value.
   */
  private mergeIntoMap(target: Map<number, string>, items: LookupItem[]): void {
    for (const item of items ?? []) {
      if (item?.id != null && item?.name != null) {
        target.set(item.id, item.name);
      }
    }
  }

  /**
   * Purpose: Applies loaded tab data, updates caches, and refreshes visible lookup names.
   * Inputs: tab - Dashboard tab name. items - Loaded class items. page - Page index. rawCount - Raw API count. setLoading - Controls loading reset.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Stores one page of dashboard data in the local cache.
   * Inputs: tab - Dashboard tab name. page - Page index. items - Page items. rawCount - Raw API count.
   * Output: Does not return a value.
   */
  private cachePage(tab: DashboardTab, page: number, items: LiveClass[], rawCount: number): void {
    this.pageCache[tab].set(page, { items, at: Date.now(), rawCount });
  }

  /**
   * Purpose: Reads a cached page when it is still fresh enough to use.
   * Inputs: tab - Dashboard tab name. page - Page index.
   * Output: Returns cached page data or null.
   */
  private readCachedPage(tab: DashboardTab, page: number): { items: LiveClass[]; rawCount: number } | null {
    const entry = this.pageCache[tab].get(page);
    if (!entry) return null;
    if ((Date.now() - entry.at) > this.cacheTtlMs) {
      this.pageCache[tab].delete(page);
      return null;
    }
    return { items: entry.items, rawCount: entry.rawCount };
  }

  /**
   * Purpose: Clears cached dashboard pages for one tab or all tabs.
   * Inputs: tab - Optional dashboard tab name.
   * Output: Does not return a value.
   */
  private clearCache(tab?: DashboardTab): void {
    if (tab) {
      this.pageCache[tab].clear();
      return;
    }
    (Object.keys(this.pageCache) as DashboardTab[]).forEach((key) => {
      this.pageCache[key].clear();
    });
  }

  /**
   * Purpose: Normalizes different quiz score fields into a single percentage value.
   * Inputs: item - Live class item.
   * Output: Returns a quiz score percentage or null.
   */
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

  /**
   * Purpose: Resolves the live class id from different possible backend field names.
   * Inputs: item - Live class item.
   * Output: Returns the resolved class id or 0 when it is invalid.
   */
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
