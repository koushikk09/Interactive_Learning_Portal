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
import {
  BarChart3,
  Clock,
  Hand,
  LucideAngularModule,
  Mic,
  MicOff,
  MessageCircle,
  PhoneOff,
  Play,
  Volume2,
  VolumeX,
  ScreenShare,
  Send,
  Smile,
  Square,
  Users,
  Video,
  VideoOff,
  X,
} from 'lucide-angular';
import {
  AudioPresets,
  LocalAudioTrack,
  LocalTrackPublication,
  LocalVideoTrack,
  RemoteTrackPublication,
  RemoteParticipant,
  RemoteTrack,
  Room,
  RoomEvent,
  Track,
} from '../../services/zego-client-shim';
import { LiveSessionService, LiveClass, Poll, ZegoRoomAccessResponse } from '../../services/live-session.service';
import { AuthService } from '../../services/auth.service';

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
  at: number;
}

interface ReactionItem {
  at: string;
  userName: string;
  emoji: string;
}

interface RealtimePacket {
  type: 'chat-message' | 'reaction' | 'poll-updated' | 'broadcast-status';
  payload: any;
}

type RoomPanel = 'poll' | 'chat' | 'participants' | 'none';

@Component({
  selector: 'app-live-room',
  standalone: true,
  imports: [CommonModule, FormsModule, LucideAngularModule],
  templateUrl: './live-room.component.html',
})
export class LiveRoomComponent implements OnInit, OnDestroy {
  readonly ClockIcon = Clock;
  readonly PollIcon = BarChart3;
  readonly MessageIcon = MessageCircle;
  readonly PeopleIcon = Users;
  readonly HandIcon = Hand;
  readonly SmileIcon = Smile;
  readonly LeaveIcon = PhoneOff;
  readonly SendIcon = Send;
  readonly CloseIcon = X;
  readonly MicOnIcon = Mic;
  readonly MicOffIcon = MicOff;
  readonly CameraOnIcon = Video;
  readonly CameraOffIcon = VideoOff;
  readonly ScreenShareIcon = ScreenShare;
  readonly StartIcon = Play;
  readonly StopIcon = Square;
  readonly SpeakerOnIcon = Volume2;
  readonly SpeakerOffIcon = VolumeX;

  @ViewChild('localVideo') localVideo?: ElementRef<HTMLVideoElement>;
  @ViewChild('remoteVideo') remoteVideo?: ElementRef<HTMLVideoElement>;

  liveClass?: LiveClass;
  loadingRoom = true;
  roomError = '';
  zegoReady = false;
  zegoStatus = 'Checking media server...';
  recordingStatus = '';
  classTimerSeconds = 0;
  subjectName = '';

  isTeacher = false;
  joined = false;
  sessionPhase: SessionPhase = 'CREATED';
  activePanel: RoomPanel = 'none';

  displayName = '';
  roomId = '';
  participants: Participant[] = [];
  autoJoin = false;

  micOn = true;
  cameraOn = true;
  screenSharing = false;
  studentAudioEnabled = false;
  studentAudioBlocked = false;
  availableMics: MediaDeviceInfo[] = [];
  selectedMicDeviceId = '';

  recording = false;
  private recorder?: MediaRecorder;
  private recordingStream?: MediaStream;
  private recordingUsesElementCapture = false;
  private recordingStopRequested = false;
  private chunks: Blob[] = [];
  private recordingStarted = 0;

  showPollPanel = true;
  showParticipantsPanel = true;
  showChatPanel = true;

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
  private currentUserId = 0;
  private teacherIdentity = '';
  private teacherUserId = '';
  private wasLiveDuringSession = false;
  private autoJoinTriggered = false;
  private classTimerId?: ReturnType<typeof setInterval>;
  private pollRefreshTimer?: ReturnType<typeof setInterval>;

  private room?: Room;
  private joinAuth?: ZegoRoomAccessResponse;
  private realtimeSocket?: WebSocket;
  private realtimeSocketReconnectTimer?: ReturnType<typeof setTimeout>;
  private localStream?: MediaStream;
  private remoteStream?: MediaStream;
  private localAudioTrack?: LocalAudioTrack;
  private localVideoTrack?: LocalVideoTrack;
  private localAudioPublication?: LocalTrackPublication;
  private localVideoPublication?: LocalTrackPublication;
  private screenShareTrack?: MediaStreamTrack;
  private screenShareStream?: MediaStream;
  private deviceChangeHandler?: () => void;
  private recoveringAudioDevice = false;
  private lastKnownMicDeviceId = '';

  constructor(
    private readonly route: ActivatedRoute,
    private readonly router: Router,
    private readonly api: LiveSessionService,
    private readonly session: AuthService,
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
    const role = this.resolveRoomRole();
    this.isTeacher = role === 'teacher';
    this.activePanel = this.isTeacher ? 'poll' : 'none';
    const query = this.route.snapshot.queryParamMap;
    const autoJoin = (query.get('autojoin') || '').toLowerCase();
    this.autoJoin = autoJoin === '1' || autoJoin === 'true' || autoJoin === 'yes';
    this.displayName = (user.userName || '').trim() || (this.isTeacher ? 'Teacher' : 'Student');
    this.currentUserId = Number(user.userId) || 0;

    this.api.getClassById(this.classId).subscribe({
      next: (cls) => {
        this.liveClass = cls;
        this.roomId = this.resolveRoomId(cls.meetingLink, cls.id);
        const teacherId = this.resolveTeacherId(String(this.currentUserId || 'teacher'));
        this.teacherUserId = teacherId;
        this.teacherIdentity = `teacher-${teacherId}`;
        this.subjectName = '';
        if (Number(cls.subjectId) > 0) {
          this.loadSubjectName(Number(cls.subjectId));
        }

        const isLive = cls.status === 'ONGOING' || !!cls.isLive;
        this.sessionPhase = isLive ? 'LIVE' : 'LOBBY';
        this.wasLiveDuringSession = false;
        if (isLive) {
          this.startClassTimer();
        } else {
          this.stopClassTimer(true);
        }
        this.loadingRoom = false;
        this.connectRealtimeSocket();
        void this.checkZegoReadiness().then(() => this.autoJoinIfNeeded());
        this.refreshPolls();
        this.startPollAutoRefresh();
        if (!this.isTeacher) {
          this.studentAudioEnabled = false;
          this.studentAudioBlocked = false;
        }
      },
      error: () => {
        this.loadingRoom = false;
        this.roomError = 'Unable to load live class.';
      },
    });
  }

  ngOnDestroy(): void {
    this.leaveRoom(false);
  }

