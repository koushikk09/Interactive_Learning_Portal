import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { LiveSessionService, LiveClass, LiveClassStatus, LookupItem } from '../../services/live-session.service';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-teacher-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe],
  templateUrl: './teacher-dashboard.component.html',
  styleUrls: ['./teacher-dashboard.component.css'],
})
export class TeacherDashboardComponent implements OnInit {
  teacherId = 0;
  teacherName = 'Teacher';
  upcomingClasses: LiveClass[] = [];
  ongoingClasses: LiveClass[] = [];
  completedClasses: LiveClass[] = [];
  searchText = '';
  statusFilter = '';
  loading = false;
  teachers: LookupItem[] = [];
  courses: LookupItem[] = [];

  // instant class modal state
  showInstantForm = false;
  subjects: LookupItem[] = [];
  instantTitle = '';
  instantSubjectName = '';
  instantTopic = '';
  instantError = '';

  // schedule class modal state
  showScheduleForm = false;
  scheduleTitle = '';
  scheduleCourseName = '';
  scheduleSubjectName = '';
  scheduleTopic = '';
  scheduleDate = '';
  scheduleTime = '';
  scheduleDurationMinutes = 60;
  scheduleError = '';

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
    this.refresh();
    this.api.getLiveClassLookups().subscribe({
      next: (lookups) => {
        this.teachers = lookups.teachers ?? [];
        this.courses = lookups.courses ?? [];
        this.subjects = lookups.subjects ?? [];
        const mappedId = this.resolveTeacherId();
        if (mappedId > 0) {
          this.teacherId = mappedId;
          this.refresh();
        }
      },
      error: () => {
        this.teachers = [];
        this.courses = [];
        this.subjects = [];
      },
    });
  }

  refresh(): void {
    this.loading = true;
    this.teacherId = this.resolveTeacherId();
    forkJoin([
      this.api.getUpcomingClasses(),
      this.api.getOngoingClasses(),
      this.api.getCompletedClasses(),
    ]).subscribe({
      next: ([upcoming, ongoing, completed]) => {
        this.upcomingClasses = this.byTeacherSorted(upcoming);
        this.ongoingClasses = this.byTeacherSorted(ongoing);
        this.completedClasses = this.byTeacherSorted(completed);
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  private byTeacherSorted(classes: LiveClass[] | null | undefined): LiveClass[] {
    const teacherId = Number(this.teacherId);
    const list = classes ?? [];
    const filtered = teacherId > 0
      ? list.filter((item) => Number(item.teacherId) === teacherId)
      : list;
    return filtered.sort(
      (a, b) => new Date(b.scheduledTime).getTime() - new Date(a.scheduledTime).getTime(),
    );
  }

  private matches(item: LiveClass, status: LiveClassStatus): boolean {
    const q = this.searchText.trim().toLowerCase();
    const byText = !q || item.title.toLowerCase().includes(q);
    const byFilter = !this.statusFilter || status === (this.statusFilter as LiveClassStatus);
    return byText && byFilter;
  }

  upcoming(): LiveClass[] { return this.upcomingClasses.filter((it) => this.matches(it, 'UPCOMING')); }
  ongoing(): LiveClass[] { return this.ongoingClasses.filter((it) => this.matches(it, 'ONGOING')); }
  completed(): LiveClass[] { return this.completedClasses.filter((it) => this.matches(it, 'COMPLETED')); }

  // open the instant class dialog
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

  submitInstant(): void {
    this.instantError = '';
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

    this.api.createInstantClass(payload).subscribe({
      next: (created) => {
        this.showInstantForm = false;
        this.router.navigate(['/live', created.id, 'teacher'], {
          queryParams: { autojoin: '1' },
        });
      },
      error: (err) => {
        console.error('instant create error', err);
        this.instantError = err?.error?.message || 'Unable to create class';
      }
    });
  }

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

  submitSchedule(): void {
    this.scheduleError = '';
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
        this.showScheduleForm = false;
        this.refresh();
        this.router.navigate(['/live/teacher']);
      },
      error: (err) => {
        console.error('schedule error', err);
        this.scheduleError = err?.error?.message ?? 'Unable to schedule class.';
      },
    });
  }

  startClass(item: LiveClass): void {
    this.api.startClass(item.id).subscribe((updated) => {
      this.router.navigate(['/live', updated.id, 'teacher']);
    });
  }

  joinClass(item: LiveClass): void {
    this.router.navigate(['/live', item.id, 'teacher']);
  }

  openQuizSection(item: LiveClass): void {
    this.router.navigate(['/live/teacher/quiz', item.id]);
  }

  endClass(item: LiveClass): void {
    this.api.endClass(item.id).subscribe(() => this.refresh());
  }

  logout(): void {
    this.session.clear();
    this.router.navigate(['/']);
  }

  private resolveTeacherId(): number {
    const idMatch = this.teachers.find((t) => t.id === this.teacherId);
    if (idMatch) return idMatch.id;
    const normalized = this.normalizeName(this.teacherName);
    const match = this.teachers.find((t) => this.normalizeName(t.name) === normalized);
    if (match) return match.id;
    if (this.teachers.length === 1) return this.teachers[0].id;
    if (this.teachers.length > 0) return this.teachers[0].id;
    return this.teacherId;
  }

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

  private normalizeName(value: string): string {
    return value.trim().toLowerCase().replace(/\s+/g, ' ');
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

}


