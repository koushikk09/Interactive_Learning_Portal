import { CommonModule } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { NgIconComponent, provideIcons } from '@ng-icons/core';
import { heroXMark, heroCalendarDays } from '@ng-icons/heroicons/outline';
import { ApiService } from '../../services/api.service';
import { SessionService } from '../../services/session.service';

@Component({
  selector: 'app-schedule-live-class',
  standalone: true,
  imports: [CommonModule, FormsModule, NgIconComponent],
  templateUrl: './schedule-live-class.component.html',
  styleUrls: ['./schedule-live-class.component.css'],
  providers: [provideIcons({ heroXMark, heroCalendarDays })],
})
export class ScheduleLiveClassComponent implements OnInit {
  courseId = 1;
  subjectId = 1;
  title = '';
  description = '';
  durationMinutes = 60;
  date = '';
  time = '';
  teacherId = 0;
  error = '';

  constructor(
    private readonly api: ApiService,
    private readonly session: SessionService,
    private readonly router: Router,
  ) {}

  ngOnInit(): void {
    const user = this.session.getSession();
    if (!user || user.role !== 'teacher') {
      this.router.navigate(['/']);
      return;
    }
    this.teacherId = user.userId;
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

    this.api.scheduleClass({
      teacherId: this.teacherId,
      courseId: Number(this.courseId),
      subjectId: Number(this.subjectId),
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
}


