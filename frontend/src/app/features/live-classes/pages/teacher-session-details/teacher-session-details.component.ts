import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';
import { LiveClassDetailsResponse, LiveSessionService } from '../../services/live-session.service';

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
    return this.details?.summary?.title
      || this.details?.title
      || '--';
  }

  pollCount(): number {
    return this.details?.summary?.pollCount ?? 0;
  }

  quizCount(): number {
    return this.details?.summary?.quizCount ?? 0;
  }

  recordingStatus(): string {
    return (this.details?.recordingCount ?? 0) > 0 ? 'Yes' : 'No';
  }

  subjectLabel(): string {
    if (this.subjectName) return this.subjectName;
    const subjectId = this.details?.subjectId ?? this.details?.summary?.subjectId;
    return subjectId ? `Subject ${subjectId}` : '--';
  }

  studentsAttended(): number {
    if (!this.details) return 0;
    const totalAttended = this.details.totalAttended;
    if (Number.isFinite(totalAttended as number)) {
      return totalAttended as number;
    }
    if (Number.isFinite(this.details.presentCount as number)) {
      return this.details.presentCount;
    }
    if (Number.isFinite(this.details.totalAttendance as number)) {
      return this.details.totalAttendance;
    }
    return 0;
  }

  durationLabel(): string {
    const total = Number(
      this.details?.recordingDurationMinutes
        ?? this.details?.durationMinutes
        ?? this.details?.summary?.durationMinutes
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
    this.api.getLiveClassDetails(this.classId).subscribe({
      next: (details: LiveClassDetailsResponse) => {
        this.details = details;
        if (details?.subjectName) this.subjectName = details.subjectName;
        this.sessionDate = this.toDate(details?.scheduledTime ?? details?.summary?.scheduledTime);
        this.loading = false;
        const subjectId = details?.subjectId ?? details?.summary?.subjectId;
        if (subjectId && !this.subjectName) this.loadSubjectName(subjectId);
      },
      error: () => {
        this.error = 'Unable to load session details.';
        this.loading = false;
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
