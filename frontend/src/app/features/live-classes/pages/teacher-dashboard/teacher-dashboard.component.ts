/**
 * Author: Renikunta Shivani
 * Description: Teacher dashboard for creating, managing, starting, and reviewing live class sessions.
 */
import { CommonModule, formatDate } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { forkJoin, of, catchError } from 'rxjs';
import { Calendar, CheckCircle, Clock, LucideAngularModule, Radio, RefreshCw, Video } from 'lucide-angular';
import { LiveSessionService, LiveClass, LiveClassDetailsResponse, LiveClassStatus, LiveClassSummary, LookupItem } from '../../services/live-session.service';
import { AuthService } from '../../services/auth.service';
import { ProfileService } from '../../../dashboards/profile/profile.service';
import { QuizService } from '../../services/quiz.service';

type DashboardTab = 'ONGOING' | 'UPCOMING' | 'COMPLETED';

@Component({
  selector: 'app-teacher-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, LucideAngularModule],
  templateUrl: './teacher-dashboard.component.html',
  styleUrls: ['./teacher-dashboard.component.css'],
})
export class TeacherDashboardComponent implements OnInit {
  // Dashboard action icons used in the teacher UI cards and buttons.
  readonly RadioIcon = Radio;
  readonly RecordingIcon = CheckCircle;
  readonly RefreshIcon = RefreshCw;
  readonly VideoIcon = Video;
  readonly CalendarIcon = Calendar;
  readonly ClockIcon = Clock;
  // Duplicate submission tracking for instant and scheduled class creation.
  private lastInstantSignature = '';
  private lastInstantAt = 0;
  private lastScheduleSignature = '';
  private lastScheduleAt = 0;
  // Main dashboard state for tabs, pagination, and live class lists.
  endingClassIds = new Set<number>();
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
  teacherId = 0;
  teacherName = 'Teacher';
  upcomingClasses: LiveClass[] = [];
  ongoingClasses: LiveClass[] = [];
  completedClasses: LiveClass[] = [];
  searchText = '';
  statusFilter = '';
  loading = false;
  // Lookup data and completed-class analytics used by the dashboard cards.
  teachers: LookupItem[] = [];
  courses: LookupItem[] = [];
  subjectNameMap: Record<number, string> = {};
  completedDetails: Record<number, LiveClassDetailsResponse> = {};

  // Instant class popup state for the start-now feature.
  showInstantForm = false;
  subjects: LookupItem[] = [];
  instantTitle = '';
  instantSubjectName = '';
  instantTopic = '';
  instantError = '';
  creatingInstant = false;

  // Schedule class popup state for future class creation.
  showScheduleForm = false;
  scheduleTitle = '';
  scheduleCourseName = '';
  scheduleSubjectName = '';
  scheduleTopic = '';
  scheduleDate = '';
  scheduleTime = '';
  scheduleDurationMinutes = 60;
  scheduleError = '';
  creatingSchedule = false;

  // Edit popup state for updating or deleting an upcoming class.
  showEditForm = false;
  editMenuOpen = false;
  editTitle = '';
  editDate = '';
  editTime = '';
  editDurationMinutes = 60;
  editError = '';
  editItem?: LiveClass;

  // Quiz creation popup state for ongoing live classes.
  showQuizForm = false;
  quizItem?: LiveClass;
  quizTitle = '';
  quizSubject = '';
  quizQuestions = 5;
  quizDurationMinutes = 10;
  quizError = '';
  creatingQuiz = false;

  /**
   * Purpose: Creates the teacher dashboard component with the services needed for API calls and page navigation.
   * Inputs: api - Live class service. session - Logged-in session service. router - Angular router service.
   * Output: Does not return a value.
   */
  constructor(
    private readonly api: LiveSessionService,
    private readonly session: AuthService,
    private readonly router: Router,
    private readonly profileService: ProfileService,
    private readonly quizApi: QuizService,
  ) {}

  /**
   * Purpose: Validates the teacher session and loads the dashboard data and lookup values.
   * Inputs: None.
   * Output: Does not return a value.
   */
  ngOnInit(): void {
    const user = this.session.getSession();
    if (!user || user.role !== 'teacher') {
      this.router.navigate(['/']);
      return;
    }

    const profileName = this.profileService.getProfile()?.fullName?.trim() || '';
    this.teacherId = user.userId;
    this.teacherName = (user.userName || '').trim() || profileName || 'Teacher';
    if (profileName && profileName !== user.userName) {
      this.session.setSession({
        ...user,
        userName: profileName,
      });
    }
    // Start loading summaries immediately; lookups can arrive in parallel.
    this.refresh();
    this.api.getLiveClassLookups().subscribe({
      next: (lookups) => {
        this.teachers = lookups.teachers ?? [];
        this.courses = lookups.courses ?? [];
        this.subjects = lookups.subjects ?? [];
        this.cacheSubjects(this.subjects);
        const mappedId = this.resolveTeacherId();
        if (mappedId > 0) {
          this.teacherId = mappedId;
        }
      },
      error: () => {
        this.teachers = [];
        this.courses = [];
        this.subjects = [];
      },
    });
  }

