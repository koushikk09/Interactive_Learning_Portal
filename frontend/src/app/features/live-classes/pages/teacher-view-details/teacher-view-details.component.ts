/**
 * Author: Renikunta Shivani
 * Description: Shows teacher analytics and summary details for a completed live class session.
 */
import { CommonModule, DatePipe } from '@angular/common';
import { ChangeDetectorRef, Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { catchError, of } from 'rxjs';
import { BarChart3, LucideAngularModule, MessageCircle, Video } from 'lucide-angular';
import { AuthService } from '../../services/auth.service';
import { LiveClass, LiveClassDetailsResponse, LiveClassSummary, LiveSessionService } from '../../services/live-session.service';

@Component({
  selector: 'app-teacher-view-details',
  standalone: true,
  imports: [CommonModule, DatePipe, LucideAngularModule],
  templateUrl: './teacher-view-details.component.html',
  styleUrls: ['./teacher-view-details.component.css'],
})
export class TeacherViewDetailsComponent implements OnInit {
  // Icon references used by the analytics summary cards.
  readonly PollIcon = BarChart3;
  readonly QuizIcon = MessageCircle;
  readonly RecordingIcon = Video;

  classId = 0;
  loading = true;
  error = '';
  details?: LiveClassDetailsResponse;
  rawDetails?: any;
  classInfo?: LiveClass;
  summary?: LiveClassSummary;
  subjectName = '';
  sessionDate: Date | null = null;
  private summaryHasCounts = false;

  /**
   * Purpose: Creates the teacher details component with the services needed for data loading and navigation.
   * Inputs: api - Live class API service, session - Live session auth service, router - Angular router, route - Current route, cdr - Change detector.
   * Output: Does not return a value.
   */
  constructor(
    private readonly api: LiveSessionService,
    private readonly session: AuthService,
    private readonly router: Router,
    private readonly route: ActivatedRoute,
    private readonly cdr: ChangeDetectorRef,
  ) {}

  /**
   * Purpose: Validates the teacher session, reads the class id, and loads the session details.
   * Inputs: None.
   * Output: Does not return a value.
   */
  ngOnInit(): void {
    const user = this.session.getSession();
    if (!user || user.role !== 'teacher') {
      this.router.navigate(['/']);
      return;
    }

    this.classId = Number(this.route.snapshot.paramMap.get('id') || 0);
    if (this.classId <= 0) {
      this.error = 'Invalid session id.';
      this.loading = false;
      return;
    }

    this.loadDetails();
  }

  /**
   * Purpose: Returns the teacher to the live sessions dashboard.
   * Inputs: None.
   * Output: Does not return a value.
   */
  goBack(): void {
    this.router.navigate(['/instructor', 'live-sessions']);
  }

  /**
   * Purpose: Resolves the main session title shown on the details page.
   * Inputs: None.
   * Output: Returns the best available session title.
   */
  sessionTitle(): string {
    const title = (
      this.rawDetails?.title
      || this.rawDetails?.summary?.title
      || this.summary?.title
      || this.details?.title
      || this.classInfo?.title
      || ''
    ).trim();
    return title || '--';
  }

  /**
   * Purpose: Resolves the total number of polls conducted in the session.
   * Inputs: None.
   * Output: Returns the poll count.
   */
  pollCount(): number {
    const rawCount = this.asNumber(
      this.rawDetails?.summary?.pollCount ?? this.rawDetails?.pollCount,
    );
    if (rawCount !== null) return rawCount;
    const summaryCount = this.asNumber(this.summary?.pollCount);
    if (summaryCount !== null) return summaryCount;
    return this.asNumber(this.readValue(this.details as any, ['pollCount', 'poll_count'])) ?? 0;
  }

  /**
   * Purpose: Resolves the total number of quizzes conducted in the session.
   * Inputs: None.
   * Output: Returns the quiz count.
   */
  quizCount(): number {
    const rawCount = this.asNumber(
      this.rawDetails?.summary?.quizCount ?? this.rawDetails?.quizCount,
    );
    if (rawCount !== null) return rawCount;
    const summaryCount = this.asNumber(this.summary?.quizCount);
    if (summaryCount !== null) return summaryCount;
    return this.asNumber(this.readValue(this.details as any, ['quizCount', 'quiz_count'])) ?? 0;
  }

  /**
   * Purpose: Resolves whether recording data exists for the session.
   * Inputs: None.
   * Output: Returns Yes or No for the recording status card.
   */
  recordingStatus(): string {
    const rawCount = this.asNumber(
      this.rawDetails?.recordingCount ?? this.rawDetails?.summary?.recordingCount,
    );
    if ((rawCount ?? 0) > 0) return 'Yes';
    const rawDuration = this.asNumber(
      this.rawDetails?.recordingDurationMinutes ?? this.rawDetails?.summary?.recordingDurationMinutes,
    );
    if ((rawDuration ?? 0) > 0) return 'Yes';
    const count = this.asNumber(this.details?.recordingCount) ?? 0;
    if (count > 0) return 'Yes';
    const duration = this.asNumber(this.details?.recordingDurationMinutes) ?? 0;
    if (duration > 0) return 'Yes';
    if (this.classInfo?.recordingUrl) return 'Yes';
    return 'No';
  }

  /**
   * Purpose: Resolves the subject name shown in the session information card.
   * Inputs: None.
   * Output: Returns the subject label text.
   */
  subjectLabel(): string {
    if (this.subjectName) return this.subjectName;
    if (this.rawDetails?.subjectName) return this.rawDetails.subjectName;
    const subjectId = this.resolveSubjectId();
    return subjectId ? `Subject ${subjectId}` : '--';
  }

  /**
   * Purpose: Resolves the number of students who attended the session.
   * Inputs: None.
   * Output: Returns the attended student count.
   */
  studentsAttended(): number {
    const rawTotalAttendance = this.asNumber(
      this.rawDetails?.totalAttendance ?? this.rawDetails?.summary?.totalAttendance,
    );
    if (rawTotalAttendance !== null) return rawTotalAttendance;
    const totalAttended = this.asNumber(this.details?.totalAttended);
    if (totalAttended !== null) return totalAttended;
    const presentCount = this.asNumber(this.details?.presentCount);
    if (presentCount !== null) return presentCount;
    const totalAttendance = this.asNumber(this.details?.totalAttendance);
    if (totalAttendance !== null) return totalAttendance;
    const baseAttended = this.asNumber(this.classInfo?.totalAttended);
    if (baseAttended !== null) return baseAttended;
    return 0;
  }

  /**
   * Purpose: Formats the session duration for the information card.
   * Inputs: None.
   * Output: Returns a readable duration label.
   */
  durationLabel(): string {
    const total = Number(
      this.rawDetails?.recordingDurationMinutes
        ?? this.rawDetails?.durationMinutes
        ?? this.rawDetails?.summary?.durationMinutes
        ?? this.details?.recordingDurationMinutes
        ?? this.details?.durationMinutes
        ?? this.summary?.durationMinutes
        ?? this.classInfo?.durationMinutes
        ?? 0,
    );
    if (!Number.isFinite(total) || total <= 0) return '--';
    const hours = Math.floor(total / 60);
    const minutes = total % 60;
    if (hours > 0 && minutes > 0) return `${hours}h ${minutes}m`;
    if (hours > 0) return `${hours}h`;
    return `${minutes}m`;
  }

  /**
   * Purpose: Loads detailed analytics first and falls back to base class details if needed.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private loadDetails(): void {
    this.loading = true;
    this.error = '';
    this.api.getLiveClassDetails(this.classId).pipe(catchError(() => of(null))).subscribe({
      next: (details) => {
        if (details) {
          this.applyDetails(details, null);
          this.loading = false;
          this.cdr.markForCheck();
          return;
        }
        this.api.getClassById(this.classId).pipe(catchError(() => of(null))).subscribe({
          next: (base) => {
            if (!base) {
              this.error = 'Unable to load session details.';
              this.loading = false;
              this.cdr.markForCheck();
              return;
            }
            this.applyDetails(null, base);
            this.loading = false;
            this.cdr.markForCheck();
          },
          error: () => {
            this.error = 'Unable to load session details.';
            this.loading = false;
            this.cdr.markForCheck();
          },
        });
      },
      error: () => {
        this.error = 'Unable to load session details.';
        this.loading = false;
        this.cdr.markForCheck();
      },
    });
  }

  /**
   * Purpose: Applies loaded detail data and prepares the page state used by the UI.
   * Inputs: details - Detailed response data, base - Fallback live class record.
   * Output: Does not return a value.
   */
  private applyDetails(details: any | null, base: LiveClass | null): void {
    if (!details && !base) {
      this.error = 'Unable to load session details.';
      return;
    }
    this.classInfo = base ?? undefined;
    const detailsSource = this.unwrapDetails(details);
    this.rawDetails = detailsSource ?? undefined;
    const summarySource = this.readValue(detailsSource, [
      'summary',
      'liveClassSummary',
      'sessionSummary',
      'summaryResponse',
    ]) ?? detailsSource;
    this.summaryHasCounts = this.hasDefined(summarySource, ['pollCount', 'quizCount']);
    const looksLikeDetails = this.hasDefined(detailsSource, [
      'summary',
      'title',
      'scheduledTime',
      'durationMinutes',
      'totalAttendance',
    ]);
    if (looksLikeDetails && detailsSource?.summary) {
      this.details = detailsSource as LiveClassDetailsResponse;
      this.summary = this.normalizeSummary(detailsSource.summary, base)
        ?? (detailsSource.summary as LiveClassSummary);
    } else {
      this.details = this.normalizeDetails(detailsSource, base) ?? undefined;
      this.summary = this.normalizeSummary(summarySource, base)
        ?? this.details?.summary
        ?? this.normalizeSummary(base as any, base)
        ?? this.summary;
    }
    if (this.details?.subjectName) this.subjectName = this.details.subjectName;
    this.sessionDate = this.toDate(
      this.details?.scheduledTime
        ?? this.summary?.scheduledTime
        ?? base?.scheduledTime,
    );
    const subjectId = this.resolveSubjectId();
    if (subjectId && !this.subjectName) this.loadSubjectName(subjectId);
    this.loadSummaryFallback();
  }

  /**
   * Purpose: Loads summary counts when the main details response is missing them.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private loadSummaryFallback(): void {
    if (this.summaryHasCounts && this.summary) return;
    const status = this.classInfo?.status;
    this.api.getSessionSummaries(status).subscribe({
      next: (list) => {
        const match = (list ?? []).find((item) => Number(item.liveClassId) === this.classId);
        if (!match) return;
        const normalized = this.normalizeSummary(match, this.classInfo) ?? match;
        this.summary = this.summary
          ? this.mergeSummary(this.summary, normalized)
          : normalized;
        if (this.details) {
          this.details.summary = this.summary;
        }
        if (!this.sessionDate) {
          this.sessionDate = this.toDate(this.summary?.scheduledTime ?? match.scheduledTime);
        }
        const subjectId = this.resolveSubjectId();
        if (subjectId && !this.subjectName) this.loadSubjectName(subjectId);
      },
    });
  }

  /**
   * Purpose: Looks up the subject name for the session information card.
   * Inputs: subjectId - Subject id to load.
   * Output: Does not return a value.
   */
  private loadSubjectName(subjectId: number): void {
    this.api.getLiveClassLookups({ subjectIds: [subjectId] }).subscribe({
      next: (lookups) => {
        const subject = (lookups.subjects ?? []).find((item) => item.id === subjectId);
        this.subjectName = subject?.name ?? `Subject ${subjectId}`;
      },
      error: () => {
        this.subjectName = `Subject ${subjectId}`;
      },
    });
  }

  /**
   * Purpose: Resolves the subject id from the available detail objects.
   * Inputs: None.
   * Output: Returns the subject id or null when it is missing.
   */
  private resolveSubjectId(): number | null {
    const subjectId = this.details?.subjectId
      ?? this.details?.summary?.subjectId
      ?? this.summary?.subjectId
      ?? this.classInfo?.subjectId;
    const value = Number(subjectId);
    if (!Number.isFinite(value) || value <= 0) return null;
    return value;
  }

  /**
   * Purpose: Normalizes mixed backend detail shapes into the expected detail response format.
   * Inputs: raw - Raw backend response, base - Fallback live class record.
   * Output: Returns a normalized detail response or null.
   */
  private normalizeDetails(raw: any, base: LiveClass | null): LiveClassDetailsResponse | null {
    if (!raw && !base) return null;
    const source = this.unwrapDetails(raw);
    if (!source && !base) return null;
    const summary = this.normalizeSummary(
      this.readValue(source, ['summary', 'liveClassSummary', 'sessionSummary', 'summaryResponse']),
      base,
    );
    const totalAttendance = this.asNumber(
      this.readValue(source, ['totalAttendance', 'total_attendance']),
    );
    const presentCount = this.asNumber(
      this.readValue(source, ['presentCount', 'present_count']),
    );
    const leftCount = this.asNumber(
      this.readValue(source, ['leftCount', 'left_count']),
    );
    const absentCount = this.asNumber(
      this.readValue(source, ['absentCount', 'absent_count']),
    );
    const recordingCount = this.asNumber(
      this.readValue(source, ['recordingCount', 'recording_count']),
    );

    const fallbackSummary: LiveClassSummary = summary ?? {
      liveClassId: this.asNumber(this.readValue(source, ['liveClassId', 'live_class_id', 'id'])) ?? this.asNumber(base?.id) ?? this.classId,
      title: this.readValue(source, ['title', 'sessionTitle']) ?? base?.title ?? '',
      courseId: this.asNumber(this.readValue(source, ['courseId', 'course_id'])) ?? this.asNumber(base?.courseId) ?? 0,
      subjectId: this.asNumber(this.readValue(source, ['subjectId', 'subject_id'])) ?? this.asNumber(base?.subjectId) ?? 0,
      teacherId: this.asNumber(this.readValue(source, ['teacherId', 'teacher_id'])) ?? this.asNumber(base?.teacherId) ?? 0,
      status: (this.readValue(source, ['status']) ?? base?.status ?? 'COMPLETED') as any,
      scheduledTime: this.readValue(source, ['scheduledTime', 'scheduled_time']) ?? base?.scheduledTime ?? '',
      durationMinutes: this.asNumber(this.readValue(source, ['durationMinutes', 'duration_minutes'])) ?? this.asNumber(base?.durationMinutes) ?? 0,
      isLive: Boolean(this.readValue(source, ['isLive', 'is_live']) ?? base?.isLive),
      pollCount: 0,
      quizCount: 0,
      activeQuizCount: 0,
      startedMinutesAgo: this.asNumber(this.readValue(source, ['startedMinutesAgo', 'started_minutes_ago'])),
    };

    const normalized: LiveClassDetailsResponse = {
      summary: fallbackSummary,
      title: this.readValue(source, ['title', 'sessionTitle']) ?? base?.title ?? summary?.title ?? null,
      subjectId: this.asNumber(
        this.readValue(source, ['subjectId', 'subject_id', 'subjectID']),
      ) ?? summary?.subjectId ?? base?.subjectId ?? null,
      subjectName: this.readValue(source, ['subjectName', 'subject_name']) ?? null,
      scheduledTime: this.readValue(source, ['scheduledTime', 'scheduled_time'])
        ?? summary?.scheduledTime
        ?? base?.scheduledTime,
      durationMinutes: this.asNumber(
        this.readValue(source, ['durationMinutes', 'duration_minutes']),
      ) ?? summary?.durationMinutes ?? base?.durationMinutes ?? null,
      recordingDurationMinutes: this.asNumber(
        this.readValue(source, ['recordingDurationMinutes', 'recording_duration_minutes']),
      ) ?? base?.recordingDurationMinutes ?? null,
      totalAttendance: totalAttendance ?? 0,
      presentCount: presentCount ?? 0,
      leftCount: leftCount ?? 0,
      absentCount: absentCount ?? 0,
      recordingCount: recordingCount ?? 0,
      totalAttended: this.asNumber(
        this.readValue(source, ['totalAttended', 'total_attended']),
      ) ?? base?.totalAttended ?? null,
      attendancePercentage: this.readValue(source, ['attendancePercentage', 'attendance_percentage']) ?? null,
    };
    return normalized;
  }

  /**
   * Purpose: Normalizes mixed backend summary shapes into a consistent summary object.
   * Inputs: raw - Raw summary source, base - Optional fallback live class record.
   * Output: Returns a normalized summary or null.
   */
  private normalizeSummary(raw: any, base?: LiveClass | null): LiveClassSummary | null {
    if (!raw && !base) return null;
    const source: any = raw ?? {};
    const fallback = base ?? ({} as LiveClass);
    const status = this.readValue(source, ['status']) ?? fallback.status ?? 'COMPLETED';
    return {
      liveClassId: this.asNumber(this.readValue(source, ['liveClassId', 'live_class_id', 'id']))
        ?? this.asNumber(fallback.id)
        ?? this.classId,
      title: this.readValue(source, ['title', 'sessionTitle']) ?? fallback.title ?? '',
      courseId: this.asNumber(this.readValue(source, ['courseId', 'course_id'])) ?? this.asNumber(fallback.courseId) ?? 0,
      subjectId: this.asNumber(this.readValue(source, ['subjectId', 'subject_id'])) ?? this.asNumber(fallback.subjectId) ?? 0,
      teacherId: this.asNumber(this.readValue(source, ['teacherId', 'teacher_id'])) ?? this.asNumber(fallback.teacherId) ?? 0,
      status: status as any,
      scheduledTime: this.readValue(source, ['scheduledTime', 'scheduled_time']) ?? fallback.scheduledTime ?? '',
      durationMinutes: this.asNumber(this.readValue(source, ['durationMinutes', 'duration_minutes']))
        ?? this.asNumber(fallback.durationMinutes)
        ?? 0,
      isLive: Boolean(
        this.readValue(source, ['isLive', 'is_live']) ?? fallback.isLive ?? (status === 'ONGOING'),
      ),
      pollCount: this.asNumber(this.readValue(source, ['pollCount', 'poll_count'])) ?? 0,
      quizCount: this.asNumber(this.readValue(source, ['quizCount', 'quiz_count'])) ?? 0,
      activeQuizCount: this.asNumber(this.readValue(source, ['activeQuizCount', 'active_quiz_count'])) ?? 0,
      startedMinutesAgo: this.asNumber(this.readValue(source, ['startedMinutesAgo', 'started_minutes_ago'])),
    };
  }

  /**
   * Purpose: Returns the first defined value from a list of possible backend keys.
   * Inputs: obj - Source object, keys - Candidate property names.
   * Output: Returns the matched value or undefined.
   */
  private readValue(obj: any, keys: string[]): any {
    if (!obj) return undefined;
    for (const key of keys) {
      if (obj[key] !== undefined && obj[key] !== null) return obj[key];
    }
    return undefined;
  }

  /**
   * Purpose: Safely converts unknown values into numbers for analytics calculations.
   * Inputs: value - Raw value from backend data.
   * Output: Returns a valid number or null.
   */
  private asNumber(value: any): number | null {
    const num = Number(value);
    return Number.isFinite(num) ? num : null;
  }

  /**
   * Purpose: Checks whether any of the provided keys exist on an object.
   * Inputs: obj - Source object, keys - Property names to check.
   * Output: Returns true when at least one key has a value.
   */
  private hasDefined(obj: any, keys: string[]): boolean {
    if (!obj) return false;
    return keys.some((key) => obj[key] !== undefined && obj[key] !== null);
  }

  /**
   * Purpose: Merges a preferred summary with fallback summary values.
   * Inputs: primary - Preferred summary, fallback - Backup summary.
   * Output: Returns the merged summary object.
   */
  private mergeSummary(primary: LiveClassSummary, fallback: LiveClassSummary): LiveClassSummary {
    return {
      ...fallback,
      ...primary,
      title: primary.title || fallback.title || '',
      scheduledTime: primary.scheduledTime || fallback.scheduledTime,
      pollCount: this.asNumber(primary.pollCount) ?? fallback.pollCount ?? 0,
      quizCount: this.asNumber(primary.quizCount) ?? fallback.quizCount ?? 0,
      activeQuizCount: this.asNumber(primary.activeQuizCount) ?? fallback.activeQuizCount ?? 0,
      durationMinutes: this.asNumber(primary.durationMinutes) ?? fallback.durationMinutes ?? 0,
    };
  }

  /**
   * Purpose: Unwraps nested backend response shapes until a detail-like object is found.
   * Inputs: raw - Raw backend response.
   * Output: Returns the best detail source object.
   */
  private unwrapDetails(raw: any): any {
    if (!raw || typeof raw !== 'object') return raw;
    const candidates = [raw, raw.data, raw.result, raw.payload, raw.response, raw.body];
    for (const candidate of candidates) {
      if (!candidate || typeof candidate !== 'object') continue;
      const hasKey = this.readValue(candidate, [
        'summary',
        'liveClassSummary',
        'sessionSummary',
        'summaryResponse',
        'title',
        'sessionTitle',
        'scheduledTime',
        'subjectId',
        'liveClassId',
        'recordingCount',
        'totalAttendance',
      ]) !== undefined;
      if (hasKey) return candidate;
    }
    return raw;
  }

  /**
   * Purpose: Converts different backend date shapes into a real JavaScript Date object.
   * Inputs: value - Raw date value from API responses.
   * Output: Returns a Date object or null when the value is invalid.
   */


  private toDate(value: any): Date | null {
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
}
