/**
 * Author: Renikunta Shivani
 * Description: Manages the live class room experience with media, chat, polls, participants, and recording.
 */
import { isPlatformBrowser } from '@angular/common';
import {
  ChangeDetectorRef,
  Directive,
  ElementRef,
  NgZone,
  OnDestroy,
  OnInit,
  PLATFORM_ID,
  ViewChild,
  inject,
} from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import {
  AlertCircle,
  BarChart3,
  Clock,
  Hand,
  MessageCircle,
  MessageCircleMore,
  PhoneOff,
  Send,
  Smile,
  SmilePlus,
  Users,
  UsersRound,
  Video,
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
} from '../../services/livekit-client-shim';
import { LiveSessionService, LiveClass, LiveKitTokenRequest, Poll } from '../../services/live-session.service';
import { AuthService } from '../../services/auth.service';
import { ProfileService } from '../../../dashboards/profile/profile.service';
import { environment } from '../../../../../environments/environment';

type SessionPhase = 'CREATED' | 'LOBBY' | 'LIVE' | 'ENDED';

interface Participant {
  socketId?: string;
  userID: string;
  userName: string;
  host: boolean;
  raisedHand: boolean;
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

@Directive()
export abstract class LiveRoomBase implements OnInit, OnDestroy {
  // Icon references used by the live room controls and action buttons.
  readonly vm = this;
  readonly ClockIcon = Clock;
  readonly PollIcon = BarChart3;
  readonly MessageIcon = MessageCircle;
  readonly PeopleIcon = Users;
  readonly VideoIcon = Video;
  readonly AlertIcon = AlertCircle;
  readonly HandIcon = Hand;
  readonly SmileIcon = Smile;
  readonly ReactionPickerIcon = SmilePlus;
  readonly FooterChatIcon = MessageCircleMore;
  readonly FooterParticipantsIcon = UsersRound;
  readonly LeaveIcon = PhoneOff;
  readonly SendIcon = Send;
  readonly CloseIcon = X;

  protected abstract readonly pageRole: 'teacher' | 'student';
  @ViewChild('localVideo') localVideo?: ElementRef<HTMLVideoElement>;
  @ViewChild('remoteVideo') remoteVideo?: ElementRef<HTMLVideoElement>;

  // Core live room state for class details, connection status, and session timers.
  liveClass?: LiveClass;
  loadingRoom = true;
  roomError = '';
  liveKitReady = false;
  liveKitStatus = 'Checking media server...';
  recordingStatus = '';
  classTimerSeconds = 0;
  subjectName = '';
  screenSharing = false;

  isTeacher = false;
  joined = false;
  sessionPhase: SessionPhase = 'CREATED';
  activePanel: RoomPanel = 'none';
  showEndClassDialog = false;
  showReactionPicker = false;

  displayName = '';
  roomId = '';
  participants: Participant[] = [];
  autoJoin = false;

  micOn = true;
  cameraOn = true;
  availableMics: MediaDeviceInfo[] = [];
  selectedMicDeviceId = '';

  recording = false;
  private recorder?: MediaRecorder;
  private recordingStream?: MediaStream;
  private recordingUsesElementCapture = false;
  private recordingStopRequested = false;
  private chunks: Blob[] = [];
  private recordingStarted = 0;

  // Live poll form data used by the teacher poll feature.
  polls: Poll[] = [];
  question = '';
  optionOne = '';
  optionTwo = '';
  optionThree = '';
  pollError = '';

  // Chat messages and reaction feed data for classroom communication.
  chatMessages: ChatItem[] = [];
  chatInput = '';
  reactionFeed: ReactionItem[] = [];
  readonly quickReactions = ['👍', '👏', '❤️', '😂', '😮'];

  protected readonly route = inject(ActivatedRoute);
  protected readonly router = inject(Router);
  protected readonly api = inject(LiveSessionService);
  protected readonly session = inject(AuthService);
  protected readonly profileService = inject(ProfileService);
  protected readonly ngZone = inject(NgZone);
  protected readonly cdr = inject(ChangeDetectorRef);

  // Browser, identity, timer, and media connection helpers used by the live room.
  private readonly platformId = inject(PLATFORM_ID);
  private readonly isBrowser = isPlatformBrowser(this.platformId);

  private classId = 0;
  private currentUserId = 0;
  private wasLiveDuringSession = false;
  private quizRedirected = false;
  private autoJoinTriggered = false;
  private classTimerId?: ReturnType<typeof setInterval>;
  private pollRefreshTimer?: ReturnType<typeof setInterval>;

  private room?: Room;
  private realtimeSocket?: WebSocket;
  private pendingRealtimePackets: RealtimePacket[] = [];
  private realtimeRoomJoined = false;
  private realtimeSocketReconnectTimer?: ReturnType<typeof setTimeout>;
  private localStream?: MediaStream;
  private remoteStream?: MediaStream;
  private localAudioTrack?: LocalAudioTrack;
  private localVideoTrack?: LocalVideoTrack;
  private localAudioPublication?: LocalTrackPublication;
  private localVideoPublication?: LocalTrackPublication;
  private deviceChangeHandler?: () => void;
  private recoveringAudioDevice = false;
  private lastKnownMicDeviceId = '';
  private realtimeSocketId = '';
  private teacherSocketId = '';
  private screenShareStream?: MediaStream;
  private readonly peerConnections = new Map<string, RTCPeerConnection>();
  private readonly pendingIceCandidates = new Map<string, RTCIceCandidateInit[]>();

  /**
   * Purpose: Validates the session and loads the live room data.
   * Inputs: None.
   * Output: Does not return a value.
   */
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
    const profileName = this.profileService.getProfile()?.fullName?.trim() || '';
    this.displayName = (user.userName || '').trim() || profileName || (this.isTeacher ? 'Teacher' : 'Student');
    this.currentUserId = Number(user.userId) || 0;
    if (profileName && profileName !== user.userName) {
      this.session.setSession({
        ...user,
        userName: profileName,
      });
    }

    this.api.getClassById(this.classId).subscribe({
      next: (cls) => {
        this.liveClass = cls;
        this.roomId = this.resolveRoomId(cls.meetingLink, cls.id);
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
        void this.checkLiveKitReadiness();
        void this.autoJoinIfNeeded();
        this.refreshPolls();
        this.startPollAutoRefresh();
      },
      error: () => {
        this.loadingRoom = false;
        this.roomError = 'Unable to load live class.';
      },
    });
  }

  /**
   * Purpose: Cleans up the live room when the page is destroyed.
   * Inputs: None.
   * Output: Does not return a value.
   */
  ngOnDestroy(): void {
    this.leaveRoom(false);
  }

  /**
   * Purpose: Gets the class timer label shown in the live room.
   * Inputs: None.
   * Output: Returns string.
   */
  get classTimerLabel(): string {
    const hours = Math.floor(this.classTimerSeconds / 3600).toString().padStart(2, '0');
    const minutes = Math.floor((this.classTimerSeconds % 3600) / 60).toString().padStart(2, '0');
    const seconds = (this.classTimerSeconds % 60).toString().padStart(2, '0');
    return `${hours}:${minutes}:${seconds}`;
  }

  /**
   * Purpose: Gets the room subtitle shown in the live room.
   * Inputs: None.
   * Output: Returns string.
   */
  get roomSubtitle(): string {
    return this.subjectName || (this.isTeacher ? 'Teacher room' : 'Student room');
  }

  /**
   * Purpose: Gets the active panel title shown in the live room.
   * Inputs: None.
   * Output: Returns string.
   */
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

  /**
   * Purpose: Gets the active panel subtitle shown in the live room.
   * Inputs: None.
   * Output: Returns string.
   */
  get activePanelSubtitle(): string {
    switch (this.activePanel) {
      case 'poll':
        return this.currentPoll?.question || 'Poll results';
      case 'chat':
        return 'Recent classroom messages';
      case 'participants':
        return `Participants (${this.participants.length})`;
      default:
        return '';
    }
  }

  /**
   * Purpose: Gets the current poll shown in the live room.
   * Inputs: None.
   * Output: Returns Poll | undefined.
   */
  get currentPoll(): Poll | undefined {
    return this.polls.find((poll) => poll.active) ?? this.polls[0];
  }

  /**
   * Purpose: Gets the is side panel active shown in the live room.
   * Inputs: None.
   * Output: Returns boolean.
   */
  get isSidePanelActive(): boolean {
    return this.activePanel === 'chat'
      || this.activePanel === 'participants'
      || this.activePanel === 'poll';
  }

  /**
   * Purpose: Gets the show floating poll shown in the live room.
   * Inputs: None.
   * Output: Returns boolean.
   */
  get showFloatingPoll(): boolean {
    if (!this.currentPoll && !this.isTeacher) {
      return false;
    }
    if (this.isTeacher) return false;
    return !this.isSidePanelActive;
  }

  /**
   * Purpose: Gets the is realtime connected shown in the live room.
   * Inputs: None.
   * Output: Returns boolean.
   */
  get isRealtimeConnected(): boolean {
    return this.realtimeSocket?.readyState === WebSocket.OPEN;
  }

  /**
   * Purpose: Gets whether the websocket is connected and joined to the class room.
   * Inputs: None.
   * Output: Returns boolean.
   */
  get isRealtimeReady(): boolean {
    return this.isRealtimeConnected && this.realtimeRoomJoined;
  }

