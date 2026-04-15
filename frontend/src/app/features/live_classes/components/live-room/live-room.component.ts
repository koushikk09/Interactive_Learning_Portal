import { CommonModule, isPlatformBrowser } from '@angular/common';

import {
  ChangeDetectorRef,
  Component,
  ElementRef,
  NgZone,
  OnDestroy,
  OnInit,
  PLATFORM_ID,
  ViewChild,
  inject,
} from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ApiService } from '../../services/api.service';
import { LiveClass, Poll, ZegoConfigResponse } from '../../models/live-session.model';
import { SessionService } from '../../services/session.service';
import { environment } from '../../../../../environments/environment';

type SessionPhase = 'CREATED' | 'LOBBY' | 'LIVE' | 'ENDED';

interface Participant { socketId?: string; userID: string; userName: string; host: boolean; }
interface ChatItem { id: string; userName: string; text: string; }
interface ReactionItem { at: string; userName: string; emoji: string; }

@Component({
  selector: 'app-live-room',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './live-room.component.html',
  styleUrl: './live-room.component.css',
})
export class LiveRoomComponent implements OnInit, OnDestroy {
  @ViewChild('localVideo') localVideo?: ElementRef<HTMLVideoElement>;
  @ViewChild('remoteVideo') remoteVideo?: ElementRef<HTMLVideoElement>;
  @ViewChild('cameraAudio') cameraAudio?: ElementRef<HTMLAudioElement>;

  liveClass?: LiveClass;
  loadingRoom = true;
  roomError = '';
  roomNotice = '';
  recordingStatus = '';
  isTeacher = false;
  joined = false;
  sessionPhase: SessionPhase = 'CREATED';
  displayName = '';
  roomId = '';
  participants: Participant[] = [];
  micOn = false;
  cameraOn = false;
  screenSharing = false;
  recording = false;

  private recorder?: MediaRecorder;
  private recordingChunks: Blob[] = [];
  private recordingStarted = 0;

  sidebarTab: 'chat' | 'students' | 'polls' = 'chat';
  polls: Poll[] = [];
  question = '';
  optionOne = '';
  optionTwo = '';
  optionThree = '';
  pollError = '';
  chatMessages: ChatItem[] = [];
  chatInput = '';
  reactionFeed: ReactionItem[] = [];
  emojiOptions = ['👍', '👏', '❤️', '🎉', '🔥', '💡'];

  private readonly platformId = inject(PLATFORM_ID);
  private readonly isBrowser = isPlatformBrowser(this.platformId);
  private classId = 0;
  private currentUserId = 0;
  private liveStartedAt = 0;

  // ── Zego ─────────────────────────────────────────────────────────────────
  private zegoEngine?: any;
  private zegoEnginePromise?: Promise<any>;
  private zegoConfig?: ZegoConfigResponse;
  private zegoConfigPromise?: Promise<ZegoConfigResponse>;
  private isZegoLoggedIn = false;
  private zegoLoginPromise?: Promise<void>;
  private lastZegoError = '';

  // Stream IDs used for publishing
  private zegoCameraStreamId = '';
  private zegoScreenStreamId = '';

  // Track all remote stream IDs we've subscribed to
  private zegoRemoteStreamIds = new Set<string>();

  // Zego MediaStreams
  private localCameraStream?: MediaStream;   // teacher camera+mic (via Zego)
  private localScreenStream?: MediaStream;   // teacher screen share (via Zego)

  // Remote streams received by students
  private remoteVideoStream?: MediaStream;   // teacher camera feed
  private remoteScreenStream?: MediaStream;  // teacher screen feed
  private remoteAudioStream?: MediaStream;   // audio clone for <audio> element

  private zegoCatchUpHandle?: number;
  private zegoCatchUpAttempts = 0;
  private audioPrimed = false;
  private readonly primeOnce = () => { void this.primeAudioContext(); };

