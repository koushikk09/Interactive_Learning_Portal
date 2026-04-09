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
  instantSubjectName = '';
  instantTopic = '';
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
    if (!this.teacherId || this.teacherId <= 0) {
      const fallbackId = Number(sessionStorage.getItem('teacherId') || sessionStorage.getItem('userId') || 0);
      if (Number.isFinite(fallbackId) && fallbackId > 0) {
        this.teacherId = fallbackId;
      }
    }
    this.refresh();
  }

  refresh(): void {
    this.loading = true;
    this.api.getAllClasses().subscribe({
      next: (classes) => {
        const all = classes ?? [];
        const filtered = this.teacherId > 0
          ? all.filter((item) => item.teacherId === this.teacherId)
          : all;
        this.classes = filtered
          .sort((a, b) => new Date(b.scheduledTime).getTime() - new Date(a.scheduledTime).getTime());
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  normalizedStatus(item: LiveClass): LiveClassStatus {
    if (item.status === 'ONGOING' || item.isLive) return 'ONGOING';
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
    this.instantSubjectName = '';
    this.instantTopic = '';
    this.instantDurationMinutes = 60;
    this.instantAllowRecording = true;
  }

  closeInstantModal(): void {
    this.instantModalOpen = false;
  }

  submitInstantClass(): void {
    const payload: Partial<LiveClass> = {
      teacherId: this.teacherId,
      title: this.instantTitle.trim(),
      subjectName: this.instantSubjectName.trim(),
      topic: this.instantTopic.trim(),
      durationMinutes: Number(this.instantDurationMinutes) || 60,
      allowRecording: this.instantAllowRecording,
    };
    if (!payload.title) {
      alert('Please enter a session title.');
      return;
    }
    if (!payload.subjectName) {
      alert('Please enter a subject.');
      return;
    }
    this.api.createInstantClass(payload).subscribe({
      next: (created) => {
        this.instantModalOpen = false;
        this.router.navigate(['/live', created.id, 'teacher']);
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
        this.router.navigate(['/live', updated.id, 'teacher']);
      },
      error: (err) => alert(err?.error?.message || 'Unable to start class.'),
    });
  }

  joinClass(item: LiveClass): void {
    const alreadyLive = item.status === 'ONGOING' || !!item.isLive;
    if (alreadyLive) {
      this.router.navigate(['/live', item.id, 'teacher']);
      return;
    }
    this.api.startClass(item.id).subscribe({
      next: (updated) => {
        this.router.navigate(['/live', updated.id, 'teacher']);
      },
      error: (err) => alert(err?.error?.message || 'Unable to start class.'),
    });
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
