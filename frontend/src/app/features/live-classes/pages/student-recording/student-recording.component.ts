/**
 * Author: Renikunta Shivani
 * Description: Shows the student recording player and recording details for a completed live class.
 */
import { CommonModule } from '@angular/common';
import { Component, ElementRef, OnInit, ViewChild } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { catchError, of } from 'rxjs';
import { ArrowLeft, LucideAngularModule, Monitor, Play, SkipBack, SkipForward, Volume2, Maximize2, Pause } from 'lucide-angular';
import { AuthService } from '../../services/auth.service';
import { AuthService as AppAuth } from '../../../authentication/auth.service';
import { LiveClass, LiveSessionService } from '../../services/live-session.service';

@Component({
  selector: 'app-student-recording',
  standalone: true,
  imports: [CommonModule, LucideAngularModule],
  templateUrl: './student-recording.component.html',
  styleUrls: ['./student-recording.component.css'],
})
export class StudentRecordingComponent implements OnInit {
  // Icon references used by the recording player toolbar and navigation.
  readonly BackIcon = ArrowLeft;
  readonly PlaceholderIcon = Monitor;
  readonly ControlPlayIcon = Play;
  readonly ControlPauseIcon = Pause;
  readonly ControlPrevIcon = SkipBack;
  readonly ControlNextIcon = SkipForward;
  readonly ControlVolumeIcon = Volume2;
  readonly ControlFullIcon = Maximize2;

  classId = 0;
  loading = true;
  recordingLoading = false;
  error = '';
  classInfo?: LiveClass;
  teacherName = '';
  sessionDate: Date | null = null;
  recordingUrl = '';
  isPlaying = false;
  currentTime = 0;
  duration = 0;
  isMuted = false;

  @ViewChild('videoPlayer') videoPlayer?: ElementRef<HTMLVideoElement>;
  @ViewChild('videoWrapper') videoWrapper?: ElementRef<HTMLElement>;

  private titleOverride = '';
  private durationOverride: number | null = null;

  /**
   * Purpose: Creates the recording screen component with the services needed for auth, data loading, and navigation.
   * Inputs: api - Live class API service, session - Live session auth service, appAuth - Main auth service, router - Angular router, route - Current route.
   * Output: Does not return a value.
   */
  constructor(
    private readonly api: LiveSessionService,
    private readonly session: AuthService,
    private readonly appAuth: AppAuth,
    private readonly router: Router,
    private readonly route: ActivatedRoute,
  ) {}

  /**
   * Purpose: Validates the student session, reads route state, and loads recording details.
   * Inputs: None.
   * Output: Does not return a value.
   */
  ngOnInit(): void {
    const user = this.session.getSession();
    if (!user || user.role !== 'student') {
      const rawRole = this.appAuth.getUserRole() ?? sessionStorage.getItem('role');
      const role = (rawRole || '').toUpperCase();
      const rawUserId = this.appAuth.getUserId() ?? Number(sessionStorage.getItem('userId'));
      const validUserId = Number.isFinite(Number(rawUserId)) && Number(rawUserId) > 0 ? Number(rawUserId) : null;

      if (role === 'STUDENT') {
        if (!validUserId) {
          this.router.navigate(['/login']);
          return;
        }
        this.session.setSession({
          role: 'student',
          userId: validUserId,
          userName: this.session.getSession()?.userName?.trim() || '',
        });
      } else {
        this.router.navigate(['/login']);
        return;
      }
    }

    this.classId = Number(this.route.snapshot.paramMap.get('classId') || 0);
    // Guard against an invalid class id before any recording request is made.
    if (!Number.isFinite(this.classId) || this.classId <= 0) {
      this.error = 'Invalid session id.';
      this.loading = false;
      return;
    }

    const state: any = history.state ?? {};
    if (state?.title) this.titleOverride = String(state.title);
    if (state?.scheduledTime) this.sessionDate = this.toDate(state.scheduledTime);
    if (Number.isFinite(Number(state?.durationMinutes))) {
      this.durationOverride = Number(state.durationMinutes);
    }
    if (state?.recordingUrl) {
      this.recordingUrl = this.resolveRecordingUrl(state.recordingUrl);
    }
    if (Number.isFinite(Number(state?.teacherId))) {
      this.loadTeacherName(Number(state.teacherId));
    }

    this.loadClass();
  }

  /**
   * Purpose: Returns the student to the live sessions listing page.
   * Inputs: None.
   * Output: Does not return a value.
   */
  backToSessions(): void {
    this.router.navigate(['/student', 'live-sessions']);
  }

  /**
   * Purpose: Resolves the page title shown above the recording player.
   * Inputs: None.
   * Output: Returns the best available recording title.
   */
  titleLabel(): string {
    const title = (this.titleOverride || this.classInfo?.title || '').trim();
    return title || 'Session Recording';
  }