  /**
   * Purpose: Gets whether the teacher broadcast is live.
   * Inputs: None.
   * Output: Returns boolean.
   */
  get isBroadcastLive(): boolean {
    return this.sessionPhase === 'LIVE';
  }

  /**
   * Purpose: Gets whether the student reaction controls should be enabled.
   * Inputs: None.
   * Output: Returns boolean.
   */
  get canUseStudentReactions(): boolean {
    return !this.isTeacher && this.joined && this.isBroadcastLive;
  }

  /**
   * Purpose: Gets the teacher primary action label shown in the studio controls.
   * Inputs: None.
   * Output: Returns string.
   */
  get teacherPrimaryActionLabel(): string {
    return this.isBroadcastLive ? 'End Class' : 'Start Class';
  }

  /**
   * Purpose: Gets the teacher stage source label for the control dock.
   * Inputs: None.
   * Output: Returns string.
   */
  get teacherStageSourceLabel(): string {
    return this.screenSharing ? 'Screen' : 'Camera';
  }

  /**
   * Purpose: Gets the active student count for teacher summaries and dialog content.
   * Inputs: None.
   * Output: Returns number.
   */
  get activeStudentCount(): number {
    return this.participants.filter((participant) => !participant.host).length;
  }

  /**
   * Purpose: Gets the class title shown in the teacher end-class dialog.
   * Inputs: None.
   * Output: Returns string.
   */
  get endClassDialogTitle(): string {
    return this.liveClass?.title?.trim() || 'Live Session';
  }

  /**
   * Purpose: Gets the status label shown in the teacher end-class dialog.
   * Inputs: None.
   * Output: Returns string.
   */
  get endClassDialogStatusLabel(): string {
    return this.isBroadcastLive ? 'Live' : 'Ready';
  }

  /**
   * Purpose: Gets whether the current user has an active raised-hand state.
   * Inputs: None.
   * Output: Returns boolean.
   */
  get hasRaisedHand(): boolean {
    const userId = this.resolveUserId();
    const name = this.normalizeParticipantName(this.displayName);
    return this.participants.some((participant) => {
      if (!participant.raisedHand) {
        return false;
      }
      const sameUser = !!userId && this.normalizeParticipantUserId(participant.userID) === userId;
      const sameName = !!name && this.normalizeParticipantName(participant.userName) === name;
      return sameUser || sameName;
    });
  }

  /**
   * Purpose: Gets the latest emoji reactions shown in the room overlay.
   * Inputs: None.
   * Output: Returns ReactionItem[].
   */
  get visibleReactionFeed(): ReactionItem[] {
    return this.reactionFeed
      .filter((item) => item.emoji !== 'Raise Hand' && item.emoji !== 'Lower Hand')
      .slice(0, 4);
  }

  /**
   * Purpose: Handles toggling the poll panel in the live room UI.
   * Inputs: None.
   * Output: Does not return a value.
   */
  togglePollPanel(): void {
    this.showReactionPicker = false;
    this.activePanel = this.activePanel === 'poll' ? 'none' : 'poll';
  }

  /**
   * Purpose: Handles toggling the participants panel in the live room UI.
   * Inputs: None.
   * Output: Does not return a value.
   */
  toggleParticipantsPanel(): void {
    this.showReactionPicker = false;
    this.activePanel = this.activePanel === 'participants' ? (this.isTeacher ? 'poll' : 'none') : 'participants';
  }

  /**
   * Purpose: Handles toggling the chat panel in the live room UI.
   * Inputs: None.
   * Output: Does not return a value.
   */
  toggleChatPanel(): void {
    this.showReactionPicker = false;
    this.activePanel = this.activePanel === 'chat' ? (this.isTeacher ? 'poll' : 'none') : 'chat';
  }

  /**
   * Purpose: Resets the live room side panel to its default state.
   * Inputs: None.
   * Output: Does not return a value.
   */
  resetPanel(): void {
    this.showReactionPicker = false;
    this.activePanel = 'none';
  }

  /**
   * Purpose: Handles toggling the student reaction tray.
   * Inputs: None.
   * Output: Does not return a value.
   */
  toggleReactionPicker(): void {
    if (this.isTeacher || !this.joined) {
      return;
    }

    this.showReactionPicker = !this.showReactionPicker;
  }

  /**
   * Purpose: Handles joining the live room and media services.
   * Inputs: None.
   * Output: Returns Promise<void>.
   */
  async joinRoom(): Promise<void> {
    if (!this.isBrowser) {
      this.roomError = 'Browser runtime is required for the live classroom.';
      return;
    }
    const tokenRequest = this.buildLiveKitTokenRequest();
    if (!tokenRequest) {
      this.roomError = 'Authenticated user details are missing. Please login again.';
      return;
    }

    this.displayName = tokenRequest.userName;
    this.roomId = tokenRequest.roomId;
    const activeSession = this.session.getSession();
    if (activeSession && activeSession.userName !== tokenRequest.userName) {
      this.session.setSession({
        ...activeSession,
        userName: tokenRequest.userName,
      });
    }
    this.joined = false;
    this.roomError = '';
    this.realtimeSocketId = '';
    this.teacherSocketId = '';
    this.realtimeRoomJoined = false;
    this.connectRealtimeSocket();
    if (this.isRealtimeConnected) {
      this.sendRealtimeJoin();
    }

    try {

      if (this.isTeacher) {
        await this.ensureLocalMedia().catch(() => {});
      }
      const liveKit = await firstValueFrom(this.api.getLiveKitToken(tokenRequest));
      if (!liveKit?.url || !liveKit?.token) {
        throw new Error('Unable to prepare the live room connection.');
      }
      await this.connectRoom(liveKit.url, liveKit.token);
      this.liveKitReady = true;
      this.liveKitStatus = 'Live room connected';
      this.joined = true;
      if (!this.isTeacher) {
        await this.room?.startAudio().catch(() => {});
      }
      this.syncStudentJoin();
      if (this.isRealtimeConnected) {
        this.sendRealtimeJoin();
      }

      this.registerMediaDeviceListener();
      await this.refreshAudioInputDevices();

      if (this.isTeacher && this.sessionPhase === 'LIVE') {
        await this.publishLocalTracks();
        await this.publishRealtime({
          type: 'broadcast-status',
          payload: { started: true },
        });
      }

      this.refreshParticipants();
      this.cdr.detectChanges();
    } catch (error: any) {
      this.joined = false;
      this.room?.disconnect();
      this.room = undefined;
      const raw = String(error?.error?.message || error?.message || '');
      this.roomError = raw || 'Unable to join the live classroom.';
    }
  }

  /**
   * Purpose: Checks whether the LiveKit media server is reachable.
   * Inputs: None.
   * Output: Returns Promise<void>.
   */
  async checkLiveKitReadiness(): Promise<void> {
    const tokenRequest = this.buildLiveKitTokenRequest();
    if (!tokenRequest) {
      this.liveKitReady = false;
      this.liveKitStatus = 'Live room details are incomplete';
      return;
    }

    try {
      const status = await firstValueFrom(this.api.getLiveKitToken(tokenRequest));
      this.liveKitReady = !!status?.url && !!status?.token;
      this.liveKitStatus = this.liveKitReady ? 'Live room connection ready' : 'Live room token unavailable';
      if (this.liveKitReady && this.roomError.toLowerCase().includes('livekit')) {
        this.roomError = '';
      }
    } catch (error: any) {
      this.liveKitReady = false;
      this.liveKitStatus = String(error?.error?.message || error?.message || 'Live room connection unavailable');
    }
  }

  /**
   * Purpose: Starts the  broadcast feature.
   * Inputs: None.
   * Output: Returns Promise<void>.
   */
  async startBroadcast(): Promise<void> {
    if (!this.isTeacher || !this.joined) return;
    try {
      await this.ensureLocalMedia();
      await this.publishLocalTracks();
      const updated = await firstValueFrom(this.api.startClass(this.classId));
      this.liveClass = updated;
      this.liveClass.isLive = true;
      this.sessionPhase = 'LIVE';
      this.wasLiveDuringSession = true;
      this.startClassTimer();
      await this.publishRealtime({
        type: 'broadcast-status',
        payload: { started: true },
      });
    } catch (err: any) {
      const msg = err?.error?.message || err?.message;
      this.roomError = msg || 'Unable to start live broadcast.';
    }
  }