  get classTimerLabel(): string {
    const hours = Math.floor(this.classTimerSeconds / 3600).toString().padStart(2, '0');
    const minutes = Math.floor((this.classTimerSeconds % 3600) / 60).toString().padStart(2, '0');
    const seconds = (this.classTimerSeconds % 60).toString().padStart(2, '0');
    return `${hours}:${minutes}:${seconds}`;
  }

  get roomSubtitle(): string {
    return this.subjectName || (this.isTeacher ? 'Teacher room' : 'Student room');
  }

  get activePanelTitle(): string {
    switch (this.activePanel) {
      case 'poll':
        return 'Live Poll';
      case 'chat':
        return 'Live Chat';
      case 'participants':
        return `Participants (${this.participants.length})`;
      default:
        return 'Live Room';
    }
  }

  get activePanelSubtitle(): string {
    switch (this.activePanel) {
      case 'poll':
        return this.currentPoll?.question || 'Poll results';
      case 'chat':
        return 'Recent classroom messages';
      case 'participants':
        return 'Who is in the room now';
      default:
        return '';
    }
  }

  get currentPoll(): Poll | undefined {
    return this.polls.find((poll) => poll.active) ?? this.polls[0];
  }

  get isSidePanelActive(): boolean {
    return this.activePanel === 'chat' || this.activePanel === 'participants';
  }

  get showFloatingPoll(): boolean {
    if (!this.currentPoll && !this.isTeacher) {
      return false;
    }
    if (this.isTeacher) {
      return this.activePanel === 'poll';
    }
    return !this.isSidePanelActive;
  }

  get isRealtimeConnected(): boolean {
    return this.realtimeSocket?.readyState === WebSocket.OPEN;
  }

  togglePollPanel(): void {
    this.activePanel = 'poll';
  }

  toggleParticipantsPanel(): void {
    this.activePanel = this.activePanel === 'participants' ? (this.isTeacher ? 'poll' : 'none') : 'participants';
  }

  toggleChatPanel(): void {
    this.activePanel = this.activePanel === 'chat' ? (this.isTeacher ? 'poll' : 'none') : 'chat';
  }

  resetPanel(): void {
    this.activePanel = this.isTeacher ? 'poll' : 'none';
  }

  async joinRoom(): Promise<void> {
    if (!this.isBrowser) {
      this.roomError = 'Browser runtime is required for SFU room connection.';
      return;
    }
    this.connectRealtimeSocket();

    const userName = (this.displayName || '').trim() || (this.isTeacher ? 'Teacher' : 'Student');
    const roomId = this.resolveRoomId(this.roomId || this.liveClass?.meetingLink, this.classId);
    const userId = this.resolveUserId();
    if (!userId) {
      this.roomError = 'Authenticated user details are missing. Please login again.';
      return;
    }

    this.displayName = userName;
    this.roomId = roomId;

    try {
      const auth = await firstValueFrom(
        this.api.getZegoRoomAccess({
          classId: this.classId,
          roomId,
          userId,
          userName,
          role: this.isTeacher ? 'teacher' : 'student',
        }),
      );
      await this.connectRoom(auth);
      if (this.isTeacher) {
        await this.ensureLocalMedia();
        if (this.sessionPhase === 'LIVE') {
          await this.publishLocalTracks();
        }
      } else {
        await this.room?.startAudio().catch(() => {});
      }
      this.joined = true;
      this.roomError = '';

      if (!this.isTeacher) {
        this.api.markAttendance({
          liveClassId: this.classId,
          studentId: this.currentUserId || 0,
          status: 'PRESENT',
        }).subscribe();
      }

      this.registerMediaDeviceListener();
      await this.refreshAudioInputDevices();
      this.refreshParticipants();
      if (!this.isTeacher) {
        await this.tryEnableStudentAudio(false);
      }
      this.cdr.detectChanges();
    } catch (error: any) {
      const raw = String(error?.message || '');
      if (/failed to fetch|could not establish signal connection/i.test(raw)) {
        if (!this.joined) {
          this.roomError = 'ZegoCloud room server is not reachable. Check the ZegoCloud SDK settings and try again.';
        } else {
          this.zegoStatus = 'Media server not reachable';
        }
      } else {
        if (!this.joined) {
          this.roomError = raw || 'Unable to join SFU room.';
        } else {
          this.zegoStatus = raw || 'Unable to join room.';
        }
      }
    }
  }

  async checkZegoReadiness(): Promise<void> {
    try {
      const status = await firstValueFrom(this.api.getZegoHealth());
      this.zegoReady = !!status?.configured;
      this.zegoStatus = status?.message || (this.zegoReady ? 'ZegoCloud ready' : 'ZegoCloud unavailable');
      if (this.zegoReady && this.roomError.toLowerCase().includes('zego')) {
        this.roomError = '';
      }
    } catch {
      this.zegoReady = false;
      this.zegoStatus = 'ZegoCloud unavailable';
    }
  }

  async startBroadcast(): Promise<void> {
    if (!this.isTeacher || !this.joined) return;
    try {
      await this.ensureLocalMedia();
      const updated = await firstValueFrom(this.api.startClass(this.classId));
      this.liveClass = updated;
      this.liveClass.isLive = true;
      this.sessionPhase = 'LIVE';
      this.wasLiveDuringSession = true;
      this.startClassTimer();
      await this.publishLocalTracks();
      await this.publishRealtime({
        type: 'broadcast-status',
        payload: { started: true },
      });
    } catch (err: any) {
      const msg = err?.error?.message || err?.message;
      this.roomError = msg || 'Unable to start live broadcast.';
    }
  }

  stopBroadcast(): void {
    if (!this.isTeacher || !this.joined) return;
    if (this.recording) {
      this.stopRecording();
    }
    this.sessionPhase = 'LOBBY';
    this.stopClassTimer(true);
    void this.publishRealtime({
      type: 'broadcast-status',
      payload: { started: false },
    });
    this.api.endClass(this.classId).subscribe({
      next: (updated) => {
        this.liveClass = updated;
        this.unpublishLocalVideoTracks();
      },
    });
  }

  async toggleMic(): Promise<void> {
    if (!this.joined) return;

    if (!this.localAudioTrack) {
      try {
        const stream = this.room?.createLocalStream
          ? await this.room.createLocalStream({
              audio: this.voiceAudioConstraints(),
              video: false,
            })
          : await navigator.mediaDevices.getUserMedia({
              audio: this.voiceAudioConstraints(),
              video: false,
            });
        const track = stream.getAudioTracks()[0];
        if (!track || !this.room) return;
        await this.switchOutgoingAudioTrack(track);
      } catch {
        this.roomError = 'Microphone permission denied.';
        return;
      }
    }

    if (!this.localAudioTrack) return;
    const enabled = this.localAudioTrack.mediaStreamTrack.enabled;
    this.localAudioTrack.mediaStreamTrack.enabled = !enabled;
    this.micOn = !enabled;
  }