  /**
   * Purpose: Resolves the teacher name shown in the session details card.
   * Inputs: None.
   * Output: Returns the teacher label text.
   */
  teacherLabel(): string {
    if (this.teacherName) return this.teacherName;
    const id = Number(this.classInfo?.teacherId);
    if (Number.isFinite(id) && id > 0) return `Teacher ${id}`;
    return '--';
  }

  /**
   * Purpose: Formats the session duration for the recording details card.
   * Inputs: None.
   * Output: Returns a readable duration label.
   */
  durationLabel(): string {
    const total = Number(
      this.durationOverride
        ?? this.classInfo?.recordingDurationMinutes
        ?? this.classInfo?.durationMinutes
        ?? 0,
    );
    if (!Number.isFinite(total) || total <= 0) return '--';
    const hours = Math.floor(total / 60);
    const minutes = total % 60;
    if (hours > 0 && minutes > 0) return `${hours}h ${minutes}m`;
    if (hours > 0) return `${hours}h`;
    return `${minutes}m`;
  }

  /**
   * Purpose: Handles the play and pause button in the recording player.
   * Inputs: None.
   * Output: Does not return a value.
   */
  togglePlay(): void {
    const video = this.videoPlayer?.nativeElement;
    if (!video) return;
    if (video.paused) {
      void video.play();
    } else {
      video.pause();
    }
  }

  /**
   * Purpose: Skips the video forward or backward from the custom player controls.
   * Inputs: seconds - Number of seconds to move the playback position.
   * Output: Does not return a value.
   */
  skip(seconds: number): void {
    const video = this.videoPlayer?.nativeElement;
    if (!video || !Number.isFinite(video.duration)) return;
    const next = Math.min(video.duration, Math.max(0, video.currentTime + seconds));
    video.currentTime = next;
  }

  /**
   * Purpose: Moves playback when the student clicks on the custom progress bar.
   * Inputs: event - Mouse event from the progress bar.
   * Output: Does not return a value.
   */
  seekTo(event: MouseEvent): void {
    const video = this.videoPlayer?.nativeElement;
    if (!video || !Number.isFinite(video.duration) || video.duration <= 0) return;
    const target = event.currentTarget as HTMLElement;
    const rect = target.getBoundingClientRect();
    const percent = Math.min(1, Math.max(0, (event.clientX - rect.left) / rect.width));
    video.currentTime = percent * video.duration;
  }

  /**
   * Purpose: Toggles mute state from the recording player control bar.
   * Inputs: None.
   * Output: Does not return a value.
   */
  toggleMute(): void {
    const video = this.videoPlayer?.nativeElement;
    if (!video) return;
    video.muted = !video.muted;
    this.isMuted = video.muted;
  }

  /**
   * Purpose: Opens or closes browser fullscreen mode for the recording player.
   * Inputs: None.
   * Output: Does not return a value.
   */
  toggleFullscreen(): void {
    const el = this.videoWrapper?.nativeElement ?? this.videoPlayer?.nativeElement;
    if (!el) return;
    if (document.fullscreenElement) {
      void document.exitFullscreen();
    } else if (el.requestFullscreen) {
      void el.requestFullscreen();
    }
  }

  /**
   * Purpose: Updates the initial duration and current time when video metadata loads.
   * Inputs: None.
   * Output: Does not return a value.
   */
  onLoadedMetadata(): void {
    const video = this.videoPlayer?.nativeElement;
    if (!video) return;
    this.duration = Number.isFinite(video.duration) ? video.duration : 0;
    this.currentTime = Number.isFinite(video.currentTime) ? video.currentTime : 0;
  }

  /**
   * Purpose: Keeps the custom player time values in sync while the video plays.
   * Inputs: None.
   * Output: Does not return a value.
   */
  onTimeUpdate(): void {
    const video = this.videoPlayer?.nativeElement;
    if (!video) return;
    this.currentTime = Number.isFinite(video.currentTime) ? video.currentTime : 0;
    if (Number.isFinite(video.duration)) {
      this.duration = video.duration;
    }
  }

  /**
   * Purpose: Marks the player state as playing.
   * Inputs: None.
   * Output: Does not return a value.
   */
  onPlay(): void { this.isPlaying = true; }
  /**
   * Purpose: Marks the player state as paused.
   * Inputs: None.
   * Output: Does not return a value.
   */
  onPause(): void { this.isPlaying = false; }
  /**
   * Purpose: Marks the player state as stopped after the video finishes.
   * Inputs: None.
   * Output: Does not return a value.
   */
  onEnded(): void { this.isPlaying = false; }

  /**
   * Purpose: Calculates the progress bar width for the custom player UI.
   * Inputs: None.
   * Output: Returns the playback percentage between 0 and 100.
   */
  progressPercent(): number {
    if (!Number.isFinite(this.duration) || this.duration <= 0) return 0;
    return Math.min(100, Math.max(0, (this.currentTime / this.duration) * 100));
  }

