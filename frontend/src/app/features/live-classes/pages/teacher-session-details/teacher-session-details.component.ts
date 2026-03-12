import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { catchError, forkJoin, of } from 'rxjs';
import { AuthService } from '../../services/auth.service';
import { LiveClass, LiveClassDetailsResponse, LiveClassSummary, LiveSessionService } from '../../services/live-session.service';

@Component({
  selector: 'app-teacher-session-details',
  standalone: true,
  imports: [CommonModule, DatePipe],
  templateUrl: './teacher-session-details.component.html',
  styleUrls: ['./teacher-session-details.component.css'],
})
export class TeacherSessionDetailsComponent implements OnInit {
  classId = 0;
  loading = true;
  error = '';
  details?: LiveClassDetailsResponse;
  classInfo?: LiveClass;
  summary?: LiveClassSummary;
  subjectName = '';
  sessionDate: Date | null = null;

  constructor(
    private readonly api: LiveSessionService,
    private readonly session: AuthService,
    private readonly router: Router,
    private readonly route: ActivatedRoute,
  ) {}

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

  goBack(): void {
    this.router.navigate(['/live/teacher']);
  }

  sessionTitle(): string {
    const title = (this.summary?.title || this.details?.title || this.classInfo?.title || '').trim();
    return title || '--';
  }

  pollCount(): number {
    return this.summary?.pollCount ?? 0;
  }

  quizCount(): number {
    return this.summary?.quizCount ?? 0;
  }

  recordingStatus(): string {
    const count = Number(this.details?.recordingCount ?? 0);
    if (Number.isFinite(count) && count > 0) return 'Yes';
    if ((this.details?.recordingDurationMinutes ?? 0) > 0) return 'Yes';
    if (this.classInfo?.recordingUrl) return 'Yes';
    return 'No';
  }

  subjectLabel(): string {
    if (this.subjectName) return this.subjectName;
    const subjectId = this.resolveSubjectId();
    return subjectId ? `Subject ${subjectId}` : '--';
  }

  studentsAttended(): number {
    const totalAttended = this.details?.totalAttended;
    if (Number.isFinite(totalAttended as number)) {
      return totalAttended as number;
    }
    if (Number.isFinite(this.details?.presentCount as number)) {
      return this.details?.presentCount as number;
    }
    if (Number.isFinite(this.details?.totalAttendance as number)) {
      return this.details?.totalAttendance as number;
    }
    if (Number.isFinite(this.classInfo?.totalAttended as number)) {
      return this.classInfo?.totalAttended as number;
    }
    return 0;
  }

