import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService, LiveClass, LiveClassStatus, LookupItem } from '../../services/api.service';
import { SessionService } from '../../services/session.service';
import { SubjectApi } from '../../../doubt-clarification/shared/services/subject-api';
import { Subject } from '../../../doubt-clarification/student/models/subject';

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

  // instant class modal state
  showInstantForm = false;
  subjects: Subject[] = [];
  instantTitle = '';
  instantSubjectId: number | null = null;
  instantTopic = '';
  instantError = '';

  constructor(
    private readonly api: ApiService,
    private readonly session: SessionService,
    private readonly router: Router,
    private readonly subjectApi: SubjectApi,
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
        const mappedId = this.resolveTeacherId();
        if (mappedId > 0) {
          this.teacherId = mappedId;
          this.refresh();
        }
      },
      error: () => (this.teachers = []),
    });

    // load available subjects for instant session
    this.subjectApi.getAllSubjects().subscribe({
      next: s => (this.subjects = s),
      error: () => console.warn('unable to load subjects')
    });
  }

  refresh(): void {
    this.loading = true;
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
    return (classes ?? [])
      .filter((item) => item.teacherId === this.teacherId)
      .sort((a, b) => new Date(b.scheduledTime).getTime() - new Date(a.scheduledTime).getTime());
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
    this.instantSubjectId = null;
    this.instantTopic = '';
    this.instantError = '';
    this.showInstantForm = true;
  }

  submitInstant(): void {
    this.instantError = '';
    if (!this.instantTitle.trim() || !this.instantSubjectId) {
      this.instantError = 'Title & subject required';
      return;
    }
    const subj = this.subjects.find((s) => s.id === this.instantSubjectId);
    if (!subj) {
      this.instantError = 'Invalid subject selected';
      return;
    }

    const payload: Partial<LiveClass> = {
      teacherId: this.resolveTeacherId(),
      courseId: 1,
      subjectId: subj.id,
      title: this.instantTitle.trim(),
      durationMinutes: 60,
      allowRecording: true,
      meetingLink: this.instantTopic.trim() || undefined,
    };

    this.api.createInstantClass(payload).subscribe({
      next: (created) => {
        this.showInstantForm = false;
        this.router.navigate(['/live', created.id, 'teacher']);
      },
      error: (err) => {
        console.error('instant create error', err);
        this.instantError = err?.error?.message || 'Unable to create class';
      }
    });
  }

  openSchedule(): void {
    this.router.navigate(['/live/teacher/schedule']);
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
    const normalized = this.teacherName.trim().toLowerCase();
    const match = this.teachers.find((t) => t.name.trim().toLowerCase() === normalized);
    return match?.id ?? this.teacherId;
  }
}


