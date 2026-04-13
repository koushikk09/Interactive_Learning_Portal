import { CommonModule, DatePipe } from '@angular/common';
import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { ApiService } from '../../services/api.service';
import { LiveClass, LiveClassRecording } from '../../models/live-session.model';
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

  recordingsMap: Record<number, LiveClassRecording[]> = {};
  playerOpen  = false;
  playerUrl   = '';
  playerTitle = '';
  private playerObjectUrl = '';

  constructor(
    private readonly api:     ApiService,
    private readonly session: SessionService,
    private readonly router:  Router,
  ) {}

  ngOnInit(): void {
    const user = this.session.getSession();
    if (!user || (user.role as string).toLowerCase() !== 'student') { this.router.navigate(['/']); return; }
    this.studentName = user.userName;
    this.refresh();
  }

  refresh(): void {
    this.loading = true;
    this.api.getAllClasses().subscribe({
      next: (classes) => {
        this.classes = (classes ?? []).sort(
          (a, b) => new Date(b.scheduledTime).getTime() - new Date(a.scheduledTime).getTime()
        );
        this.loading = false;
      },
      error: () => (this.loading = false),
    });
  }

  normalizedStatus(item: LiveClass): 'UPCOMING' | 'ONGOING' | 'COMPLETED' {
    if (item.status === 'ONGOING' || item.isLive) return 'ONGOING';
    if (item.status === 'UPCOMING') return 'UPCOMING';
    return 'COMPLETED';
  }

  ongoing():   LiveClass[] { return this.classes.filter(it => this.normalizedStatus(it) === 'ONGOING');   }
  upcoming():  LiveClass[] { return this.classes.filter(it => this.normalizedStatus(it) === 'UPCOMING');  }
  completed(): LiveClass[] { return this.classes.filter(it => this.normalizedStatus(it) === 'COMPLETED'); }
  recorded():  LiveClass[] { return this.classes.filter(it => this.normalizedStatus(it) === 'COMPLETED'); }

  /**
   * Navigate to /live/:id/student — full-screen live room with role param.
   */
  joinClass(item: LiveClass): void {
    this.router.navigate(['/live', item.id, 'student']);
  }

  openRecording(item: LiveClass): void {
    const cached = this.recordingsMap[item.id];
    if (cached && cached.length > 0) { this.playRecording(item.title, cached[0]); return; }

    this.api.listRecordings(item.id).subscribe({
      next: (recordings) => {
        this.recordingsMap[item.id] = recordings;
        if (!recordings.length) { alert('No recordings available for this class yet.'); return; }
        this.playRecording(item.title, recordings[0]);
      },
      error: () => alert('Unable to load recordings.'),
    });
  }

  private playRecording(title: string, recording: LiveClassRecording): void {
    this.playerTitle = title;
    this.playerOpen  = true;

    const url = recording.downloadUrl.startsWith('http')
      ? recording.downloadUrl
      : `${environment.apiUrl}${recording.downloadUrl.startsWith('/') ? '' : '/'}${recording.downloadUrl}`;

    // Prefer blob playback to avoid CORS/range issues; fall back to direct URL.
    this.api.getRecordingBlob(recording.id).subscribe({
      next: (blob) => {
        if (this.playerObjectUrl) URL.revokeObjectURL(this.playerObjectUrl);
        this.playerObjectUrl = URL.createObjectURL(blob);
        this.playerUrl = this.playerObjectUrl;
      },
      error: () => {
        this.playerUrl = url;
      },
    });
  }

  closePlayer(): void {
    this.playerOpen = false;
    this.playerUrl = '';
    this.playerTitle = '';
    if (this.playerObjectUrl) {
      URL.revokeObjectURL(this.playerObjectUrl);
      this.playerObjectUrl = '';
    }
  }
  logout(): void { this.session.clear(); this.router.navigate(['/home']); }
}