  async toggleCamera(): Promise<void> {
    if (!this.isTeacher || !this.joined) return;
    if (this.screenSharing) {
      await this.stopScreenShare();
    }
    await this.ensureLocalMedia();
    if (!this.localVideoTrack) {
      const track = this.localStream?.getVideoTracks()[0];
      if (track && this.room) {
        await this.replaceOutgoingVideoTrack(track);
      }
    }
    if (!this.localVideoTrack) return;
    const enabled = this.localVideoTrack.mediaStreamTrack.enabled;
    this.localVideoTrack.mediaStreamTrack.enabled = !enabled;
    this.cameraOn = !enabled;
  }

  async toggleScreenShare(): Promise<void> {
    if (!this.isTeacher || !this.joined) return;
    if (!this.isBrowser || !navigator?.mediaDevices?.getDisplayMedia) {
      this.roomError = 'Screen share is not supported in this browser.';
      return;
    }
    if (this.screenSharing) {
      await this.stopScreenShare();
      return;
    }

    try {
      const stream = await navigator.mediaDevices.getDisplayMedia({
        video: {
          width: { ideal: 1280, max: 1920 },
          height: { ideal: 720, max: 1080 },
          frameRate: { ideal: 30, max: 30 },
        },
        audio: false,
      });
      const track = stream.getVideoTracks()[0];
      if (!track) {
        this.roomError = 'Unable to start screen share.';
        return;
      }

      this.screenShareStream = stream;
      this.screenShareTrack = track;
      this.screenSharing = true;
      track.onended = () => {
        this.ngZone.run(() => {
          void this.stopScreenShare();
          this.cdr.detectChanges();
        });
      };

      await this.replaceOutgoingVideoTrack(track);
      this.roomError = '';
    } catch {
      this.roomError = 'Screen share permission denied.';
    }
  }

  async changeMicDevice(deviceId: string): Promise<void> {
    const next = (deviceId || '').trim();
    if (!next || !this.joined) return;
    await this.switchMicrophoneDevice(next);
  }

