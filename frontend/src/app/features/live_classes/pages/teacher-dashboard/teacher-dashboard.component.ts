import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { LiveClass, LiveClassStatus } from '../../models/live-session.model';
import { SessionService } from '../../services/session.service';

@Component({
  selector: 'app-teacher-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule, DatePipe],
  templateUrl: './teacher-dashboard.component.html',
  styleUrl: './teacher-dashboard.component.css',
})
export class TeacherDashboardComponent implements OnInit {
  teacherId = 0;
  teacherName = 'Teacher';
  classes: LiveClass[] = [];
  searchText = '';
  statusFilter = '';
  loading = false;
  instantModalOpen = false;
  instantTitle = '';
  instantSubTopic = '';
  instantDurationMinutes = 60;
  instantAllowRecording = true;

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
    this.teacherName = user.userName;
    this.refresh();
  }

  refresh(): void {
    this.loading = true;
    this.api.getAllClasses().subscribe({
      next: (classes) => {
        this.classes = (classes ?? [])
          .filter((item) => item.teacherId === this.teacherId)
          .sort((a, b) => new Date(b.scheduledTime).getTime() - new Date(a.scheduledTime).getTime());
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  normalizedStatus(item: LiveClass): LiveClassStatus {
    if (item.status === 'ONGOING' || item.isLive) return 'ONGOING';
    if (item.status === 'SCHEDULED') return 'UPCOMING';
    return item.status;
  }

  matches(item: LiveClass, status: LiveClassStatus): boolean {
    const q = this.searchText.trim().toLowerCase();
    const byText = !q || item.title.toLowerCase().includes(q);
    const byStatus = this.normalizedStatus(item) === status;
    const byFilter = !this.statusFilter || this.normalizedStatus(item) === (this.statusFilter as LiveClassStatus);
    return byText && byStatus && byFilter;
  }

  upcoming(): LiveClass[] { return this.classes.filter((it) => this.matches(it, 'UPCOMING')); }
  ongoing(): LiveClass[] { return this.classes.filter((it) => this.matches(it, 'ONGOING')); }
  completed(): LiveClass[] { return this.classes.filter((it) => this.matches(it, 'COMPLETED')); }

  openInstantModal(): void {
    this.instantModalOpen = true;
    this.instantTitle = '';
    this.instantSubTopic = '';
    this.instantDurationMinutes = 60;
    this.instantAllowRecording = true;
  }

  closeInstantModal(): void {
    this.instantModalOpen = false;
  }

  submitInstantClass(): void {
    const payload: Partial<LiveClass> = {
      teacherId: this.teacherId,
      title: this.buildTitle(this.instantTitle, this.instantSubTopic),
      durationMinutes: Number(this.instantDurationMinutes) || 60,
      allowRecording: this.instantAllowRecording,
    };
    if (!payload.title) {
      alert('Please enter a session title.');
      return;
    }
    this.api.createInstantClass(payload).subscribe({
      next: (created) => {
        this.instantModalOpen = false;
        this.router.navigate(['/instructor/live-sessions/live-room', created.id]);
      },
      error: (err) => {
        alert(this.extractErrorMessage(err, 'Unable to create instant class.'));
      },
    });
  }

  openSchedule(): void {
    this.router.navigate(['/instructor/live-sessions/schedule']);
  }

  editClass(item: LiveClass): void {
    this.router.navigate(['/instructor/live-sessions/schedule', item.id]);
  }

  deleteClass(item: LiveClass): void {
    if (!confirm(`Delete "${item.title}"?`)) return;
    this.api.deleteClass(item.id).subscribe({
      next: () => this.refresh(),
      error: (err) => alert(err?.error?.message || 'Unable to delete class.'),
    });
  }

  startClass(item: LiveClass): void {
    this.api.startClass(item.id).subscribe({
      next: (updated) => {
        this.router.navigate(['/instructor/live-sessions/live-room', updated.id]);
      },
      error: (err) => alert(err?.error?.message || 'Unable to start class.'),
    });
  }

  joinClass(item: LiveClass): void {
    this.router.navigate(['/instructor/live-sessions/live-room', item.id]);
  }

  endClass(item: LiveClass): void {
    this.api.endClass(item.id).subscribe({
      next: () => this.refresh(),
      error: (err) => alert(err?.error?.message || 'Unable to end class.'),
    });
  }

  logout(): void {
    this.session.clear();
    this.router.navigate(['/home']);
  }

  private buildTitle(title: string, subTopic: string): string {
    const main = title.trim();
    const topic = subTopic.trim();
    if (!main && !topic) return '';
    if (!topic) return main;
    if (!main) return topic;
    return `${main} - ${topic}`;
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