  /**
   * Purpose: Reloads the teacher dashboard data from the API.
   * Inputs: None.
   * Output: Does not return a value.
   */
  refresh(): void {
    this.loading = true;
    this.teacherId = this.resolveTeacherId();
    forkJoin([
      this.api.getSessionSummaries('UPCOMING').pipe(catchError(() => of([]))),
      this.api.getSessionSummaries('ONGOING').pipe(catchError(() => of([]))),
      this.api.getSessionSummaries('COMPLETED').pipe(catchError(() => of([]))),
    ]).subscribe({
      next: ([upcoming, ongoing, completed]) => {
        const upcomingPage = this.byTeacherSorted(this.mapSummariesToClasses(upcoming ?? []));
        const ongoingPage = this.byTeacherSorted(this.mapSummariesToClasses(ongoing ?? []));
        const completedPage = this.byTeacherSorted(this.mapSummariesToClasses(completed ?? []));

        this.pageIndex = { ONGOING: 0, UPCOMING: 0, COMPLETED: 0 };
        this.pageHasNext = {
          ONGOING: ongoingPage.length > this.pageSize,
          UPCOMING: upcomingPage.length > this.pageSize,
          COMPLETED: completedPage.length > this.pageSize,
        };

        this.upcomingClasses = upcomingPage;
        this.ongoingClasses = ongoingPage;
        this.completedClasses = completedPage;
        this.prefetchSubjects([
          ...this.upcomingClasses,
          ...this.ongoingClasses,
          ...this.completedClasses,
        ]);
        this.loadCompletedDetails(this.completedClasses);
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  /**
   * Purpose: Handles teacher dashboard tab switching.
   * Inputs: tab - Value passed into this function.
   * Output: Does not return a value.
   */
  setActiveTab(tab: DashboardTab): void {
    if (this.activeTab === tab) return;
    this.activeTab = tab;
    if (tab === 'COMPLETED') {
      this.loadCompletedDetails(this.completedClasses);
    }
  }

  /**
   * Purpose: Handles page label.
   * Inputs: tab - Value passed into this function.
   * Output: Returns number.
   */
  pageLabel(tab: DashboardTab): number {
    return (this.pageIndex[tab] ?? 0) + 1;
  }

  /**
   * Purpose: Handles has prev.
   * Inputs: tab - Value passed into this function.
   * Output: Returns boolean.
   */
  hasPrev(tab: DashboardTab): boolean {
    return (this.pageIndex[tab] ?? 0) > 0;
  }

  /**
   * Purpose: Handles has next.
   * Inputs: tab - Value passed into this function.
   * Output: Returns boolean.
   */
  hasNext(tab: DashboardTab): boolean {
    return this.filteredItemsForTab(tab).length > ((this.pageIndex[tab] ?? 0) + 1) * this.pageSize;
  }

  /**
   * Purpose: Handles prev page.
   * Inputs: tab - Value passed into this function.
   * Output: Does not return a value.
   */
  prevPage(tab: DashboardTab): void {
    if (this.loading || !this.hasPrev(tab)) return;
    const nextPage = (this.pageIndex[tab] ?? 0) - 1;
    this.loadTabPage(tab, nextPage);
  }

  /**
   * Purpose: Handles next page.
   * Inputs: tab - Value passed into this function.
   * Output: Does not return a value.
   */
  nextPage(tab: DashboardTab): void {
    if (this.loading || !this.hasNext(tab)) return;
    const nextPage = (this.pageIndex[tab] ?? 0) + 1;
    this.loadTabPage(tab, nextPage);
  }

  /**
   * Purpose: Handles load tab page.
   * Inputs: tab - Value passed into this function. page - Value passed into this function.
   * Output: Does not return a value.
   */
  private loadTabPage(tab: DashboardTab, page: number): void {
    const totalItems = this.filteredItemsForTab(tab).length;
    const maxPage = Math.max(0, Math.ceil(totalItems / this.pageSize) - 1);
    this.pageIndex[tab] = Math.min(Math.max(0, page), maxPage);
    this.pageHasNext[tab] = this.hasNext(tab);
    if (tab === 'COMPLETED') {
      this.loadCompletedDetails(this.completedClasses);
    }
  }

  /**
   * Purpose: Handles by teacher sorted.
   * Inputs: classes - Value passed into this function.
   * Output: Returns LiveClass[].
   */
  private byTeacherSorted(classes: LiveClass[] | null | undefined): LiveClass[] {
    const list = this.uniqueByKey(classes ?? []);
    return list.sort(
      (a, b) => new Date(b.scheduledTime).getTime() - new Date(a.scheduledTime).getTime(),
    );
  }

  /**
   * Purpose: Returns the filtered full dataset for the requested dashboard tab.
   * Inputs: tab - Dashboard tab value.
   * Output: Returns LiveClass[].
   */
  private filteredItemsForTab(tab: DashboardTab): LiveClass[] {
    const source = tab === 'UPCOMING'
      ? this.upcomingClasses
      : tab === 'ONGOING'
        ? this.ongoingClasses
        : this.completedClasses;
    const status = tab === 'UPCOMING'
      ? 'UPCOMING'
      : tab === 'ONGOING'
        ? 'ONGOING'
        : 'COMPLETED';
    return source.filter((item) => this.matches(item, status));
  }

  /**
   * Purpose: Returns the current local page of teacher dashboard data for one tab.
   * Inputs: tab - Dashboard tab value.
   * Output: Returns LiveClass[].
   */
  private pageItemsForTab(tab: DashboardTab): LiveClass[] {
    const filtered = this.filteredItemsForTab(tab);
    const page = Math.max(0, this.pageIndex[tab] ?? 0);
    const start = page * this.pageSize;
    return filtered.slice(start, start + this.pageSize);
  }

  /**
   * Purpose: Converts teacher summary responses into the live-class shape used by the dashboard UI.
   * Inputs: summaries - Summary list from the teacher summaries API.
   * Output: Returns LiveClass[].
   */
  private mapSummariesToClasses(summaries: LiveClassSummary[]): LiveClass[] {
    return (summaries ?? []).map((summary) => ({
      id: Number(summary.liveClassId),
      courseId: Number(summary.courseId),
      subjectId: Number(summary.subjectId),
      teacherId: Number(summary.teacherId),
      title: summary.title || 'Untitled Session',
      scheduledTime: summary.scheduledTime,
      durationMinutes: Number(summary.durationMinutes || 0),
      meetingLink: '',
      allowRecording: true,
      status: summary.status,
      isLive: !!summary.isLive,
      totalAttended: 0,
    }));
  }

  /**
   * Purpose: Handles matches.
   * Inputs: item - Value passed into this function. status - Value passed into this function.
   * Output: Returns boolean.
   */
  private matches(item: LiveClass, status: LiveClassStatus): boolean {
    const q = this.searchText.trim().toLowerCase();
    const byText = !q || item.title.toLowerCase().includes(q);
    const byFilter = !this.statusFilter || status === (this.statusFilter as LiveClassStatus);
    return byText && byFilter;
  }

  /**
   * Purpose: Handles upcoming.
   * Inputs: None.
   * Output: Returns LiveClass[].
   */
  upcoming(): LiveClass[] { return this.pageItemsForTab('UPCOMING'); }
  /**
   * Purpose: Handles ongoing.
   * Inputs: None.
   * Output: Returns LiveClass[].
   */
  ongoing(): LiveClass[] { return this.pageItemsForTab('ONGOING'); }
  /**
   * Purpose: Handles completed.
   * Inputs: None.
   * Output: Returns LiveClass[].
   */
  completed(): LiveClass[] { return this.pageItemsForTab('COMPLETED'); }

  /**
   * Purpose: Handles title label.
   * Inputs: item - Value passed into this function.
   * Output: Returns string.
   */
  titleLabel(item: LiveClass): string {
    const detailTitle = this.completedDetails[item.id]?.title;
    const title = (detailTitle ?? item.title ?? '').trim();
    return title ? title : 'Untitled Session';
  }

  /**
   * Purpose: Handles subject label.
   * Inputs: item - Value passed into this function.
   * Output: Returns string.
   */
  subjectLabel(item: LiveClass): string {
    const subjectId = Number(item.subjectId);
    const detailsName = this.completedDetails[item.id]?.subjectName;
    if (detailsName) return detailsName;
    if (Number.isFinite(subjectId) && subjectId > 0) {
      const cached = this.subjectNameMap[subjectId];
      if (cached) return cached;
      const match = this.subjects.find((s) => s.id === subjectId);
      if (match?.name) {
        this.subjectNameMap[subjectId] = match.name;
        return match.name;
      }
      this.fetchSubjectName(subjectId);
    }
    if (Number.isFinite(subjectId) && subjectId > 0) return `Subject ${subjectId}`;
    return 'Subject';
  }

  /**
   * Purpose: Handles ongoing subline.
   * Inputs: item - Value passed into this function.
   * Output: Returns string.
   */
  ongoingSubline(item: LiveClass): string {
    const subject = this.subjectLabel(item);
    const topic = item.meetingLink?.trim();
    return topic ? `${subject} · ${topic}` : subject;
  }

  /**
   * Purpose: Formats how long ago an ongoing class started.
   * Inputs: item - Value passed into this function.
   * Output: Returns string.
   */
  startedAgoLabel(item: LiveClass): string {
    const start = this.toDate(item.scheduledTime);
    if (!start) return 'Started recently';
    const diffMs = Date.now() - start.getTime();
    const mins = Math.max(0, Math.round(diffMs / 60000));
    if (mins <= 1) return 'Started just now';
    if (mins < 60) return `Started ${mins} mins ago`;
    const hours = Math.floor(mins / 60);
    const rem = mins % 60;
    if (rem === 0) return `Started ${hours}h ago`;
    return `Started ${hours}h ${rem}m ago`;
  }

  /**
   * Purpose: Handles upcoming date label.
   * Inputs: item - Value passed into this function.
   * Output: Returns string.
   */
  upcomingDateLabel(item: LiveClass): string {
    const date = this.toDate(item.scheduledTime);
    if (!date) return 'Date TBD';
    const today = new Date();
    const startOfToday = new Date(today.getFullYear(), today.getMonth(), today.getDate());
    const startOfThatDay = new Date(date.getFullYear(), date.getMonth(), date.getDate());
    const diffDays = Math.round((startOfThatDay.getTime() - startOfToday.getTime()) / 86400000);
    const timePart = this.formatTime(date);
    if (diffDays === 0) return `Today, ${timePart}`;
    if (diffDays === 1) return `Tomorrow, ${timePart}`;
    return `${this.formatDate(date)}, ${timePart}`;
  }

  /**
   * Purpose: Handles upcoming duration label.
   * Inputs: item - Value passed into this function.
   * Output: Returns string.
   */
  upcomingDurationLabel(item: LiveClass): string {
    const total = Number(item.durationMinutes ?? 0);
    if (!Number.isFinite(total) || total <= 0) return 'Duration TBD';
    const hours = Math.floor(total / 60);
    const minutes = total % 60;
    if (hours > 0 && minutes === 0) return hours === 1 ? '1 hour' : `${hours} hours`;
    if (hours > 0 && minutes > 0) return `${hours}h ${minutes}m`;
    return `${minutes} min`;
  }

  /**
   * Purpose: Handles past date label.
   * Inputs: item - Value passed into this function.
   * Output: Returns string.
   */
  pastDateLabel(item: LiveClass): string {
    const details = this.completedDetails[item.id];
    const date = this.toDate(details?.scheduledTime ?? details?.summary?.scheduledTime ?? item.scheduledTime);
    if (!date) return 'Date TBD';
    return this.formatDate(date);
  }

  /**
   * Purpose: Handles past duration label.
   * Inputs: item - Value passed into this function.
   * Output: Returns string.
   */
  pastDurationLabel(item: LiveClass): string {
    const details = this.completedDetails[item.id];
    const total = Number(
      details?.recordingDurationMinutes
        ?? item.recordingDurationMinutes
        ?? details?.durationMinutes
        ?? details?.summary?.durationMinutes
        ?? item.durationMinutes
        ?? 0,
    );
    if (!Number.isFinite(total) || total <= 0) return 'Duration: --';
    const hours = Math.floor(total / 60);
    const minutes = total % 60;
    if (hours > 0 && minutes > 0) return `Duration: ${hours}h ${minutes}m`;
    if (hours > 0) return `Duration: ${hours}h`;
    return `Duration: ${minutes}m`;
  }

  /**
   * Purpose: Handles past attended count.
   * Inputs: item - Value passed into this function.
   * Output: Returns number.
   */
  pastAttendedCount(item: LiveClass): number {
    const details = this.completedDetails[item.id];
    if (details) {
      const totalAttended = details.totalAttended;
      if (Number.isFinite(totalAttended as number)) return totalAttended as number;
      if (Number.isFinite(details.presentCount as number)) return details.presentCount;
      if (Number.isFinite(details.totalAttendance as number)) return details.totalAttendance;
    }
    return item.totalAttended ?? 0;
  }



  /**
   * Purpose: Handles ongoing students label.
   * Inputs: item - Value passed into this function.
   * Output: Returns string.
   */
  ongoingStudentsLabel(item: LiveClass): string {
    const count = this.safeCount(item.totalAttended);
    return `${count} ${count === 1 ? 'student' : 'students'}`;
  }

  /**
   * Purpose: Handles past poll count.
   * Inputs: item - Value passed into this function.
   * Output: Returns number.
   */
  pastPollCount(item: LiveClass): number {
    return this.safeCount(this.completedDetails[item.id]?.summary?.pollCount);
  }

  /**
   * Purpose: Handles past quiz count.
   * Inputs: item - Value passed into this function.
   * Output: Returns number.
   */
  pastQuizCount(item: LiveClass): number {
    return this.safeCount(this.completedDetails[item.id]?.summary?.quizCount);
  }

  /**
   * Purpose: Handles past recording available.
   * Inputs: item - Value passed into this function.
   * Output: Returns boolean.
   */
  pastRecordingAvailable(item: LiveClass): boolean {
    const details = this.completedDetails[item.id];
    const recordingCount = Number(details?.recordingCount ?? 0);
    if (Number.isFinite(recordingCount) && recordingCount > 0) return true;
    const duration = Number(
      details?.recordingDurationMinutes ?? item.recordingDurationMinutes ?? 0,
    );
    if (Number.isFinite(duration) && duration > 0) return true;
    if (item.recordingUrl) return true;
    return false;
  }

  // Button click feature for opening the instant class popup.
  /**
   * Purpose: Opens the instant feature in the teacher dashboard.
   * Inputs: None.
   * Output: Does not return a value.
   */
  openInstant(): void {
    this.instantTitle = '';
    this.instantSubjectName = '';
    this.instantTopic = '';
    this.instantError = '';
    this.showInstantForm = true;

    if (!this.subjects.length) {
      this.api.getLiveClassLookups().subscribe({
        next: (lookups) => {
          this.courses = lookups.courses ?? [];
          this.subjects = lookups.subjects ?? [];
        },
      });
    }
  }

  /**
   * Purpose: Validates and submits the instant action.
   * Inputs: None.
   * Output: Does not return a value.
   */
  submitInstant(): void {
    this.instantError = '';
    if (this.creatingInstant) return;
    if (!this.instantTitle.trim() || !this.instantSubjectName.trim()) {
      this.instantError = 'Title & subject required';
      return;
    }
    const subjectId = this.resolveSubjectIdByName(this.instantSubjectName);
    if (!subjectId) {
      this.instantError = this.subjects.length
        ? 'Subject not found. Use an existing subject name.'
        : 'Subjects not loaded yet.';
      return;
    }

    const courseId = this.resolveCourseId();
    if (!courseId) {
      this.instantError = this.courses.length
        ? 'Course not found. Provide a valid course.'
        : 'Courses not loaded yet.';
      return;
    }

    const payload: Partial<LiveClass> = {
      teacherId: this.resolveTeacherId(),
      courseId,
      subjectId,
      title: this.instantTitle.trim(),
      durationMinutes: 60,
      allowRecording: true,
      meetingLink: this.instantTopic.trim() || undefined,
    };

    const signature = this.buildInstantSignature(payload);
    if (this.isRecentDuplicate(signature, 'instant')) {
      this.instantError = 'This session is already being created.';
      return;
    }
    if (this.hasDuplicateInstant(payload)) {
      this.instantError = 'A similar live class already exists.';
      return;
    }

    this.creatingInstant = true;
    this.showInstantForm = false;
    this.markDuplicate(signature, 'instant');
    this.api.createInstantClass(payload).subscribe({
      next: (created) => {
        this.creatingInstant = false;
        this.refresh();
        this.openLiveRoom(created.id, 'teacher', {
          role: 'teacher',
          autojoin: '1',
        });
      },
      error: (err) => {
        this.creatingInstant = false;
        this.showInstantForm = true;
        console.error('instant create error', err);
        this.instantError = err?.error?.message || 'Unable to create class';
      }
    });
  }

  /**
   * Purpose: Opens the schedule feature in the teacher dashboard.
   * Inputs: None.
   * Output: Does not return a value.
   */
  openSchedule(): void {
    this.scheduleTitle = '';
    this.scheduleCourseName = '';
    this.scheduleSubjectName = '';
    this.scheduleTopic = '';
    this.scheduleDate = '';
    this.scheduleTime = '';
    this.scheduleDurationMinutes = 60;
    this.scheduleError = '';
    this.showScheduleForm = true;

    if (!this.courses.length || !this.subjects.length || !this.teachers.length) {
      this.api.getLiveClassLookups().subscribe({
        next: (lookups) => {
          this.teachers = lookups.teachers ?? this.teachers;
          this.courses = lookups.courses ?? this.courses;
          this.subjects = lookups.subjects ?? this.subjects;
        },
      });
    }
  }

  /**
   * Purpose: Validates and submits the schedule action.
   * Inputs: None.
   * Output: Does not return a value.
   */
  submitSchedule(): void {
    this.scheduleError = '';
    if (this.creatingSchedule) return;
    if (!this.scheduleTitle.trim() || !this.scheduleDate || !this.scheduleTime) {
      this.scheduleError = 'Please fill title, date and time.';
      return;
    }

    const scheduledTime = this.buildScheduledTime(this.scheduleDate, this.scheduleTime);
    if (!scheduledTime) {
      this.scheduleError = 'Invalid date/time format.';
      return;
    }

    const resolvedTeacherId = this.resolveTeacherId();
    const resolvedCourseId = this.resolveCourseId(this.scheduleCourseName);
    const resolvedSubjectId = this.resolveSubjectIdByName(this.scheduleSubjectName);

    if (!resolvedTeacherId || !resolvedCourseId || !resolvedSubjectId) {
      this.scheduleError = 'Unable to map teacher/course/subject name to IDs. Use exact names or IDs.';
      return;
    }

    const signature = this.buildScheduleSignature({
      title: this.scheduleTitle.trim(),
      courseId: resolvedCourseId,
      subjectId: resolvedSubjectId,
      teacherId: resolvedTeacherId,
      durationMinutes: Number(this.scheduleDurationMinutes),
      scheduledTime,
    });
    if (this.isRecentDuplicate(signature, 'schedule')) {
      this.scheduleError = 'This session is already being created.';
      return;
    }
    if (this.hasDuplicateSchedule(this.scheduleTitle.trim(), resolvedSubjectId, resolvedCourseId, scheduledTime)) {
      this.scheduleError = 'A session with the same title and time already exists.';
      return;
    }

    this.creatingSchedule = true;
    this.showScheduleForm = false;
    this.markDuplicate(signature, 'schedule');
    this.api.scheduleClass({
      teacherId: resolvedTeacherId,
      courseId: resolvedCourseId,
      subjectId: resolvedSubjectId,
      title: this.scheduleTitle.trim(),
      durationMinutes: Number(this.scheduleDurationMinutes),
      scheduledTime,
      allowRecording: true,
      meetingLink: this.scheduleTopic.trim() || undefined,
    }).subscribe({
      next: () => {
        this.creatingSchedule = false;
        this.activeTab = 'UPCOMING';
        this.refresh();
      },
      error: (err) => {
        this.creatingSchedule = false;
        this.showScheduleForm = true;
        console.error('schedule error', err);
        this.scheduleError = err?.error?.message ?? 'Unable to schedule class.';
      },
    });
  }

  /**
   * Purpose: Opens the edit feature in the teacher dashboard.
   * Inputs: item - Value passed into this function.
   * Output: Does not return a value.
   */
  openEdit(item: LiveClass): void {
    this.editItem = item;
    this.editTitle = item.title ?? '';
    const split = this.splitScheduledTime(item.scheduledTime);
    this.editDate = split.date;
    this.editTime = split.time;
    this.editDurationMinutes = Number(item.durationMinutes || 60);
    this.editError = '';
    this.editMenuOpen = false;
    this.showEditForm = true;
  }

  /**
   * Purpose: Handles close edit.
   * Inputs: None.
   * Output: Does not return a value.
   */
  closeEdit(): void {
    this.showEditForm = false;
    this.editMenuOpen = false;
    this.editError = '';
  }

  /**
   * Purpose: Controls the edit menu behavior.
   * Inputs: None.
   * Output: Does not return a value.
   */
  toggleEditMenu(): void {
    this.editMenuOpen = !this.editMenuOpen;
  }

  /**
   * Purpose: Validates and submits the edit action.
   * Inputs: None.
   * Output: Does not return a value.
   */
  submitEdit(): void {
    if (!this.editItem) return;
    this.editError = '';
    this.editMenuOpen = false;
    if (!this.editTitle.trim() || !this.editDate || !this.editTime) {
      this.editError = 'Please fill title, date and time.';
      return;
    }

    const scheduledTime = this.buildScheduledTime(this.editDate, this.editTime);
    if (!scheduledTime) {
      this.editError = 'Invalid date/time format.';
      return;
    }

    const payload: Partial<LiveClass> = {
      title: this.editTitle.trim(),
      scheduledTime,
      durationMinutes: Number(this.editDurationMinutes),
    };

    this.api.updateClass(this.editItem.id, payload).subscribe({
      next: () => {
        this.showEditForm = false;
        this.editMenuOpen = false;
        this.refresh();
      },
      error: (err) => {
        console.error('update error', err);
        this.editError = err?.error?.message ?? 'Unable to update class.';
      },
    });
  }

  /**
   * Purpose: Deletes the selected class from the edit popup.
   * Inputs: None.
   * Output: Does not return a value.
   */
  deleteUpcomingClass(): void {
    if (!this.editItem) return;
    this.editError = '';
    this.editMenuOpen = false;
    this.api.deleteClass(this.editItem.id).subscribe({
      next: () => {
        this.showEditForm = false;
        this.editMenuOpen = false;
        this.refresh();
      },
      error: (err) => {
        console.error('delete error', err);
        this.editError = err?.error?.message ?? 'Unable to delete class.';
      },
    });
  }

  /**
   * Purpose: Opens the past details feature in the teacher dashboard.
   * Inputs: item - Value passed into this function.
   * Output: Does not return a value.
   */
  openPastDetails(item: LiveClass): void {
    this.router.navigate(['/instructor', 'live-sessions', 'view-details', item.id]);
  }

  /**
   * Purpose: Starts the selected live class.
   * Inputs: item - Value passed into this function.
   * Output: Does not return a value.
   */
  startClass(item: LiveClass): void {
    this.api.startClass(item.id).subscribe((updated) => {
      this.refresh();
      this.openLiveRoom(updated.id, 'teacher', {
        role: 'teacher',
        autojoin: '1',
      });
    });
  }

  /**
   * Purpose: Opens the selected live class room.
   * Inputs: item - Value passed into this function.
   * Output: Does not return a value.
   */
  joinClass(item: LiveClass): void {
    this.openLiveRoom(item.id, 'teacher', {
      role: 'teacher',
      autojoin: '1',
    });
  }

  /**
   * Purpose: Opens the quiz section feature in the teacher dashboard.
   * Inputs: item - Value passed into this function.
   * Output: Does not return a value.
   */
  openQuizSection(item: LiveClass): void {
    this.quizItem = item;
    this.quizTitle = `${this.titleLabel(item)} Quiz`.trim();
    this.quizSubject = this.subjectLabel(item);
    this.quizQuestions = 5;
    this.quizDurationMinutes = 10;
    this.quizError = '';
    this.showQuizForm = true;
  }

  /**
   * Purpose: Closes the quiz creation dialog.
   * Inputs: None.
   * Output: Does not return a value.
   */
  closeQuizDialog(): void {
    this.showQuizForm = false;
    this.quizError = '';
    this.quizItem = undefined;
  }

  /**
   * Purpose: Creates the quiz for the selected live class.
   * Inputs: None.
   * Output: Does not return a value.
   */
  submitQuiz(): void {
    if (!this.quizItem) return;
    const title = this.quizTitle.trim();
    const subject = this.quizSubject.trim();
    const questions = Number(this.quizQuestions);
    const duration = Number(this.quizDurationMinutes);

    if (!title) {
      this.quizError = 'Quiz title is required.';
      return;
    }
    if (!subject) {
      this.quizError = 'Subject is required.';
      return;
    }
    if (!Number.isFinite(questions) || questions < 1) {
      this.quizError = 'Enter a valid question count.';
      return;
    }
    if (!Number.isFinite(duration) || duration < 1) {
      this.quizError = 'Enter a valid duration.';
      return;
    }

    this.creatingQuiz = true;
    this.quizApi.createQuiz({
      classId: this.quizItem.id,
      teacherId: this.teacherId,
      title,
      durationMinutes: duration,
      totalMarks: questions,
    }).subscribe({
      next: () => {
        this.creatingQuiz = false;
        this.showQuizForm = false;
        this.router.navigate(['/instructor', 'live-sessions', 'quiz', this.quizItem!.id]);
      },
      error: (err) => {
        this.creatingQuiz = false;
        this.quizError = String(err?.error?.message || err?.message || 'Unable to create quiz.');
      },
    });
  }



  /**
   * Purpose: Handles end class.
   * Inputs: item - Value passed into this function.
   * Output: Does not return a value.
   */
  endClass(item: LiveClass): void {
    if (this.endingClassIds.has(item.id)) return;
    this.endingClassIds.add(item.id);
    const prevOngoing = [...this.ongoingClasses];
    const prevCompleted = [...this.completedClasses];
    const optimistic: LiveClass = { ...item, status: 'COMPLETED', isLive: false };
    this.ongoingClasses = prevOngoing.filter((cls) => cls.id !== item.id);
    this.completedClasses = this.byTeacherSorted([
      optimistic,
      ...prevCompleted.filter((cls) => cls.id !== item.id),
    ]);
    if (this.activeTab === 'COMPLETED') {
      this.loadCompletedDetails(this.completedClasses);
    }
    this.api.endClass(item.id).subscribe({
      next: (updated) => {
        const ended = updated ?? optimistic;
        this.completedClasses = this.byTeacherSorted([
          ended,
          ...this.completedClasses.filter((cls) => cls.id !== item.id),
        ]);
        if (this.activeTab === 'COMPLETED') {
          this.loadCompletedDetails(this.completedClasses);
        }
        this.endingClassIds.delete(item.id);
      },
      error: () => {
        this.ongoingClasses = prevOngoing;
        this.completedClasses = prevCompleted;
        this.endingClassIds.delete(item.id);
      },
    });
  }

  /**
   * Purpose: Clears the session and returns to the home page.
   * Inputs: None.
   * Output: Does not return a value.
   */
  logout(): void {
    this.session.clear();
    this.router.navigate(['/']);
  }

  /**
   * Purpose: Handles resolve teacher id.
   * Inputs: None.
   * Output: Returns number.
   */
  private resolveTeacherId(): number {
    const match = this.findTeacherLookupMatch();
    if (match) return match.id;
    if (this.teachers.length === 1) return this.teachers[0].id;
    return this.teacherId;
  }

  /**
   * Purpose: Resolves a teacher id for list filtering without hiding all classes when lookup mapping is missing.
   * Inputs: None.
   * Output: Returns number.
   */
  private resolveTeacherIdForFilter(): number {
    const match = this.findTeacherLookupMatch();
    if (match) return match.id;
    if (this.teachers.length === 1) return this.teachers[0].id;
    return 0;
  }

  /**
   * Purpose: Matches the current teacher session to the lookup list using id and tolerant name matching.
   * Inputs: None.
   * Output: Returns LookupItem | undefined.
   */
  private findTeacherLookupMatch(): LookupItem | undefined {
    const idMatch = this.teachers.find((t) => t.id === this.teacherId);
    if (idMatch) return idMatch;

    const normalized = this.normalizeName(this.teacherName);
    if (!normalized) return undefined;

    const exact = this.teachers.find((t) => this.normalizeName(t.name) === normalized);
    if (exact) return exact;

    const partial = this.teachers.filter((t) => {
      const teacherNormalized = this.normalizeName(t.name);
      return teacherNormalized.includes(normalized) || normalized.includes(teacherNormalized);
    });
    if (partial.length === 1) return partial[0];

    return undefined;
  }

  /**
   * Purpose: Handles resolve subject id by name.
   * Inputs: name - Value passed into this function.
   * Output: Returns number | null.
   */
  private resolveSubjectIdByName(name: string): number | null {
    const normalized = this.normalizeName(name);
    if (!normalized) return null;
    const numeric = Number(name);
    if (Number.isFinite(numeric)) {
      const idMatch = this.subjects.find((s) => s.id === numeric);
      if (idMatch) return idMatch.id;
    }
    const exact = this.subjects.find((s) => this.normalizeName(s.name) === normalized);
    if (exact) return exact.id;
    const partial = this.subjects.filter((s) =>
      this.normalizeName(s.name).includes(normalized),
    );
    if (partial.length === 1) return partial[0].id;
    if (this.subjects.length === 1) return this.subjects[0].id;
    return null;
  }

  /**
   * Purpose: Handles resolve course id.
   * Inputs: None.
   * Output: Returns number | null.
   */
  private resolveCourseId(nameValue = ''): number | null {
    if (!this.courses.length) return null;
    const numeric = Number(nameValue);
    if (Number.isFinite(numeric)) {
      const idMatch = this.courses.find((c) => c.id === numeric);
      if (idMatch) return idMatch.id;
    }
    const normalized = this.normalizeName(nameValue);
    if (!normalized) {
      return this.courses[0].id;
    }
    const exact = this.courses.find((c) => this.normalizeName(c.name) === normalized);
    if (exact) return exact.id;
    const partial = this.courses.filter((c) => this.normalizeName(c.name).includes(normalized));
    if (partial.length === 1) return partial[0].id;
    return null;
  }

  /**
   * Purpose: Handles normalize name.
   * Inputs: value - Value passed into this function.
   * Output: Returns string.
   */
  private normalizeName(value: string): string {
    return value
      .trim()
      .toLowerCase()
      .replace(/^(dr|mr|mrs|ms|prof)\.?\s+/i, '')
      .replace(/[^a-z0-9]+/g, ' ')
      .replace(/\s+/g, ' ')
      .trim();
  }



  /**
   * Purpose: Handles safe count.
   * Inputs: value - Value passed into this function.
   * Output: Returns number.
   */
  private safeCount(value: any): number {
    const num = Number(value);
    return Number.isFinite(num) && num >= 0 ? num : 0;
  }

  /**
   * Purpose: Opens the native picker feature in the teacher dashboard.
   * Inputs: input - Value passed into this function. event - Value passed into this function.
   * Output: Does not return a value.
   */
  openNativePicker(input: HTMLInputElement | null, event: MouseEvent): void {
    if (!input) return;

    if (event.target === input) {
      return;
    }

    input.focus();
    const pickerInput = input as HTMLInputElement & { showPicker?: () => void };
    if (typeof pickerInput.showPicker === 'function') {
      try {
        pickerInput.showPicker();
        return;
      } catch {
        // Fall back to a normal click if the browser rejects showPicker().
      }
    }

    input.click();
  }

  /**
   * Purpose: Opens the live room feature in the teacher dashboard.
   * Inputs: classId - Value passed into this function. role - Value passed into this function. queryParams - Value passed into this function.
   * Output: Does not return a value.
   */
  private openLiveRoom(classId: number, role: 'teacher' | 'student', queryParams: Record<string, string>): void {
    const target = role === 'teacher'
      ? ['/instructor', 'live-sessions', 'live-room', classId]
      : ['/student', 'live-sessions', 'live-room', classId];
    this.router.navigate(target, { queryParams }).catch(() => {
      this.refresh();
    });
  }

  /**
   * Purpose: Handles build scheduled time.
   * Inputs: dateValue - Value passed into this function. timeValue - Value passed into this function.
   * Output: Returns string | null.
   */
  private buildScheduledTime(dateValue: string, timeValue: string): string | null {
    const isoDate = this.normalizeDate(dateValue);
    if (!isoDate) return null;

    const [year, month, day] = isoDate.split('-').map((x) => Number(x));
    const [hours, minutes] = timeValue.split(':').map((x) => Number(x));

    if (!Number.isFinite(year) || !Number.isFinite(month) || !Number.isFinite(day)) return null;
    if (!Number.isFinite(hours) || !Number.isFinite(minutes)) return null;

    const pad = (n: number) => String(n).padStart(2, '0');
    return `${year}-${pad(month)}-${pad(day)}T${pad(hours)}:${pad(minutes)}:00`;
  }

  /**
   * Purpose: Handles normalize date.
   * Inputs: value - Value passed into this function.
   * Output: Returns string | null.
   */
  private normalizeDate(value: string): string | null {
    if (/^\d{4}-\d{2}-\d{2}$/.test(value)) {
      return value;
    }

    const dayFirst = value.match(/^(\d{2})-(\d{2})-(\d{4})$/);
    if (dayFirst) {
      const [, dd, mm, yyyy] = dayFirst;
      return `${yyyy}-${mm}-${dd}`;
    }

    return null;
  }

  /**
   * Purpose: Handles to date.
   * Inputs: value - Value passed into this function.
   * Output: Returns Date | null.
   */
  private toDate(value?: any): Date | null {
    if (!value) return null;
    if (value instanceof Date) return Number.isNaN(value.getTime()) ? null : value;
    if (typeof value === 'number' || typeof value === 'string') {
      const parsed = new Date(value);
      return Number.isNaN(parsed.getTime()) ? null : parsed;
    }
    if (Array.isArray(value)) {
      const [y, m, d, h = 0, min = 0, s = 0] = value;
      if (!Number.isFinite(y) || !Number.isFinite(m) || !Number.isFinite(d)) return null;
      return new Date(y, m - 1, d, h ?? 0, min ?? 0, s ?? 0);
    }
    if (typeof value === 'object') {
      const y = value.year ?? value.yearValue;
      const m = value.monthValue ?? value.month;
      const d = value.dayOfMonth ?? value.day;
      const h = value.hour ?? 0;
      const min = value.minute ?? value.minutes ?? 0;
      const s = value.second ?? 0;
      if (!Number.isFinite(y) || !Number.isFinite(m) || !Number.isFinite(d)) return null;
      return new Date(y, m - 1, d, h ?? 0, min ?? 0, s ?? 0);
    }
    return null;
  }

  /**
   * Purpose: Handles format date.
   * Inputs: value - Value passed into this function.
   * Output: Returns string.
   */
  private formatDate(value: Date): string {
    return formatDate(value, 'MMM d, y', 'en-IN');
  }

  /**
   * Purpose: Handles format time.
   * Inputs: value - Value passed into this function.
   * Output: Returns string.
   */
  private formatTime(value: Date): string {
    return formatDate(value, 'h:mm a', 'en-IN');
  }

  /**
   * Purpose: Handles cache subjects.
   * Inputs: list - Value passed into this function.
   * Output: Does not return a value.
   */
  private cacheSubjects(list: LookupItem[]): void {
    for (const item of list ?? []) {
      if (item?.id != null && item?.name) {
        this.subjectNameMap[item.id] = item.name;
      }
    }
  }

  /**
   * Purpose: Handles prefetch subjects.
   * Inputs: items - Value passed into this function.
   * Output: Does not return a value.
   */
  private prefetchSubjects(items: LiveClass[]): void {
    const ids = Array.from(new Set(
      items
        .map((item) => Number(item.subjectId))
        .filter((id) => Number.isFinite(id) && id > 0 && !this.subjectNameMap[id]),
    ));
    if (!ids.length) return;
    this.api.getLiveClassLookups({ subjectIds: ids }).subscribe({
      next: (lookups) => {
        const subjects = lookups.subjects ?? [];
        if (subjects.length) {
          this.cacheSubjects(subjects);
          this.subjects = this.mergeLookups(this.subjects, subjects);
        }
      },
    });
  }

  /**
   * Purpose: Handles fetch subject name.
   * Inputs: subjectId - Value passed into this function.
   * Output: Does not return a value.
   */
  private fetchSubjectName(subjectId: number): void {
    if (this.subjectNameMap[subjectId]) return;
    this.api.getLiveClassLookups({ subjectIds: [subjectId] }).subscribe({
      next: (lookups) => {
        const subject = (lookups.subjects ?? []).find((item) => item.id === subjectId);
        if (subject?.name) {
          this.subjectNameMap[subjectId] = subject.name;
          this.subjects = this.mergeLookups(this.subjects, [subject]);
        }
      },
    });
  }

  /**
   * Purpose: Handles merge lookups.
   * Inputs: existing - Value passed into this function. incoming - Value passed into this function.
   * Output: Returns LookupItem[].
   */
  private mergeLookups(existing: LookupItem[], incoming: LookupItem[]): LookupItem[] {
    const map = new Map<number, LookupItem>();
    for (const item of existing ?? []) {
      map.set(item.id, item);
    }
    for (const item of incoming ?? []) {
      map.set(item.id, item);
    }
    return Array.from(map.values());
  }

  /**
   * Purpose: Handles unique by key.
   * Inputs: items - Value passed into this function.
   * Output: Returns LiveClass[].
   */
  private uniqueByKey(items: LiveClass[]): LiveClass[] {
    const seen = new Set<string>();
    const result: LiveClass[] = [];
    for (const item of items ?? []) {
      const numericId = Number(item.id);
      const key = Number.isFinite(numericId) && numericId > 0
        ? `id:${numericId}`
        : `t:${(item.title || '').trim().toLowerCase()}|s:${String(item.scheduledTime || '').trim()}|teacher:${item.teacherId}|subject:${item.subjectId}|course:${item.courseId}`;
      if (seen.has(key)) continue;
      seen.add(key);
      result.push(item);
    }
    return result;
  }

  /**
   * Purpose: Handles is ending.
   * Inputs: item - Value passed into this function.
   * Output: Returns boolean.
   */
  isEnding(item: LiveClass): boolean {
    return this.endingClassIds.has(item.id);
  }

  /**
   * Purpose: Handles is recent duplicate.
   * Inputs: signature - Value passed into this function. type - Value passed into this function.
   * Output: Returns boolean.
   */
  private isRecentDuplicate(signature: string, type: 'instant' | 'schedule', windowMs = 5000): boolean {
    const now = Date.now();
    if (type === 'instant') {
      return this.lastInstantSignature === signature && (now - this.lastInstantAt) < windowMs;
    }
    return this.lastScheduleSignature === signature && (now - this.lastScheduleAt) < windowMs;
  }

  /**
   * Purpose: Handles mark duplicate.
   * Inputs: signature - Value passed into this function. type - Value passed into this function.
   * Output: Does not return a value.
   */
  private markDuplicate(signature: string, type: 'instant' | 'schedule'): void {
    if (type === 'instant') {
      this.lastInstantSignature = signature;
      this.lastInstantAt = Date.now();
      return;
    }
    this.lastScheduleSignature = signature;
    this.lastScheduleAt = Date.now();
  }

  /**
   * Purpose: Handles build instant signature.
   * Inputs: payload - Value passed into this function.
   * Output: Returns string.
   */
  private buildInstantSignature(payload: Partial<LiveClass>): string {
    return [
      (payload.title || '').trim().toLowerCase(),
      payload.subjectId ?? '',
      payload.courseId ?? '',
      payload.teacherId ?? '',
    ].join('|');
  }

  /**
   * Purpose: Handles build schedule signature.
   * Inputs: payload - Value passed into this function. scheduledTime - Value passed into this function.
   * Output: Returns string.
   */
  private buildScheduleSignature(payload: Partial<LiveClass> & { scheduledTime: string }): string {
    return [
      (payload.title || '').trim().toLowerCase(),
      payload.subjectId ?? '',
      payload.courseId ?? '',
      payload.teacherId ?? '',
      payload.scheduledTime ?? '',
      payload.durationMinutes ?? '',
    ].join('|');
  }

  /**
   * Purpose: Handles has duplicate instant.
   * Inputs: payload - Value passed into this function.
   * Output: Returns boolean.
   */
  private hasDuplicateInstant(payload: Partial<LiveClass>): boolean {
    const title = (payload.title || '').trim().toLowerCase();
    const subjectId = Number(payload.subjectId);
    const courseId = Number(payload.courseId);
    const teacherId = Number(payload.teacherId);
    const lists = [...this.upcomingClasses, ...this.ongoingClasses];
    return lists.some((item) => {
      return (item.title || '').trim().toLowerCase() === title
        && Number(item.subjectId) === subjectId
        && Number(item.courseId) === courseId
        && Number(item.teacherId) === teacherId;
    });
  }

  /**
   * Purpose: Handles has duplicate schedule.
   * Inputs: title - Value passed into this function. subjectId - Value passed into this function. courseId - Value passed into this function. scheduledTime - Value passed into this function.
   * Output: Returns boolean.
   */
  private hasDuplicateSchedule(title: string, subjectId: number, courseId: number, scheduledTime: string): boolean {
    const normalizedTitle = title.trim().toLowerCase();
    const lists = [...this.upcomingClasses, ...this.ongoingClasses, ...this.completedClasses];
    return lists.some((item) => {
      return (item.title || '').trim().toLowerCase() === normalizedTitle
        && Number(item.subjectId) === Number(subjectId)
        && Number(item.courseId) === Number(courseId)
        && this.isSameScheduleTime(item.scheduledTime, scheduledTime);
    });
  }

  /**
   * Purpose: Handles is same schedule time.
   * Inputs: a - Value passed into this function. b - Value passed into this function.
   * Output: Returns boolean.
   */
  private isSameScheduleTime(a?: string, b?: string): boolean {
    if (!a || !b) return false;
    const da = new Date(a);
    const db = new Date(b);
    if (Number.isNaN(da.getTime()) || Number.isNaN(db.getTime())) {
      return a.trim() === b.trim();
    }
    return Math.abs(da.getTime() - db.getTime()) < 60000;
  }

  /**
   * Purpose: Handles load completed details.
   * Inputs: items - Value passed into this function.
   * Output: Does not return a value.
   */
  private loadCompletedDetails(items: LiveClass[]): void {
    const ids = Array.from(new Set(items.map((item) => item.id).filter((id) => Number.isFinite(id))));
    const pending = ids.filter((id) => !this.completedDetails[id]);
    if (!pending.length) return;
    const requests = pending.map((id) =>
      this.api.getLiveClassDetails(id).pipe(catchError(() => of(null))),
    );
    forkJoin(requests).subscribe({
      next: (results) => {
        const updates: Record<number, LiveClassDetailsResponse> = {};
        const subjectIds: number[] = [];
        results.forEach((details, idx) => {
          if (!details) return;
          const id = pending[idx];
          updates[id] = details;
          const subjectId = Number(details.summary?.subjectId);
          if (Number.isFinite(subjectId) && subjectId > 0 && !this.subjectNameMap[subjectId]) {
            subjectIds.push(subjectId);
          }
        });
        if (Object.keys(updates).length) {
          this.completedDetails = { ...this.completedDetails, ...updates };
        }
        if (subjectIds.length) {
          this.api.getLiveClassLookups({ subjectIds: Array.from(new Set(subjectIds)) }).subscribe({
            next: (lookups) => {
              const subjects = lookups.subjects ?? [];
              this.cacheSubjects(subjects);
              this.subjects = this.mergeLookups(this.subjects, subjects);
            },
          });
        }
      },
    });
  }

  /**
   * Purpose: Handles split scheduled time.
   * Inputs: value - Value passed into this function.
   * Output: Returns the split date and time object.
   */
  private splitScheduledTime(value?: string | null): { date: string; time: string } {
    if (!value) return { date: '', time: '' };
    const match = value.match(/^(\d{4}-\d{2}-\d{2})[T ](\d{2}:\d{2})/);
    if (match) {
      return { date: match[1], time: match[2] };
    }
    const parsed = new Date(value);
    if (Number.isNaN(parsed.getTime())) return { date: '', time: '' };
    const pad = (n: number) => String(n).padStart(2, '0');
    const date = `${parsed.getFullYear()}-${pad(parsed.getMonth() + 1)}-${pad(parsed.getDate())}`;
    const time = `${pad(parsed.getHours())}:${pad(parsed.getMinutes())}`;
    return { date, time };
  }

}