  async startRecording(): Promise<void> {
    if (!this.isTeacher || this.recording || !this.joined || this.sessionPhase !== 'LIVE') return;
    this.chunks = [];
    this.recordingStatus = '';
    this.recordingStarted = Date.now();
    this.recordingStopRequested = false;
    this.recordingUsesElementCapture = false;

    try {
      const recordingSource = new MediaStream();
      let videoTrack = this.getRecordingVideoTrack();
      if (videoTrack) {
        this.recordingUsesElementCapture = true;
      }
      if (!videoTrack) {
        await this.ensureLocalMedia(true);
        videoTrack = this.localVideoTrack?.mediaStreamTrack;
      }
      const audioTrack = this.localAudioTrack?.mediaStreamTrack;
      if (videoTrack) recordingSource.addTrack(videoTrack.clone());
      if (audioTrack) recordingSource.addTrack(audioTrack.clone());

      if (!recordingSource.getVideoTracks().length) {
        this.recordingStatus = 'No video track available for recording.';
        return;
      }

      this.recordingStream = recordingSource;

      const mimeTypes = ['video/webm;codecs=vp8,opus', 'video/webm;codecs=vp9,opus', 'video/webm'];
      const supported = mimeTypes.find((m) => (window as any).MediaRecorder?.isTypeSupported?.(m));
      const recorderOptions: MediaRecorderOptions = supported
        ? { mimeType: supported, videoBitsPerSecond: 1200000, audioBitsPerSecond: 128000 }
        : { videoBitsPerSecond: 1200000, audioBitsPerSecond: 128000 };
      this.recorder = new MediaRecorder(recordingSource, recorderOptions);

      this.recorder.ondataavailable = (e) => {
        if (e.data.size > 0) this.chunks.push(e.data);
      };

      this.recorder.onstop = () => {
        const userStopped = this.recordingStopRequested;
        this.recordingStopRequested = false;

        if (!userStopped && this.joined && this.sessionPhase === 'LIVE') {
          this.recordingStatus = 'Recording interrupted. Recovering...';
          this.recording = false;
          this.recorder = undefined;
          this.cleanupRecordingResources();
          this.chunks = [];
          setTimeout(() => {
            void this.startRecording();
          }, 120);
          return;
        }

        const blob = new Blob(this.chunks, { type: 'video/webm' });
        const duration = Math.max(1, Math.floor((Date.now() - this.recordingStarted) / 1000));
        if (!blob || blob.size === 0) {
          this.recordingStatus = 'Recording stopped, but file is empty.';
          this.cleanupRecordingResources();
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
        this.cleanupRecordingResources();
      };

      this.recorder.start(1000);
      this.recording = true;
      this.recordingStatus = 'Recording started...';
    } catch {
      this.recordingStatus = 'Unable to start recording.';
      this.recording = false;
      this.recorder = undefined;
      this.recordingStopRequested = false;
      this.cleanupRecordingResources();
    }
  }

  stopRecording(): void {
    if (!this.recording || !this.recorder) return;
    const recorder = this.recorder;
    this.recorder = undefined;
    this.recording = false;
    this.recordingStopRequested = true;
    this.recordingStatus = 'Stopping recording...';
    try {
      if (recorder.state === 'recording') {
        recorder.requestData();
        recorder.stop();
      }
    } catch {
      this.cleanupRecordingResources();
      this.recordingStatus = 'Recording stopped.';
    }
  }

  sendChat(): void {
    const text = this.chatInput.trim();
    if (!text || !this.isRealtimeConnected || this.sessionPhase !== 'LIVE') return;

    const id = `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
    this.chatMessages = [
      ...this.chatMessages,
      { id, userName: this.displayName, text, at: Date.now() },
    ].slice(-200);
    void this.publishRealtime({
      type: 'chat-message',
      payload: {
        id,
        userName: this.displayName,
        text,
        at: Date.now(),
      },
    });
    this.chatInput = '';
  }

  sendReaction(emoji: string): void {
    if (!this.isRealtimeConnected || this.sessionPhase !== 'LIVE') return;
    void this.publishRealtime({
      type: 'reaction',
      payload: {
        userName: this.displayName,
        emoji,
        at: Date.now(),
      },
    });
  }

  copyStudentLink(): void {
    if (!this.liveClass) return;
    const link = `${window.location.origin}/live/${this.liveClass.id}/student`;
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
    const normalized = options.map((opt) => opt.toLowerCase());
    if (new Set(normalized).size !== options.length) {
      this.pollError = 'Poll options must be unique.';
      return;
    }

    this.api.createPoll({ liveClassId: this.classId, question: this.question.trim(), options }).subscribe({
      next: (poll) => {
        this.polls = [poll, ...this.polls];
        void this.publishRealtime({
          type: 'poll-updated',
          payload: { poll },
        });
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
        void this.publishRealtime({
          type: 'poll-updated',
          payload: { poll: updated },
        });
      },
    });
  }

  closePoll(pollId: number): void {
    if (!this.isTeacher) return;
    this.api.closePoll(pollId).subscribe({
      next: (updated) => {
        this.replacePoll(updated);
        void this.publishRealtime({
          type: 'poll-updated',
          payload: { poll: updated },
        });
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

  formatChatTime(value: number | string | undefined): string {
    const date = new Date(Number(value || Date.now()));
    if (Number.isNaN(date.getTime())) return '';
    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }

  get hostName(): string {
    const host = this.participants.find((participant) => participant.host);
    if (this.isTeacher && this.displayName.trim()) {
      return this.displayName.trim();
    }
    if (host?.userName?.trim()) {
      return host.userName.trim();
    }
    return 'Host';
  }

  get hostInitial(): string {
    const parts = this.hostName.split(/\s+/).filter(Boolean);
    if (parts.length >= 2) {
      return `${parts[0][0]}${parts[1][0]}`.toUpperCase();
    }
    return this.participantInitial(this.hostName);
  }

  goBack(): void {
    this.leaveRoom(false);
    this.router.navigate([this.isTeacher ? '/instructor/live-sessions' : '/student/live-sessions']);
  }

  leaveRoom(navigate = true): void {
    if (this.joined && !this.isTeacher) {
      this.api.markAttendance({
        liveClassId: this.classId,
        studentId: this.currentUserId || 0,
        status: 'ABSENT',
      }).subscribe();
    }

    this.joined = false;
    this.sessionPhase = 'ENDED';
    this.stopClassTimer(true);
    this.stopPollAutoRefresh();
    if (this.recording) {
      this.stopRecording();
    }

    this.unpublishLocalVideoTracks();
    this.unregisterMediaDeviceListener();
    this.cleanupMedia();
    this.cleanupRemoteVideo();
    this.disconnectRealtimeSocket();
    this.room?.disconnect();
    this.room = undefined;
    this.joinAuth = undefined;
    this.participants = [];

    if (navigate) {
      this.router.navigate([this.isTeacher ? '/instructor/live-sessions' : '/student/live-sessions']);
    }
  }

  private async connectRoom(auth: ZegoRoomAccessResponse): Promise<void> {
    this.room?.disconnect();
    this.joinAuth = auth;
    const room = new Room({
      adaptiveStream: false,
      dynacast: false,
    });

    room
      .on(RoomEvent.ParticipantConnected, () => {
        this.ngZone.run(() => {
          this.refreshParticipants();
          this.cdr.detectChanges();
        });
      })
      .on(RoomEvent.ParticipantDisconnected, (participant: RemoteParticipant) => {
        this.ngZone.run(() => {
          this.refreshParticipants();
          if (!this.isTeacher && this.isTeacherIdentity(participant.identity)) {
            this.cleanupRemoteVideo();
            if (this.wasLiveDuringSession) {
              // No post-live redirect.
            }
          }
          this.cdr.detectChanges();
        });
      })
      .on(
        RoomEvent.TrackSubscribed,
        (
          track: RemoteTrack,
          _publication: RemoteTrackPublication,
          participant: RemoteParticipant,
        ) => {
          this.ngZone.run(() => {
            if (!this.isTeacher && this.isTeacherIdentity(participant.identity)) {
              this.attachRemoteTrack(track);
            }
            this.refreshParticipants();
            this.cdr.detectChanges();
          });
        },
      )
      .on(
        RoomEvent.TrackUnsubscribed,
        (
          track: RemoteTrack,
          _publication: RemoteTrackPublication,
          participant: RemoteParticipant,
        ) => {
          this.ngZone.run(() => {
            if (!this.isTeacher && this.isTeacherIdentity(participant.identity)) {
              this.detachRemoteTrack(track);
            }
            this.cdr.detectChanges();
          });
        },
      )
      .on(RoomEvent.MediaDevicesChanged, () => {
        this.ngZone.run(() => {
          void this.handleMediaDevicesChanged();
        });
      })
      .on(RoomEvent.Reconnecting, () => {
        this.ngZone.run(() => {
          this.roomError = 'Reconnecting to SFU room...';
          this.cdr.detectChanges();
        });
      })
      .on(RoomEvent.Reconnected, () => {
        this.ngZone.run(() => {
          this.roomError = '';
          this.cdr.detectChanges();
        });
      })
      .on(RoomEvent.Disconnected, () => {
        this.ngZone.run(() => {
          if (this.sessionPhase !== 'ENDED') {
            this.joined = false;
            this.sessionPhase = 'LOBBY';
            this.roomError = 'Disconnected from SFU room.';
            this.cleanupRemoteVideo();
            this.refreshParticipants();
            this.cdr.detectChanges();
          }
        });
      });

    await room.connect(auth.serverUrl, auth.token, auth);
    this.room = room;
  }

  private refreshParticipants(): void {
    if (!this.room || this.room.remoteParticipants.size === 0) {
      return;
    }

    const list: Participant[] = [];

    const local = this.room.localParticipant;
    list.push({
      socketId: local.sid,
      userID: local.identity,
      userName: this.displayName || local.identity,
      host: this.isTeacherIdentity(local.identity),
    });

    for (const participant of this.room.remoteParticipants.values()) {
      list.push({
        socketId: participant.sid,
        userID: participant.identity,
        userName: participant.name || participant.identity,
        host: this.isTeacherIdentity(participant.identity),
      });
    }

    this.participants = list;
  }

  private attachRemoteTrack(track: RemoteTrack): void {
    const mediaTrack = track.mediaStreamTrack;
    if (!mediaTrack) return;

    if (!this.remoteStream) {
      this.remoteStream = new MediaStream();
    }

    const existing = this.remoteStream.getTracks().find((t) => t.kind === mediaTrack.kind);
    if (existing) {
      this.remoteStream.removeTrack(existing);
    }
    this.remoteStream.addTrack(mediaTrack);

    if (this.remoteVideo?.nativeElement) {
      this.remoteVideo.nativeElement.srcObject = this.remoteStream;
      void this.remoteVideo.nativeElement.play().catch(() => {
        if (!this.isTeacher) {
          this.studentAudioBlocked = true;
        }
      });
      if (!this.isTeacher) {
        void this.tryEnableStudentAudio(false);
      }
    }
  }

  private detachRemoteTrack(track: RemoteTrack): void {
    const mediaTrack = track.mediaStreamTrack;
    if (!this.remoteStream || !mediaTrack) return;
    const existing = this.remoteStream.getTracks().find((t) => t.id === mediaTrack.id);
    if (existing) {
      this.remoteStream.removeTrack(existing);
    }
  }

  private handleRealtimePacket(bytes: Uint8Array): void {
    let packet: RealtimePacket | null = null;
    try {
      packet = JSON.parse(new TextDecoder().decode(bytes)) as RealtimePacket;
    } catch {
      packet = null;
    }
    if (!packet) return;

    this.handleRealtimeEvent(packet.type, packet.payload);
  }

  private async publishRealtime(packet: RealtimePacket): Promise<void> {
    this.sendRealtimeSocketEvent(packet.type, packet.payload);
  }

  private connectRealtimeSocket(): void {
    if (!this.isBrowser || !this.roomId || this.realtimeSocket?.readyState === WebSocket.OPEN || this.realtimeSocket?.readyState === WebSocket.CONNECTING) {
      return;
    }

    if (this.realtimeSocketReconnectTimer) {
      clearTimeout(this.realtimeSocketReconnectTimer);
      this.realtimeSocketReconnectTimer = undefined;
    }

    const socketUrl = this.getRealtimeSocketUrl();
    try {
      const socket = new WebSocket(socketUrl);
      this.realtimeSocket = socket;

      socket.onopen = () => {
        this.ngZone.run(() => {
          this.roomError = '';
          this.sendRealtimeJoin();
          this.cdr.detectChanges();
        });
      };

      socket.onmessage = (event) => {
        this.ngZone.run(() => {
          if (typeof event.data === 'string') {
            this.handleRealtimeSocketMessage(event.data);
          } else if (event.data instanceof Blob) {
            event.data
              .text()
              .then((text) => this.ngZone.run(() => {
                this.handleRealtimeSocketMessage(text);
                this.cdr.detectChanges();
              }))
              .catch(() => {});
          } else {
            this.handleRealtimeSocketMessage(String(event.data || ''));
          }
          this.cdr.detectChanges();
        });
      };

      socket.onerror = () => {
        this.ngZone.run(() => {
          if (!this.roomError) {
            this.roomError = 'Live room chat connection failed.';
          }
          this.cdr.detectChanges();
        });
      };

      socket.onclose = () => {
        this.ngZone.run(() => {
          const shouldReconnect = this.sessionPhase !== 'ENDED' && !!this.roomId;
          if (shouldReconnect) {
            this.realtimeSocketReconnectTimer = setTimeout(() => {
              this.realtimeSocketReconnectTimer = undefined;
              this.connectRealtimeSocket();
            }, 1500);
          }
        });
      };
    } catch {
      this.roomError = 'Unable to open the live room websocket.';
    }
  }

  private disconnectRealtimeSocket(): void {
    if (this.realtimeSocketReconnectTimer) {
      clearTimeout(this.realtimeSocketReconnectTimer);
      this.realtimeSocketReconnectTimer = undefined;
    }
    if (this.realtimeSocket) {
      const socket = this.realtimeSocket;
      this.realtimeSocket = undefined;
      try {
        socket.onopen = null;
        socket.onmessage = null;
        socket.onerror = null;
        socket.onclose = null;
        socket.close();
      } catch {
        // Ignore disconnect errors.
      }
    }
  }

  private getRealtimeSocketUrl(): string {
    if (!this.isBrowser) return '';
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    return `${protocol}//${window.location.host}/ws/live-classes`;
  }

  private sendRealtimeJoin(): void {
    const userId = this.resolveUserId();
    if (!userId) {
      return;
    }

    this.sendRealtimeSocketEvent('join-room', {
      roomId: this.roomId || this.resolveRoomId(this.liveClass?.meetingLink, this.classId),
      userId,
      userName: this.displayName || (this.isTeacher ? 'Teacher' : 'Student'),
      role: this.isTeacher ? 'teacher' : 'student',
      teacherId: this.teacherIdentity || undefined,
    });
  }

  private sendRealtimeSocketEvent(event: string, payload: any): void {
    if (!this.realtimeSocket || this.realtimeSocket.readyState !== WebSocket.OPEN) {
      return;
    }

    try {
      this.realtimeSocket.send(JSON.stringify({ event, payload }));
    } catch {
      // Ignore transient send errors; reconnect logic will recover.
    }
  }

  private async loadSubjectName(subjectId: number): Promise<void> {
    try {
      const lookups = await firstValueFrom(this.api.getLiveClassLookups({ subjectIds: [subjectId] }, this.isTeacher ? 'teacher' : 'student'));
      const subject = (lookups.subjects ?? []).find((item) => item.id === subjectId);
      this.subjectName = subject?.name || `Subject ${subjectId}`;
    } catch {
      this.subjectName = `Subject ${subjectId}`;
    }
  }

  private handleRealtimeSocketMessage(data: string): void {
    try {
      const parsed = JSON.parse(data) as { event?: string; payload?: any };
      if (!parsed?.event) return;
      this.handleRealtimeEvent(parsed.event, parsed.payload);
    } catch {
      // Ignore malformed websocket messages.
    }
  }

  private handleRealtimeEvent(event: string, payload: any): void {
    switch (event) {
      case 'chat-message': {
        const id = payload?.id || `${Date.now()}`;
        this.chatMessages = [
          ...this.chatMessages,
          {
            id,
            userName: payload?.userName || 'User',
            text: payload?.text || '',
            at: Number(payload?.at || Date.now()),
          },
        ].slice(-200);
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
      case 'broadcast-status': {
        const started = !!payload?.started;
        this.sessionPhase = started ? 'LIVE' : 'LOBBY';
        if (started) {
          this.wasLiveDuringSession = true;
          this.startClassTimer();
        } else {
          this.stopClassTimer(true);
          if (!this.isTeacher && this.wasLiveDuringSession) {
            // No post-live redirect.
          }
        }
        break;
      }
      case 'participants-update': {
        const next = Array.isArray(payload?.participants) ? payload.participants : [];
        this.participants = next
          .map((item: any) => ({
            socketId: String(item?.socketId || ''),
            userID: String(item?.userID || item?.userId || ''),
            userName: String(item?.userName || item?.name || 'User'),
            host: !!item?.host,
          }))
          .sort((a: Participant, b: Participant) => Number(b.host) - Number(a.host));
        break;
      }
      case 'room-error': {
        this.roomError = String(payload?.message || 'Unable to join the room.');
        break;
      }
      case 'room-joined': {
        this.joined = true;
        this.roomError = '';
        break;
      }
      case 'peer-left': {
        const socketId = String(payload?.socketId || '');
        if (!socketId) break;
        this.participants = this.participants.filter((item) => item.socketId !== socketId);
        break;
      }
      default:
        break;
    }
  }

  private async ensureLocalMedia(forceRefresh = false): Promise<void> {
    if (!this.isTeacher) return;
    if (this.localStream && !forceRefresh) {
      const hasLiveVideo = this.localStream.getVideoTracks().some((t) => t.readyState === 'live');
      // For teacher preview/stage, we must require a live video track.
      // Audio-only stream is not enough when switching back from screen share.
      if (hasLiveVideo) {
        return;
      }
    }

    if (this.localStream) {
      this.localStream.getTracks().forEach((t: MediaStreamTrack) => t.stop());
      this.localStream = undefined;
    }

    this.localStream = await this.acquireLocalMedia();
    const audioTrack = this.localStream.getAudioTracks()[0];
    const videoTrack = this.localStream.getVideoTracks()[0];
    if (audioTrack) {
      this.localAudioTrack = new LocalAudioTrack(audioTrack);
    }
    if (videoTrack) {
      this.localVideoTrack = new LocalVideoTrack(videoTrack);
    }
    if (this.room) {
      this.room.localParticipant.setTracks(this.localAudioTrack, this.localVideoTrack);
    }
    this.micOn = !!audioTrack?.enabled;
    this.cameraOn = !!videoTrack?.enabled;

    if (this.localVideo?.nativeElement) {
      this.localVideo.nativeElement.muted = true;
      this.localVideo.nativeElement.volume = 0;
      this.localVideo.nativeElement.srcObject = this.localStream;
      void this.localVideo.nativeElement.play().catch(() => {});
    }
    this.renderTeacherStagePreview(this.localStream);
  }

  private async publishLocalTracks(): Promise<void> {
    if (!this.room || !this.localStream) return;

    const audioTrack = this.localStream.getAudioTracks()[0];
    const videoTrack = this.localStream.getVideoTracks()[0];

    if (audioTrack) {
      await this.switchOutgoingAudioTrack(audioTrack);
      this.micOn = !!this.localAudioTrack?.mediaStreamTrack.enabled;
    }

    if (videoTrack) {
      if (this.localVideoPublication?.track) {
        // Keep the existing camera source alive while republishing to avoid blank stage after screen share ends.
        await this.room.localParticipant.unpublishTrack(this.localVideoPublication.track, false);
      }
      this.localVideoTrack = new LocalVideoTrack(videoTrack);
      this.room.localParticipant.setTracks(this.localAudioTrack, this.localVideoTrack);
      this.localVideoPublication = await this.room.localParticipant.publishTrack(
        this.localVideoTrack,
        this.cameraPublishOptions(),
      );
      this.cameraOn = this.localVideoTrack.mediaStreamTrack.enabled;
    }
  }

  private unpublishLocalVideoTracks(): void {
    if (!this.room) return;
    const local = this.room.localParticipant;
    if (this.localVideoPublication?.track) {
      void local.unpublishTrack(this.localVideoPublication.track);
    }
    if (this.localAudioPublication?.track) {
      void local.unpublishTrack(this.localAudioPublication.track);
    }
    this.localVideoPublication = undefined;
    this.localAudioPublication = undefined;
  }

  private async replaceOutgoingVideoTrack(track: MediaStreamTrack): Promise<void> {
    if (!track) return;
    if (!this.localStream) {
      this.localStream = new MediaStream();
    }

    for (const old of this.localStream.getVideoTracks()) {
      if (old.id !== track.id) {
        this.localStream.removeTrack(old);
        old.stop();
      }
    }

    if (!this.localStream.getVideoTracks().some((t) => t.id === track.id)) {
      this.localStream.addTrack(track);
    }

    if (this.localVideo?.nativeElement) {
      this.localVideo.nativeElement.muted = true;
      this.localVideo.nativeElement.volume = 0;
      this.localVideo.nativeElement.srcObject = this.localStream;
      void this.localVideo.nativeElement.play().catch(() => {});
    }
    this.renderTeacherStagePreview(this.localStream);

    if (this.room) {
      if (this.localVideoPublication?.track) {
        await this.room.localParticipant.unpublishTrack(this.localVideoPublication.track, false);
      }
      this.localVideoTrack = new LocalVideoTrack(track);
      this.room.localParticipant.setTracks(this.localAudioTrack, this.localVideoTrack);
      this.localVideoPublication = await this.room.localParticipant.publishTrack(
        this.localVideoTrack,
        this.cameraPublishOptions(),
      );
      this.cameraOn = this.localVideoTrack.mediaStreamTrack.enabled;
    }
  }

  private async stopScreenShare(): Promise<void> {
    if (!this.screenSharing) return;
    this.screenSharing = false;
    if (this.screenShareStream) {
      this.screenShareStream.getTracks().forEach((t) => t.stop());
    }
    this.screenShareStream = undefined;
    this.screenShareTrack = undefined;

    await this.ensureLocalMedia(true);
    if (this.room) {
      await this.publishLocalTracks();
    }
  }

  private replaceRecordingAudioTrack(track: MediaStreamTrack): void {
    if (!this.recordingStream || !track) return;

    const nextTrack = track.clone();
    this.recordingStream.addTrack(nextTrack);

    const staleTracks = this.recordingStream
      .getAudioTracks()
      .filter((t) => t.id !== nextTrack.id);

    for (const oldTrack of staleTracks) {
      this.recordingStream.removeTrack(oldTrack);
      setTimeout(() => oldTrack.stop(), 0);
    }
  }

  private getRecordingVideoTrack(): MediaStreamTrack | undefined {
    // Prefer stage capture so the recording follows screen share/camera switches seamlessly.
    const stage = this.remoteVideo?.nativeElement as HTMLVideoElement | undefined;
    if (stage) {
      const stageCapture = (stage as any).captureStream?.() as MediaStream | undefined;
      const stageTrack = stageCapture?.getVideoTracks?.()[0];
      if (stageTrack) {
        return stageTrack;
      }
    }

    const element = this.localVideo?.nativeElement as HTMLVideoElement | undefined;
    if (element) {
      const capture = (element as any).captureStream?.() as MediaStream | undefined;
      const capturedTrack = capture?.getVideoTracks?.()[0];
      if (capturedTrack) {
        return capturedTrack;
      }
    }
    return undefined;
  }

  private async acquireLocalMedia(): Promise<MediaStream> {
    const full: MediaStreamConstraints = {
      video: {
        width: { ideal: 1280, max: 1920 },
        height: { ideal: 720, max: 1080 },
        frameRate: { ideal: 30, max: 30 },
      },
      audio: {
        ...this.voiceAudioConstraints(),
      },
    };
    try {
      this.roomError = '';
      if (this.room?.createLocalStream) {
        return await this.room.createLocalStream(full);
      }
      return await navigator.mediaDevices.getUserMedia(full);
    } catch (err: any) {
      const code = String(err?.name || '');
      const msg = String(err?.message || '');
      const isNotFound =
        code === 'NotFoundError' ||
        code === 'DevicesNotFoundError' ||
        /requested device not found/i.test(msg);
      const isNotAllowed = code === 'NotAllowedError' || code === 'SecurityError';

      if (isNotAllowed) {
        this.roomError = 'Camera/microphone permission denied.';
        return new MediaStream();
      }

      if (isNotFound) {
        try {
          const audioOnly = this.room?.createLocalStream
            ? await this.room.createLocalStream({
                video: false,
                audio: {
                  ...this.voiceAudioConstraints(),
                },
              })
            : await navigator.mediaDevices.getUserMedia({
                video: false,
                audio: {
                  ...this.voiceAudioConstraints(),
                },
              });
          this.roomError = 'Camera device not found. Continuing with audio only.';
          return audioOnly;
        } catch {
          this.roomError = 'Requested camera/microphone device not found.';
          return new MediaStream();
        }
      }

      this.roomError = msg || 'Unable to access media devices.';
      return new MediaStream();
    }
  }

  private cleanupMedia(): void {
    if (this.screenShareStream) {
      this.screenShareStream.getTracks().forEach((t) => t.stop());
    }
    this.screenShareStream = undefined;
    this.screenShareTrack = undefined;
    this.screenSharing = false;
    this.localStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
    this.localStream = undefined;
    this.localAudioTrack?.stop();
    this.localVideoTrack?.stop();
    this.localAudioTrack = undefined;
    this.localVideoTrack = undefined;
    this.micOn = false;
    this.cameraOn = false;
    if (this.localVideo?.nativeElement) this.localVideo.nativeElement.srcObject = null;
    if (this.isTeacher && this.remoteVideo?.nativeElement) this.remoteVideo.nativeElement.srcObject = null;
  }

  private cleanupRecordingResources(): void {
    this.recordingStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
    this.recordingStream = undefined;
    this.recordingUsesElementCapture = false;
  }

  private startPollAutoRefresh(): void {
    if (this.pollRefreshTimer) return;
    this.pollRefreshTimer = setInterval(() => {
      if (this.sessionPhase !== 'ENDED' && this.classId > 0) {
        this.refreshPolls();
      }
    }, 3000);
  }

  private stopPollAutoRefresh(): void {
    if (this.pollRefreshTimer) {
      clearInterval(this.pollRefreshTimer);
      this.pollRefreshTimer = undefined;
    }
  }

  private registerMediaDeviceListener(): void {
    if (!this.isBrowser || !navigator?.mediaDevices || this.deviceChangeHandler) return;
    this.deviceChangeHandler = () => {
      void this.handleMediaDevicesChanged();
    };
    navigator.mediaDevices.addEventListener('devicechange', this.deviceChangeHandler);
  }

  private unregisterMediaDeviceListener(): void {
    if (!this.isBrowser || !navigator?.mediaDevices || !this.deviceChangeHandler) return;
    navigator.mediaDevices.removeEventListener('devicechange', this.deviceChangeHandler);
    this.deviceChangeHandler = undefined;
  }

  private async handleMediaDevicesChanged(): Promise<void> {
    if (!this.joined || !this.room || this.recoveringAudioDevice) return;

    try {
      await this.refreshAudioInputDevices();
      if (!this.isTeacher) {
        await this.room.startAudio().catch(() => {});
      }
      if (!this.micOn) return;

      const activeTrack = this.localAudioTrack?.mediaStreamTrack;
      const trackHealthy = !!activeTrack && activeTrack.readyState === 'live' && !activeTrack.muted;
      if (trackHealthy) return;

      this.recoveringAudioDevice = true;
      await this.restoreMicrophoneTrack();
      this.roomError = '';
    } catch {
      this.roomError = 'Audio device changed. Re-enable microphone if needed.';
    } finally {
      this.recoveringAudioDevice = false;
    }
  }

  private async refreshAudioInputDevices(): Promise<void> {
    if (!this.isBrowser || !navigator?.mediaDevices?.enumerateDevices) return;
    try {
      const devices = await navigator.mediaDevices.enumerateDevices();
      this.availableMics = devices.filter((d) => d.kind === 'audioinput');
      if (!this.availableMics.length) {
        this.selectedMicDeviceId = '';
        return;
      }

      const activeId = this.localAudioTrack?.mediaStreamTrack.getSettings?.().deviceId || this.lastKnownMicDeviceId || '';
      const activeExists = !!activeId && this.availableMics.some((d) => d.deviceId === activeId);
      if (activeExists) {
        this.selectedMicDeviceId = activeId;
        return;
      }

      const preferredBuiltIn = this.availableMics.find((d) => {
        const label = (d.label || '').toLowerCase();
        return label.includes('internal') || label.includes('built') || label.includes('array') || label.includes('realtek');
      });
      this.selectedMicDeviceId = preferredBuiltIn?.deviceId || this.availableMics[0].deviceId;
    } catch {
      // Ignore enumerate errors; mic dropdown will stay unchanged.
    }
  }

  private async switchMicrophoneDevice(deviceId: string): Promise<void> {
    if (!this.room || !this.joined) return;
    try {
      const stream = this.room?.createLocalStream
        ? await this.room.createLocalStream({
            audio: {
              ...this.voiceAudioConstraints(),
              deviceId: { exact: deviceId },
            },
            video: false,
          })
        : await navigator.mediaDevices.getUserMedia({
            audio: {
              ...this.voiceAudioConstraints(),
              deviceId: { exact: deviceId },
            },
            video: false,
          });
      const freshTrack = stream.getAudioTracks()[0];
      if (!freshTrack) return;

      if (!this.localStream) {
        this.localStream = new MediaStream();
      }
      for (const old of this.localStream.getAudioTracks()) {
        this.localStream.removeTrack(old);
        if (!this.recording) {
          old.stop();
        }
      }
      this.localStream.addTrack(freshTrack);

      await this.switchOutgoingAudioTrack(freshTrack);
      this.selectedMicDeviceId = deviceId;
      this.roomError = '';
    } catch {
      this.roomError = 'Unable to switch microphone. Check device permissions.';
    }
  }

  private async switchOutgoingAudioTrack(track: MediaStreamTrack): Promise<void> {
    if (!this.room || !track) return;
    if (this.localAudioPublication?.track) {
      // Keep source track alive while republishing; stopping it can cause silent mic after screen-share transitions.
      await this.room.localParticipant.unpublishTrack(this.localAudioPublication.track, false);
    }
    this.localAudioTrack = new LocalAudioTrack(track);
    this.room.localParticipant.setTracks(this.localAudioTrack, this.localVideoTrack);
    this.localAudioPublication = await this.room.localParticipant.publishTrack(
      this.localAudioTrack,
      this.microphonePublishOptions(),
    );
    this.lastKnownMicDeviceId = this.localAudioTrack.mediaStreamTrack.getSettings?.().deviceId || '';
    this.replaceRecordingAudioTrack(this.localAudioTrack.mediaStreamTrack);
    this.micOn = this.localAudioTrack.mediaStreamTrack.enabled;
  }

  private async restoreMicrophoneTrack(): Promise<void> {
    let micTrack = this.localStream?.getAudioTracks()[0];
    if (!micTrack || micTrack.readyState === 'ended') {
      let stream: MediaStream | undefined;
      if (this.lastKnownMicDeviceId) {
        try {
          stream = await navigator.mediaDevices.getUserMedia({
            audio: {
              ...this.voiceAudioConstraints(),
              deviceId: { exact: this.lastKnownMicDeviceId },
            },
            video: false,
          });
        } catch {
          stream = undefined;
        }
      }
      if (!stream) {
        stream = await navigator.mediaDevices.getUserMedia({
          audio: this.voiceAudioConstraints(),
          video: false,
        });
      }
      micTrack = stream.getAudioTracks()[0];
      if (!micTrack) return;
      if (!this.localStream) {
        this.localStream = new MediaStream();
      }
      for (const old of this.localStream.getAudioTracks()) {
        this.localStream.removeTrack(old);
        if (!this.recording) {
          old.stop();
        }
      }
      this.localStream.addTrack(micTrack);
    }
    await this.switchOutgoingAudioTrack(micTrack);
  }

  private voiceAudioConstraints(): MediaTrackConstraints {
    return {
      echoCancellation: true,
      noiseSuppression: true,
      // AGC often causes pumping/distortion in classroom speech.
      autoGainControl: false,
      sampleRate: 48000,
      sampleSize: 16,
      channelCount: 2,
    };
  }

  private microphonePublishOptions(): any {
    return {
      audioPreset: AudioPresets.speech,
      dtx: false,
      red: true,
      audioEncoding: {
        // Higher bitrate improves speech intelligibility and reduces metallic artifacts.
        maxBitrate: 128000,
      },
    };
  }

  // Use explicit camera encoding targets instead of SDK defaults to reduce blur at low bitrate.
  private cameraPublishOptions(): any {
    return {
      source: Track.Source.Camera,
      simulcast: false,
      videoEncoding: {
        maxBitrate: 4_000_000,
        maxFramerate: 30,
      },
    };
  }

  private cleanupRemoteVideo(): void {
    this.remoteStream?.getTracks().forEach((t: MediaStreamTrack) => {
      this.remoteStream?.removeTrack(t);
    });
    this.remoteStream = undefined;
    if (!this.isTeacher && this.remoteVideo?.nativeElement) {
      this.remoteVideo.nativeElement.srcObject = null;
    }
    if (!this.isTeacher) {
      this.studentAudioEnabled = false;
      this.studentAudioBlocked = false;
    }
  }

  async enableStudentAudio(): Promise<void> {
    if (this.isTeacher) return;
    await this.tryEnableStudentAudio(true);
  }

  private async tryEnableStudentAudio(userInitiated: boolean): Promise<void> {
    if (this.isTeacher || !this.remoteVideo?.nativeElement) return;
    const element = this.remoteVideo.nativeElement;
    element.muted = false;
    element.defaultMuted = false;
    element.volume = 1;
    try {
      await element.play();
      this.studentAudioEnabled = true;
      this.studentAudioBlocked = false;
    } catch {
      if (userInitiated) {
        this.roomError = 'Click again to allow audio playback.';
      }
      this.studentAudioEnabled = false;
      this.studentAudioBlocked = true;
    }
  }

  private renderTeacherStagePreview(stream: MediaStream): void {
    if (!this.isTeacher || !this.remoteVideo?.nativeElement) return;
    const videoTrack = stream.getVideoTracks().find((t) => t.readyState === 'live');
    const element = this.remoteVideo.nativeElement;
    if (!videoTrack) {
      element.srcObject = null;
      return;
    }

    // Teacher stage preview must stay video-only to prevent local audio loopback.
    element.muted = true;
    element.defaultMuted = true;
    element.volume = 0;
    element.srcObject = new MediaStream([videoTrack]);
    void element.play().catch(() => {});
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

  private startClassTimer(): void {
    if (this.classTimerId) return;
    this.classTimerId = setInterval(() => {
      this.classTimerSeconds += 1;
      this.cdr.detectChanges();
    }, 1000);
  }

  private stopClassTimer(reset: boolean): void {
    if (this.classTimerId) {
      clearInterval(this.classTimerId);
      this.classTimerId = undefined;
    }
    if (reset) {
      this.classTimerSeconds = 0;
    }
  }

  private resolveRoomId(rawRoomId: string | null | undefined, fallbackClassId: number | string): string {
    const trimmed = String(rawRoomId ?? '').trim();
    if (trimmed) return trimmed;
    return `class-${String(fallbackClassId || 'live').trim()}`;
  }

  private resolveUserId(): string | null {
    const id = Number(this.currentUserId);
    if (Number.isFinite(id) && id > 0) {
      return String(id);
    }
    return null;
  }

  private resolveTeacherId(defaultValue: string): string {
    const id = Number(this.liveClass?.teacherId);
    if (Number.isFinite(id) && id > 0) {
      return String(id);
    }
    return defaultValue;
  }

  private isTeacherIdentity(identity: string | undefined | null): boolean {
    const normalized = String(identity || '').trim();
    if (!normalized) return false;
    if (normalized.startsWith('teacher-')) return true;
    if (this.teacherUserId && normalized === this.teacherUserId) return true;
    return false;
  }

  private async autoJoinIfNeeded(): Promise<void> {
    if (!this.autoJoin || this.autoJoinTriggered || this.joined) return;
    this.autoJoinTriggered = true;
    await this.joinRoom();
  }

  private resolveRoomRole(): 'teacher' | 'student' {
    const queryRole = (this.route.snapshot.queryParamMap.get('role') || '').toLowerCase();
    if (queryRole === 'teacher' || queryRole === 'student') {
      return queryRole;
    }

    const dataRole = String(this.route.snapshot.data?.['expectedRole'] || '').toLowerCase();
    if (dataRole === 'teacher' || dataRole === 'student') {
      return dataRole as 'teacher' | 'student';
    }

    const paramRole = (this.route.snapshot.paramMap.get('role') || '').toLowerCase();
    if (paramRole === 'teacher' || paramRole === 'student') {
      return paramRole;
    }

    const routePath = (this.route.snapshot.routeConfig?.path || '').toLowerCase();
    if (routePath.includes('/teacher')) return 'teacher';
    if (routePath.includes('/student')) return 'student';

    const urlSegments = this.route.snapshot.url;
    const lastUrlSegment = (urlSegments.length ? urlSegments[urlSegments.length - 1] : undefined)?.path?.toLowerCase();
    if (lastUrlSegment === 'teacher' || lastUrlSegment === 'student') {
      return lastUrlSegment;
    }

    return 'student';
  }
}