  /**
   * Purpose: Stops the  broadcast feature.
   * Inputs: None.
   * Output: Does not return a value.
   */
  stopBroadcast(): void {
    if (!this.isTeacher || !this.joined) return;
    if (this.recording) {
      this.stopRecording();
    }
    if (this.screenSharing) {
      void this.stopScreenShare();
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
        this.closeAllPeerConnections();
        this.navigateToQuizIfNeeded('teacher');
      },
    });
  }

  /**
   * Purpose: Handles toggling the mic in the live room UI.
   * Inputs: None.
   * Output: Returns Promise<void>.
   */
  async toggleMic(): Promise<void> {
    if (!this.joined) return;

    if (!this.localAudioTrack) {
      try {
        const stream = await navigator.mediaDevices.getUserMedia({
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
    await this.syncAllPeerConnections();
  }

  /**
   * Purpose: Handles toggling the camera in the live room UI.
   * Inputs: None.
   * Output: Returns Promise<void>.
   */
  async toggleCamera(): Promise<void> {
    if (!this.isTeacher || !this.joined) return;
    await this.ensureLocalMedia();
    if (!this.localVideoTrack) {
      const track = this.localStream?.getVideoTracks()[0];
      if (track) {
        await this.replaceLocalVideoTrack(track);
      }
    }
    if (!this.localVideoTrack) return;
    const enabled = this.localVideoTrack.mediaStreamTrack.enabled;
    this.localVideoTrack.mediaStreamTrack.enabled = !enabled;
    this.cameraOn = !enabled;
    await this.syncAllPeerConnections();
  }

  /**
   * Purpose: Starts or stops teacher screen sharing and pushes the selected stage to students.
   * Inputs: None.
   * Output: Returns Promise<void>.
   */
  async toggleScreenShare(): Promise<void> {
    if (!this.isTeacher || !this.joined) return;
    if (this.screenSharing) {
      await this.stopScreenShare();
      return;
    }

    try {
      const stream = await navigator.mediaDevices.getDisplayMedia({
        video: {
          frameRate: { ideal: 30, max: 30 },
        },
        audio: false,
      });
      const screenTrack = stream.getVideoTracks()[0];
      if (!screenTrack) {
        return;
      }

      this.screenShareStream?.getTracks().forEach((track) => track.stop());
      this.screenShareStream = stream;
      this.screenSharing = true;
      screenTrack.addEventListener('ended', () => {
        if (this.screenSharing) {
          void this.stopScreenShare();
        }
      });
      await this.replaceLocalVideoTrack(screenTrack);
      this.roomError = '';
    } catch {
      this.roomError = 'Screen share was cancelled or blocked.';
    }
  }

  /**
   * Purpose: Handles change mic device.
   * Inputs: deviceId - Value passed into this function.
   * Output: Returns Promise<void>.
   */
  async changeMicDevice(deviceId: string): Promise<void> {
    const next = (deviceId || '').trim();
    if (!next || !this.joined) return;
    await this.switchMicrophoneDevice(next);
  }

  /**
   * Purpose: Starts the  recording feature.
   * Inputs: None.
   * Output: Returns Promise<void>.
   */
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

  /**
   * Purpose: Stops the  recording feature.
   * Inputs: None.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Handles sending the chat feature.
   * Inputs: None.
   * Output: Does not return a value.
   */
  sendChat(): void {
    const text = this.chatInput.trim();
    if (!text) return;

    const id = `${Date.now()}-${Math.random().toString(36).slice(2, 8)}`;
    const nextMessage: ChatItem = {
      id,
      userName: this.displayName || (this.isTeacher ? 'Teacher' : 'Student'),
      text,
      at: Date.now(),
    };
    this.chatMessages = [...this.chatMessages, nextMessage].slice(-200);
    this.chatInput = '';
    const packet: RealtimePacket = {
      type: 'chat-message',
      payload: {
        id,
        userName: nextMessage.userName,
        text: nextMessage.text,
        at: nextMessage.at,
      },
    };

    void this.publishRealtime(packet);
  }

  /**
   * Purpose: Toggles the raised-hand state for the current participant.
   * Inputs: None.
   * Output: Does not return a value.
   */
  toggleRaisedHand(): void {
    if (!this.joined || this.sessionPhase !== 'LIVE') return;
    this.showReactionPicker = false;
    const nextRaisedHand = !this.hasRaisedHand;
    this.setRaisedHandState(this.resolveUserId() ?? '', this.displayName, nextRaisedHand);
    void this.publishRealtime({
      type: 'reaction',
      payload: {
        userName: this.displayName,
        emoji: nextRaisedHand ? 'Raise Hand' : 'Lower Hand',
        at: Date.now(),
      },
    });
  }

  /**
   * Purpose: Handles sending the reaction feature.
   * Inputs: emoji - Value passed into this function.
   * Output: Does not return a value.
   */
  sendReaction(emoji: string): void {
    if (!this.joined || this.sessionPhase !== 'LIVE') return;
    this.showReactionPicker = false;
    void this.publishRealtime({
      type: 'reaction',
      payload: {
        userName: this.displayName,
        emoji,
        at: Date.now(),
      },
    });
  }

  /**
   * Purpose: Copies the student link value.
   * Inputs: None.
   * Output: Does not return a value.
   */
  copyStudentLink(): void {
    if (!this.liveClass) return;
    const link = `${window.location.origin}/student/live-sessions/live-room/${this.liveClass.id}?autojoin=1`;
    navigator.clipboard?.writeText(link);
  }

  /**
   * Purpose: Refreshes the polls data.
   * Inputs: None.
   * Output: Does not return a value.
   */
  refreshPolls(): void {
    this.api.getPollsByClass(this.classId, this.isTeacher ? 'teacher' : 'student').subscribe({
      next: (list) => {
        this.polls = list ?? [];
        this.pollError = '';
      },
      error: () => (this.pollError = 'Unable to load polls.'),
    });
  }

  /**
   * Purpose: Creates the  poll item.
   * Inputs: None.
   * Output: Does not return a value.
   */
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
      complete: () => {
        this.refreshPolls();
      },
    });
  }

  /**
   * Purpose: Submits a vote for the selected poll option.
   * Inputs: pollId - Value passed into this function. option - Value passed into this function.
   * Output: Does not return a value.
   */
  vote(pollId: number, option: string): void {
    const poll = this.polls.find((item) => item.id === pollId);
    if (this.isTeacher) return;
    if (this.sessionPhase !== 'LIVE') {
      this.pollError = 'Polling is available only while the class is live.';
      return;
    }
    if (!poll?.active) {
      this.pollError = 'This poll is closed.';
      return;
    }
    this.api.votePoll(pollId, { option }).subscribe({
      next: (updated) => {
        this.replacePoll(updated);
        this.pollError = '';
        void this.publishRealtime({
          type: 'poll-updated',
          payload: { poll: updated },
        });
      },
      error: (err) => {
        this.pollError = err?.error?.message || 'Unable to submit your vote.';
      },
      complete: () => {
        this.refreshPolls();
      },
    });
  }

  /**
   * Purpose: Closes the selected poll.
   * Inputs: pollId - Value passed into this function.
   * Output: Does not return a value.
   */
  closePoll(pollId: number): void {
    if (!this.isTeacher) return;
    this.api.closePoll(pollId).subscribe({
      next: (updated) => {
        this.replacePoll(updated);
        this.pollError = '';
        void this.publishRealtime({
          type: 'poll-updated',
          payload: { poll: updated },
        });
      },
      error: (err) => {
        this.pollError = err?.error?.message || 'Unable to close poll.';
      },
      complete: () => {
        this.refreshPolls();
      },
    });
  }

  /**
   * Purpose: Handles is polls active.
   * Inputs: None.
   * Output: Returns boolean.
   */
  isPollsActive(): boolean {
    return this.sessionPhase === 'LIVE';
  }

  /**
   * Purpose: Handles total votes.
   * Inputs: poll - Value passed into this function.
   * Output: Returns number.
   */
  totalVotes(poll: Poll): number {
    return Object.values(poll.votes || {}).reduce((sum, v) => sum + (Number(v) || 0), 0);
  }

  /**
   * Purpose: Handles option votes.
   * Inputs: poll - Value passed into this function. option - Value passed into this function.
   * Output: Returns number.
   */
  optionVotes(poll: Poll, option: string): number {
    return Number(poll.votes?.[option] || 0);
  }

  /**
   * Purpose: Handles participant initial.
   * Inputs: name - Value passed into this function.
   * Output: Returns string.
   */
  participantInitial(name: string): string {
    const parts = String(name || '')
      .trim()
      .split(/\s+/)
      .filter(Boolean);
    if (!parts.length) {
      return '?';
    }
    if (parts.length === 1) {
      return parts[0].slice(0, 2).toUpperCase();
    }
    return `${parts[0][0] || ''}${parts[1][0] || ''}`.toUpperCase();
  }

  /**
   * Purpose: Handles format chat time.
   * Inputs: value - Value passed into this function.
   * Output: Returns string.
   */
  formatChatTime(value: number | string | undefined): string {
    const date = new Date(Number(value || Date.now()));
    if (Number.isNaN(date.getTime())) return '';
    return date.toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }

  /**
   * Purpose: Detects whether a chat item continues the previous sender block so the UI can keep messages visually grouped.
   * Inputs: index - Chat item index in the current list.
   * Output: Returns boolean.
   */
  isChatContinuation(index: number): boolean {
    if (index <= 0 || index >= this.chatMessages.length) {
      return false;
    }

    const current = this.chatMessages[index];
    const previous = this.chatMessages[index - 1];
    if (!current || !previous) {
      return false;
    }

    const sameUser = this.normalizeParticipantName(current.userName) === this.normalizeParticipantName(previous.userName);
    const withinFiveMinutes = Math.abs(Number(current.at) - Number(previous.at)) <= 5 * 60 * 1000;
    return sameUser && withinFiveMinutes;
  }

  /**
   * Purpose: Gets the host name shown in the live room.
   * Inputs: None.
   * Output: Returns string.
   */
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

  /**
   * Purpose: Gets the host initial shown in the live room.
   * Inputs: None.
   * Output: Returns string.
   */
  get hostInitial(): string {
    const parts = this.hostName.split(/\s+/).filter(Boolean);
    if (parts.length >= 2) {
      return `${parts[0][0]}${parts[1][0]}`.toUpperCase();
    }
    return this.participantInitial(this.hostName);
  }

  /**
   * Purpose: Navigates away from the live room page.
   * Inputs: None.
   * Output: Does not return a value.
   */
  goBack(): void {
    this.leaveRoom(false);
    this.router.navigate(this.isTeacher ? ['/instructor', 'live-sessions'] : ['/student', 'live-sessions']);
  }

  /**
   * Purpose: Handles the footer leave/end action so teachers end the class while students simply leave the room.
   * Inputs: None.
   * Output: Does not return a value.
   */
  handleFooterLeaveAction(): void {
    if (this.isTeacher) {
      this.openEndClassDialog();
      return;
    }
    this.leaveRoom();
  }

  /**
   * Purpose: Gets the footer leave button label.
   * Inputs: None.
   * Output: Returns string.
   */
  get footerLeaveLabel(): string {
    return this.isTeacher && this.isBroadcastLive ? 'End class' : 'Leave room';
  }

  /**
   * Purpose: Opens the teacher end-class confirmation dialog.
   * Inputs: None.
   * Output: Does not return a value.
   */
  openEndClassDialog(): void {
    if (!this.isTeacher) {
      return;
    }
    this.showEndClassDialog = true;
  }

  /**
   * Purpose: Closes the teacher end-class confirmation dialog.
   * Inputs: None.
   * Output: Does not return a value.
   */
  closeEndClassDialog(): void {
    this.showEndClassDialog = false;
  }

  /**
   * Purpose: Confirms the teacher end-class action from the popup dialog.
   * Inputs: None.
   * Output: Does not return a value.
   */
  confirmEndClassDialog(): void {
    this.showEndClassDialog = false;
    if (this.isBroadcastLive) {
      this.stopBroadcast();
      return;
    }
    this.leaveRoom();
  }

  /**
   * Purpose: Handles leaving the live room and cleaning up connections.
   * Inputs: None.
   * Output: Does not return a value.
   */
  leaveRoom(navigate = true): void {
    if (this.joined && !this.isTeacher) {
      this.syncStudentLeave();
    }

    this.showEndClassDialog = false;
    this.showReactionPicker = false;
    this.joined = false;
    this.sessionPhase = 'ENDED';
    this.stopClassTimer(true);
    this.stopPollAutoRefresh();
    if (this.recording) {
      this.stopRecording();
    }
    if (this.screenSharing) {
      void this.stopScreenShare(false);
    }

    this.unpublishLocalVideoTracks();
    this.unregisterMediaDeviceListener();
    this.cleanupMedia();
    this.cleanupRemoteVideo();
    this.closeAllPeerConnections();
    this.disconnectRealtimeSocket();
    this.room?.disconnect();
    this.room = undefined;
    this.participants = [];
    this.pendingRealtimePackets = [];

    if (navigate) {
      this.router.navigate(this.isTeacher ? ['/instructor', 'live-sessions'] : ['/student', 'live-sessions']);
    }
  }

  /**
   * Purpose: Connects the  room feature for the live room.
   * Inputs: url - Value passed into this function. token - Value passed into this function.
   * Output: Returns Promise<void>.
   */
  private async connectRoom(url: string, token: string): Promise<void> {
    this.room?.disconnect();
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
          if (!this.isTeacher && participant.identity.startsWith('teacher-')) {
            this.cleanupRemoteVideo();
            if (this.sessionPhase === 'LIVE' && this.wasLiveDuringSession) {
              this.navigateToQuizIfNeeded('student');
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
          if (!this.isTeacher && participant.identity.startsWith('teacher-')) {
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
          if (!this.isTeacher && participant.identity.startsWith('teacher-')) {
            this.detachRemoteTrack(track);
          }
          this.cdr.detectChanges();
        });
      },
      )
      .on(RoomEvent.DataReceived, (payload: Uint8Array) => {
        this.ngZone.run(() => {
          this.handleRealtimePacket(payload);
          this.cdr.detectChanges();
        });
      })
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

    await room.connect(url, token);
    this.room = room;
  }

  /**
   * Purpose: Refreshes the participants data.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private refreshParticipants(): void {
    if (!this.room) {
      return;
    }

    this.participants = this.mergeParticipants(this.participants, this.collectLiveKitParticipants());
  }

  /**
   * Purpose: Attaches the remote track to the live room UI.
   * Inputs: track - Value passed into this function.
   * Output: Does not return a value.
   */
  private attachRemoteTrack(track: RemoteTrack): void {
    const mediaTrack = track.mediaStreamTrack;
    this.attachRemoteMediaTrack(mediaTrack);
  }

  /**
   * Purpose: Attaches a remote browser media track to the student stage.
   * Inputs: mediaTrack - Remote media track. stream - Optional remote media stream.
   * Output: Does not return a value.
   */
  private attachRemoteMediaTrack(mediaTrack?: MediaStreamTrack, stream?: MediaStream): void {
    if (!mediaTrack) return;

    if (stream) {
      this.remoteStream = stream;
    } else {
      this.remoteStream = this.remoteStream ?? new MediaStream();
      const existing = this.remoteStream.getTracks().find((t) => t.kind === mediaTrack.kind);
      if (existing) {
        this.remoteStream.removeTrack(existing);
      }
      this.remoteStream.addTrack(mediaTrack);
    }

    if (this.remoteVideo?.nativeElement) {
      this.remoteVideo.nativeElement.srcObject = this.remoteStream;
      this.remoteVideo.nativeElement.muted = !!this.isTeacher;
      void this.remoteVideo.nativeElement.play().catch(() => {});
    }
  }

  /**
   * Purpose: Detaches the remote track from the live room UI.
   * Inputs: track - Value passed into this function.
   * Output: Does not return a value.
   */
  private detachRemoteTrack(track: RemoteTrack): void {
    const mediaTrack = track.mediaStreamTrack;
    if (!this.remoteStream || !mediaTrack) return;
    const existing = this.remoteStream.getTracks().find((t) => t.id === mediaTrack.id);
    if (existing) {
      this.remoteStream.removeTrack(existing);
    }
  }

  /**
   * Purpose: Handles  realtime packet for the live room.
   * Inputs: bytes - Value passed into this function.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Publishes the  realtime to the live room.
   * Inputs: packet - Value passed into this function.
   * Output: Returns Promise<void>.
   */
  private async publishRealtime(packet: RealtimePacket): Promise<void> {
    const roomId = this.roomId || this.resolveRoomId(this.liveClass?.meetingLink, this.classId);
    if (!this.isRealtimeReady) {
      this.pendingRealtimePackets = [...this.pendingRealtimePackets, packet].slice(-50);
      this.connectRealtimeSocket();
      if (this.isRealtimeConnected) {
        this.sendRealtimeJoin();
      }
      return;
    }

    if (packet.type === 'broadcast-status') {
      this.sendRealtimeSocketEvent(packet.payload?.started ? 'start-broadcast' : 'stop-broadcast', {
        roomId,
      });
      return;
    }

    this.sendRealtimeSocketEvent(packet.type, {
      roomId,
      ...(packet.payload ?? {}),
    });
  }

  /**
   * Purpose: Connects the  realtime socket feature for the live room.
   * Inputs: None.
   * Output: Does not return a value.
   */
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
          if (this.realtimeSocket === socket) {
            this.realtimeSocket = undefined;
          }
          this.realtimeSocketId = '';
          this.teacherSocketId = '';
          this.realtimeRoomJoined = false;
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

  /**
   * Purpose: Disconnects the  realtime socket feature.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private disconnectRealtimeSocket(): void {
    if (this.realtimeSocketReconnectTimer) {
      clearTimeout(this.realtimeSocketReconnectTimer);
      this.realtimeSocketReconnectTimer = undefined;
    }
    this.realtimeSocketId = '';
    this.teacherSocketId = '';
    this.realtimeRoomJoined = false;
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

  /**
   * Purpose: Handles get realtime socket url.
   * Inputs: None.
   * Output: Returns string.
   */
  private getRealtimeSocketUrl(): string {
    if (!this.isBrowser) return '';
    const apiBase = String(environment.apiUrl || '').trim().replace(/\/+$/, '');
    if (apiBase) {
      return apiBase.replace(/^http:/i, 'ws:').replace(/^https:/i, 'wss:') + '/ws/live-classes';
    }
    const protocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    return `${protocol}//${window.location.host}/ws/live-classes`;
  }

  /**
   * Purpose: Handles sending the realtime join feature.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private sendRealtimeJoin(): void {
    const userId = this.resolveUserId();
    if (!userId) {
      return;
    }

    this.realtimeRoomJoined = false;

    this.sendRealtimeSocketEvent('join-room', {
      roomId: this.roomId || this.resolveRoomId(this.liveClass?.meetingLink, this.classId),
      userId,
      userName: this.displayName || (this.isTeacher ? 'Teacher' : 'Student'),
      role: this.isTeacher ? 'teacher' : 'student',
      teacherId: this.isTeacher ? userId : undefined,
    });
  }

  /**
   * Purpose: Handles sending the realtime socket event feature.
   * Inputs: event - Value passed into this function. payload - Value passed into this function.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Sends queued chat messages after the websocket connection becomes ready.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private flushPendingRealtimePackets(): void {
    if (!this.isRealtimeReady || !this.pendingRealtimePackets.length) {
      return;
    }

    const queued = [...this.pendingRealtimePackets];
    this.pendingRealtimePackets = [];
    for (const packet of queued) {
      void this.publishRealtime(packet);
    }
  }

  /**
   * Purpose: Builds the LiveKit token request payload from the active live room state.
   * Inputs: None.
   * Output: Returns the token request or null when room details are incomplete.
   */
  private buildLiveKitTokenRequest(): LiveKitTokenRequest | null {
    const userId = this.resolveUserId();
    const roomId = this.resolveRoomId(this.roomId || this.liveClass?.meetingLink, this.classId);
    const userName = (this.displayName || '').trim() || (this.isTeacher ? 'Teacher' : 'Student');
    if (!userId || !roomId || this.classId <= 0) {
      return null;
    }
    return {
      classId: this.classId,
      roomId,
      userId,
      userName,
      role: this.isTeacher ? 'teacher' : 'student',
    };
  }

  /**
   * Purpose: Syncs the joined student state with the backend live-class join API.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private syncStudentJoin(): void {
    if (this.isTeacher || this.classId <= 0) {
      return;
    }
    this.api.joinClassAsStudent(this.classId).subscribe({
      next: () => undefined,
      error: () => undefined,
    });
  }

  /**
   * Purpose: Syncs the leaving student state with the backend live-class leave API.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private syncStudentLeave(): void {
    if (this.isTeacher || this.classId <= 0) {
      return;
    }
    this.api.leaveClassAsStudent(this.classId).subscribe({
      next: () => undefined,
      error: () => undefined,
    });
  }

  /**
   * Purpose: Loads the  subject name data.
   * Inputs: subjectId - Value passed into this function.
   * Output: Returns Promise<void>.
   */
  private async loadSubjectName(subjectId: number): Promise<void> {
    try {
      const lookups = await firstValueFrom(this.api.getLiveClassLookups(
        { subjectIds: [subjectId] },
        this.isTeacher ? 'teacher' : 'student',
      ));
      const subject = (lookups.subjects ?? []).find((item) => item.id === subjectId);
      this.subjectName = subject?.name || `Subject ${subjectId}`;
    } catch {
      this.subjectName = `Subject ${subjectId}`;
    }
  }

  /**
   * Purpose: Handles  realtime socket message for the live room.
   * Inputs: data - Value passed into this function.
   * Output: Does not return a value.
   */
  private handleRealtimeSocketMessage(data: string): void {
    try {
      const parsed = JSON.parse(data) as { event?: string; payload?: any };
      if (!parsed?.event) return;
      this.handleRealtimeEvent(parsed.event, parsed.payload);
    } catch {
      // Ignore malformed websocket messages.
    }
  }

  /**
   * Purpose: Handles  realtime event for the live room.
   * Inputs: event - Value passed into this function. payload - Value passed into this function.
   * Output: Does not return a value.
   */
  private handleRealtimeEvent(event: string, payload: any): void {
    switch (event) {
      case 'chat-message': {
        const id = payload?.id || `${Date.now()}`;
        const nextMessage: ChatItem = {
          id,
          userName: payload?.userName || 'User',
          text: payload?.text || '',
          at: Number(payload?.at || Date.now()),
        };
        const existingIndex = this.chatMessages.findIndex((item) => item.id === id);
        if (existingIndex === -1) {
          this.chatMessages = [...this.chatMessages, nextMessage].slice(-200);
          break;
        }
        const updated = [...this.chatMessages];
        updated[existingIndex] = nextMessage;
        this.chatMessages = updated.slice(-200);
        break;
      }
      case 'reaction': {
        const emoji = String(payload?.emoji || '');
        const userId = String(payload?.userId || '');
        const userName = String(payload?.userName || 'User');
        if (emoji === 'Raise Hand' || emoji === 'Lower Hand') {
          this.setRaisedHandState(userId, userName, emoji === 'Raise Hand');
        }
        this.reactionFeed = [
          {
            at: String(payload?.at || Date.now()),
            userName,
            emoji,
          },
          ...this.reactionFeed,
        ].slice(0, 20);
        break;
      }
      case 'poll-updated': {
        if (payload?.poll) {
          const previousActivePollId = this.polls.find((poll) => poll.active)?.id ?? 0;
          const updatedPoll = payload.poll as Poll;
          this.replacePoll(updatedPoll);
          this.pollError = '';
          if (!this.isTeacher && updatedPoll?.active && updatedPoll.id !== previousActivePollId) {
            this.activePanel = 'poll';
          }
        }
        break;
      }
      case 'broadcast-status': {
        const started = !!payload?.started;
        this.teacherSocketId = String(payload?.teacherSocketId || this.teacherSocketId || '');
        if (started) {
          this.sessionPhase = 'LIVE';
          this.wasLiveDuringSession = true;
          this.roomError = '';
          this.startClassTimer();
        } else {
          this.sessionPhase = !this.isTeacher && this.wasLiveDuringSession ? 'ENDED' : 'LOBBY';
          this.closeAllPeerConnections();
          this.cleanupRemoteVideo();
          this.stopClassTimer(true);
          if (!this.isTeacher && this.wasLiveDuringSession) {
            this.roomError = 'Class ended by teacher.';
            this.stopPollAutoRefresh();
          }
        }
        break;
      }
      case 'participants-update': {
        const next = Array.isArray(payload?.participants) ? payload.participants : [];
        this.teacherSocketId = String(payload?.teacherSocketId || this.teacherSocketId || '');
        const mapped = next.map((item: any) => {
          const userID = String(item?.userID || item?.userId || '');
          const userName = String(item?.userName || item?.name || 'User');
          const socketId = String(item?.socketId || '');
          return {
            socketId,
            userID,
            userName,
            host: this.isHostParticipant({
              socketId,
              userID,
              userName,
              host: !!item?.host,
              raisedHand: false,
            }),
            raisedHand: item?.raisedHand ?? this.resolveRaisedHandState(userID, userName),
          };
        });
        this.participants = this.mergeParticipants(mapped, this.collectLiveKitParticipants());
        break;
      }
      case 'room-error': {
        this.realtimeRoomJoined = false;
        this.roomError = String(payload?.message || 'Unable to join the room.');
        break;
      }
      case 'room-joined': {
        this.realtimeSocketId = String(payload?.socketId || '');
        this.realtimeRoomJoined = true;
        this.roomError = '';
        this.flushPendingRealtimePackets();
        this.refreshParticipants();
        if (this.isTeacher && this.joined && this.sessionPhase === 'LIVE') {
          void this.publishRealtime({
            type: 'broadcast-status',
            payload: { started: true },
          });
        }
        break;
      }
      case 'student-joined': {
        if (!this.isTeacher || !this.isBroadcastLive) {
          break;
        }
        void this.handleStudentJoined(String(payload?.socketId || ''));
        break;
      }
      case 'webrtc-offer': {
        if (this.isTeacher) {
          break;
        }
        void this.handleTeacherOffer(
          String(payload?.fromSocketId || ''),
          payload?.sdp as RTCSessionDescriptionInit | undefined,
        );
        break;
      }
      case 'webrtc-answer': {
        if (!this.isTeacher) {
          break;
        }
        void this.handleStudentAnswer(
          String(payload?.fromSocketId || ''),
          payload?.sdp as RTCSessionDescriptionInit | undefined,
        );
        break;
      }
      case 'ice-candidate': {
        void this.handleRemoteIceCandidate(
          String(payload?.fromSocketId || ''),
          payload?.candidate as RTCIceCandidateInit | undefined,
        );
        break;
      }
      case 'peer-left': {
        const socketId = String(payload?.socketId || '');
        if (!socketId) break;
        this.closePeerConnection(socketId);
        this.participants = this.participants.filter((item) => item.socketId !== socketId);
        break;
      }
      default:
        break;
    }
  }

  /**
   * Purpose: Creates an offer for a newly joined student so teacher media reaches that student.
   * Inputs: socketId - Student websocket id.
   * Output: Returns Promise<void>.
   */
  private async handleStudentJoined(socketId: string): Promise<void> {
    if (!socketId || socketId === this.realtimeSocketId || !this.isTeacher) {
      return;
    }
    await this.publishLocalTracks();
    const peer = this.ensurePeerConnection(socketId);
    await this.syncPeerConnectionTracks(peer);
    const offer = await peer.createOffer();
    await peer.setLocalDescription(offer);
    this.sendRealtimeSocketEvent('webrtc-offer', {
      roomId: this.roomId,
      toSocketId: socketId,
      sdp: peer.localDescription,
    });
  }

  /**
   * Purpose: Accepts the teacher media offer on the student room and responds with an answer.
   * Inputs: fromSocketId - Teacher websocket id. sdp - Offer description.
   * Output: Returns Promise<void>.
   */
  private async handleTeacherOffer(fromSocketId: string, sdp?: RTCSessionDescriptionInit): Promise<void> {
    if (!fromSocketId || !sdp) {
      return;
    }
    this.teacherSocketId = fromSocketId;
    const peer = this.ensurePeerConnection(fromSocketId);
    await peer.setRemoteDescription(new RTCSessionDescription(sdp));
    await this.flushPendingIceCandidates(fromSocketId);
    const answer = await peer.createAnswer();
    await peer.setLocalDescription(answer);
    this.sendRealtimeSocketEvent('webrtc-answer', {
      roomId: this.roomId,
      toSocketId: fromSocketId,
      sdp: peer.localDescription,
    });
  }

  /**
   * Purpose: Applies the student's answer on the teacher side after sending an offer.
   * Inputs: fromSocketId - Student websocket id. sdp - Answer description.
   * Output: Returns Promise<void>.
   */
  private async handleStudentAnswer(fromSocketId: string, sdp?: RTCSessionDescriptionInit): Promise<void> {
    if (!fromSocketId || !sdp) {
      return;
    }
    const peer = this.peerConnections.get(fromSocketId);
    if (!peer) {
      return;
    }
    await peer.setRemoteDescription(new RTCSessionDescription(sdp));
    await this.flushPendingIceCandidates(fromSocketId);
  }

  /**
   * Purpose: Adds remote ICE candidates received through the websocket signaling channel.
   * Inputs: fromSocketId - Remote websocket id. candidate - ICE candidate payload.
   * Output: Returns Promise<void>.
   */
  private async handleRemoteIceCandidate(fromSocketId: string, candidate?: RTCIceCandidateInit): Promise<void> {
    if (!fromSocketId || !candidate) {
      return;
    }
    const peer = this.peerConnections.get(fromSocketId);
    if (!peer || !peer.remoteDescription) {
      const list = this.pendingIceCandidates.get(fromSocketId) ?? [];
      list.push(candidate);
      this.pendingIceCandidates.set(fromSocketId, list);
      return;
    }
    try {
      await peer.addIceCandidate(new RTCIceCandidate(candidate));
    } catch {
      // Ignore invalid late ICE candidates.
    }
  }

  /**
   * Purpose: Ensures a peer connection exists for the requested websocket peer.
   * Inputs: socketId - Remote websocket id.
   * Output: Returns RTCPeerConnection.
   */
  private ensurePeerConnection(socketId: string): RTCPeerConnection {
    const existing = this.peerConnections.get(socketId);
    if (existing) {
      return existing;
    }

    const peer = new RTCPeerConnection(this.peerConnectionConfig());
    peer.onicecandidate = (event) => {
      if (!event.candidate) {
        return;
      }
      this.sendRealtimeSocketEvent('ice-candidate', {
        roomId: this.roomId,
        toSocketId: socketId,
        candidate: event.candidate.toJSON ? event.candidate.toJSON() : {
          candidate: event.candidate.candidate,
          sdpMid: event.candidate.sdpMid,
          sdpMLineIndex: event.candidate.sdpMLineIndex,
          usernameFragment: (event.candidate as any).usernameFragment,
        },
      });
    };
    peer.ontrack = (event) => {
      if (!this.isTeacher) {
        const stream = event.streams?.[0];
        this.attachRemoteMediaTrack(event.track, stream);
      }
    };
    peer.onconnectionstatechange = () => {
      const state = peer.connectionState;
      if (state === 'failed' || state === 'closed' || state === 'disconnected') {
        this.closePeerConnection(socketId);
      }
    };

    this.peerConnections.set(socketId, peer);
    return peer;
  }

  /**
   * Purpose: Synchronizes the current teacher media tracks to one peer connection.
   * Inputs: peer - Peer connection to update.
   * Output: Returns Promise<void>.
   */
  private async syncPeerConnectionTracks(peer: RTCPeerConnection): Promise<void> {
    const audioTrack = this.localAudioTrack?.mediaStreamTrack
      ?? this.localStream?.getAudioTracks()[0]
      ?? null;
    const videoTrack = this.localVideoTrack?.mediaStreamTrack
      ?? this.localStream?.getVideoTracks()[0]
      ?? null;

    await this.syncPeerConnectionTrack(peer, 'audio', audioTrack);
    await this.syncPeerConnectionTrack(peer, 'video', videoTrack);
  }

  /**
   * Purpose: Synchronizes the active local track of a single kind to the peer connection.
   * Inputs: peer - Peer connection. kind - Media kind. track - Local media track.
   * Output: Returns Promise<void>.
   */
  private async syncPeerConnectionTrack(
    peer: RTCPeerConnection,
    kind: 'audio' | 'video',
    track: MediaStreamTrack | null,
  ): Promise<void> {
    const sender = peer.getSenders().find((item) => item.track?.kind === kind);
    if (sender) {
      await sender.replaceTrack(track);
      return;
    }
    if (track) {
      peer.addTrack(track, this.localStream ?? new MediaStream([track]));
    }
  }

  /**
   * Purpose: Updates every active student peer connection after a teacher media change.
   * Inputs: None.
   * Output: Returns Promise<void>.
   */
  private async syncAllPeerConnections(): Promise<void> {
    const peers = Array.from(this.peerConnections.values());
    for (const peer of peers) {
      await this.syncPeerConnectionTracks(peer);
    }
  }

  /**
   * Purpose: Flushes ICE candidates that arrived before the remote description was applied.
   * Inputs: socketId - Remote websocket id.
   * Output: Returns Promise<void>.
   */
  private async flushPendingIceCandidates(socketId: string): Promise<void> {
    const peer = this.peerConnections.get(socketId);
    if (!peer || !peer.remoteDescription) {
      return;
    }
    const queued = this.pendingIceCandidates.get(socketId) ?? [];
    if (!queued.length) {
      return;
    }
    this.pendingIceCandidates.delete(socketId);
    for (const candidate of queued) {
      try {
        await peer.addIceCandidate(new RTCIceCandidate(candidate));
      } catch {
        // Ignore invalid queued ICE candidates.
      }
    }
  }

  /**
   * Purpose: Closes one peer connection and clears associated signaling state.
   * Inputs: socketId - Remote websocket id.
   * Output: Does not return a value.
   */
  private closePeerConnection(socketId: string): void {
    const peer = this.peerConnections.get(socketId);
    if (peer) {
      try {
        peer.onicecandidate = null;
        peer.ontrack = null;
        peer.onconnectionstatechange = null;
        peer.close();
      } catch {
        // Ignore close errors.
      }
      this.peerConnections.delete(socketId);
    }
    this.pendingIceCandidates.delete(socketId);
  }

  /**
   * Purpose: Closes all peer connections for the current live room.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private closeAllPeerConnections(): void {
    for (const socketId of Array.from(this.peerConnections.keys())) {
      this.closePeerConnection(socketId);
    }
  }

  /**
   * Purpose: Provides the ICE configuration used for browser WebRTC connections.
   * Inputs: None.
   * Output: Returns RTCConfiguration.
   */
  private peerConnectionConfig(): RTCConfiguration {
    return {
      iceServers: [
        { urls: ['stun:stun.l.google.com:19302', 'stun:stun1.l.google.com:19302'] },
      ],
    };
  }

  /**
   * Purpose: Collects participants from the LiveKit room when media is connected.
   * Inputs: None.
   * Output: Returns Participant[].
   */
  private collectLiveKitParticipants(): Participant[] {
    if (!this.room) {
      return [];
    }

    const list: Participant[] = [];
    const local = this.room.localParticipant;
    const localUserId = this.normalizeParticipantUserId(local.identity);
    const localUserName = this.displayName || local.identity;
    list.push({
      socketId: local.sid,
      userID: localUserId,
      userName: localUserName,
      host: this.isHostParticipant({
        socketId: local.sid,
        userID: localUserId,
        userName: localUserName,
        host: local.identity.startsWith('teacher-'),
        raisedHand: false,
      }),
      raisedHand: this.resolveRaisedHandState(local.identity, localUserName),
    });

    for (const participant of this.room.remoteParticipants.values()) {
      const userID = this.normalizeParticipantUserId(participant.identity);
      const userName = participant.name || participant.identity;
      list.push({
        socketId: participant.sid,
        userID,
        userName,
        host: this.isHostParticipant({
          socketId: participant.sid,
          userID,
          userName,
          host: participant.identity.startsWith('teacher-'),
          raisedHand: false,
        }),
        raisedHand: this.resolveRaisedHandState(participant.identity, userName),
      });
    }

    return list;
  }

  /**
   * Purpose: Merges participant state from websocket and LiveKit sources without dropping raised hands.
   * Inputs: lists - Participant collections to combine.
   * Output: Returns Participant[].
   */
  private mergeParticipants(...lists: Participant[][]): Participant[] {
    const merged = new Map<string, Participant>();

    for (const list of lists) {
      for (const participant of list ?? []) {
        const key = this.participantKey(participant);
        const existing = merged.get(key);
        const nextParticipant: Participant = {
          socketId: existing?.socketId || participant.socketId,
          userID: this.normalizeParticipantUserId(participant.userID || existing?.userID || ''),
          userName: (participant.userName || existing?.userName || 'User').trim() || 'User',
          host: participant.host || !!existing?.host,
          raisedHand: existing?.raisedHand ?? participant.raisedHand ?? false,
        };
        merged.set(key, {
          ...nextParticipant,
          host: this.isHostParticipant(nextParticipant),
        });
      }
    }

    return this.sortParticipants(Array.from(merged.values()));
  }

  /**
   * Purpose: Sorts participants so the host and raised hands stay visible at the top.
   * Inputs: list - Participant list to order.
   * Output: Returns Participant[].
   */
  private sortParticipants(list: Participant[]): Participant[] {
    return [...list].sort((a, b) => {
      const byHost = Number(b.host) - Number(a.host);
      if (byHost !== 0) {
        return byHost;
      }
      const byRaisedHand = Number(b.raisedHand) - Number(a.raisedHand);
      if (byRaisedHand !== 0) {
        return byRaisedHand;
      }
      return a.userName.localeCompare(b.userName, undefined, { sensitivity: 'base' });
    });
  }

  /**
   * Purpose: Builds a stable merge key for participant state.
   * Inputs: participant - Participant value.
   * Output: Returns string.
   */
  private participantKey(participant: Participant): string {
    const userID = this.normalizeParticipantUserId(participant.userID);
    if (userID) {
      return `user:${userID}`;
    }
    const userName = this.normalizeParticipantName(participant.userName);
    if (userName) {
      return `name:${userName}`;
    }
    return `socket:${String(participant.socketId || '')}`;
  }

  /**
   * Purpose: Normalizes participant ids so websocket users and LiveKit identities can be matched.
   * Inputs: userID - Participant id value.
   * Output: Returns string.
   */
  private normalizeParticipantUserId(userID: string | undefined): string {
    return String(userID || '').trim().replace(/^(teacher-|student-)/, '');
  }

  /**
   * Purpose: Normalizes participant names for frontend-only raised-hand matching.
   * Inputs: name - Participant display name.
   * Output: Returns string.
   */
  private normalizeParticipantName(name: string | undefined): string {
    return String(name || '').trim().toLowerCase().replace(/\s+/g, ' ');
  }

  /**
   * Purpose: Detects whether a participant row belongs to the current room user.
   * Inputs: participant - Participant candidate.
   * Output: Returns boolean.
   */
  private isCurrentParticipant(participant: Partial<Participant> | null | undefined): boolean {
    if (!participant) {
      return false;
    }

    const currentId = this.resolveUserId();
    const participantId = this.normalizeParticipantUserId(participant.userID);
    if (currentId && participantId && currentId === participantId) {
      return true;
    }

    const currentName = this.normalizeParticipantName(this.displayName);
    const participantName = this.normalizeParticipantName(participant.userName);
    return !!currentName && !!participantName && currentName === participantName;
  }

  /**
   * Purpose: Resolves whether a participant should be shown as the host across websocket and LiveKit state.
   * Inputs: participant - Participant candidate.
   * Output: Returns boolean.
   */
  private isHostParticipant(participant: Partial<Participant> | null | undefined): boolean {
    if (!participant) {
      return false;
    }

    if (participant.host) {
      return true;
    }

    const socketId = String(participant.socketId || '').trim();
    if (socketId && this.teacherSocketId && socketId === this.teacherSocketId) {
      return true;
    }

    if (this.isTeacher && socketId && this.realtimeSocketId && socketId === this.realtimeSocketId) {
      return true;
    }

    const participantId = this.normalizeParticipantUserId(participant.userID);
    const teacherId = Number(this.liveClass?.teacherId || 0);
    if (participantId && teacherId > 0 && participantId === String(teacherId)) {
      return true;
    }

    return false;
  }

  /**
   * Purpose: Resolves the current raised-hand state for a participant using existing frontend state.
   * Inputs: userID - Participant id. userName - Participant display name.
   * Output: Returns boolean.
   */
  private resolveRaisedHandState(userID: string, userName: string): boolean {
    const normalizedId = this.normalizeParticipantUserId(userID);
    const normalizedName = this.normalizeParticipantName(userName);
    return this.participants.some((participant) => {
      if (!participant.raisedHand) {
        return false;
      }
      const sameUser = !!normalizedId && this.normalizeParticipantUserId(participant.userID) === normalizedId;
      const sameName = !!normalizedName && this.normalizeParticipantName(participant.userName) === normalizedName;
      return sameUser || sameName;
    });
  }

  /**
 * Purpose: Updates raised-hand state using participant id or fallback display name matching.
 * Inputs: userID - Participant id. userName - Participant name. raisedHand - Current raised-hand state.
 * Output: Does not return a value.
 */
  private setRaisedHandState(userID: string, userName: string, raisedHand: boolean): void {
    const normalizedId = this.normalizeParticipantUserId(userID);
    const normalizedName = this.normalizeParticipantName(userName);
    if (!normalizedId && !normalizedName) {
      return;
    }

    const next = this.participants.map((participant) => {
      const sameUser = !!normalizedId && this.normalizeParticipantUserId(participant.userID) === normalizedId;
      const sameName = !!normalizedName && this.normalizeParticipantName(participant.userName) === normalizedName;
      if (!sameUser && !sameName) {
        return participant;
      }
      return { ...participant, raisedHand };
    });

    this.participants = this.sortParticipants(next);
  }

  /**
   * Purpose: Makes sure the  local media is ready before continuing.
   * Inputs: None.
   * Output: Returns Promise<void>.
   */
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
    this.micOn = !!this.localStream.getAudioTracks()[0]?.enabled;
    this.cameraOn = !!this.localStream.getVideoTracks()[0]?.enabled;

    if (this.localVideo?.nativeElement) {
      this.localVideo.nativeElement.muted = true;
      this.localVideo.nativeElement.volume = 0;
      this.localVideo.nativeElement.srcObject = this.localStream;
      void this.localVideo.nativeElement.play().catch(() => {});
    }
    this.renderTeacherStagePreview(this.localStream);
  }

  /**
   * Purpose: Publishes the  local tracks to the live room.
   * Inputs: None.
   * Output: Returns Promise<void>.
   */
  private async publishLocalTracks(): Promise<void> {
    if (!this.localStream) return;

    const audioTrack = this.localStream.getAudioTracks()[0];
    const videoTrack = this.localStream.getVideoTracks()[0];

    if (audioTrack) {
      await this.switchOutgoingAudioTrack(audioTrack);
      this.micOn = !!this.localAudioTrack?.mediaStreamTrack.enabled;
    }

    if (videoTrack) {
      await this.replaceLocalVideoTrack(videoTrack);
    }
  }

  /**
   * Purpose: Replaces the teacher video source and propagates the new track to every student.
   * Inputs: track - Video track to publish.
   * Output: Returns Promise<void>.
   */
  private async replaceLocalVideoTrack(track: MediaStreamTrack): Promise<void> {
    if (!track) return;
    if (!this.localStream) {
      this.localStream = new MediaStream();
    }

    for (const oldTrack of this.localStream.getVideoTracks()) {
      if (oldTrack.id === track.id) {
        continue;
      }
      this.localStream.removeTrack(oldTrack);
      oldTrack.stop();
    }
    if (!this.localStream.getVideoTracks().some((item) => item.id === track.id)) {
      this.localStream.addTrack(track);
    }

    if (this.room && this.localVideoPublication?.track) {
      // Keep the existing camera source alive while republishing to avoid blank stage after screen share ends.
      await this.room.localParticipant.unpublishTrack(this.localVideoPublication.track, false);
    }

    this.localVideoTrack = new LocalVideoTrack(track);
    if (this.room) {
      this.localVideoPublication = await this.room.localParticipant.publishTrack(
        this.localVideoTrack,
        this.cameraPublishOptions(),
      );
    } else {
      this.localVideoPublication = { track: this.localVideoTrack };
    }

    this.cameraOn = this.localVideoTrack.mediaStreamTrack.enabled;
    this.replaceRecordingVideoTrack(this.localVideoTrack.mediaStreamTrack);
    if (this.localVideo?.nativeElement) {
      this.localVideo.nativeElement.srcObject = this.localStream;
      void this.localVideo.nativeElement.play().catch(() => {});
    }
    this.renderTeacherStagePreview(this.localStream);
    await this.syncAllPeerConnections();
  }

  /**
   * Purpose: Stops screen sharing and restores the teacher camera preview/stream.
   * Inputs: recoverCamera - Whether to restore the camera after stopping share.
   * Output: Returns Promise<void>.
   */
  private async stopScreenShare(recoverCamera = true): Promise<void> {
    this.screenShareStream?.getTracks().forEach((track) => track.stop());
    this.screenShareStream = undefined;
    this.screenSharing = false;

    if (!recoverCamera || !this.isTeacher) {
      return;
    }

    await this.ensureLocalMedia(true);
    const cameraTrack = this.localStream?.getVideoTracks()[0];
    if (cameraTrack) {
      await this.replaceLocalVideoTrack(cameraTrack);
    }
  }

  /**
   * Purpose: Unpublishes the  local video tracks from the live room.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private unpublishLocalVideoTracks(): void {
    if (this.room) {
      const local = this.room.localParticipant;
      if (this.localVideoPublication?.track) {
        void local.unpublishTrack(this.localVideoPublication.track);
      }
      if (this.localAudioPublication?.track) {
        void local.unpublishTrack(this.localAudioPublication.track);
      }
    }
    this.localVideoPublication = undefined;
    this.localAudioPublication = undefined;
  }

  /**
   * Purpose: Replaces the  recording audio track data with the latest value.
   * Inputs: track - Value passed into this function.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Replaces the recording video track data with the latest active teacher stage.
   * Inputs: track - Value passed into this function.
   * Output: Does not return a value.
   */
  private replaceRecordingVideoTrack(track: MediaStreamTrack): void {
    if (!this.recordingStream || !track) return;

    const nextTrack = track.clone();
    this.recordingStream.addTrack(nextTrack);

    const staleTracks = this.recordingStream
      .getVideoTracks()
      .filter((t) => t.id !== nextTrack.id);

    for (const oldTrack of staleTracks) {
      this.recordingStream.removeTrack(oldTrack);
      setTimeout(() => oldTrack.stop(), 0);
    }
  }

  /**
   * Purpose: Handles get recording video track.
   * Inputs: None.
   * Output: Returns MediaStreamTrack | undefined.
   */
  private getRecordingVideoTrack(): MediaStreamTrack | undefined {
    const activePublishedTrack = this.localVideoTrack?.mediaStreamTrack;
    if (activePublishedTrack && activePublishedTrack.readyState === 'live') {
      return activePublishedTrack;
    }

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

  /**
   * Purpose: Requests local camera and microphone media for the live room.
   * Inputs: None.
   * Output: Returns Promise<MediaStream>.
   */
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
          const audioOnly = await navigator.mediaDevices.getUserMedia({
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

  /**
   * Purpose: Cleans up the  media resources.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private cleanupMedia(): void {
    this.localStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
    this.localStream = undefined;
    this.screenShareStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
    this.screenShareStream = undefined;
    this.localAudioTrack?.stop();
    this.localVideoTrack?.stop();
    this.localAudioTrack = undefined;
    this.localVideoTrack = undefined;
    this.micOn = false;
    this.cameraOn = false;
    this.screenSharing = false;
    if (this.localVideo?.nativeElement) this.localVideo.nativeElement.srcObject = null;
    if (this.isTeacher && this.remoteVideo?.nativeElement) this.remoteVideo.nativeElement.srcObject = null;
  }

  /**
   * Purpose: Cleans up the  recording resources resources.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private cleanupRecordingResources(): void {
    this.recordingStream?.getTracks().forEach((t: MediaStreamTrack) => t.stop());
    this.recordingStream = undefined;
    this.recordingUsesElementCapture = false;
  }

  /**
   * Purpose: Starts the  poll auto refresh feature.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private startPollAutoRefresh(): void {
    if (this.pollRefreshTimer) return;
    this.pollRefreshTimer = setInterval(() => {
      if (this.sessionPhase !== 'ENDED' && this.classId > 0) {
        this.refreshPolls();
      }
    }, 3000);
  }

  /**
   * Purpose: Stops the  poll auto refresh feature.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private stopPollAutoRefresh(): void {
    if (this.pollRefreshTimer) {
      clearInterval(this.pollRefreshTimer);
      this.pollRefreshTimer = undefined;
    }
  }

  /**
   * Purpose: Registers the  media device listener listener.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private registerMediaDeviceListener(): void {
    if (!this.isBrowser || !navigator?.mediaDevices || this.deviceChangeHandler) return;
    this.deviceChangeHandler = () => {
      void this.handleMediaDevicesChanged();
    };
    navigator.mediaDevices.addEventListener('devicechange', this.deviceChangeHandler);
  }

  /**
   * Purpose: Unregisters the  media device listener listener.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private unregisterMediaDeviceListener(): void {
    if (!this.isBrowser || !navigator?.mediaDevices || !this.deviceChangeHandler) return;
    navigator.mediaDevices.removeEventListener('devicechange', this.deviceChangeHandler);
    this.deviceChangeHandler = undefined;
  }

  /**
   * Purpose: Handles  media devices changed for the live room.
   * Inputs: None.
   * Output: Returns Promise<void>.
   */
  private async handleMediaDevicesChanged(): Promise<void> {
    if (!this.joined || this.recoveringAudioDevice) return;

    try {
      await this.refreshAudioInputDevices();
      if (!this.isTeacher) return;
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

  /**
   * Purpose: Refreshes the audio input devices data.
   * Inputs: None.
   * Output: Returns Promise<void>.
   */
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

  /**
   * Purpose: Switches the  microphone device used by the live room.
   * Inputs: deviceId - Value passed into this function.
   * Output: Returns Promise<void>.
   */
  private async switchMicrophoneDevice(deviceId: string): Promise<void> {
    if (!this.joined) return;
    try {
      const stream = await navigator.mediaDevices.getUserMedia({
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

  /**
   * Purpose: Switches the  outgoing audio track used by the live room.
   * Inputs: track - Value passed into this function.
   * Output: Returns Promise<void>.
   */
  private async switchOutgoingAudioTrack(track: MediaStreamTrack): Promise<void> {
    if (!track) return;
    if (this.room && this.localAudioPublication?.track) {
      // Keep source track alive while republishing; stopping it can cause silent mic after screen-share transitions.
      await this.room.localParticipant.unpublishTrack(this.localAudioPublication.track, false);
    }
    this.localAudioTrack = new LocalAudioTrack(track);
    if (this.room) {
      this.localAudioPublication = await this.room.localParticipant.publishTrack(
        this.localAudioTrack,
        this.microphonePublishOptions(),
      );
    } else {
      this.localAudioPublication = { track: this.localAudioTrack };
    }
    this.lastKnownMicDeviceId = this.localAudioTrack.mediaStreamTrack.getSettings?.().deviceId || '';
    this.replaceRecordingAudioTrack(this.localAudioTrack.mediaStreamTrack);
    this.micOn = this.localAudioTrack.mediaStreamTrack.enabled;
    await this.syncAllPeerConnections();
  }

  /**
   * Purpose: Restores the  microphone track feature.
   * Inputs: None.
   * Output: Returns Promise<void>.
   */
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

  /**
   * Purpose: Builds the preferred microphone constraints for classroom audio.
   * Inputs: None.
   * Output: Returns MediaTrackConstraints.
   */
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

  /**
   * Purpose: Builds the publish options for the microphone track.
   * Inputs: None.
   * Output: Returns any.
   */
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
  /**
   * Purpose: Builds the publish options for the camera track.
   * Inputs: None.
   * Output: Returns any.
   */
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

  /**
   * Purpose: Cleans up the  remote video resources.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private cleanupRemoteVideo(): void {
    this.remoteStream?.getTracks().forEach((t: MediaStreamTrack) => {
      this.remoteStream?.removeTrack(t);
    });
    this.remoteStream = undefined;
    if (!this.isTeacher && this.remoteVideo?.nativeElement) {
      this.remoteVideo.nativeElement.srcObject = null;
    }
  }

  /**
   * Purpose: Handles render teacher stage preview.
   * Inputs: stream - Value passed into this function.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Replaces the  poll data with the latest value.
   * Inputs: updated - Value passed into this function.
   * Output: Does not return a value.
   */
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

  /**
   * Purpose: Handles navigation to the next live room page.
   * Inputs: role - Value passed into this function.
   * Output: Does not return a value.
   */
  private navigateToQuizIfNeeded(role: 'teacher' | 'student'): void {
    if (this.quizRedirected || this.classId <= 0) return;
    this.quizRedirected = true;
    this.leaveRoom(false);
    if (role === 'teacher') {
      this.router.navigate(['/instructor', 'live-sessions', 'quiz', this.classId]);
      return;
    }
    this.router.navigate(['/student', 'live-sessions', 'quiz', this.classId]);
  }

  /**
   * Purpose: Starts the  class timer feature.
   * Inputs: None.
   * Output: Does not return a value.
   */
  private startClassTimer(): void {
    if (this.classTimerId) return;
    this.classTimerId = setInterval(() => {
      this.classTimerSeconds += 1;
      this.cdr.detectChanges();
    }, 1000);
  }

  /**
   * Purpose: Stops the  class timer feature.
   * Inputs: reset - Value passed into this function.
   * Output: Does not return a value.
   */
  private stopClassTimer(reset: boolean): void {
    if (this.classTimerId) {
      clearInterval(this.classTimerId);
      this.classTimerId = undefined;
    }
    if (reset) {
      this.classTimerSeconds = 0;
    }
  }

  /**
   * Purpose: Resolves the  room id value.
   * Inputs: rawRoomId - Value passed into this function. fallbackClassId - Value passed into this function.
   * Output: Returns string.
   */
  private resolveRoomId(rawRoomId: string | null | undefined, fallbackClassId: number | string): string {
    const trimmed = String(rawRoomId ?? '').trim();
    if (trimmed) return trimmed;
    return `class-${String(fallbackClassId || 'live').trim()}`;
  }

  /**
   * Purpose: Resolves the  user id value.
   * Inputs: None.
   * Output: Returns string | null.
   */
  private resolveUserId(): string | null {
    const id = Number(this.currentUserId);
    if (Number.isFinite(id) && id > 0) {
      return String(id);
    }
    return null;
  }

  /**
   * Purpose: Automatically joins the room when auto-join is enabled.
   * Inputs: None.
   * Output: Returns Promise<void>.
   */
  private async autoJoinIfNeeded(): Promise<void> {
    if (!this.autoJoin || this.autoJoinTriggered || this.joined) return;
    this.autoJoinTriggered = true;
    await this.joinRoom();
  }

  /**
   * Purpose: Resolves the  room role value.
   * Inputs: None.
   * Output: Returns 'teacher' | 'student'.
   */
  private resolveRoomRole(): 'teacher' | 'student' {
    if (this.pageRole === 'teacher' || this.pageRole === 'student') {
      return this.pageRole;
    }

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

    const lastUrlSegment = this.route.snapshot.url.at(-1)?.path?.toLowerCase();
    if (lastUrlSegment === 'teacher' || lastUrlSegment === 'student') {
      return lastUrlSegment;
    }

    return 'student';
  }
}