  // ── WebSocket ─────────────────────────────────────────────────────────────
  private socket?: WebSocket;
  private socketId = '';
  private teacherSocketId = '';
  private socketUrl = '';
  private autoJoinSent = false;
  private autoBroadcastTriggered = false;
  private broadcastInFlight = false;
  private pendingSignals: { event: string; payload: any }[] = [];
  private socketReconnectHandle?: number;
  private socketReconnectAttempts = 0;
  private liveClockHandle?: number;
  private zegoStorageShimInstalled = false;
  private zegoStorageOriginals?: {
    setItem: (this: Storage, key: string, value: string) => void;
    getItem: (this: Storage, key: string) => string | null;
    removeItem: (this: Storage, key: string) => void;
    clear: (this: Storage) => void;
  };
  private readonly zegoStoragePrefixes = [
    'z_',
    'setting_online_',
    'zego_',
  ];

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly api: ApiService,
    private readonly session: SessionService,
    private readonly ngZone: NgZone,
    private readonly cdr: ChangeDetectorRef,
  ) {}

  // ══════════════════════════════════════════════════════════════════════════
  // LIFECYCLE
  // ══════════════════════════════════════════════════════════════════════════

  ngOnInit(): void {
    const user = this.session.getSession();
    if (!user) { this.router.navigate(['/']); return; }

    this.classId = Number(this.route.snapshot.paramMap.get('id') || 0);
    const routeRole = (this.route.snapshot.paramMap.get('role') || '').toLowerCase();
    if (routeRole === 'teacher' || routeRole === 'instructor') {
      this.isTeacher = true;
    } else if (routeRole === 'student') {
      this.isTeacher = false;
    } else {
      this.isTeacher = (user.role || '').toLowerCase() === 'teacher';
    }
    this.displayName = user.userName?.trim() || (this.isTeacher ? 'Teacher' : 'Student');
    this.currentUserId = user.userId;

    if (!this.currentUserId || this.currentUserId <= 0) {
      const fb = Number(
        sessionStorage.getItem(this.isTeacher ? 'teacherId' : 'studentId')
        || sessionStorage.getItem('userId') || 0,
      );
      if (fb > 0) this.currentUserId = fb;
    }

    this.api.getClassById(this.classId).subscribe({
      next: (cls) => {
        this.liveClass = cls;
        const teacherId = Number(cls?.teacherId || 0);
        // If session storage is stale/missing, align IDs with the role and class data.
        if (this.isTeacher && teacherId > 0 && this.currentUserId !== teacherId) {
          this.currentUserId = teacherId;
        } else if (!this.isTeacher && teacherId > 0 && this.currentUserId === teacherId) {
          const studentId = Number(sessionStorage.getItem('studentId') || 0);
          if (studentId > 0 && studentId !== teacherId) this.currentUserId = studentId;
        }
        this.roomId = (cls.meetingLink || `class-${cls.id}`).trim();
        this.sessionPhase = (cls.status === 'ONGOING' || !!cls.isLive) ? 'LIVE' : 'LOBBY';
        this.loadingRoom = false;
        this.autoBroadcastTriggered = false;
        this.installZegoSessionStorageShim();
        this.refreshPolls();

        if (this.isBrowser) {
          window.addEventListener('pointerdown', this.primeOnce, { once: true });
          window.addEventListener('keydown', this.primeOnce, { once: true });
          this.connectSocket();
          this.liveClockHandle = window.setInterval(() => {
            if (this.sessionPhase === 'LIVE') this.cdr.detectChanges();
          }, 1000);
        }

        this.tryAutoJoinRoom();
      },
      error: () => {
        this.loadingRoom = false;
        this.roomError = 'Unable to load live class.';
      },
    });
  }

  ngOnDestroy(): void {
    if (this.isBrowser) {
      window.removeEventListener('pointerdown', this.primeOnce);
      window.removeEventListener('keydown', this.primeOnce);
    }
    this.uninstallZegoSessionStorageShim();
    this.cleanupEverything(false);
  }

  // ══════════════════════════════════════════════════════════════════════════
  // UI HELPERS
  // ══════════════════════════════════════════════════════════════════════════

  selectSidebarTab(tab: 'chat' | 'students' | 'polls'): void { this.sidebarTab = tab; }
  isPollsActive(): boolean { return this.sessionPhase === 'LIVE'; }
  totalVotes(p: Poll): number { return Object.values(p.votes || {}).reduce((s, v) => s + (Number(v) || 0), 0); }
  optionVotes(p: Poll, opt: string): number { return Number(p.votes?.[opt] || 0); }
  participantInitial(name: string): string { return (name || '?').charAt(0).toUpperCase(); }

  shouldShowThumbnailTile(): boolean {
    if (this.isTeacher) return this.screenSharing && !!this.localCameraStream;
    return !!(this.remoteScreenStream && this.remoteVideoStream);
  }

  hostLabel(): string {
    const host = this.participants.find(p => p.host)?.userName;
    return this.isTeacher ? `${this.displayName} – Host` : `${host || 'Host'} – Live`;
  }

  liveTimerLabel(): string {
    if (this.sessionPhase !== 'LIVE' || !this.liveStartedAt) return '00:00';
    const e = Math.max(0, Math.floor((Date.now() - this.liveStartedAt) / 1000));
    return `${String(Math.floor(e / 60)).padStart(2, '0')}:${String(e % 60).padStart(2, '0')}`;
  }

  // ══════════════════════════════════════════════════════════════════════════
  // JOIN ROOM
  // ══════════════════════════════════════════════════════════════════════════

  joinRoom(): void {
    if (!this.displayName.trim()) return;
    if (!this.roomId?.trim()) this.roomId = this.liveClass?.meetingLink || `class-${this.classId}`;
    if (!this.socket || this.socket.readyState !== WebSocket.OPEN) {
      this.roomError = 'Connecting to server…';
      return;
    }
    this.sendSignal('join-room', {
      roomId: this.roomId,
      userId: String(this.currentUserId),
      teacherId: String(this.liveClass?.teacherId ?? this.currentUserId),
      userName: this.displayName.trim(),
      role: this.isTeacher ? 'teacher' : 'student',
    });
    if (this.isTeacher) this.api.teacherJoinClass(this.classId).subscribe();
    else this.api.studentJoinClass(this.classId, this.currentUserId).subscribe();
  }

  // ══════════════════════════════════════════════════════════════════════════
  // BROADCAST (teacher)
  // ══════════════════════════════════════════════════════════════════════════

  async startBroadcast(): Promise<void> {
    if (!this.isTeacher || this.broadcastInFlight) return;
    this.broadcastInFlight = true;
    this.roomError = '';
    this.roomNotice = '';

    try {
      if (!this.roomId?.trim()) this.roomId = this.liveClass?.meetingLink || `class-${this.classId}`;

      // 1. WebSocket join — hard failure if this fails
      await this.ensureSocketConnected();
      await this.ensureJoined();

      // 2. Acquire camera+mic via Zego createStream
      const { notice } = await this.safeAcquireLocalMedia();
      if (notice) this.roomNotice = notice;

      // 3. Login to Zego room
      const zegoReady = await this.safeZegoLogin();

      // 4. Publish camera+mic stream to Zego
      if (zegoReady && this.localCameraStream) {
        this.zegoCameraStreamId = `liveclass-${this.classId}-${this.currentUserId}-camera`;
        await this.safePublishStream(this.zegoCameraStreamId, this.localCameraStream);
      }

      // 5. Sync teacher preview
      this.syncStageViews();

      // 6. Mark LIVE in backend
      const updated = await firstValueFrom(this.api.startClass(this.classId));
      this.liveClass = updated;
      this.sessionPhase = 'LIVE';
      this.liveStartedAt = Date.now();

      // 7. Notify all clients
      this.sendSignal('start-broadcast', { roomId: this.roomId });

      console.info('[LiveRoom] broadcast started — camera:', this.cameraOn, 'mic:', this.micOn, 'zegoReady:', zegoReady);

    } catch (err: any) {
      this.roomError = err?.error?.message || err?.message || 'Unable to start broadcast.';
      console.error('[LiveRoom] startBroadcast critical error', err);
    } finally {
      this.broadcastInFlight = false;
      this.cdr.detectChanges();
    }
  }

  async stopBroadcast(): Promise<void> {
    if (!this.isTeacher || !this.joined) return;
    if (this.recording) this.stopRecording();
    if (this.screenSharing) await this.stopTeacherScreenShare();
    await this.stopZegoPublishing();
    this.roomNotice = '';
    this.sessionPhase = 'LOBBY';
    this.liveStartedAt = 0;
    this.sendSignal('stop-broadcast', { roomId: this.roomId });
    this.api.endClass(this.classId).subscribe({ next: u => (this.liveClass = u) });
    this.stopZegoCatchUpPolling();
    this.cdr.detectChanges();
  }

  // ══════════════════════════════════════════════════════════════════════════
  // ZEGO MEDIA ACQUISITION — uses Zego createStream ONLY (no navigator.*)
  // ══════════════════════════════════════════════════════════════════════════

  private async safeAcquireLocalMedia(): Promise<{ notice: string }> {
    const notices: string[] = [];

    if (!this.isTeacher) {
      // Students do not create or publish any local stream.
      return { notice: '' };
    }

    // Case 1: Camera + Mic
    this.localCameraStream = await this.safeCreateZegoStream({ camera: { audio: true, video: true } });
    if (this.localCameraStream) {
      this.cameraOn = true;
      this.micOn = true;
      return { notice: notices.join(' ') };
    }

    // Case 2: Mic only
    this.localCameraStream = await this.safeCreateZegoStream({ camera: { audio: true, video: false } });
    if (this.localCameraStream) {
      this.cameraOn = false;
      this.micOn = true;
      notices.push('Camera unavailable — broadcasting audio only.');
      return { notice: notices.join(' ') };
    }

    // Case 3: Nothing
    this.cameraOn = false;
    this.micOn = false;
    notices.push('No camera or microphone detected. Chat, polls, and screen share still work.');
    return { notice: notices.join(' ') };
  }

  // ══════════════════════════════════════════════════════════════════════════
  // ZEGO PUBLISH — only after loginRoom completes
  // ══════════════════════════════════════════════════════════════════════════

  private async safePublishStream(streamId: string, stream: MediaStream | undefined): Promise<void> {
    if (!this.isZegoLoggedIn) {
      console.error('[Zego] not logged in — cannot publish');
      return;
    }
    if (!stream) {
      console.error('[Zego] invalid stream — cannot publish');
      return;
    }
    const engine = await this.ensureZegoEngine();
    await engine.startPublishingStream(streamId, stream);
  }

  private async safeCreateZegoStream(config: any): Promise<MediaStream | undefined> {
    try {
      const engine = await this.ensureZegoEngine();
      if (typeof engine.createStream === 'function') {
        return await engine.createStream(config);
      }
      if (typeof engine.createZegoStream === 'function') {
        return await engine.createZegoStream(config);
      }
      console.error('[Zego] createStream not available on SDK');
      return undefined;
    } catch (err: any) {
      console.warn('[Zego] createStream failed:', err?.message || err);
      return undefined;
    }
  }

  // ══════════════════════════════════════════════════════════════════════════
  // SAFE ZEGO LOGIN — never throws
  // ══════════════════════════════════════════════════════════════════════════

  private async safeZegoLogin(): Promise<boolean> {
    try {
      await this.ensureZegoLogin();
      return true;
    } catch (err: any) {
      const extra = this.roomNotice ? ' ' + this.roomNotice : '';
      this.roomNotice = 'Video connection unavailable — using chat only.' + extra;
      console.warn('[LiveRoom] Zego login failed (non-fatal):', err?.message || err);
      return false;
    }
  }

  // ══════════════════════════════════════════════════════════════════════════
  // MEDIA CONTROLS
  // ══════════════════════════════════════════════════════════════════════════

  async toggleMic(): Promise<void> {
    if (!this.joined) return;

    if (this.isTeacher && this.localCameraStream) {
      const track = this.localCameraStream.getAudioTracks()[0];
      if (!track) {
        // Re-create stream with mic via Zego only
        const next = await this.safeCreateZegoStream({ camera: { audio: true, video: this.cameraOn } });
        if (!next) {
          this.roomNotice = 'No microphone available.';
          this.cdr.detectChanges();
          return;
        }
        this.localCameraStream?.getTracks().forEach(t => t.stop());
        this.localCameraStream = next;
        this.micOn = true;
        if (this.isZegoLoggedIn && this.zegoCameraStreamId) {
          await this.safePublishStream(this.zegoCameraStreamId, this.localCameraStream);
        }
        this.cdr.detectChanges();
        return;
      }
      track.enabled = !track.enabled;
      this.micOn = track.enabled;
    } else if (!this.isTeacher) {
      this.roomNotice = 'Students cannot unmute.';
    }

    this.cdr.detectChanges();
  }

  async toggleCamera(): Promise<void> {
    if (!this.isTeacher || !this.joined) return;

    if (this.localCameraStream) {
      const track = this.localCameraStream.getVideoTracks()[0];
      if (!track) {
        this.roomNotice = 'No camera available.';
        this.cdr.detectChanges();
        return;
      }
      track.enabled = !track.enabled;
      this.cameraOn = track.enabled;
    }

    this.syncStageViews();
    this.cdr.detectChanges();
  }

  async toggleScreenShare(): Promise<void> {
    if (!this.isTeacher || this.sessionPhase !== 'LIVE') return;
    this.screenSharing ? await this.stopTeacherScreenShare() : await this.startTeacherScreenShare();
  }

  // ══════════════════════════════════════════════════════════════════════════
  // SCREEN SHARE
  // ══════════════════════════════════════════════════════════════════════════

  private async startTeacherScreenShare(): Promise<void> {
    try {
      // 1. Ensure Zego is ready
      const zegoReady = this.isZegoLoggedIn || await this.safeZegoLogin();
      if (!zegoReady) {
        this.roomNotice = 'Video connection unavailable — screen share not started.';
        return;
      }

      // 2. Create screen stream via Zego only
      this.localScreenStream = await this.safeCreateZegoStream({ screen: true, audio: true });
      if (!this.localScreenStream) {
        this.roomError = 'Screen sharing cancelled.';
        return;
      }

      // 3. Publish
      this.zegoScreenStreamId = `liveclass-${this.classId}-${this.currentUserId}-screen`;
      await this.safePublishStream(this.zegoScreenStreamId, this.localScreenStream);

      this.screenSharing = true;
      this.syncStageViews();
      this.sendSignal('screen-share-started', { roomId: this.roomId });
      this.cdr.detectChanges();

    } catch (err: any) {
      if (err?.name !== 'NotAllowedError') {
        this.roomError = err?.message || 'Screen sharing failed.';
      }
      this.screenSharing = false;
      this.cdr.detectChanges();
    }
  }

  private async stopTeacherScreenShare(): Promise<void> {
    try {
      if (this.zegoEngine && this.zegoScreenStreamId) {
        await this.zegoEngine.stopPublishingStream(this.zegoScreenStreamId);
      }
    } catch { /* ignore */ }

    // Stop all screen tracks
    this.localScreenStream?.getTracks().forEach(t => t.stop());
    this.localScreenStream = undefined;
    this.zegoScreenStreamId = '';
    this.screenSharing = false;

    this.sendSignal('screen-share-stopped', { roomId: this.roomId });
    this.syncStageViews();
    this.cdr.detectChanges();
  }

  // ══════════════════════════════════════════════════════════════════════════
  // RECORDING
  // ══════════════════════════════════════════════════════════════════════════

  async startRecording(): Promise<void> {
    if (!this.isTeacher || this.recording || this.sessionPhase !== 'LIVE') return;
    this.recordingChunks = [];
    this.recordingStatus = '';
    this.recordingStarted = Date.now();

    try {
      // Record the currently published teacher media (no screen share prompt).
      const tracks: MediaStreamTrack[] = [];
      const videoSource = this.screenSharing ? this.localScreenStream : this.localCameraStream;
      const videoTrack = videoSource?.getVideoTracks()[0];
      if (videoTrack) tracks.push(videoTrack);

      const audioTrack = this.localCameraStream?.getAudioTracks()[0];
      if (audioTrack) tracks.push(audioTrack);

      if (!tracks.length) {
        this.recordingStatus = 'No media available to record.';
        return;
      }

      const recordStream = new MediaStream(tracks);
      const mimeTypes = ['video/webm;codecs=vp8,opus', 'video/webm;codecs=vp9,opus', 'video/webm'];
      const supported = mimeTypes.find(m => (window as any).MediaRecorder?.isTypeSupported?.(m));
      const opts: MediaRecorderOptions = supported
        ? { mimeType: supported, videoBitsPerSecond: 1_500_000, audioBitsPerSecond: 128_000 }
        : {};

      this.recorder = new MediaRecorder(recordStream, opts);
      this.recorder.ondataavailable = e => { if (e.data.size > 0) this.recordingChunks.push(e.data); };
      this.recorder.onstop = () => {
        recordStream.getTracks().forEach(t => t.stop());
        const blob = new Blob(this.recordingChunks, { type: supported || 'video/webm' });
        if (!blob.size) { this.recordingStatus = 'Recording empty.'; return; }
        const duration = Math.max(1, Math.floor((Date.now() - this.recordingStarted) / 1000));
        this.recordingStatus = 'Saving…';
        this.api.uploadRecording(this.classId, blob, duration).subscribe({
          next: () => (this.recordingStatus = 'Recording saved ✓'),
          error: e => (this.recordingStatus = `Upload failed: ${e?.error?.message || e?.message}`),
        });
      };

      this.recorder.start(1000);
      this.recording = true;
      this.recordingStatus = 'Recording…';
      this.cdr.detectChanges();

    } catch (err: any) {
      this.recordingStatus = err?.message || 'Unable to start recording.';
      this.cdr.detectChanges();
    }
  }

  stopRecording(): void {
    if (!this.recording || !this.recorder) return;
    const rec = this.recorder;
    this.recorder = undefined;
    this.recording = false;
    try {
      if (rec.state === 'recording' || rec.state === 'paused') { rec.requestData(); rec.stop(); }
    } catch { this.recordingStatus = 'Recording stopped.'; }
    this.cdr.detectChanges();
  }

  // ══════════════════════════════════════════════════════════════════════════
  // CHAT + REACTIONS
  // ══════════════════════════════════════════════════════════════════════════

  sendChat(): void {
    const text = this.chatInput.trim();
    if (!text || !this.joined || this.sessionPhase !== 'LIVE') return;
    const id = `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
    this.chatMessages = [...this.chatMessages, { id, userName: this.displayName, text }].slice(-200);
    this.sendSignal('chat-message', { id, roomId: this.roomId, userName: this.displayName, text, at: Date.now() });
    this.chatInput = '';
    this.cdr.detectChanges();
  }

  sendReaction(emoji: string): void {
    if (!this.joined || this.sessionPhase !== 'LIVE') return;
    this.reactionFeed = [
      { at: String(Date.now()), userName: this.displayName, emoji },
      ...this.reactionFeed,
    ].slice(0, 20);
    this.sendSignal('reaction', { roomId: this.roomId, userName: this.displayName, emoji, at: Date.now() });
    this.cdr.detectChanges();
  }

  // ══════════════════════════════════════════════════════════════════════════
  // POLLS
  // ══════════════════════════════════════════════════════════════════════════

  refreshPolls(): void {
    this.api.getPollsByClass(this.classId).subscribe({
      next: list => (this.polls = list ?? []),
      error: () => {},
    });
  }

  createPoll(): void {
    this.pollError = '';
    if (!this.isTeacher || !this.isPollsActive()) return;
    const options = [this.optionOne, this.optionTwo, this.optionThree].map(o => o.trim()).filter(Boolean);
    const unique = Array.from(new Map(options.map(o => [o.toLowerCase(), o])).values());
    if (!this.question.trim() || options.length < 2) {
      this.pollError = 'Question and at least two options are required.';
      return;
    }
    if (unique.length !== options.length) {
      this.pollError = 'Poll options must be unique.';
      return;
    }
    this.api.createPoll({ liveClassId: this.classId, question: this.question.trim(), options }).subscribe({
      next: poll => {
        this.polls = [poll, ...this.polls];
        this.sendSignal('poll-updated', { roomId: this.roomId, poll });
        this.question = ''; this.optionOne = ''; this.optionTwo = ''; this.optionThree = '';
        this.cdr.detectChanges();
      },
      error: err => (this.pollError = err?.error?.message || 'Unable to create poll.'),
    });
  }

  vote(pollId: number, option: string): void {
    if (this.isTeacher || !this.currentUserId) return;
    this.api.votePoll(pollId, { studentId: this.currentUserId, option }).subscribe({
      next: updated => {
        this.replacePoll(updated);
        this.sendSignal('poll-updated', { roomId: this.roomId, poll: updated });
        this.cdr.detectChanges();
      },
    });
  }

  closePoll(pollId: number): void {
    if (!this.isTeacher) return;
    this.api.closePoll(pollId).subscribe({
      next: updated => {
        this.replacePoll(updated);
        this.sendSignal('poll-updated', { roomId: this.roomId, poll: updated });
        this.cdr.detectChanges();
      },
    });
  }

  private replacePoll(updated: Poll): void {
    const idx = this.polls.findIndex(p => p.id === updated.id);
    if (idx === -1) { this.polls = [updated, ...this.polls]; return; }
    const copy = [...this.polls]; copy[idx] = updated; this.polls = copy;
  }

  // ══════════════════════════════════════════════════════════════════════════
  // LEAVE / CLEANUP
  // ══════════════════════════════════════════════════════════════════════════

  leaveRoom(navigate = true): void {
    if (this.joined) {
      if (this.isTeacher) this.api.teacherLeaveClass(this.classId).subscribe();
      else this.api.studentLeaveClass(this.classId, this.currentUserId || 0).subscribe();
    }
    this.cleanupEverything(navigate);
  }

  private cleanupEverything(navigate: boolean): void {
    if (this.recording) this.stopRecording();
    this.cleanupMedia();
    void this.leaveZegoRoom();
    this.socket?.close(); this.socket = undefined;
    if (this.liveClockHandle) { clearInterval(this.liveClockHandle); this.liveClockHandle = undefined; }
    if (this.socketReconnectHandle) { clearTimeout(this.socketReconnectHandle); this.socketReconnectHandle = undefined; }
    this.stopZegoCatchUpPolling();
    this.joined = false;
    this.sessionPhase = 'ENDED';
    this.liveStartedAt = 0;
    if (navigate) this.router.navigate([this.isTeacher ? '/instructor/live-sessions' : '/student/live-sessions']);
  }

  private cleanupMedia(): void {
    this.localCameraStream?.getTracks().forEach(t => t.stop());
    this.localScreenStream?.getTracks().forEach(t => t.stop());
    this.remoteVideoStream?.getTracks().forEach(t => t.stop());
    this.remoteScreenStream?.getTracks().forEach(t => t.stop());
    this.remoteAudioStream?.getTracks().forEach(t => t.stop());

    this.localCameraStream = undefined;
    this.localScreenStream = undefined;
    this.remoteVideoStream = undefined;
    this.remoteScreenStream = undefined;
    this.remoteAudioStream = undefined;

    this.micOn = false; this.cameraOn = false; this.screenSharing = false;

    if (this.localVideo?.nativeElement) this.localVideo.nativeElement.srcObject = null;
    if (this.remoteVideo?.nativeElement) this.remoteVideo.nativeElement.srcObject = null;
    if (this.cameraAudio?.nativeElement) {
      this.cameraAudio.nativeElement.srcObject = null;
      this.cameraAudio.nativeElement.pause();
    }
  }

  // ══════════════════════════════════════════════════════════════════════════
  // WEBSOCKET
  // ══════════════════════════════════════════════════════════════════════════

  private connectSocket(): void {
    this.socketUrl = `${environment.apiUrl.replace(/^http/, 'ws')}/ws/live-classes`;
    try { this.socket?.close(); } catch { /* ignore */ }
    this.socket = undefined;

    const ws = new WebSocket(this.socketUrl);
    this.socket = ws;

    ws.onopen = () => {
      this.roomError = '';
      this.socketReconnectAttempts = 0;
      if (this.socketReconnectHandle) { clearTimeout(this.socketReconnectHandle); this.socketReconnectHandle = undefined; }
      this.flushPendingSignals();
      this.tryAutoJoinRoom();
    };

    ws.onerror = () => {
      this.ngZone.run(() => {
        this.roomError = 'Connection error — retrying…';
        this.scheduleSocketReconnect();
        this.cdr.detectChanges();
      });
    };

    ws.onclose = () => {
      this.ngZone.run(() => {
        if (this.sessionPhase !== 'ENDED') {
          this.joined = false; this.autoJoinSent = false;
          this.roomError = 'Connection lost — reconnecting…';
          this.scheduleSocketReconnect();
        }
        this.cdr.detectChanges();
      });
    };

    ws.onmessage = (event: MessageEvent<string>) => {
      this.ngZone.run(() => {
        let packet: any;
        try { packet = JSON.parse(event.data || '{}'); } catch { return; }
        const type = packet?.event;
        const payload = packet?.payload ?? {};
        if (!type) return;

        switch (type) {
          case 'room-error':
            this.roomError = payload?.message ?? 'Room join failed.';
            this.joined = false; this.autoJoinSent = false;
            break;

          case 'room-joined':
            this.socketId = payload?.socketId || this.socketId;
            this.joined = true;
            this.sessionPhase = payload?.broadcastStarted ? 'LIVE' : 'LOBBY';
            if (payload?.broadcastStarted && !this.liveStartedAt) this.liveStartedAt = Date.now();

            if (this.isTeacher && !this.autoBroadcastTriggered) {
              this.autoBroadcastTriggered = true;
              void this.startBroadcast();
            } else if (!this.isTeacher) {
              // Students should login to Zego immediately (even before broadcast)
              void this.safeZegoLogin().then(() => {
                if (payload?.broadcastStarted) void this.catchUpZegoRoomStreams();
              });
            }
            break;

          case 'broadcast-status': {
            this.teacherSocketId = payload?.teacherSocketId || this.teacherSocketId;
            const started = !!payload?.started;
            if (started && !this.liveStartedAt) this.liveStartedAt = Date.now();
            if (!started) this.liveStartedAt = 0;
            this.sessionPhase = started ? 'LIVE' : 'LOBBY';

            if (!this.isTeacher) {
              void this.safeZegoLogin().then(() => {
                if (started) void this.catchUpZegoRoomStreams();
              });
            }

            if (!started && !this.isTeacher) {
              this.remoteVideoStream?.getTracks().forEach(t => t.stop());
              this.remoteScreenStream?.getTracks().forEach(t => t.stop());
              this.remoteAudioStream?.getTracks().forEach(t => t.stop());
              this.remoteVideoStream = this.remoteScreenStream = this.remoteAudioStream = undefined;
              this.syncStageViews();
            }
            break;
          }

          case 'participants-update':
            this.participants = payload?.participants ?? [];
            this.teacherSocketId = payload?.teacherSocketId || this.teacherSocketId;
            break;

          case 'chat-message': {
            const msgId = payload?.id || `${Date.now()}`;
            if (this.chatMessages.some(m => m.id === msgId)) break;
            this.chatMessages = [
              ...this.chatMessages,
              { id: msgId, userName: payload.userName || 'User', text: payload.text || '' },
            ].slice(-200);
            break;
          }

          case 'reaction':
            this.reactionFeed = [
              { at: String(payload?.at || Date.now()), userName: payload?.userName || 'User', emoji: payload?.emoji || '' },
              ...this.reactionFeed,
            ].slice(0, 20);
            break;

          case 'poll-updated':
            if (payload?.poll) this.replacePoll(payload.poll as Poll);
            break;

          case 'screen-share-started':
            if (!this.isTeacher) {
              void this.ensureZegoLogin().then(() => void this.catchUpZegoRoomStreams());
            }
            break;

          case 'screen-share-stopped':
            if (!this.isTeacher) {
              this.remoteScreenStream?.getTracks().forEach(t => t.stop());
              this.remoteScreenStream = undefined;
              this.syncStageViews();
            }
            break;
        }

        this.cdr.detectChanges();
      });
    };
  }

  private scheduleSocketReconnect(): void {
    if (!this.isBrowser || this.sessionPhase === 'ENDED' || this.socketReconnectHandle) return;
    this.socketReconnectAttempts++;
    const delay = Math.min(5000, 500 + this.socketReconnectAttempts * 500);
    this.socketReconnectHandle = window.setTimeout(() => {
      this.socketReconnectHandle = undefined;
      this.connectSocket();
    }, delay);
  }

  private sendSignal(event: string, payload: any): void {
    if (!this.socket || this.socket.readyState !== WebSocket.OPEN) {
      this.pendingSignals.push({ event, payload }); return;
    }
    this.socket.send(JSON.stringify({ event, payload }));
  }

  private flushPendingSignals(): void {
    if (!this.socket || this.socket.readyState !== WebSocket.OPEN) return;
    const q = [...this.pendingSignals];
    this.pendingSignals = [];
    for (const item of q) {
      try { this.socket.send(JSON.stringify({ event: item.event, payload: item.payload })); }
      catch { this.pendingSignals.push(item); }
    }
  }

  private tryAutoJoinRoom(): void {
    if (this.joined || this.autoJoinSent) return;
    if (!this.displayName.trim() || !this.socket || this.socket.readyState !== WebSocket.OPEN) return;
    this.autoJoinSent = true;
    this.joinRoom();
  }

  private async ensureSocketConnected(timeoutMs = 8000): Promise<void> {
    if (this.socket?.readyState === WebSocket.OPEN) return;
    if (!this.socket || this.socket.readyState === WebSocket.CLOSED) this.connectSocket();
    const start = Date.now();
    while (this.socket?.readyState !== WebSocket.OPEN) {
      if (Date.now() - start > timeoutMs) throw new Error('Unable to connect to signaling server.');
      await this.sleep(200);
    }
  }

  private async ensureJoined(timeoutMs = 8000): Promise<void> {
    if (this.joined) return;
    await this.ensureSocketConnected();
    if (!this.autoJoinSent) this.joinRoom();
    const start = Date.now();
    while (!this.joined) {
      if (Date.now() - start > timeoutMs) throw new Error('Unable to join the live room.');
      await this.sleep(200);
    }
  }

  // ══════════════════════════════════════════════════════════════════════════
  // ZEGO ENGINE + ROOM
  // ══════════════════════════════════════════════════════════════════════════

  private async ensureZegoEngine(): Promise<any> {
    if (this.zegoEngine) return this.zegoEngine;
    if (this.zegoEnginePromise) return this.zegoEnginePromise;

    this.zegoEnginePromise = (async () => {
      if (!this.isBrowser) throw new Error('ZEGOCLOUD SDK cannot run server-side.');
      const cfg = await this.ensureZegoConfig();
      const { ZegoExpressEngine } = await import('zego-express-engine-webrtc');
      this.zegoEngine = new ZegoExpressEngine(cfg.appId, cfg.serverUrl);

      // Set up room stream event listeners once at engine creation
      this.setupZegoStreamListeners(this.zegoEngine);

      return this.zegoEngine;
    })();

    return this.zegoEnginePromise;
  }

  /**
   * Wire up roomStreamUpdate ONCE at engine creation.
   * This handles ADD/DELETE for both camera and screen streams.
   */
  private setupZegoStreamListeners(engine: any): void {
    engine.on?.('roomStreamUpdate', async (roomId: string, updateType: string, streamList: any[]) => {
      if (updateType === 'ADD') {
        for (const item of (streamList ?? [])) {
          const sid: string = item?.streamID || item?.streamId || '';
          if (!sid || this.isOwnStreamId(sid) || this.zegoRemoteStreamIds.has(sid)) continue;

          console.info('[Zego] New remote stream added:', sid);

          try {
            // startPlayingStream returns a MediaStream directly in Zego Web SDK
            const rs: MediaStream = await engine.startPlayingStream(sid);
            this.zegoRemoteStreamIds.add(sid);

            this.ngZone.run(() => {
              this.assignRemoteStream(sid, rs);
              this.syncStageViews();
              this.cdr.detectChanges();
            });
          } catch (e) {
            console.warn('[Zego] startPlayingStream failed for', sid, e);
          }
        }
      } else if (updateType === 'DELETE') {
        for (const item of (streamList ?? [])) {
          const sid: string = item?.streamID || item?.streamId || '';
          if (!sid) continue;

          try { engine.stopPlayingStream(sid); } catch { /* ignore */ }
          this.zegoRemoteStreamIds.delete(sid);

          this.ngZone.run(() => {
            this.clearRemoteStream(sid);
            this.syncStageViews();
            this.cdr.detectChanges();
          });
        }
      }
    });

    engine.on?.('roomTokenWillExpire', async () => {
      try {
        const r = await firstValueFrom(this.api.getZegoToken({
          roomId: this.roomId, userId: String(this.currentUserId),
          userName: this.displayName, role: this.isTeacher ? 'teacher' : 'student',
          effectiveTimeInSeconds: 3600,
        }));
        await engine.renewToken?.(this.roomId, r.token);
      } catch { /* ignore */ }
    });
  }

  private async ensureZegoConfig(): Promise<ZegoConfigResponse> {
    if (this.zegoConfig) return this.zegoConfig;
    if (this.zegoConfigPromise) return this.zegoConfigPromise;
    this.zegoConfigPromise = firstValueFrom(this.api.getZegoConfig()).then(cfg => {
      if (!cfg?.appId || !cfg?.serverUrl) throw new Error('Invalid Zego config from backend.');
      this.zegoConfig = cfg;
      return cfg;
    });
    return this.zegoConfigPromise;
  }

  async ensureZegoLogin(): Promise<void> {
    if (this.isZegoLoggedIn) return;
    if (!this.zegoLoginPromise) {
      this.zegoLoginPromise = this.joinZegoRoom()
        .finally(() => { this.zegoLoginPromise = undefined; });
    }
    await this.withTimeout(this.zegoLoginPromise, 14000, 'ZEGOCLOUD login timed out.');
    if (!this.isZegoLoggedIn) throw new Error(this.lastZegoError || 'ZEGOCLOUD login failed.');
  }

  private async joinZegoRoom(): Promise<void> {
    try {
      if (!this.isBrowser || this.isZegoLoggedIn) return;
      if (!this.roomId?.trim()) this.roomId = this.liveClass?.meetingLink || `class-${this.classId}`;
      if (!this.roomId?.trim()) throw new Error('Room ID is missing.');
      if (!this.currentUserId || this.currentUserId <= 0) throw new Error('Invalid user ID.');

      const engine = await this.ensureZegoEngine();

      const tokenResp = await firstValueFrom(this.api.getZegoToken({
        roomId: this.roomId,
        userId: String(this.currentUserId),
        userName: this.displayName.trim() || 'User',
        role: this.isTeacher ? 'teacher' : 'student',
        effectiveTimeInSeconds: 3600,
      }));

      if (!tokenResp?.token) throw new Error('Empty Zego token.');

      const loginResult: any = await this.withTimeout(
        engine.loginRoom(
          this.roomId,
          tokenResp.token,
          { userID: String(this.currentUserId), userName: this.displayName.trim() || 'User' },
          { maxMemberCount: 1000, userUpdate: true, isUserStatusNotify: true },
        ),
        12000,
        'ZEGOCLOUD login timed out.'
      );

      const code = typeof loginResult?.errorCode === 'number' ? loginResult.errorCode : 0;
      if (code !== 0) throw new Error(`Zego loginRoom failed with code ${code}`);

      this.isZegoLoggedIn = true;
      console.info('[Zego] logged in roomId=', this.roomId, 'userId=', this.currentUserId);

      // Catch up with any streams already in the room
      await this.catchUpZegoRoomStreams();

    } catch (err: any) {
      this.lastZegoError = err?.message || 'ZEGOCLOUD connection failed.';
      throw err;
    }
  }

  // ══════════════════════════════════════════════════════════════════════════
  // STREAM CATCH-UP (student joining mid-class)
  // ══════════════════════════════════════════════════════════════════════════

  private async catchUpZegoRoomStreams(): Promise<void> {
    if (!this.zegoEngine || !this.isZegoLoggedIn) return;

    try {
      const streams: any[] = await (
        this.zegoEngine.getRoomStreamList?.(this.roomId) ?? Promise.resolve([])
      );

      console.info('[Zego] catchUp: found', streams?.length ?? 0, 'streams in room');

      for (const item of (streams ?? [])) {
        const sid: string = item?.streamID || item?.streamId || '';
        if (!sid || this.isOwnStreamId(sid) || this.zegoRemoteStreamIds.has(sid)) continue;

        try {
          const rs: MediaStream = await this.zegoEngine.startPlayingStream(sid);
          this.zegoRemoteStreamIds.add(sid);
          this.assignRemoteStream(sid, rs);
          console.info('[Zego] catchUp: subscribed to stream', sid);
        } catch (e) {
          console.warn('[Zego] catchUp: failed to play stream', sid, e);
        }
      }

      this.syncStageViews();
      this.cdr.detectChanges();

    } catch (e) {
      console.warn('[Zego] getRoomStreamList not available, will poll:', e);
    }

    if (!this.remoteVideoStream && !this.remoteScreenStream && !this.isTeacher) {
      this.startZegoCatchUpPolling();
    } else {
      this.stopZegoCatchUpPolling();
    }
  }

  private startZegoCatchUpPolling(): void {
    if (this.isTeacher || !this.isBrowser || this.zegoCatchUpHandle) return;
    this.zegoCatchUpAttempts = 0;
    this.zegoCatchUpHandle = window.setInterval(() => {
      if (this.remoteVideoStream || this.remoteScreenStream) { this.stopZegoCatchUpPolling(); return; }
      this.zegoCatchUpAttempts++;
      void this.catchUpZegoRoomStreams();
      if (this.zegoCatchUpAttempts >= 30) this.stopZegoCatchUpPolling();
    }, 2000);
  }

  private stopZegoCatchUpPolling(): void {
    if (this.zegoCatchUpHandle) { clearInterval(this.zegoCatchUpHandle); this.zegoCatchUpHandle = undefined; }
    this.zegoCatchUpAttempts = 0;
  }

  // ══════════════════════════════════════════════════════════════════════════
  // ZEGO STOP + LOGOUT
  // ══════════════════════════════════════════════════════════════════════════

  private async stopZegoPublishing(): Promise<void> {
    if (!this.zegoEngine) return;
    try {
      if (this.zegoCameraStreamId) await this.zegoEngine.stopPublishingStream(this.zegoCameraStreamId);
      if (this.zegoScreenStreamId) await this.zegoEngine.stopPublishingStream(this.zegoScreenStreamId);
    } catch { /* ignore */ }
    this.zegoCameraStreamId = '';
    this.zegoScreenStreamId = '';
  }

  private async leaveZegoRoom(): Promise<void> {
    if (!this.zegoEngine) return;
    try {
      await this.stopZegoPublishing();
      await this.zegoEngine.logoutRoom(this.roomId);
    } catch { /* ignore */ } finally {
      this.isZegoLoggedIn = false;
      this.zegoRemoteStreamIds.clear();
      this.stopZegoCatchUpPolling();
    }
  }

  private isOwnStreamId(id: string): boolean {
    return id === this.zegoCameraStreamId
      || id === this.zegoScreenStreamId
      || id === `liveclass-${this.classId}-${this.currentUserId}-camera`
      || id === `liveclass-${this.classId}-${this.currentUserId}-screen`;
  }

  /**
   * Assign a received MediaStream to the correct slot based on stream ID.
   * Screen streams go to remoteScreenStream; camera streams go to remoteVideoStream.
   */
  private assignRemoteStream(sid: string, stream: MediaStream): void {
    console.info('[Zego] assignRemoteStream', sid,
      '| video tracks:', stream.getVideoTracks().length,
      '| audio tracks:', stream.getAudioTracks().length);

    if (this.isScreenStreamId(sid)) {
      // Stop old screen stream tracks
      this.remoteScreenStream?.getTracks().forEach(t => t.stop());
      this.remoteScreenStream = stream;
    } else {
      // Camera stream — separate audio for <audio> element
      this.remoteVideoStream?.getTracks().forEach(t => t.stop());
      this.remoteAudioStream?.getTracks().forEach(t => t.stop());

      this.remoteVideoStream = stream;

      // Clone audio tracks for the dedicated <audio> element
      const audioTracks = stream.getAudioTracks();
      if (audioTracks.length) {
        try {
          this.remoteAudioStream = new MediaStream(audioTracks.map(t => t.clone()));
        } catch {
          this.remoteAudioStream = new MediaStream(audioTracks);
        }
      }
    }

    this.syncStageViews();
    this.stopZegoCatchUpPolling();
  }

  private clearRemoteStream(sid: string): void {
    if (this.isScreenStreamId(sid)) {
      this.remoteScreenStream?.getTracks().forEach(t => t.stop());
      this.remoteScreenStream = undefined;
    } else {
      this.remoteVideoStream?.getTracks().forEach(t => t.stop());
      this.remoteAudioStream?.getTracks().forEach(t => t.stop());
      this.remoteVideoStream = undefined;
      this.remoteAudioStream = undefined;
    }
  }

  private isScreenStreamId(streamID: string): boolean {
    const id = (streamID || '').toLowerCase();
    return id.endsWith('-screen')
      || id.includes('screenshare')
      || id.includes('screen-share')
      || id.includes('presentation');
  }

  // ══════════════════════════════════════════════════════════════════════════
  // STAGE / VIDEO SYNC
  //
  // Teacher:
  //   remoteVideo = screen share (if sharing), else camera preview
  //   localVideo  = camera PiP (only while screen sharing)
  //   cameraAudio = null (never hear yourself)
  //
  // Student:
  //   remoteVideo = teacher screen (if sharing), else teacher camera
  //   localVideo  = teacher camera PiP (while teacher screen shares)
  //   cameraAudio = teacher audio — UNMUTED so students hear teacher
  // ══════════════════════════════════════════════════════════════════════════

  private syncStageViews(): void {
    const mainEl = this.remoteVideo?.nativeElement;
    const thumbEl = this.localVideo?.nativeElement;
    const audioEl = this.cameraAudio?.nativeElement;

    if (this.isTeacher) {
      // Teacher sees their own streams as preview
      const mainStream = this.screenSharing ? this.localScreenStream : this.localCameraStream;
      const thumbStream = this.screenSharing ? this.localCameraStream : undefined;

      this.setVideoEl(mainEl, mainStream, true);
      this.setVideoEl(thumbEl, thumbStream, true);

      // Teacher never hears themselves
      if (audioEl) { audioEl.srcObject = null; audioEl.pause(); }

    } else {
      // Student: show teacher's streams
      const mainStream = this.remoteScreenStream ?? this.remoteVideoStream;
      const thumbStream = this.remoteScreenStream ? this.remoteVideoStream : undefined;

      // Video-only on video elements (muted) to prevent double audio
      if (mainEl) {
        if (mainStream) {
          const videoTracks = mainStream.getVideoTracks();
          const videoOnlyStream = videoTracks.length
            ? new MediaStream(videoTracks)
            : mainStream;
          if (mainEl.srcObject !== videoOnlyStream) {
            mainEl.srcObject = videoOnlyStream;
          }
          mainEl.muted = true;
          mainEl.volume = 0;
          if (mainEl.paused) void mainEl.play().catch(() => {});
        } else {
          mainEl.srcObject = null;
        }
      }

      if (thumbEl) {
        if (thumbStream) {
          const videoTracks = thumbStream.getVideoTracks();
          const videoOnlyStream = videoTracks.length
            ? new MediaStream(videoTracks)
            : thumbStream;
          if (thumbEl.srcObject !== videoOnlyStream) {
            thumbEl.srcObject = videoOnlyStream;
          }
          thumbEl.muted = true;
          thumbEl.volume = 0;
          if (thumbEl.paused) void thumbEl.play().catch(() => {});
        } else {
          thumbEl.srcObject = null;
        }
      }

      // Audio via dedicated <audio> element — MUST NOT be muted for students to hear teacher
      if (audioEl) {
        // Prefer dedicated audio stream; fall back to extracting from video stream
        const audioSrc = this.remoteAudioStream
          ?? this.extractAudio(this.remoteVideoStream)
          ?? this.extractAudio(this.remoteScreenStream);

        if (audioSrc && audioSrc.getAudioTracks().some(t => t.readyState === 'live')) {
          if (audioEl.srcObject !== audioSrc) {
            audioEl.srcObject = audioSrc;
          }
          audioEl.muted = false;
          audioEl.volume = 1.0;
          if (audioEl.paused) void audioEl.play().catch(e => {
            console.warn('[Audio] autoplay blocked:', e);
          });
        } else {
          audioEl.srcObject = null;
          audioEl.pause();
        }
      }
    }

    this.cdr.detectChanges();
  }

  private setVideoEl(
    el: HTMLVideoElement | undefined,
    stream: MediaStream | undefined,
    muted: boolean,
  ): void {
    if (!el) return;
    if (stream) {
      if (el.srcObject !== stream) el.srcObject = stream;
      el.muted = muted;
      el.volume = muted ? 0 : 1;
      if (el.paused) void el.play().catch(() => {});
    } else {
      el.srcObject = null;
    }
  }

  private extractAudio(src?: MediaStream): MediaStream | undefined {
    if (!src) return undefined;
    const tracks = src.getAudioTracks().filter(t => t.readyState === 'live');
    if (!tracks.length) return undefined;
    try { return new MediaStream(tracks.map(t => t.clone())); } catch { return undefined; }
  }

  // ══════════════════════════════════════════════════════════════════════════
  // UTILITIES
  // ══════════════════════════════════════════════════════════════════════════

  private sleep(ms: number): Promise<void> {
    return new Promise<void>(r => setTimeout(r, ms));
  }

  private async withTimeout<T>(p: Promise<T>, ms: number, msg: string): Promise<T> {
    let h: number | undefined;
    const t = new Promise<T>((_, rej) => {
      h = window.setTimeout(() => rej(new Error(msg)), ms);
    });
    try { return await Promise.race([p, t]); }
    finally { if (h !== undefined) clearTimeout(h); }
  }

  private async primeAudioContext(): Promise<void> {
    if (!this.isBrowser || this.audioPrimed) return;
    this.audioPrimed = true;

    try {
      const AC = (window as any).AudioContext || (window as any).webkitAudioContext;
      if (AC) {
        const ctx = new AC() as AudioContext;
        await ctx.resume();
        ctx.close();
      }
    } catch { /* ignore */ }

    try {
      const el = this.cameraAudio?.nativeElement;
      if (el) {
        const prev = el.muted;
        el.muted = true;
        await el.play().catch(() => {});
        el.muted = prev;
        // Retry audio sync after priming
        this.syncStageViews();
      }
    } catch { /* ignore */ }
  }

  private installZegoSessionStorageShim(): void {
    if (!this.isBrowser || this.zegoStorageShimInstalled) return;

    const local = window.localStorage;
    const session = window.sessionStorage;
    const prefixes = this.zegoStoragePrefixes;

    const shouldRedirect = (key: string): boolean =>
      prefixes.some(prefix => key.startsWith(prefix));

    const storageProto = Storage.prototype as Storage & Record<string, any>;
    const originalSetItem = storageProto.setItem;
    const originalGetItem = storageProto.getItem;
    const originalRemoveItem = storageProto.removeItem;
    const originalClear = storageProto.clear;

    this.zegoStorageOriginals = {
      setItem: originalSetItem,
      getItem: originalGetItem,
      removeItem: originalRemoveItem,
      clear: originalClear,
    };

    for (const key of [...Array(local.length).keys()].map(i => local.key(i)).filter((k): k is string => !!k)) {
      if (shouldRedirect(key)) {
        const value = local.getItem(key);
        if (value !== null) {
          session.setItem(key, value);
          local.removeItem(key);
        }
      }
    }

    storageProto.setItem = function (this: Storage, key: string, value: string): void {
      const k = String(key);
      if (this === local && shouldRedirect(k)) {
        session.setItem(k, String(value));
        return;
      }
      originalSetItem.call(this, k, String(value));
    };

    storageProto.getItem = function (this: Storage, key: string): string | null {
      const k = String(key);
      if (this === local && shouldRedirect(k)) {
        return session.getItem(k);
      }
      return originalGetItem.call(this, k);
    };

    storageProto.removeItem = function (this: Storage, key: string): void {
      const k = String(key);
      if (this === local && shouldRedirect(k)) {
        session.removeItem(k);
        return;
      }
      originalRemoveItem.call(this, k);
    };

    storageProto.clear = function (this: Storage): void {
      if (this === local) {
        const keysToClear: string[] = [];
        for (let i = 0; i < local.length; i++) {
          const actualKey = local.key(i);
          if (actualKey && shouldRedirect(actualKey)) keysToClear.push(actualKey);
        }
        for (const key of keysToClear) session.removeItem(key);
        return;
      }
      originalClear.call(this);
    };

    this.zegoStorageShimInstalled = true;
  }

  private uninstallZegoSessionStorageShim(): void {
    if (!this.isBrowser || !this.zegoStorageShimInstalled) return;

    if (this.zegoStorageOriginals) {
      const storageProto = Storage.prototype as Storage & Record<string, any>;
      storageProto.setItem = this.zegoStorageOriginals.setItem;
      storageProto.getItem = this.zegoStorageOriginals.getItem;
      storageProto.removeItem = this.zegoStorageOriginals.removeItem;
      storageProto.clear = this.zegoStorageOriginals.clear;
      this.zegoStorageOriginals = undefined;
    }

    this.zegoStorageShimInstalled = false;
  }
}

