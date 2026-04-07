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

interface Participant {
  socketId?: string;
  userID: string;
  userName: string;
  host: boolean;
}

interface ChatItem {
  id: string;
  userName: string;
  text: string;
}

interface PendingChatItem {
  id: string;
  expiresAt: number;
}

interface ReactionItem {
  at: string;
  userName: string;
  emoji: string;
}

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
  recordingStatus = '';

  isTeacher = false;
  joined = false;
  sessionPhase: SessionPhase = 'CREATED';

  displayName = '';
  roomId = '';
  participants: Participant[] = [];

  micOn = true;
  cameraOn = true;
  screenSharing = false;

  recording = false;
  private recorder?: MediaRecorder;
  private recordingStream?: MediaStream;
  private recordingVideoSourceStream?: MediaStream;
  private recordingAudioStream?: MediaStream;
  private recordingCanvas?: HTMLCanvasElement;
  private recordingCanvasContext?: CanvasRenderingContext2D | null;
  private recordingCanvasFrameHandle?: number;
  private recordingMainPreview?: HTMLVideoElement;
  private recordingThumbPreview?: HTMLVideoElement;
  private chunks: Blob[] = [];
  private recordingStarted = 0;
  private liveStartedAt = 0;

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
  emojiOptions = ['Like', 'Clap', 'Love', 'Great', 'Celebrate', 'Support'];

  private readonly platformId = inject(PLATFORM_ID);
  private readonly isBrowser = isPlatformBrowser(this.platformId);

  private classId = 0;
  private localStream?: any;
  private screenShareStream?: any;
  private remoteStream?: MediaStream;
  private remoteCameraStream?: MediaStream;
  private remoteScreenStream?: MediaStream;
  private remoteTrackMap = new Map<string, { audio?: MediaStreamTrack; video?: MediaStreamTrack }>();
  private zegoEngine?: any;
  private zegoEnginePromise?: Promise<any>;
  private zegoConfig?: ZegoConfigResponse;
  private zegoConfigPromise?: Promise<ZegoConfigResponse>;
  private zegoLoggedIn = false;
  private zegoCameraStreamId = '';
  private zegoScreenStreamId = '';
  private zegoRemoteStreamIds = new Set<string>();

  private socket?: WebSocket;
  private socketId = '';
  private teacherSocketId = '';
  private pendingChat = new Map<string, PendingChatItem>();
  private currentUserId = 0;
  private socketUrl = '';
  private autoJoinSent = false;
  private liveClockHandle?: number;
  private zegoCatchUpHandle?: number;
  private zegoCatchUpAttempts = 0;
  private audioUnlockContext?: AudioContext;

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly api: ApiService,
    private readonly session: SessionService,
    private readonly ngZone: NgZone,
    private readonly cdr: ChangeDetectorRef,
  ) {}

  ngOnInit(): void {
    const user = this.session.getSession();
    if (!user) {
      this.router.navigate(['/']);
      return;
    }

    this.classId = Number(this.route.snapshot.paramMap.get('id') || 0);
    this.isTeacher = user?.role === 'teacher';
    this.displayName = user.userName;
    this.currentUserId = user.userId;

    this.api.getClassById(this.classId).subscribe({
      next: (cls) => {
        this.liveClass = cls;
        this.roomId = cls.meetingLink || `class-${cls.id}`;
        const isLive = cls.status === 'ONGOING' || !!cls.isLive;
        this.sessionPhase = isLive ? 'LIVE' : 'LOBBY';
        this.loadingRoom = false;
        if (this.isBrowser) {
          console.info('[LiveRoom] class loaded', {
            classId: this.classId,
            roomId: this.roomId,
            backendBaseUrl: this.getBackendBaseUrl(),
            apiBaseUrl: this.getApiBaseUrl(),
            websocketBaseUrl: this.getBackendSocketUrl(),
            role: this.isTeacher ? 'teacher' : 'student',
          });
        }
        this.refreshPolls();
        if (this.isBrowser) {
          this.connectSocket();
          this.liveClockHandle = window.setInterval(() => {
            if (this.sessionPhase === 'LIVE') {
              this.cdr.detectChanges();
            }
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
    this.leaveRoom(false);
    this.socket?.close();
    this.socket = undefined;
    this.autoJoinSent = false;
    if (this.liveClockHandle) {
      clearInterval(this.liveClockHandle);
      this.liveClockHandle = undefined;
    }
    this.stopZegoCatchUpPolling();
    void this.leaveZegoRoom();
  }

  togglePollPanel(): void {
    this.sidebarTab = 'polls';
  }

  toggleParticipantsPanel(): void {
    this.sidebarTab = 'students';
  }

  toggleChatPanel(): void {
    this.sidebarTab = 'chat';
  }

  selectSidebarTab(tab: 'chat' | 'students' | 'polls'): void {
    this.sidebarTab = tab;
  }

  joinRoom(): void {
    if (!this.displayName.trim()) return;
    if (!this.socket || this.socket.readyState !== WebSocket.OPEN) {
      this.roomError = 'Signaling websocket is not connected yet.';
      return;
    }

    const user = this.session.getSession();
    if (!user) return;

    this.sendSignal('join-room', {
      roomId: this.roomId,
      userId: String(this.currentUserId),
      teacherId: String(this.liveClass?.teacherId ?? this.currentUserId),
      userName: this.displayName.trim(),
      role: this.isTeacher ? 'teacher' : 'student',
    });
    if (this.isTeacher) {
      this.api.teacherJoinClass(this.classId).subscribe();
    } else {
      this.api.studentJoinClass(this.classId, this.currentUserId).subscribe();
    }
    this.primePlayback();
    void this.joinZegoRoom();
  }

  async startBroadcast(): Promise<void> {
    if (!this.isTeacher || !this.joined) return;
    try {
      await this.joinZegoRoom();
      await this.ensureLocalMedia();
      await this.startZegoPublishing();
      const updated = await firstValueFrom(this.api.startClass(this.classId));
      this.liveClass = updated;
      this.liveClass.isLive = true;
      this.sessionPhase = 'LIVE';
      this.liveStartedAt = Date.now();
      this.sendSignal('start-broadcast', { roomId: this.roomId });
    } catch (err: any) {
      const msg = err?.error?.message || err?.message;
      this.roomError = msg || 'Unable to start live broadcast.';
    }
  }

  async stopBroadcast(): Promise<void> {
    if (!this.isTeacher || !this.joined) return;
    if (this.recording) {
      this.stopRecording();
    }
    if (this.screenSharing) {
      await this.stopTeacherScreenShare();
    }
    void this.stopZegoPublishing();
    this.sessionPhase = 'LOBBY';
    this.liveStartedAt = 0;
    this.sendSignal('stop-broadcast', { roomId: this.roomId });
    this.api.endClass(this.classId).subscribe({
      next: (updated) => (this.liveClass = updated),
    });
    this.stopZegoCatchUpPolling();
    this.cleanupRemoteVideo();
  }
  async toggleMic(): Promise<void> {
    if (!this.joined) return;

    if (this.isTeacher) {
      if (!this.localStream) {
        await this.ensureLocalMedia();
      }
      const track = this.localStream?.getAudioTracks()[0];
      if (!track) return;
      track.enabled = !track.enabled;
      this.micOn = track.enabled;
      return;
    }

    if (!this.localStream) {
      try {
        this.localStream = await navigator.mediaDevices.getUserMedia({ audio: true, video: false });
        this.localStream.getTracks().forEach((track: MediaStreamTrack) => {
          track.enabled = true;
        });
        this.micOn = true;
      } catch {
        this.roomError = 'Microphone permission denied.';
      }
      return;
    }

    const track = this.localStream.getAudioTracks()[0];
    if (!track) return;
    track.enabled = !track.enabled;
    this.micOn = track.enabled;
  }

  async toggleCamera(): Promise<void> {
    if (!this.isTeacher || !this.joined) return;
    await this.ensureLocalMedia();
    const zegoStream = this.localStream as any;
    if (!zegoStream) return;

    try {
      if (this.cameraOn) {
        if (typeof zegoStream.stopCaptureVideo === 'function') {
          await zegoStream.stopCaptureVideo();
        }
        this.cameraOn = false;
      } else {
        if (typeof zegoStream.startCaptureCameraAndMicrophone === 'function') {
          await zegoStream.startCaptureCameraAndMicrophone();
        } else if (typeof zegoStream.startCaptureCamera === 'function') {
          await zegoStream.startCaptureCamera();
        }
        this.cameraOn = true;
        this.micOn = true;
      }

      if (!this.screenSharing && this.zegoEngine?.updatePublishingStream) {
        await this.zegoEngine.updatePublishingStream(
          zegoStream,
          this.cameraOn ? 2 : 0,
        );
      }
      this.attachTeacherPreview();
      if (this.screenSharing) {
        this.attachTeacherScreenPreview();
      }
    } catch {
      this.roomError = 'Unable to switch teacher camera.';
    }
  }

  async toggleScreenShare(): Promise<void> {
    if (!this.isTeacher || this.sessionPhase !== 'LIVE') return;

    if (this.screenSharing) {
      await this.stopTeacherScreenShare();
      return;
    }

    try {
      await this.ensureLocalMedia();
      const cameraStream = this.localStream as any;
      if (!cameraStream) return;

      if (this.screenShareStream) {
        await this.stopTeacherScreenShare();
      }

      const engine = await this.ensureZegoEngine();
      const shareStream = await engine.createZegoStream();
      this.screenShareStream = shareStream;
      this.zegoScreenStreamId = `liveclass-${this.classId}-${this.currentUserId}-screen`;

      const result = typeof shareStream.startCaptureScreenWithAudio === 'function'
        ? await shareStream.startCaptureScreenWithAudio()
        : await shareStream.startCaptureScreen();

      if (typeof result?.errorCode === 'number' && result.errorCode !== 0) {
        throw new Error(result.extendedData || 'Unable to start screen sharing.');
      }

      shareStream.on?.('screenSharingEnded', async () => {
        if (this.isTeacher) {
          await this.stopTeacherScreenShare();
        }
      });

      if (this.zegoEngine?.startPublishingStream) {
        await this.zegoEngine.startPublishingStream(this.zegoScreenStreamId, shareStream);
      }
      this.screenSharing = true;
      this.cameraOn = true;
      this.scheduleStageSync();
    } catch {
      this.roomError = 'Screen sharing was cancelled.';
      this.screenSharing = false;
      this.zegoScreenStreamId = '';
    }
  }

  async startRecording(): Promise<void> {
    if (!this.isTeacher || this.recording || !this.joined || this.sessionPhase !== 'LIVE') return;
    this.chunks = [];
    this.recordingStatus = '';
    this.recordingStarted = Date.now();

    try {
      await this.ensureLocalMedia();
      this.syncStageViews();
      await this.syncStageRenderFrame();

      const stageStream = await this.buildRecordingStageStream();
      if (!stageStream || !stageStream.getVideoTracks().length) {
        this.recordingStatus = 'No video track available for recording.';
        return;
      }

      this.recordingVideoSourceStream = stageStream;
      const recordStream = new MediaStream(stageStream.getVideoTracks().map((track: MediaStreamTrack) => track.clone()));

      const audioSource = this.getRecordingAudioSource();
      const audioTrack = audioSource?.getAudioTracks()[0];
      if (audioTrack) {
        recordStream.addTrack(audioTrack.clone());
      }

      this.recordingStream = recordStream;

      const mimeTypes = ['video/webm;codecs=vp8,opus', 'video/webm;codecs=vp9,opus', 'video/webm'];
      const supported = mimeTypes.find((m) => (window as any).MediaRecorder?.isTypeSupported?.(m));
      const recorderOptions: MediaRecorderOptions = supported
        ? { mimeType: supported, videoBitsPerSecond: 450000, audioBitsPerSecond: 64000 }
        : { videoBitsPerSecond: 450000, audioBitsPerSecond: 64000 };
      this.recorder = new MediaRecorder(recordStream, recorderOptions);

      this.recorder.ondataavailable = (e) => {
        if (e.data.size > 0) this.chunks.push(e.data);
      };

      this.recorder.onstop = () => {
        const blob = new Blob(this.chunks, { type: 'video/webm' });
        const duration = Math.max(1, Math.floor((Date.now() - this.recordingStarted) / 1000));
        if (!blob || blob.size === 0) {
          this.recordingStatus = 'Recording stopped, but file is empty.';
          this.recordingStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
          this.recordingVideoSourceStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
          this.recordingAudioStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
          this.recordingStream = undefined;
          this.recordingVideoSourceStream = undefined;
          this.recordingAudioStream = undefined;
          return;
        }
        this.recordingStatus = 'Recording stopped. Saving...';
        this.api.uploadRecording(this.classId, blob, duration).subscribe({
          next: () => (this.recordingStatus = 'Recording saved to database.'),
          error: (err) => {
            const msg = err?.error?.message || err?.message || 'Upload failed';
            this.recordingStatus = `Recording upload failed: ${msg}`;
          },
        });
        this.recordingStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
        this.recordingVideoSourceStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
        this.recordingAudioStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
        if (this.recordingCanvasFrameHandle) {
          clearTimeout(this.recordingCanvasFrameHandle);
          this.recordingCanvasFrameHandle = undefined;
        }
        this.recordingMainPreview = undefined;
        this.recordingThumbPreview = undefined;
        this.recordingStream = undefined;
        this.recordingVideoSourceStream = undefined;
        this.recordingAudioStream = undefined;
      };

      this.recorder.start(1000);
      this.recording = true;
      this.recordingStatus = 'Recording started...';
    } catch {
      this.recordingStatus = 'Unable to start recording.';
      this.recording = false;
      this.recorder = undefined;
      this.recordingStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
      this.recordingVideoSourceStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
      this.recordingAudioStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
      if (this.recordingCanvasFrameHandle) {
        clearTimeout(this.recordingCanvasFrameHandle);
        this.recordingCanvasFrameHandle = undefined;
      }
      this.recordingMainPreview = undefined;
      this.recordingThumbPreview = undefined;
      this.recordingStream = undefined;
      this.recordingVideoSourceStream = undefined;
      this.recordingAudioStream = undefined;
    }
  }
  stopRecording(): void {
    if (!this.recording || !this.recorder) return;
    const recorder = this.recorder;
    this.recorder = undefined;
    this.recording = false;
    this.recordingStatus = 'Stopping recording...';
    try {
      if (recorder.state === 'recording') {
        recorder.requestData();
        recorder.stop();
      }
    } catch {
      this.recordingStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
      this.recordingVideoSourceStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
      this.recordingAudioStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
      if (this.recordingCanvasFrameHandle) {
        clearTimeout(this.recordingCanvasFrameHandle);
        this.recordingCanvasFrameHandle = undefined;
      }
      this.recordingMainPreview = undefined;
      this.recordingThumbPreview = undefined;
      this.recordingStream = undefined;
      this.recordingVideoSourceStream = undefined;
      this.recordingAudioStream = undefined;
      this.recordingStatus = 'Recording stopped.';
    }
  }

  sendChat(): void {
    const text = this.chatInput.trim();
    if (!text || !this.joined || this.sessionPhase !== 'LIVE') return;

    const id = `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
    this.chatMessages = [...this.chatMessages, { id, userName: this.displayName, text }].slice(-200);
    this.pendingChat.set(id, { id, expiresAt: Date.now() + 10000 });

    this.sendSignal('chat-message', {
      id,
      roomId: this.roomId,
      userName: this.displayName,
      text,
      at: Date.now(),
    });
    this.chatInput = '';
  }

  sendReaction(emoji: string): void {
    if (!this.joined || this.sessionPhase !== 'LIVE') return;
    this.sendSignal('reaction', {
      roomId: this.roomId,
      userName: this.displayName,
      emoji,
      at: Date.now(),
    });
  }

  copyStudentLink(): void {
    if (!this.liveClass) return;
    const link = `${window.location.origin}/student/live-sessions/live-room/${this.liveClass.id}`;
    navigator.clipboard?.writeText(link);
  }

  refreshPolls(): void {
    this.api.getPollsByClass(this.classId).subscribe({
      next: (list) => (this.polls = list ?? []),
      error: () => (this.pollError = 'Unable to load polls.'),
    });
  }

  createPoll(): void {
    this.pollError = '';
    if (!this.isTeacher || !this.isPollsActive()) return;

    const options = [this.optionOne.trim(), this.optionTwo.trim(), this.optionThree.trim()].filter(Boolean);
    if (!this.question.trim() || options.length < 2) {
      this.pollError = 'Question and at least two options are required.';
      return;
    }

    this.api.createPoll({ liveClassId: this.classId, question: this.question.trim(), options }).subscribe({
      next: (poll) => {
        this.polls = [poll, ...this.polls];
        this.sendSignal('poll-updated', { roomId: this.roomId, poll });
        this.question = '';
        this.optionOne = '';
        this.optionTwo = '';
        this.optionThree = '';
      },
      error: (err) => {
        this.pollError = err?.error?.message || 'Unable to create poll.';
      },
    });
  }

  vote(pollId: number, option: string): void {
    if (this.isTeacher) return;
    if (!this.currentUserId) return;
    this.api.votePoll(pollId, { studentId: this.currentUserId, option }).subscribe({
      next: (updated) => {
        this.replacePoll(updated);
        this.sendSignal('poll-updated', { roomId: this.roomId, poll: updated });
      },
    });
  }

  closePoll(pollId: number): void {
    if (!this.isTeacher) return;
    this.api.closePoll(pollId).subscribe({
      next: (updated) => {
        this.replacePoll(updated);
        this.sendSignal('poll-updated', { roomId: this.roomId, poll: updated });
      },
    });
  }

  isPollsActive(): boolean {
    return this.sessionPhase === 'LIVE';
  }

  totalVotes(poll: Poll): number {
    return Object.values(poll.votes || {}).reduce((sum, v) => sum + (Number(v) || 0), 0);
  }

  optionVotes(poll: Poll, option: string): number {
    return Number(poll.votes?.[option] || 0);
  }

  participantInitial(name: string): string {
    return (name || '?').charAt(0).toUpperCase();
  }

  goBack(): void {
    this.leaveRoom(false);
    this.router.navigate([this.isTeacher ? '/instructor/live-sessions' : '/student/live-sessions']);
  }

  leaveRoom(navigate = true): void {
    if (this.joined) {
      if (this.isTeacher) {
        this.api.teacherLeaveClass(this.classId).subscribe();
      } else {
        this.api.studentLeaveClass(this.classId, this.currentUserId || 0).subscribe();
      }
    }

    this.joined = false;
    this.sessionPhase = 'ENDED';
    this.liveStartedAt = 0;
    if (this.recording) {
      this.stopRecording();
    }
    this.cleanupMedia();
    this.cleanupRemoteVideo();
    void this.leaveZegoRoom();

    this.socket?.close();
    this.socket = undefined;
    if (this.liveClockHandle) {
      clearInterval(this.liveClockHandle);
      this.liveClockHandle = undefined;
    }

    if (navigate) {
      this.router.navigate([this.isTeacher ? '/instructor/live-sessions' : '/student/live-sessions']);
    }
  }

  private connectSocket(): void {
    this.socketUrl = this.getBackendSocketUrl();
    this.socket = new WebSocket(this.socketUrl);

    this.socket.onopen = () => {
      this.roomError = '';
      this.tryAutoJoinRoom();
    };

    this.socket.onerror = () => {
      this.ngZone.run(() => {
        this.roomError = `Unable to connect Spring Boot websocket (${this.socketUrl}).`;
        this.joined = false;
        this.sessionPhase = 'LOBBY';
        this.autoJoinSent = false;
        this.cdr.detectChanges();
      });
    };

    this.socket.onclose = () => {
      this.ngZone.run(() => {
        if (this.sessionPhase !== 'ENDED') {
          this.joined = false;
          this.sessionPhase = 'LOBBY';
        }
        this.autoJoinSent = false;
        this.cdr.detectChanges();
      });
    };

    this.socket.onmessage = (event: MessageEvent<string>) => {
      this.ngZone.run(() => {
        let packet: any;
        try {
          packet = JSON.parse(event.data || '{}');
        } catch {
          return;
        }

        const type = packet?.event;
        const payload = packet?.payload ?? {};
        if (!type) {
          return;
        }

        switch (type) {
          case 'room-error': {
            this.roomError = payload?.message ?? 'Room join failed.';
            this.joined = false;
            this.sessionPhase = 'LOBBY';
            this.autoJoinSent = false;
            break;
          }
          case 'room-joined': {
            this.socketId = payload?.socketId || this.socketId;
            this.joined = true;
            this.sessionPhase = payload?.broadcastStarted ? 'LIVE' : 'LOBBY';
            break;
          }
          case 'broadcast-status': {
            this.teacherSocketId = payload?.teacherSocketId || this.teacherSocketId;
            const started = !!payload?.started;
            this.sessionPhase = started ? 'LIVE' : 'LOBBY';
            if (started && !this.liveStartedAt) {
              this.liveStartedAt = Date.now();
            }
            if (!started && !this.isTeacher) {
              this.cleanupRemoteVideo();
            } else if (started && !this.isTeacher) {
              void this.catchUpZegoRoomStreams();
            }
            break;
          }
          case 'participants-update': {
            this.participants = payload?.participants ?? [];
            this.teacherSocketId = payload?.teacherSocketId || this.teacherSocketId;
            break;
          }
          case 'chat-message': {
            const id = payload?.id || `${Date.now()}`;
            this.chatMessages = [...this.chatMessages, { id, userName: payload.userName, text: payload.text }].slice(-200);
            break;
          }
          case 'reaction': {
            this.reactionFeed = [
              {
                at: String(payload?.at || Date.now()),
                userName: payload?.userName || 'User',
                emoji: payload?.emoji || '',
              },
              ...this.reactionFeed,
            ].slice(0, 20);
            break;
          }
          case 'poll-updated': {
            if (payload?.poll) {
              this.replacePoll(payload.poll as Poll);
            }
            break;
          }
          default:
            break;
        }

        this.cdr.detectChanges();
      });
    };
  }

  private getBackendSocketUrl(): string {
    return `${environment.apiUrl.replace(/^http/, 'ws')}/ws/live-classes`;
  }

  private getBackendBaseUrl(): string {
    return environment.apiUrl;
  }

  private getApiBaseUrl(): string {
    return `${environment.apiUrl}/api`;
  }
  private sendSignal(event: string, payload: any): void {
    if (!this.socket || this.socket.readyState !== WebSocket.OPEN) {
      return;
    }
    this.socket.send(JSON.stringify({ event, payload }));
  }

  private tryAutoJoinRoom(): void {
    if (this.joined || this.autoJoinSent) {
      return;
    }
    if (!this.displayName.trim() || !this.socket || this.socket.readyState !== WebSocket.OPEN) {
      return;
    }

    this.autoJoinSent = true;
    this.joinRoom();
  }

  private async joinZegoRoom(): Promise<void> {
    try {
      if (!this.liveClass || !this.isBrowser || this.zegoLoggedIn) {
        return;
      }

      const engine = await this.ensureZegoEngine();
      console.info('[LiveRoom][ZEGO] requesting token', {
        roomId: this.roomId,
        userId: this.currentUserId,
        role: this.isTeacher ? 'teacher' : 'student',
        displayName: this.displayName.trim() || 'User',
      });
      const tokenResponse = await firstValueFrom(
        this.api.getZegoToken({
          roomId: this.roomId,
          userId: String(this.currentUserId),
          userName: this.displayName.trim() || 'User',
          role: this.isTeacher ? 'teacher' : 'student',
          effectiveTimeInSeconds: 3600,
        }),
      );

      const user = {
        userID: String(this.currentUserId),
        userName: this.displayName.trim() || 'User',
      };
      const config = {
        token: tokenResponse.token,
        maxMemberCount: 1000,
        userUpdate: true,
        isUserStatusNotify: true,
      };

      engine.on?.('roomStreamUpdate', async (_roomId: string, updateType: string, streamList: any[]) => {
        console.info('[LiveRoom][ZEGO] roomStreamUpdate', {
          roomId: _roomId,
          updateType,
          streams: (streamList ?? []).map((item) => item?.streamID || item?.streamId || item?.stream_id || item?.id_name || item?.user_id),
        });
        if (updateType === 'ADD') {
          for (const item of streamList ?? []) {
            const streamID = item?.streamID || item?.streamId || item?.stream_id || item?.id_name || item?.user_id;
            if (!streamID || this.isOwnStreamId(streamID) || this.zegoRemoteStreamIds.has(streamID)) {
              continue;
            }
            try {
              const remoteStream = await engine.startPlayingStream(streamID);
              this.zegoRemoteStreamIds.add(streamID);
              this.assignRemoteStream(streamID, remoteStream);
              this.syncStageViews();
            } catch {
              // ignore
            }
          }
        } else if (updateType === 'DELETE') {
          for (const item of streamList ?? []) {
            const streamID = item?.streamID || item?.streamId || item?.stream_id || item?.id_name || item?.user_id;
            if (!streamID) continue;
            try {
              engine.stopPlayingStream(streamID);
            } catch {
              // ignore
            }
            this.zegoRemoteStreamIds.delete(streamID);
            this.clearRemoteStream(streamID);
            this.syncStageViews();
          }
        }
      });

      engine.on?.('playerVideoTrackUpdate', (streamID: string, track: MediaStreamTrack) => {
        if (!streamID || this.isOwnStreamId(streamID) || !track) {
          return;
        }
        const state = this.remoteTrackMap.get(streamID) || {};
        state.video = track;
        this.remoteTrackMap.set(streamID, state);
        this.updateRemoteStreamFromTracks(streamID);
      });

      engine.on?.('playerAudioTrackUpdate', (streamID: string, track: MediaStreamTrack) => {
        if (!streamID || this.isOwnStreamId(streamID) || !track) {
          return;
        }
        const state = this.remoteTrackMap.get(streamID) || {};
        state.audio = track;
        this.remoteTrackMap.set(streamID, state);
        this.updateRemoteStreamFromTracks(streamID);
      });

      engine.on?.('roomTokenWillExpire', async () => {
        try {
          const refreshed = await firstValueFrom(
            this.api.getZegoToken({
              roomId: this.roomId,
              userId: String(this.currentUserId),
              userName: this.displayName.trim() || 'User',
              role: this.isTeacher ? 'teacher' : 'student',
              effectiveTimeInSeconds: 3600,
            }),
          );
          await engine.renewToken?.(this.roomId, refreshed.token);
        } catch {
          // ignore
        }
      });

      engine.on?.('screenSharingEnded', async () => {
        if (!this.isTeacher) {
          return;
        }
        try {
          await this.stopTeacherScreenShare();
        } catch {
          // ignore
        }
      });

      const loginResult = await engine.loginRoom(this.roomId, tokenResponse.token, user, config);
      const loginError = typeof loginResult?.errorCode === 'number' ? loginResult.errorCode : 0;
      if (loginError !== 0) {
        throw new Error(`ZEGO login failed (${loginError})`);
      }
      this.zegoLoggedIn = true;
      console.info('[LiveRoom][ZEGO] login success', {
        roomId: this.roomId,
        userID: user.userID,
        isTeacher: this.isTeacher,
      });
      await this.catchUpZegoRoomStreams();

      if (this.isTeacher) {
        await this.ensureLocalMedia();
        if (this.liveClass?.status === 'ONGOING' && !this.zegoCameraStreamId) {
          await this.startZegoPublishing();
          this.liveStartedAt = Date.now();
          this.sendSignal('start-broadcast', { roomId: this.roomId });
        }
      } else if (!this.remoteCameraStream && !this.remoteScreenStream) {
        this.startZegoCatchUpPolling();
      }
    } catch (err: any) {
      this.autoJoinSent = false;
      this.joined = false;
      this.roomError = err?.error?.message || err?.message || 'Unable to connect to ZEGOCLOUD.';
    }
  }

  private async ensureZegoEngine(): Promise<any> {
    if (this.zegoEngine) {
      return this.zegoEngine;
    }

    if (this.zegoEnginePromise) {
      return this.zegoEnginePromise;
    }

    this.zegoEnginePromise = (async () => {
      if (!this.isBrowser) {
        throw new Error('ZEGOCLOUD SDK cannot be initialized on the server.');
      }

      const config = await this.ensureZegoConfig();
      const { ZegoExpressEngine } = await import('zego-express-engine-webrtc');
      this.zegoEngine = new ZegoExpressEngine(config.appId, config.serverUrl);
      return this.zegoEngine;
    })();

    return this.zegoEnginePromise;
  }

  private async ensureZegoConfig(): Promise<ZegoConfigResponse> {
    if (this.zegoConfig) {
      return this.zegoConfig;
    }

    if (this.zegoConfigPromise) {
      return this.zegoConfigPromise;
    }

    this.zegoConfigPromise = firstValueFrom(this.api.getZegoConfig()).then((config) => {
      if (!config?.appId || !config?.serverUrl) {
        throw new Error('Invalid Zego config returned from backend.');
      }
      this.zegoConfig = config;
      return config;
    });

    return this.zegoConfigPromise;
  }

  private async startZegoPublishing(): Promise<void> {
    if (!this.isTeacher || !this.zegoLoggedIn || !this.localStream) {
      return;
    }

    this.zegoCameraStreamId = `liveclass-${this.classId}-${this.currentUserId}-camera`;
    const engine = await this.ensureZegoEngine();
    console.info('[LiveRoom][ZEGO] start publishing camera', {
      streamId: this.zegoCameraStreamId,
      roomId: this.roomId,
      cameraOn: this.cameraOn,
      micOn: this.micOn,
      screenSharing: this.screenSharing,
    });
    await engine.startPublishingStream(this.zegoCameraStreamId, this.localStream);
    console.info('[LiveRoom][ZEGO] camera publishing started', { streamId: this.zegoCameraStreamId });
    this.syncStageViews();
  }

  private async catchUpZegoRoomStreams(): Promise<void> {
    if (!this.zegoEngine || !this.zegoLoggedIn || !this.roomId) {
      return;
    }

    const roomModules = this.zegoEngine?.rtm?.getRoomModules?.(this.roomId);
    const liveRoomHandler = roomModules?.liveRoomHandler;
    if (!roomModules || !liveRoomHandler?.getStreamList) {
      return;
    }

    await new Promise<void>((resolve) => {
      const applyStreams = async (payload: any) => {
        const rawList =
          payload?.body?.stream_info_list ||
          payload?.body?.streamList ||
          payload?.body?.stream_list ||
          payload?.stream_info_list ||
          payload?.streamList ||
          payload?.stream_list ||
          [];

        const streams = Array.isArray(rawList) ? rawList : [];
        console.info('[LiveRoom][ZEGO] catchUp room streams', {
          roomId: this.roomId,
          count: streams.length,
          raw: streams.map((item) => item?.stream_id || item?.streamID || item?.streamId || item?.id_name || item?.user_id),
        });
        for (const item of streams) {
          const streamID =
            item?.stream_id ||
            item?.streamID ||
            item?.streamId ||
            item?.id_name ||
            item?.user_id;

          if (!streamID || this.isOwnStreamId(streamID) || this.zegoRemoteStreamIds.has(streamID)) {
            continue;
          }

          try {
            const remoteStream = await this.zegoEngine.startPlayingStream(streamID);
            this.zegoRemoteStreamIds.add(streamID);
            this.assignRemoteStream(streamID, remoteStream);
            console.info('[LiveRoom][ZEGO] started playing remote stream', { streamID });
          } catch {
            // ignore and keep trying through live updates
          }
        }

        this.syncStageViews();
        if (!this.remoteCameraStream && !this.remoteScreenStream) {
          this.startZegoCatchUpPolling();
        } else {
          this.stopZegoCatchUpPolling();
        }
        resolve();
      };

      try {
        liveRoomHandler.getStreamList({}, (msg: any) => void applyStreams(msg), () => resolve(), roomModules);
      } catch {
        resolve();
      }
    });
  }

  private async stopZegoPublishing(): Promise<void> {
    if (!this.zegoEngine) {
      return;
    }

    try {
      if (this.zegoCameraStreamId) {
        await this.zegoEngine.stopPublishingStream(this.zegoCameraStreamId);
      }
      if (this.zegoScreenStreamId) {
        await this.zegoEngine.stopPublishingStream(this.zegoScreenStreamId);
      }
    } catch {
      // ignore
    }
    this.zegoCameraStreamId = '';
    this.zegoScreenStreamId = '';
  }

  private async leaveZegoRoom(): Promise<void> {
    if (!this.zegoEngine) {
      return;
    }

    try {
      await this.stopZegoPublishing();
      await this.zegoEngine.logoutRoom(this.roomId);
    } catch {
      // ignore
    } finally {
      this.zegoLoggedIn = false;
      this.zegoRemoteStreamIds.clear();
      this.stopZegoCatchUpPolling();
    }
  }

  private async ensureLocalMedia(forceRefresh = false): Promise<void> {
    if (this.localStream && !forceRefresh) {
      if (this.isTeacher) {
        this.attachTeacherPreview();
      }
      return;
    }

    if (this.localStream) {
      try {
        if (typeof this.localStream.destroy === 'function') {
          this.localStream.destroy();
        } else if (typeof this.localStream.getTracks === 'function') {
          this.localStream.getTracks().forEach((t: MediaStreamTrack) => t.stop());
        }
      } catch {
        // ignore
      }
      this.localStream = undefined;
    }

    if (!this.isTeacher) {
      this.localStream = await navigator.mediaDevices.getUserMedia({ video: false, audio: true });
      this.micOn = true;
      this.cameraOn = false;
      return;
    }

    const engine = await this.ensureZegoEngine();
    const localStream = await engine.createZegoStream();
    this.localStream = localStream;

    if (typeof localStream.startCaptureCameraAndMicrophone === 'function') {
      const captureResult = await localStream.startCaptureCameraAndMicrophone();
      if (typeof captureResult?.errorCode === 'number' && captureResult.errorCode !== 0) {
        throw new Error(captureResult.extendedData || 'Unable to access camera and microphone.');
      }
    }

    this.micOn = true;
    this.cameraOn = true;
    this.attachTeacherPreview();
  }

  private attachTeacherPreview(): void {
    this.syncStageViews();
  }

  private attachTeacherScreenPreview(): void {
    this.syncStageViews();
  }

  private async stopTeacherScreenShare(): Promise<void> {
    if (!this.isTeacher || !this.screenShareStream) {
      return;
    }

    const shareStream = this.screenShareStream as any;
    try {
      const streamId = this.zegoScreenStreamId;
      this.stopLocalStreamPlayback(shareStream);
      if (typeof shareStream.destroy === 'function') {
        shareStream.destroy();
      }
      if (this.zegoEngine && streamId) {
        await this.zegoEngine.stopPublishingStream(streamId);
      }
      this.zegoScreenStreamId = '';
      this.screenSharing = false;
      this.cameraOn = !!this.localStream;
      this.screenShareStream = undefined;
      this.scheduleStageSync();
    } catch {
      this.roomError = 'Unable to stop screen sharing.';
      this.screenSharing = true;
    }
  }

  private replaceVideoTrack(track: MediaStreamTrack): void {
  }

  private cleanupMedia(): void {
    if (this.zegoEngine && this.localStream && typeof this.zegoEngine.destroyStream === 'function') {
      try {
        this.stopLocalStreamPlayback(this.localStream as any);
        void this.zegoEngine.destroyStream(this.localStream);
      } catch {
        // ignore
      }
    }
    if (this.screenShareStream && typeof this.screenShareStream.destroy === 'function') {
      try {
        this.stopLocalStreamPlayback(this.screenShareStream as any);
        this.screenShareStream.destroy();
      } catch {
        // ignore
      }
    }
    this.localStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
    this.localStream = undefined;
    this.screenShareStream = undefined;
    this.remoteCameraStream = undefined;
    this.remoteScreenStream = undefined;
    this.remoteTrackMap.clear();
    this.micOn = false;
    this.cameraOn = false;
    this.screenSharing = false;
    if (this.localVideo?.nativeElement) this.localVideo.nativeElement.srcObject = null;
    if (this.remoteVideo?.nativeElement) this.remoteVideo.nativeElement.srcObject = null;
    if (this.recordingCanvasFrameHandle) {
      clearTimeout(this.recordingCanvasFrameHandle);
      this.recordingCanvasFrameHandle = undefined;
    }
    this.recordingMainPreview?.pause();
    this.recordingMainPreview?.removeAttribute('src');
    this.recordingMainPreview?.load();
    this.recordingThumbPreview?.pause();
    this.recordingThumbPreview?.removeAttribute('src');
    this.recordingThumbPreview?.load();
    this.recordingMainPreview = undefined;
    this.recordingThumbPreview = undefined;
    this.recordingCanvasContext = null;
  }

  private cleanupRemoteVideo(): void {
    this.remoteStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
    this.remoteStream = undefined;
    if (this.remoteVideo?.nativeElement) {
      this.remoteVideo.nativeElement.srcObject = null;
    }
  }

  private isOwnStreamId(streamID: string): boolean {
    if (!streamID) return false;
    return (
      streamID === this.zegoCameraStreamId ||
      streamID === this.zegoScreenStreamId ||
      streamID === `liveclass-${this.classId}-${this.currentUserId}-camera` ||
      streamID === `liveclass-${this.classId}-${this.currentUserId}-screen`
    );
  }

  private assignRemoteStream(streamID: string, stream: MediaStream): void {
    if (streamID.includes('-screen')) {
      this.remoteScreenStream = stream;
      this.screenSharing = true;
    } else {
      this.remoteCameraStream = stream;
    }
    this.remoteStream = stream;
    this.scheduleStageSync();
  }

  private updateRemoteStreamFromTracks(streamID: string): void {
    const state = this.remoteTrackMap.get(streamID);
    if (!state) {
      return;
    }

    const tracks = [state.video, state.audio].filter((track): track is MediaStreamTrack => !!track);
    if (!tracks.length) {
      return;
    }

    try {
      this.assignRemoteStream(streamID, new MediaStream(tracks));
    } catch {
      // ignore
    }
  }

  private clearRemoteStream(streamID: string): void {
    this.remoteTrackMap.delete(streamID);
    if (streamID.includes('-screen')) {
      this.remoteScreenStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
      this.remoteScreenStream = undefined;
      this.screenSharing = false;
      this.zegoScreenStreamId = '';
    } else {
      this.remoteCameraStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
      this.remoteCameraStream = undefined;
      if (this.isTeacher) {
        this.zegoCameraStreamId = '';
      }
    }
  }

  private startZegoCatchUpPolling(): void {
    if (this.isTeacher || !this.isBrowser || this.zegoCatchUpHandle) {
      return;
    }

    this.zegoCatchUpAttempts = 0;
    this.zegoCatchUpHandle = window.setInterval(() => {
      if (!this.zegoLoggedIn || this.remoteCameraStream || this.remoteScreenStream) {
        this.stopZegoCatchUpPolling();
        return;
      }

      this.zegoCatchUpAttempts += 1;
      void this.catchUpZegoRoomStreams();

      if (this.zegoCatchUpAttempts >= 15) {
        this.stopZegoCatchUpPolling();
      }
    }, 1000);
  }

  private stopZegoCatchUpPolling(): void {
    if (this.zegoCatchUpHandle) {
      clearInterval(this.zegoCatchUpHandle);
      this.zegoCatchUpHandle = undefined;
    }
    this.zegoCatchUpAttempts = 0;
  }

  private scheduleStageSync(): void {
    if (!this.isBrowser) {
      return;
    }

    this.cdr.detectChanges();
    requestAnimationFrame(() => {
      this.syncStageViews();
      requestAnimationFrame(() => this.syncStageViews());
    });
  }

  private syncStageViews(): void {
    const mainVideo = this.remoteVideo?.nativeElement;
    const thumbVideo = this.localVideo?.nativeElement;
    const cameraAudio = this.cameraAudio?.nativeElement;

    const mainSource = this.getMainStageSource();
    const thumbSource = this.getThumbnailStageSource();
    const audioSource = this.getStageAudioSource();
    const mainMuted = true;
    const thumbMuted = true;

    if (mainVideo) {
      if (mainSource) {
        const rendered = this.playStreamOnVideoElement(mainSource, mainVideo);
        if (!rendered) {
          const fallbackStream = this.resolveMediaStream(mainSource);
          if (fallbackStream instanceof MediaStream) {
            mainVideo.srcObject = fallbackStream;
            mainVideo.muted = mainMuted;
            mainVideo.volume = mainMuted ? 0 : 1;
            void mainVideo.play().catch(() => {});
          }
        }
        mainVideo.muted = mainMuted;
        mainVideo.volume = mainMuted ? 0 : 1;
      } else {
        mainVideo.pause();
        mainVideo.srcObject = null;
      }
    }

    if (thumbVideo) {
      if (thumbSource) {
        const thumbRendered = this.playStreamOnVideoElement(thumbSource, thumbVideo);
        if (!thumbRendered) {
          const fallbackStream = this.resolveMediaStream(thumbSource);
          if (fallbackStream instanceof MediaStream) {
            thumbVideo.srcObject = fallbackStream;
          }
        }
        thumbVideo.muted = thumbMuted;
        thumbVideo.volume = 0;
        void thumbVideo.play().catch(() => {});
      } else {
        thumbVideo.pause();
        thumbVideo.srcObject = null;
      }
    }

    if (cameraAudio) {
      if (!this.isTeacher && audioSource) {
        cameraAudio.srcObject = this.extractAudioOnlyStream(audioSource) || null;
        cameraAudio.muted = false;
        cameraAudio.volume = 1;
        void cameraAudio.play().catch(() => {});
      } else {
        cameraAudio.pause();
        cameraAudio.srcObject = null;
      }
    }
  }

  private getLocalCameraVideoTrack(): MediaStreamTrack | undefined {
    const localStream = this.resolveMediaStream(this.localStream);
    return localStream?.getVideoTracks()[0];
  }

  private getMainStageSource(): any {
    if (this.screenSharing) {
      return this.isTeacher ? this.screenShareStream : this.remoteScreenStream || this.remoteCameraStream;
    }
    return this.isTeacher ? this.localStream : this.remoteCameraStream;
  }

  private getThumbnailStageSource(): any {
    if (!this.screenSharing) {
      return undefined;
    }
    return this.isTeacher ? this.localStream : this.remoteCameraStream;
  }

  shouldShowThumbnailTile(): boolean {
    return !!this.getThumbnailStageSource();
  }

  private getStageAudioSource(): MediaStream | undefined {
    const source = this.screenSharing
      ? (this.isTeacher ? this.localStream : this.remoteScreenStream || this.remoteCameraStream || this.remoteStream)
      : (this.isTeacher ? this.localStream : this.remoteCameraStream || this.remoteStream);
    return this.resolveMediaStream(source);
  }

  private getRecordingAudioSource(): MediaStream | undefined {
    if (this.screenSharing && this.isTeacher) {
      return this.resolveMediaStream(this.localStream) ?? this.resolveMediaStream(this.screenShareStream);
    }

    return this.getStageAudioSource();
  }

  private async syncStageRenderFrame(): Promise<void> {
    this.syncStageViews();
    await new Promise<void>((resolve) => requestAnimationFrame(() => resolve()));
    await new Promise<void>((resolve) => requestAnimationFrame(() => resolve()));
  }

  private async buildRecordingStageStream(): Promise<MediaStream | undefined> {
    const visibleStage = await this.captureRecordingCanvasStream();
    if (visibleStage?.getVideoTracks().length) {
      return visibleStage;
    }

    return this.captureRecordingFromSources();
  }

  private async captureRecordingCanvasStream(): Promise<MediaStream | undefined> {
    const mainVideo = this.remoteVideo?.nativeElement;
    if (!mainVideo) {
      return undefined;
    }

    await this.waitForVideoFrame(mainVideo);
    if (!mainVideo.videoWidth || !mainVideo.videoHeight) {
      return undefined;
    }

    if (!this.recordingCanvas) {
      this.recordingCanvas = document.createElement('canvas');
    }

    const canvas = this.recordingCanvas;
    const width = mainVideo.videoWidth || mainVideo.clientWidth || 1280;
    const height = mainVideo.videoHeight || mainVideo.clientHeight || 720;
    if (!width || !height) {
      return undefined;
    }

    canvas.width = width;
    canvas.height = height;
    this.recordingCanvasContext = canvas.getContext('2d');
    if (!this.recordingCanvasContext) {
      return undefined;
    }

    const drawFrame = () => {
      const ctx = this.recordingCanvasContext;
      const canvasEl = this.recordingCanvas;
      const stage = this.remoteVideo?.nativeElement;
      const thumb = this.localVideo?.nativeElement;
      if (!ctx || !canvasEl || !stage) {
        this.recordingCanvasFrameHandle = window.setTimeout(drawFrame, 66) as unknown as number;
        return;
      }

      const stageWidth = stage.videoWidth || stage.clientWidth || canvasEl.width;
      const stageHeight = stage.videoHeight || stage.clientHeight || canvasEl.height;
      if (!stageWidth || !stageHeight) {
        this.recordingCanvasFrameHandle = window.setTimeout(drawFrame, 66) as unknown as number;
        return;
      }

      if (canvasEl.width !== stageWidth || canvasEl.height !== stageHeight) {
        canvasEl.width = stageWidth;
        canvasEl.height = stageHeight;
      }

      ctx.clearRect(0, 0, canvasEl.width, canvasEl.height);
      try {
        ctx.drawImage(stage, 0, 0, canvasEl.width, canvasEl.height);
        if (this.screenSharing && thumb && thumb.videoWidth && thumb.videoHeight) {
          const insetWidth = Math.max(220, Math.floor(canvasEl.width * 0.24));
          const insetHeight = Math.max(124, Math.floor(insetWidth * (thumb.videoHeight / Math.max(1, thumb.videoWidth))));
          const insetX = canvasEl.width - insetWidth - 24;
          const insetY = canvasEl.height - insetHeight - 24;
          ctx.save();
          ctx.shadowColor = 'rgba(0, 0, 0, 0.35)';
          ctx.shadowBlur = 16;
          ctx.fillStyle = 'rgba(10, 18, 34, 0.92)';
          ctx.fillRect(insetX - 6, insetY - 6, insetWidth + 12, insetHeight + 12);
          ctx.restore();
          ctx.drawImage(thumb, insetX, insetY, insetWidth, insetHeight);
        }
      } catch {
        // ignore draw errors while the video is switching sources
      }

      this.recordingCanvasFrameHandle = window.setTimeout(drawFrame, 33) as unknown as number;
    };

    if (this.recordingCanvasFrameHandle) {
      clearTimeout(this.recordingCanvasFrameHandle);
    }
    drawFrame();

    const canvasStream = canvas.captureStream?.(30);
    if (canvasStream instanceof MediaStream && canvasStream.getVideoTracks().length > 0) {
      return canvasStream;
    }

    return undefined;
  }

  private async captureRecordingFromSources(): Promise<MediaStream | undefined> {
    const mainSource = this.getMainStageSource();
    if (!mainSource) {
      return undefined;
    }

    const mainPreview = this.recordingMainPreview ?? this.createDetachedVideoElement();
    this.recordingMainPreview = mainPreview;
    const thumbSource = this.getThumbnailStageSource();
    const thumbPreview = thumbSource ? (this.recordingThumbPreview ?? this.createDetachedVideoElement()) : undefined;
    if (thumbPreview) {
      this.recordingThumbPreview = thumbPreview;
    }

    const mainAttached = this.playStreamOnVideoElement(mainSource, mainPreview);
    if (!mainAttached) {
      const mainStream = this.resolveMediaStream(mainSource);
      if (mainStream) {
        mainPreview.srcObject = this.cloneMediaStream(mainStream) || null;
      }
    }

    if (thumbPreview && thumbSource) {
      const thumbAttached = this.playStreamOnVideoElement(thumbSource, thumbPreview);
      if (!thumbAttached) {
        const thumbStream = this.resolveMediaStream(thumbSource);
        if (thumbStream) {
          thumbPreview.srcObject = this.cloneMediaStream(thumbStream) || null;
        }
      }
    }

    await this.waitForVideoFrame(mainPreview);
    if (!mainPreview.videoWidth || !mainPreview.videoHeight) {
      return undefined;
    }

    if (!this.recordingCanvas) {
      this.recordingCanvas = document.createElement('canvas');
    }
    this.recordingCanvas.width = mainPreview.videoWidth;
    this.recordingCanvas.height = mainPreview.videoHeight;
    this.recordingCanvasContext = this.recordingCanvas.getContext('2d');
    if (!this.recordingCanvasContext) {
      return undefined;
    }

    const drawFrame = () => {
      const ctx = this.recordingCanvasContext;
      const canvas = this.recordingCanvas;
      if (!ctx || !canvas) {
        this.recordingCanvasFrameHandle = window.setTimeout(drawFrame, 66) as unknown as number;
        return;
      }

      const stageWidth = mainPreview.videoWidth || canvas.width;
      const stageHeight = mainPreview.videoHeight || canvas.height;
      if (canvas.width !== stageWidth || canvas.height !== stageHeight) {
        canvas.width = stageWidth;
        canvas.height = stageHeight;
      }

      ctx.clearRect(0, 0, canvas.width, canvas.height);
      try {
        ctx.drawImage(mainPreview, 0, 0, canvas.width, canvas.height);
        if (this.screenSharing && thumbPreview && thumbPreview.videoWidth && thumbPreview.videoHeight) {
          const insetWidth = Math.max(220, Math.floor(canvas.width * 0.24));
          const insetHeight = Math.max(124, Math.floor(insetWidth * (thumbPreview.videoHeight / Math.max(1, thumbPreview.videoWidth))));
          const insetX = canvas.width - insetWidth - 24;
          const insetY = canvas.height - insetHeight - 24;
          ctx.save();
          ctx.shadowColor = 'rgba(0, 0, 0, 0.35)';
          ctx.shadowBlur = 16;
          ctx.fillStyle = 'rgba(10, 18, 34, 0.92)';
          ctx.fillRect(insetX - 6, insetY - 6, insetWidth + 12, insetHeight + 12);
          ctx.restore();
          ctx.drawImage(thumbPreview, insetX, insetY, insetWidth, insetHeight);
        }
      } catch {
        // ignore draw errors while the video is switching sources
      }

      this.recordingCanvasFrameHandle = window.setTimeout(drawFrame, 33) as unknown as number;
    };

    if (this.recordingCanvasFrameHandle) {
      clearTimeout(this.recordingCanvasFrameHandle);
    }
    drawFrame();

    const canvasStream = this.recordingCanvas.captureStream?.(30);
    if (canvasStream instanceof MediaStream && canvasStream.getVideoTracks().length > 0) {
      return canvasStream;
    }

    return undefined;
  }

  private createDetachedVideoElement(): HTMLVideoElement {
    const video = document.createElement('video');
    video.autoplay = true;
    video.playsInline = true;
    video.muted = true;
    video.preload = 'auto';
    return video;
  }

  private async waitForVideoFrame(video: HTMLVideoElement): Promise<void> {
    if (!video) {
      return;
    }

    for (let i = 0; i < 30 && (!video.videoWidth || !video.videoHeight); i++) {
      await new Promise<void>((resolve) => requestAnimationFrame(() => resolve()));
    }
  }

  private resolveMediaStream(candidate: any): MediaStream | undefined {
    if (!candidate) {
      return undefined;
    }
    if (candidate instanceof MediaStream) {
      return candidate;
    }
    const nestedCandidates = [
      candidate?.stream,
      candidate?.mediaStream,
      candidate?.audioCaptureStream,
      candidate?.videoCaptureStream,
      candidate?.zegoStream,
      candidate?.zegoStream?.stream,
      candidate?.zegoStream?.mediaStream,
      candidate?.zegoStream?.audioCaptureStream,
      candidate?.zegoStream?.videoCaptureStream,
    ];

    for (const nested of nestedCandidates) {
      if (nested instanceof MediaStream) {
        return nested;
      }
    }

    if (typeof candidate.getTracks === 'function') {
      return candidate as MediaStream;
    }

    return undefined;
  }

  private cloneMediaStream(stream?: MediaStream): MediaStream | undefined {
    if (!stream) {
      return undefined;
    }
    try {
      return new MediaStream(stream.getTracks().map((track: MediaStreamTrack) => track.clone()));
    } catch {
      return stream;
    }
  }

  private extractAudioOnlyStream(stream?: any): MediaStream | undefined {
    if (!stream) {
      return undefined;
    }

    const resolved = this.resolveMediaStream(stream) ?? stream;
    const tracks = typeof resolved.getAudioTracks === 'function' ? resolved.getAudioTracks() : [];
    if (!tracks.length) {
      return undefined;
    }

    try {
      return new MediaStream(tracks.map((track: MediaStreamTrack) => track.clone()));
    } catch {
      return undefined;
    }
  }

  private stopLocalStreamPlayback(source?: any): void {
    if (!source) {
      return;
    }

    try {
      if (typeof source.stopPlayCaptureVideo === 'function') {
        source.stopPlayCaptureVideo();
      }
      if (typeof source.stopVideo === 'function') {
        source.stopVideo();
      }
    } catch {
      // ignore
    }
  }

  private playStreamOnVideoElement(source: any, element: HTMLVideoElement): boolean {
    if (!source || !element) {
      return false;
    }

    try {
      const resolved = this.resolveMediaStream(source);
      if (resolved instanceof MediaStream) {
        element.srcObject = resolved;
        element.muted = true;
        element.volume = 0;
        void element.play().catch(() => {});
        return true;
      }

      if (typeof source.playVideo === 'function') {
        source.playVideo(element, { mirror: false, objectFit: 'cover' });
        element.muted = true;
        element.volume = 0;
        void element.play().catch(() => {});
        return true;
      }

      if (typeof source.zegoStream?.playVideo === 'function') {
        source.zegoStream.playVideo(element, { mirror: false, objectFit: 'cover' });
        element.muted = true;
        element.volume = 0;
        void element.play().catch(() => {});
        return true;
      }

      if (typeof source.playCaptureVideo === 'function') {
        source.playCaptureVideo(element, { mirror: false, objectFit: 'cover' });
        element.muted = true;
        element.volume = 0;
        void element.play().catch(() => {});
        return true;
      }

      if (typeof source.zegoStream?.playCaptureVideo === 'function') {
        source.zegoStream.playCaptureVideo(element, { mirror: false, objectFit: 'cover' });
        element.muted = true;
        element.volume = 0;
        void element.play().catch(() => {});
        return true;
      }
    } catch {
      // fall back to srcObject
    }

    const fallbackStream = this.resolveMediaStream(source);
    if (fallbackStream instanceof MediaStream) {
      element.srcObject = fallbackStream;
      element.muted = true;
      element.volume = 0;
      void element.play().catch(() => {});
      return true;
    }

    return false;
  }

  hostLabel(): string {
    const host = this.participants.find((participant) => participant.host)?.userName;
    if (this.isTeacher) {
      return `${this.displayName} - Host`;
    }
    return `${host || 'Host'} - Live`;
  }

  liveTimerLabel(): string {
    if (this.sessionPhase !== 'LIVE' || !this.liveStartedAt) {
      return '00:00';
    }

    const elapsedSeconds = Math.max(0, Math.floor((Date.now() - this.liveStartedAt) / 1000));
    const minutes = Math.floor(elapsedSeconds / 60);
    const seconds = elapsedSeconds % 60;
    return `${String(minutes).padStart(2, '0')}:${String(seconds).padStart(2, '0')}`;
  }

  private replacePoll(updated: Poll): void {
    const idx = this.polls.findIndex((p) => p.id === updated.id);
    if (idx === -1) {
      this.polls = [updated, ...this.polls];
      return;
    }
    const copy = [...this.polls];
    copy[idx] = updated;
    this.polls = copy;
  }

  private primePlayback(): void {
    if (!this.isBrowser || this.isTeacher) {
      return;
    }

    try {
      this.audioUnlockContext?.close().catch(() => {});
      this.audioUnlockContext = new AudioContext();
      const oscillator = this.audioUnlockContext.createOscillator();
      const gain = this.audioUnlockContext.createGain();
      const destination = this.audioUnlockContext.createMediaStreamDestination();

      gain.gain.value = 0;
      oscillator.connect(gain);
      gain.connect(destination);
      oscillator.start();
      void this.audioUnlockContext.resume().catch(() => {});
      setTimeout(() => {
        try {
          oscillator.stop();
          oscillator.disconnect();
          gain.disconnect();
          this.audioUnlockContext?.close().catch(() => {});
        } catch {
          // ignore
        }
      }, 300);
    } catch {
      // ignore
    }
  }
}







































