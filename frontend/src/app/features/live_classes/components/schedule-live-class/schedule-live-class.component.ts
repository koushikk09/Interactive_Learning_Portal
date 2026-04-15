import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ApiService } from '../../services/api.service';
import { LiveClass } from '../../models/live-session.model';
import { SessionService } from '../../services/session.service';

@Component({
  selector: 'app-schedule-live-class',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './schedule-live-class.component.html',
  styleUrl: './schedule-live-class.component.css',
})
export class ScheduleLiveClassComponent implements OnInit {
  editingId: number | null = null;
  courseName = '';
  availableCourses: Array<{ id: number; title: string }> = [];
  loadingCourses = false;
  title = '';
  subTopic = '';
  durationMinutes = 60;
  date = '';
  time = '';
  allowRecording = false;
  teacherId = 0;
  error = '';
  courseNameLocked = false;

  constructor(
    private readonly api: ApiService,
    private readonly session: SessionService,
    private readonly route: ActivatedRoute,
    private readonly router: Router,
  ) {}

  async ngOnInit(): Promise<void> {
    const user = this.session.getSession();
    if (!user || user.role !== 'teacher') {
      this.router.navigate(['/']);
      return;
    }
    this.teacherId = user.userId;
    if (!this.teacherId || this.teacherId <= 0) {
      const fallbackId = Number(sessionStorage.getItem('teacherId') || sessionStorage.getItem('userId') || 0);
      if (Number.isFinite(fallbackId) && fallbackId > 0) {
        this.teacherId = fallbackId;
      }
    }

    await this.loadTeacherCourses();

    const idParam = Number(this.route.snapshot.paramMap.get('id') || 0);
    if (idParam > 0) {
      this.editingId = idParam;
      const existing = await firstValueFrom(this.api.getClassById(idParam));
      this.applyExistingClass(existing);
    } else {
      const prefilledCourseName = (this.route.snapshot.queryParamMap.get('courseName') || '').trim();
      if (prefilledCourseName) {
        this.courseName = prefilledCourseName;
        this.courseNameLocked = true;
      }
    }
  }

  submit(): void {
    this.error = '';
    const courseName = this.courseName.trim();
    if (!courseName) {
      this.error = 'Please enter Course Name.';
      return;
    }

    if (!this.title.trim() || !this.date || !this.time) {
      this.error = 'Please fill title, date and time.';
      return;
    }

    const scheduledTime = `${this.date}T${this.time}:00`;

    const payload: Partial<LiveClass> = {
      courseName,
      teacherId: this.teacherId,
      title: this.buildTitle(this.title, this.subTopic),
      durationMinutes: Number(this.durationMinutes),
      scheduledTime,
      allowRecording: this.allowRecording,
    };

    if (!payload.title) {
      this.error = 'Please enter a session title.';
      return;
    }

    const request$ = this.editingId
      ? this.api.updateClass(this.editingId, payload)
      : this.api.scheduleClass(payload);

    request$.subscribe({
      next: () => this.router.navigate(['/instructor/live-sessions']),
      error: (err) => (this.error = this.extractErrorMessage(err, this.editingId ? 'Unable to update class.' : 'Unable to schedule class.')),
    });
  }

  cancel(): void {
    this.router.navigate(['/instructor/live-sessions']);
  }

  private async loadTeacherCourses(): Promise<void> {
    if (!this.teacherId || this.teacherId <= 0) return;
    this.loadingCourses = true;
    try {
      const courses = await firstValueFrom(this.api.getTeacherCourses(this.teacherId));
      this.availableCourses = (courses ?? []).filter(course => !!course?.title?.trim());
    } catch {
      this.availableCourses = [];
    } finally {
      this.loadingCourses = false;
    }
  }

  private applyExistingClass(existing: LiveClass): void {
    const { mainTitle, subTopic } = this.splitTitle(existing.title || '');
    this.courseName = (existing.courseName || '').trim();
    this.title = mainTitle;
    this.subTopic = subTopic;
    this.durationMinutes = existing.durationMinutes || 60;
    this.allowRecording = !!existing.allowRecording;

    const when = existing.scheduledTime ? new Date(existing.scheduledTime) : null;
    if (when && !Number.isNaN(when.getTime())) {
      this.date = this.formatLocalDate(when);
      this.time = this.formatLocalTime(when);
    }
  }

  private formatLocalDate(date: Date): string {
    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');
    return `${year}-${month}-${day}`;
  }

  private formatLocalTime(date: Date): string {
    const hours = String(date.getHours()).padStart(2, '0');
    const minutes = String(date.getMinutes()).padStart(2, '0');
    return `${hours}:${minutes}`;
  }

  private buildTitle(title: string, subTopic: string): string {
    const main = title.trim();
    const topic = subTopic.trim();
    if (!main && !topic) return '';
    if (!topic) return main;
    if (!main) return topic;
    return `${main} - ${topic}`;
  }

  private splitTitle(value: string): { mainTitle: string; subTopic: string } {
    const parts = value.split(' - ');
    if (parts.length < 2) {
      return { mainTitle: value, subTopic: '' };
    }
    return {
      mainTitle: parts[0].trim(),
      subTopic: parts.slice(1).join(' - ').trim(),
    };
  }

  private extractErrorMessage(err: any, fallback: string): string {
    const error = err?.error;
    if (typeof error === 'string' && error.trim()) {
      return error;
    }
    if (error?.message) {
      return error.message;
    }
    if (error?.detail) {
      return error.detail;
    }
    if (error?.error) {
      return error.error;
    }
    if (err?.message) {
      return err.message;
    }
    return fallback;
  }
}
