import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { LiveClass } from '../../models/live-session.model';
import { SessionService } from '../../services/session.service';
import { environment } from '../../../../../environments/environment';

@Component({
  selector: 'app-student-dashboard',
  standalone: true,
  imports: [CommonModule, DatePipe],
  templateUrl: './student-dashboard.component.html',
  styleUrl: './student-dashboard.component.css',
})
export class StudentDashboardComponent implements OnInit {
  studentName = 'Student';
  classes: LiveClass[] = [];
  loading = false;

  playerOpen = false;
  playerUrl = '';
  playerTitle = '';

  constructor(
    private readonly api: ApiService,
    private readonly session: SessionService,
    private readonly router: Router,
  ) {}

  ngOnInit(): void {
    const user = this.session.getSession();
    if (!user || user.role !== 'student') {
      this.router.navigate(['/']);
      return;
    }

    this.studentName = user.userName;
    this.refresh();
  }

  refresh(): void {
    this.loading = true;
    this.api.getAllClasses().subscribe({
      next: (classes) => {
        this.classes = (classes ?? []).sort(
          (a, b) => new Date(b.scheduledTime).getTime() - new Date(a.scheduledTime).getTime(),
        );
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  normalizedStatus(item: LiveClass): 'UPCOMING' | 'ONGOING' | 'COMPLETED' {
    if (item.status === 'ONGOING' || item.isLive) return 'ONGOING';
    if (item.status === 'UPCOMING' || item.status === 'SCHEDULED') return 'UPCOMING';
    return 'COMPLETED';
  }

  ongoing(): LiveClass[] { return this.classes.filter((it) => this.normalizedStatus(it) === 'ONGOING'); }
  upcoming(): LiveClass[] { return this.classes.filter((it) => this.normalizedStatus(it) === 'UPCOMING'); }
  completed(): LiveClass[] { return this.classes.filter((it) => this.normalizedStatus(it) === 'COMPLETED'); }
  recorded(): LiveClass[] { return this.classes.filter((it) => !!it.recordingUrl); }

  joinClass(item: LiveClass): void {
    this.router.navigate(['/student/live-sessions/live-room', item.id]);
  }

  openRecording(item: LiveClass): void {
    if (!item.recordingUrl) return;
    const normalizedPath = item.recordingUrl.startsWith('/') ? item.recordingUrl : `/${item.recordingUrl}`;
    this.playerUrl = item.recordingUrl.startsWith('http')
      ? item.recordingUrl
      : `${environment.apiUrl}${normalizedPath}`;
    this.playerTitle = item.title;
    this.playerOpen = true;
  }

  closePlayer(): void {
    this.playerOpen = false;
    this.playerUrl = '';
    this.playerTitle = '';
  }

  logout(): void {
    this.session.clear();
    this.router.navigate(['/home']);
  }
}