  durationLabel(): string {
    const total = Number(
      this.details?.recordingDurationMinutes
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

  private loadDetails(): void {
    this.loading = true;
    this.error = '';
    forkJoin({
      details: this.api.getLiveClassDetails(this.classId).pipe(catchError(() => of(null))),
      base: this.api.getClassById(this.classId).pipe(catchError(() => of(null))),
    }).subscribe({
      next: ({ details, base }) => {
        if (!details && !base) {
          this.error = 'Unable to load session details.';
          this.loading = false;
          return;
        }
        this.classInfo = base ?? undefined;
        this.details = this.normalizeDetails(details, base) ?? undefined;
        this.summary = this.details?.summary ?? this.summary;
        if (this.details?.subjectName) this.subjectName = this.details.subjectName;
        this.sessionDate = this.toDate(
          this.details?.scheduledTime
            ?? this.summary?.scheduledTime
            ?? base?.scheduledTime,
        );
        const subjectId = this.resolveSubjectId();
        if (subjectId && !this.subjectName) this.loadSubjectName(subjectId);
        this.loadSummaryFallback();
        this.loading = false;
      },
      error: () => {
        this.error = 'Unable to load session details.';
        this.loading = false;
      },
    });
  }

  private loadSummaryFallback(): void {
    const status = this.classInfo?.status;
    this.api.getSessionSummaries(status).subscribe({
      next: (list) => {
        const match = (list ?? []).find((item) => Number(item.liveClassId) === this.classId);
        if (!match) return;
        this.summary = this.normalizeSummary(match, this.classInfo) ?? match;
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

  private resolveSubjectId(): number | null {
    const subjectId = this.details?.subjectId
      ?? this.details?.summary?.subjectId
      ?? this.summary?.subjectId
      ?? this.classInfo?.subjectId;
    const value = Number(subjectId);
    if (!Number.isFinite(value) || value <= 0) return null;
    return value;
  }

  private normalizeDetails(raw: any, base: LiveClass | null): LiveClassDetailsResponse | null {
    if (!raw && !base) return null;
    const summary = this.normalizeSummary(
      this.readValue(raw, ['summary', 'liveClassSummary', 'sessionSummary', 'summaryResponse']),
      base,
    );
    const totalAttendance = this.asNumber(
      this.readValue(raw, ['totalAttendance', 'total_attendance']),
    );
    const presentCount = this.asNumber(
      this.readValue(raw, ['presentCount', 'present_count']),
    );
    const leftCount = this.asNumber(
      this.readValue(raw, ['leftCount', 'left_count']),
    );
    const absentCount = this.asNumber(
      this.readValue(raw, ['absentCount', 'absent_count']),
    );
    const recordingCount = this.asNumber(
      this.readValue(raw, ['recordingCount', 'recording_count']),
    );

    const fallbackSummary: LiveClassSummary = summary ?? {
      liveClassId: this.asNumber(this.readValue(raw, ['liveClassId', 'live_class_id', 'id'])) ?? this.asNumber(base?.id) ?? this.classId,
      title: this.readValue(raw, ['title', 'sessionTitle']) ?? base?.title ?? '',
      courseId: this.asNumber(this.readValue(raw, ['courseId', 'course_id'])) ?? this.asNumber(base?.courseId) ?? 0,
      subjectId: this.asNumber(this.readValue(raw, ['subjectId', 'subject_id'])) ?? this.asNumber(base?.subjectId) ?? 0,
      teacherId: this.asNumber(this.readValue(raw, ['teacherId', 'teacher_id'])) ?? this.asNumber(base?.teacherId) ?? 0,
      status: (this.readValue(raw, ['status']) ?? base?.status ?? 'COMPLETED') as any,
      scheduledTime: this.readValue(raw, ['scheduledTime', 'scheduled_time']) ?? base?.scheduledTime ?? '',
      durationMinutes: this.asNumber(this.readValue(raw, ['durationMinutes', 'duration_minutes'])) ?? this.asNumber(base?.durationMinutes) ?? 0,
      isLive: Boolean(this.readValue(raw, ['isLive', 'is_live']) ?? base?.isLive),
      pollCount: 0,
      quizCount: 0,
      activeQuizCount: 0,
      startedMinutesAgo: this.asNumber(this.readValue(raw, ['startedMinutesAgo', 'started_minutes_ago'])),
    };

    const normalized: LiveClassDetailsResponse = {
      summary: fallbackSummary,
      title: this.readValue(raw, ['title', 'sessionTitle']) ?? base?.title ?? summary?.title ?? null,
      subjectId: this.asNumber(
        this.readValue(raw, ['subjectId', 'subject_id', 'subjectID']),
      ) ?? summary?.subjectId ?? base?.subjectId ?? null,
      subjectName: this.readValue(raw, ['subjectName', 'subject_name']) ?? null,
      scheduledTime: this.readValue(raw, ['scheduledTime', 'scheduled_time'])
        ?? summary?.scheduledTime
        ?? base?.scheduledTime,
      durationMinutes: this.asNumber(
        this.readValue(raw, ['durationMinutes', 'duration_minutes']),
      ) ?? summary?.durationMinutes ?? base?.durationMinutes ?? null,
      recordingDurationMinutes: this.asNumber(
        this.readValue(raw, ['recordingDurationMinutes', 'recording_duration_minutes']),
      ) ?? base?.recordingDurationMinutes ?? null,
      totalAttendance: totalAttendance ?? 0,
      presentCount: presentCount ?? 0,
      leftCount: leftCount ?? 0,
      absentCount: absentCount ?? 0,
      recordingCount: recordingCount ?? 0,
      totalAttended: this.asNumber(
        this.readValue(raw, ['totalAttended', 'total_attended']),
      ) ?? base?.totalAttended ?? null,
      attendancePercentage: this.readValue(raw, ['attendancePercentage', 'attendance_percentage']) ?? null,
    };
    return normalized;
  }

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

  private readValue(obj: any, keys: string[]): any {
    if (!obj) return undefined;
    for (const key of keys) {
      if (obj[key] !== undefined && obj[key] !== null) return obj[key];
    }
    return undefined;
  }

  private asNumber(value: any): number | null {
    const num = Number(value);
    return Number.isFinite(num) ? num : null;
  }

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
