import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { LiveSessionService, LookupItem } from '../../services/live-session.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-schedule-live-class',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './schedule-live-class.component.html',
  styleUrls: ['./schedule-live-class.component.css'],
})
export class ScheduleLiveClassComponent implements OnInit {
  courseId: number | null = null;
  subjectId: number | null = null;
  courseName = '';
  subjectName = '';
  title = '';
  description = '';
  durationMinutes = 60;
  date = '';
  time = '';
  teacherId: number | null = null;
  teacherName = '';
  error = '';
  teachers: LookupItem[] = [];
  courses: LookupItem[] = [];
  subjects: LookupItem[] = [];

  constructor(
    private readonly api: LiveSessionService,
    private readonly session: AuthService,
    private readonly router: Router,
  ) {}

  ngOnInit(): void {
    const user = this.session.getSession();
    if (!user || user.role !== 'teacher') {
      this.router.navigate(['/']);
      return;
    }
    this.teacherId = user.userId;
    this.teacherName = user.userName;
    this.api.getLiveClassLookups().subscribe({
      next: (lookups) => {
        this.teachers = lookups.teachers ?? [];
        this.courses = lookups.courses ?? [];
        this.subjects = lookups.subjects ?? [];
      },
      error: () => {
        this.teachers = [];
        this.courses = [];
        this.subjects = [];
      }
    });
  }

  submit(): void {
    this.error = '';
    if (!this.title.trim() || !this.date || !this.time) {
      this.error = 'Please fill title, date and time.';
      return;
    }

    const scheduledTime = this.buildScheduledTime(this.date, this.time);
    if (!scheduledTime) {
      this.error = 'Invalid date/time format.';
      return;
    }

    const resolvedTeacherId = this.resolveId(this.teacherId, this.teacherName, this.teachers);
    const resolvedCourseId = this.resolveId(this.courseId, this.courseName, this.courses);
    const resolvedSubjectId = this.resolveId(this.subjectId, this.subjectName, this.subjects);

    if (!resolvedTeacherId || !resolvedCourseId || !resolvedSubjectId) {
      this.error = 'Unable to map teacher/course/subject name to IDs. Use exact names or IDs.';
      return;
    }

    this.api.scheduleClass({
      teacherId: resolvedTeacherId,
      courseId: resolvedCourseId,
      subjectId: resolvedSubjectId,
      title: this.title.trim(),
      durationMinutes: Number(this.durationMinutes),
      scheduledTime,
      allowRecording: true,
      meetingLink: this.description?.trim() || undefined,
    }).subscribe({
      next: (created) => {
        // backend returned the newly created live class, navigate directly to it
        console.log('scheduled live class', created);
        this.router.navigate(['/live', created.id, 'teacher']);
      },
      error: (err) => {
        console.error('schedule error', err);
        this.error = err?.error?.message ?? 'Unable to schedule class.';
      },
    });
  }

  cancel(): void {
    this.router.navigate(['/live/teacher']);
  }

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

  private resolveId(idValue: number | null, nameValue: string, options: LookupItem[]): number | null {
    if (idValue && idValue > 0) return idValue;
    const numeric = Number(nameValue);
    if (Number.isFinite(numeric)) {
      const idMatch = options.find((it) => it.id === numeric);
      if (idMatch) return idMatch.id;
    }
    const name = this.normalizeName(nameValue);
    if (!name) {
      return options.length === 1 ? options[0].id : null;
    }
    const exact = options.find((it) => this.normalizeName(it.name) === name);
    if (exact) return exact.id;
    const partial = options.filter((it) => this.normalizeName(it.name).includes(name));
    if (partial.length === 1) return partial[0].id;
    return options.length === 1 ? options[0].id : null;
  }

  private normalizeName(value: string): string {
    return value.trim().toLowerCase().replace(/\s+/g, ' ');
  }
}