  /**
   * Purpose: Formats a playback time value for the custom player.
   * Inputs: value - Time in seconds.
   * Output: Returns a readable time label or a placeholder.
   */
  formatTime(value: number): string {
    if (!Number.isFinite(value) || value < 0) return '--:--';
    const total = Math.floor(value);
    const hours = Math.floor(total / 3600);
    const minutes = Math.floor((total % 3600) / 60);
    const seconds = total % 60;
    if (hours > 0) {
      return `${hours}:${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`;
    }
    return `${minutes}:${String(seconds).padStart(2, '0')}`;
  }

  /**
   * Purpose: Loads class details first and then falls back to recording lookup when needed.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private loadClass(): void {
    this.loading = true;
    this.api.getClassById(this.classId).pipe(catchError(() => of(null))).subscribe({
      next: (info) => {
        if (info) {
          this.classInfo = info;
          if (!this.titleOverride && info.title) this.titleOverride = info.title;
          if (!this.sessionDate) this.sessionDate = this.toDate(info.scheduledTime);
          if (!this.durationOverride && Number.isFinite(Number(info.durationMinutes))) {
            this.durationOverride = Number(info.durationMinutes);
          }
          if (!this.teacherName && Number(info.teacherId) > 0) {
            this.loadTeacherName(Number(info.teacherId));
          }
          if (!this.recordingUrl && info.recordingUrl) {
            this.recordingUrl = this.resolveRecordingUrl(info.recordingUrl);
          }
        }
        this.loading = false;
        if (!this.recordingUrl) {
          this.loadRecordings();
        }
      },
      error: () => {
        this.error = 'Unable to load recording details.';
        this.loading = false;
        if (!this.recordingUrl) {
          this.loadRecordings();
        }
      },
    });
  }

  /**
   * Purpose: Resolves and stores the teacher name for the details card.
   * Inputs: teacherId - Teacher id to look up.
   * Output: Does not return a value.
   */
  private loadTeacherName(teacherId: number): void {
    if (!Number.isFinite(teacherId) || teacherId <= 0 || this.teacherName) return;
    this.api.getLiveClassLookups({ teacherIds: [teacherId] }, 'student').subscribe({
      next: (lookups) => {
        const match = (lookups.teachers ?? []).find((t) => t.id === teacherId);
        this.teacherName = match?.name ?? `Teacher ${teacherId}`;
      },
      error: () => {
        if (!this.teacherName) this.teacherName = `Teacher ${teacherId}`;
      },
    });
  }

  /**
   * Purpose: Loads saved recordings when the class record itself does not include a recording url.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private loadRecordings(): void {
    if (this.recordingLoading) return;
    this.recordingLoading = true;
    this.api.listRecordings(this.classId).pipe(catchError(() => of([]))).subscribe({
      next: (items) => {
        const first = (items ?? [])[0];
        if (first?.downloadUrl) {
          this.recordingUrl = this.resolveRecordingUrl(first.downloadUrl);
        }
        this.recordingLoading = false;
      },
      error: () => {
        this.recordingLoading = false;
      },
    });
  }

  /**
   * Purpose: Converts relative recording urls into full backend urls for the video player.
   * Inputs: url - Raw recording url from state or API.
   * Output: Returns a usable video url string.
   */
  private resolveRecordingUrl(url: string): string {
    if (!url) return '';
    if (/^https?:\/\//i.test(url)) return url;
    try {
      const origin = new URL(this.api.getApiBaseUrl()).origin;
      return `${origin}${url.startsWith('/') ? '' : '/'}${url}`;
    } catch {
      return `http://localhost:8080${url.startsWith('/') ? '' : '/'}${url}`;
    }
  }

  /**
   * Purpose: Converts different backend date shapes into a real JavaScript Date object.
   * Inputs: value - Raw date value from state or API responses.
   * Output: Returns a Date object or null when the value is invalid.
   */
  private toDate(value: any): Date | null {
    if (!value) return null;
    if (value instanceof Date) return Number.isNaN(value.getTime()) ? null : value;
    if (typeof value === 'number' || typeof value === 'string') {
      const parsed = new Date(value);
      return Number.isNaN(parsed.getTime()) ? null : parsed;
    }
    if (Array.isArray(value)) {
      const [y, m, d, h = 0, min = 0, s = 0] = value;
      if (!Number.isFinite(y) || !Number.isFinite(m) || !Number.isFinite(d)) return null;
      return new Date(y, m - 1, d, h ?? 0, min ?? 0, s ?? 0);
    }
    if (typeof value === 'object') {
      const y = value.year ?? value.yearValue;
      const m = value.monthValue ?? value.month;
      const d = value.dayOfMonth ?? value.day;
      const h = value.hour ?? 0;
      const min = value.minute ?? value.minutes ?? 0;
      const s = value.second ?? 0;
      if (!Number.isFinite(y) || !Number.isFinite(m) || !Number.isFinite(d)) return null;
      return new Date(y, m - 1, d, h ?? 0, min ?? 0, s ?? 0);
    }
    return null;
  }
}
