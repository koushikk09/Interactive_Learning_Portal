import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { forkJoin } from 'rxjs';
import { ApiService, LiveClass, LiveClassStatus } from '../../services/api.service';
import { SessionService } from '../../services/session.service';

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

  createInstant(): void {
    const payload: Partial<LiveClass> = {
      teacherId: this.teacherId,
      courseId: 1,
      subjectId: 1,
      title: `Instant Live Class - ${new Date().toLocaleString()}`,
      durationMinutes: 60,
      allowRecording: true,
    };
    this.api.createInstantClass(payload).subscribe((created) => {
      this.router.navigate(['/live', created.id, 'teacher']);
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
}


