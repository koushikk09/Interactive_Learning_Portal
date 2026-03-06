// Purpose: Implements live classes UI, API integration, and realtime room features.
// Author: shivani
import { CommonModule } from '@angular/common';
import { AfterViewInit, Component, ElementRef, OnDestroy, OnInit, ViewChild, inject } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router } from '@angular/router';
import { forkJoin, of, Subscription } from 'rxjs';
import { catchError, finalize } from 'rxjs/operators';
import {
  ChatMessage,
  LiveClass,
  LiveClassDetailsResponse,
  PollResponse,
  QuestionResponse,
  QuizResponse,
  QuizResultResponse,
  SocketInbound
} from '../../models/live-class.models';
import { AttendanceApiService } from '../../services/attendance-api.service';
import { LiveClassApiService } from '../../services/live-class-api.service';
import { LiveRoomSocketService } from '../../services/live-room-socket.service';
import { PollApiService } from '../../services/poll-api.service';
import { StudentQuizApiService } from '../../services/student-quiz-api.service';
import { TeacherQuizApiService } from '../../services/teacher-quiz-api.service';

type UserRole = 'teacher' | 'student';

interface ReactionItem {
  userName: string;
  emoji: string;
  at: number;
  userId?: string;
}

interface RoomParticipant {
  socketId: string;
  userId: string;
  userName: string;
  host: boolean;
}

interface ParticipantsUpdatePayload {
  participants?: unknown[];
  teacherSocketId?: string;
}

interface BroadcastStatusPayload {
  started?: boolean;
  teacherSocketId?: string;
}

interface StudentJoinedPayload {
  socketId?: string;
}

interface WebrtcOfferPayload {
  fromSocketId?: string;
  sdp?: RTCSessionDescriptionInit;
}

interface WebrtcAnswerPayload {
  fromSocketId?: string;
  sdp?: RTCSessionDescriptionInit;
}

interface IceCandidatePayload {
  fromSocketId?: string;
  candidate?: RTCIceCandidateInit;
}

interface ChatBridgePayload {
  roomId: string;
  senderId: string;
  message: ChatMessage;
}

@Component({
  selector: 'app-live-room-page',
  standalone: true,
  imports: [CommonModule, FormsModule, ReactiveFormsModule],
  templateUrl: './live-room-page.component.html',
  styleUrl: './live-room-page.component.css'
})
export class LiveRoomPageComponent implements OnInit, AfterViewInit, OnDestroy {
  @ViewChild('localVideo')
  private localVideoRef?: ElementRef<HTMLVideoElement>;

  @ViewChild('remoteVideo')
  private remoteVideoRef?: ElementRef<HTMLVideoElement>;

  @ViewChild('chatInput')
  private chatInputRef?: ElementRef<HTMLInputElement>;

  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  private readonly liveClassApi = inject(LiveClassApiService);
  private readonly attendanceApi = inject(AttendanceApiService);
  private readonly pollApi = inject(PollApiService);
  private readonly teacherQuizApi = inject(TeacherQuizApiService);
  private readonly studentQuizApi = inject(StudentQuizApiService);
  private readonly socketService = inject(LiveRoomSocketService);

  private localStream: MediaStream | null = null;
  private remoteStream = new MediaStream();
  private readonly peerConnections = new Map<string, RTCPeerConnection>();
  private readonly pendingCandidates = new Map<string, RTCIceCandidateInit[]>();
  private readonly raisedHandUserIds = new Set<string>();
  private readonly raisedHandUserNames = new Set<string>();
  private readonly raisedHandTimers = new Map<string, ReturnType<typeof setTimeout>>();
  private readonly raisedHandTimeoutMs = 60_000;
  private readonly recentReactionKeys = new Map<string, number>();
  private readonly reactionDedupeMs = 1500;
  private liveClockTimer: ReturnType<typeof setInterval> | null = null;
  private reconnectTimer: ReturnType<typeof setTimeout> | null = null;
  private raiseHandBannerTimer: ReturnType<typeof setTimeout> | null = null;
  private socketSubscription?: Subscription;
  private isLeavingRoom = false;
  private chatBroadcastChannel: BroadcastChannel | null = null;
  private readonly chatBridgeSenderId = `live-chat-${Math.random().toString(36).slice(2, 9)}`;
  private readonly chatStorageKeyPrefix = 'liveclass-chat-sync';
  private readonly chatHistoryStorageKeyPrefix = 'liveclass-chat-history';

  protected role: UserRole = 'student';
  protected liveClassId = 0;
  protected roomId = '';
  protected userName = 'User';
  protected userId = '';
  protected teacherSocketId = '';

  protected isLoading = false;
  protected isBusy = false;
  protected errorMessage = '';
  protected successMessage = '';
  protected connectionState = 'Connecting...';

  protected liveClass: LiveClass | null = null;
  protected details: LiveClassDetailsResponse | null = null;

  protected participantCount = 0;
  protected broadcastStarted = false;
  protected remoteStreamActive = false;

  protected chatText = '';
  protected chatMessages: ChatMessage[] = [];
  protected showEmojiPicker = false;
  protected readonly emojiOptions = ['😀', '😁', '😂', '😊', '😍', '👍', '👏', '🔥', '🎉', '🙏'];

  protected polls: PollResponse[] = [];
  protected selectedPollOption = '';

  protected reactions: ReactionItem[] = [];
  protected participants: RoomParticipant[] = [];

  protected showPollPanel = true;
  protected showUsersPanel = false;
  protected showChatPanel = true;
  protected liveClockLabel = '00:00:00';
  private fallbackPoll: PollResponse | null = null;

  protected quizzes: QuizResponse[] = [];
  protected studentQuestions: QuestionResponse[] = [];
  protected selectedAnswers: Record<number, number> = {};
  protected quizResult: QuizResultResponse | null = null;
  protected currentAttemptId: number | null = null;

  protected teacherQuizId: number | null = null;

  protected micEnabled = false;
  protected cameraEnabled = false;

  protected readonly pollForm = this.fb.nonNullable.group({
    question: ['', [Validators.required]],
    option1: ['Easy', [Validators.required]],
    option2: ['Medium', [Validators.required]],
    option3: ['Hard']
  });

  protected readonly teacherQuizForm = this.fb.nonNullable.group({
    title: ['Live Quiz', [Validators.required]],
    durationMinutes: [10, [Validators.required, Validators.min(1)]],
    totalMarks: [0, [Validators.required, Validators.min(0)]]
  });

  protected readonly teacherQuestionForm = this.fb.nonNullable.group({
    questionText: ['', [Validators.required]],
    marks: [1, [Validators.required, Validators.min(1)]],
    option1: ['', [Validators.required]],
    option2: ['', [Validators.required]],
    option3: [''],
    option4: [''],
    correctOption: [1, [Validators.required]]
  });

  ngOnInit(): void {
    this.liveClassId = Number(this.route.snapshot.paramMap.get('id'));
    this.role = (this.route.snapshot.data['role'] as UserRole) || this.resolveRoleFromPath();
    this.roomId = `class-${this.liveClassId}`;

    const teacherId = this.route.snapshot.queryParamMap.get('teacherId');
    const studentId = this.route.snapshot.queryParamMap.get('studentId');
    this.userName = this.route.snapshot.queryParamMap.get('userName') || (this.role === 'teacher' ? 'Teacher' : 'Student');

    this.userId = this.role === 'teacher' ? (teacherId || '10') : (studentId || '25');

    this.setupChatSync();
    this.loadPersistedChatHistory();
    this.ensureFallbackRoomData();
    this.loadInitialData();
    this.connectSocket();
  }

  ngAfterViewInit(): void {
    this.attachStream(this.remoteVideoRef?.nativeElement, this.remoteStream);
    this.attachStream(this.localVideoRef?.nativeElement, this.localStream);
  }

  ngOnDestroy(): void {
    this.clearReconnectTimer();
    this.clearRaiseHandBannerTimer();
    this.clearRaisedHandTimers();
    this.socketSubscription?.unsubscribe();
    this.stopLiveClock();
    this.cleanupMedia();
    this.socketService.disconnect();
    this.teardownChatSync();
  }

  protected get activePoll(): PollResponse | null {
    return this.polls.find((poll) => poll.active) || null;
  }

  protected get displayPoll(): PollResponse | null {
    return this.activePoll || this.fallbackPoll;
  }

  protected get isTeacher(): boolean {
    return this.role === 'teacher';
  }

  protected get isStudent(): boolean {
    return this.role === 'student';
  }

  protected get localStreamActive(): boolean {
    return !!this.localStream;
  }

  protected get isLobby(): boolean {
    return this.liveClass?.status === 'UPCOMING';
  }

  protected get instructorDisplayName(): string {
    return this.isTeacher ? this.userName : 'Dr. Sarah Jenkins';
  }

  protected togglePollPanel(): void {
    this.showPollPanel = !this.showPollPanel;
  }

  protected toggleUsersPanel(): void {
    this.showUsersPanel = !this.showUsersPanel;
  }

  protected toggleChatPanel(): void {
    this.showChatPanel = !this.showChatPanel;
  }

  protected refreshRoom(): void {
    this.successMessage = 'Refreshing room...';
    this.loadInitialData();
  }

  protected openChatTab(): void {
    this.showChatPanel = true;
    this.showUsersPanel = false;
  }

  protected openParticipantsTab(): void {
    this.showUsersPanel = true;
    this.showChatPanel = false;
  }

  protected participantDisplayName(participant: RoomParticipant): string {
    return this.isCurrentParticipant(participant) ? `${participant.userName} (You)` : participant.userName;
  }

  protected isParticipantHandRaised(participant: RoomParticipant): boolean {
    const participantUserId = participant.userId.trim();
    if (participantUserId && this.raisedHandUserIds.has(participantUserId)) {
      return true;
    }

    const nameKey = this.normalizeParticipantName(participant.userName);
    return !!nameKey && this.raisedHandUserNames.has(nameKey);
  }

  protected formatChatTime(value: number): string {
    return new Date(value).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });
  }

  protected isOwnMessage(message: ChatMessage): boolean {
    return message.userName?.trim().toLowerCase() === this.userName?.trim().toLowerCase();
  }

  protected isInstructorMessage(message: ChatMessage): boolean {
    return message.userName.trim().toLowerCase() === this.instructorDisplayName.trim().toLowerCase();
  }

  protected avatarInitials(name: string): string {
    const parts = name
      .trim()
      .split(/\s+/)
      .filter(Boolean);

    if (!parts.length) {
      return 'U';
    }

    if (parts.length === 1) {
      return parts[0].slice(0, 2).toUpperCase();
    }

    return `${parts[0][0]}${parts[1][0]}`.toUpperCase();
  }

  protected choosePollOption(poll: PollResponse, option: string): void {
    this.selectedPollOption = option;

    if (!this.isStudent) {
      return;
    }

    this.applyLocalPollVote(poll, option);

    if (poll.id <= 0) {
      this.successMessage = 'Vote submitted.';
      return;
    }

    this.votePoll();
  }

  protected raiseHand(): void {
    if (this.isCurrentUserHandRaisedActive()) {
      this.successMessage = 'Raise hand already active.';
      this.clearRaiseHandBannerTimer();
      this.raiseHandBannerTimer = setTimeout(() => {
        if (this.successMessage === 'Raise hand already active.') {
          this.successMessage = '';
        }
        this.raiseHandBannerTimer = null;
      }, 3500);
      return;
    }

    this.sendReaction('raised_hand');
    this.successMessage = 'Raise hand sent.';
    this.clearRaiseHandBannerTimer();
    this.raiseHandBannerTimer = setTimeout(() => {
      if (this.successMessage === 'Raise hand sent.') {
        this.successMessage = '';
      }
      this.raiseHandBannerTimer = null;
    }, 60000);
  }

  protected startSessionFromLobby(): void {
    if (!this.isTeacher) {
      return;
    }

    this.isBusy = true;
    this.liveClassApi
      .start(this.liveClassId)
      .pipe(finalize(() => (this.isBusy = false)))
      .subscribe({
        next: (updatedClass) => {
          this.liveClass = updatedClass;
          this.successMessage = 'Live class started. Start broadcast when you are ready.';
          this.loadInitialData(false);
        },
        error: () => {
          this.errorMessage = 'Could not start session from lobby.';
        }
      });
  }

  protected sendChat(): void {
    const text = this.chatText.trim();
    if (!text) {
      return;
    }

    const localMessage = this.createChatMessage(this.userName, text);
    this.appendChatMessage(localMessage);

    this.socketService.send('chat-message', {
      roomId: this.roomId,
      id: localMessage.id,
      text,
      userName: this.userName,
      at: Date.now()
    });
    this.broadcastChatMessage(localMessage);

    this.chatText = '';
    this.showEmojiPicker = false;
  }

  protected toggleEmojiPicker(): void {
    this.showEmojiPicker = !this.showEmojiPicker;
  }

  protected insertEmoji(emoji: string): void {
    this.chatText = `${this.chatText}${emoji}`;
    this.showEmojiPicker = false;
    this.chatInputRef?.nativeElement.focus();
  }

  protected createPoll(): void {
    if (!this.isTeacher) {
      return;
    }

    if (this.pollForm.invalid) {
      this.pollForm.markAllAsTouched();
      return;
    }

    const raw = this.pollForm.getRawValue();
    const options = [raw.option1, raw.option2, raw.option3]
      .map((opt) => opt.trim())
      .filter((opt) => opt.length > 0);

    this.isBusy = true;
    this.pollApi
      .create({
        liveClassId: this.liveClassId,
        question: raw.question,
        options
      })
      .pipe(finalize(() => (this.isBusy = false)))
      .subscribe({
        next: (poll) => {
          this.upsertPoll(poll);
          this.socketService.send('poll-updated', { roomId: this.roomId, poll });
          this.successMessage = 'Poll sent to live class.';
          this.pollForm.patchValue({ question: '' });
        },
        error: () => {
          this.errorMessage = 'Could not create poll.';
        }
      });
  }

  protected votePoll(): void {
    const poll = this.activePoll;
    if (!poll || !this.selectedPollOption) {
      return;
    }

    this.isBusy = true;
    this.pollApi
      .vote(poll.id, {
        studentId: Number(this.userId),
        option: this.selectedPollOption
      })
      .pipe(finalize(() => (this.isBusy = false)))
      .subscribe({
        next: (updatedPoll) => {
          this.upsertPoll(updatedPoll);
          this.socketService.send('poll-updated', { roomId: this.roomId, poll: updatedPoll });
          this.successMessage = 'Vote submitted.';
        },
        error: () => {
          this.errorMessage = 'Could not submit vote.';
        }
      });
  }

  protected closePoll(): void {
    const poll = this.activePoll;
    if (!poll || !this.isTeacher) {
      return;
    }

    this.isBusy = true;
    this.pollApi
      .close(poll.id)
      .pipe(finalize(() => (this.isBusy = false)))
      .subscribe({
        next: (updatedPoll) => {
          this.upsertPoll(updatedPoll);
          this.socketService.send('poll-updated', { roomId: this.roomId, poll: updatedPoll });
          this.successMessage = 'Poll closed.';
        },
        error: () => {
          this.errorMessage = 'Failed to close poll.';
        }
      });
  }

  protected createTeacherQuiz(): void {
    if (!this.isTeacher) {
      return;
    }

    if (this.teacherQuizForm.invalid) {
      this.teacherQuizForm.markAllAsTouched();
      return;
    }

    this.isBusy = true;
    this.teacherQuizApi
      .createQuiz({
        classId: this.liveClassId,
        teacherId: Number(this.userId),
        title: this.teacherQuizForm.getRawValue().title,
        totalMarks: this.teacherQuizForm.getRawValue().totalMarks,
        durationMinutes: this.teacherQuizForm.getRawValue().durationMinutes
      })
      .pipe(finalize(() => (this.isBusy = false)))
      .subscribe({
        next: (quiz) => {
          this.teacherQuizId = quiz.quizId;
          this.successMessage = `Quiz created (ID ${quiz.quizId}).`;
        },
        error: () => {
          this.errorMessage = 'Could not create quiz.';
        }
      });
  }

  protected addTeacherQuestion(): void {
    if (!this.teacherQuizId || this.teacherQuestionForm.invalid) {
      this.teacherQuestionForm.markAllAsTouched();
      return;
    }

    const raw = this.teacherQuestionForm.getRawValue();
    const options = [raw.option1, raw.option2, raw.option3, raw.option4]
      .filter((option) => option.trim().length)
      .map((option, index) => ({
        optionText: option.trim(),
        isCorrect: index + 1 === raw.correctOption
      }));

    if (options.length < 2) {
      this.errorMessage = 'Question needs at least 2 options.';
      return;
    }

    this.isBusy = true;
    this.teacherQuizApi
      .addQuestion(this.teacherQuizId, {
        questionText: raw.questionText,
        questionType: 'MCQ',
        marks: raw.marks,
        options
      })
      .pipe(finalize(() => (this.isBusy = false)))
      .subscribe({
        next: () => {
          this.successMessage = 'Question added.';
          this.teacherQuestionForm.patchValue({
            questionText: '',
            marks: 1,
            option1: '',
            option2: '',
            option3: '',
            option4: '',
            correctOption: 1
          });
        },
        error: () => {
          this.errorMessage = 'Could not add question.';
        }
      });
  }

  protected activateTeacherQuiz(): void {
    if (!this.teacherQuizId) {
      return;
    }

    this.isBusy = true;
    this.teacherQuizApi
      .activateQuiz(this.teacherQuizId)
      .pipe(finalize(() => (this.isBusy = false)))
      .subscribe({
        next: () => {
          this.successMessage = 'Quiz activated for students.';
          this.loadStudentQuizzes();
        },
        error: () => {
          this.errorMessage = 'Could not activate quiz.';
        }
      });
  }

  protected startStudentQuiz(quiz: QuizResponse): void {
    this.isBusy = true;
    forkJoin({
      attempt: this.studentQuizApi.startQuiz(quiz.quizId, Number(this.userId)),
      questions: this.studentQuizApi.getQuestions(quiz.quizId)
    })
      .pipe(finalize(() => (this.isBusy = false)))
      .subscribe({
        next: ({ attempt, questions }) => {
          this.currentAttemptId = attempt.attemptId;
          this.studentQuestions = questions;
          this.selectedAnswers = {};
          this.quizResult = null;
          this.successMessage = 'Quiz attempt started.';
        },
        error: () => {
          this.errorMessage = 'Could not start quiz.';
        }
      });
  }

  protected submitStudentQuiz(): void {
    if (!this.currentAttemptId) {
      return;
    }

    const answers = Object.entries(this.selectedAnswers)
      .filter(([, selectedOptionId]) => Number(selectedOptionId) > 0)
      .map(([questionId, selectedOptionId]) => ({
        questionId: Number(questionId),
        selectedOptionId: Number(selectedOptionId)
      }));

    if (!answers.length) {
      this.errorMessage = 'Select at least one answer before submit.';
      return;
    }

    this.isBusy = true;
    this.studentQuizApi
      .submitQuiz(this.currentAttemptId, { answers })
      .pipe(finalize(() => (this.isBusy = false)))
      .subscribe({
        next: (result) => {
          this.quizResult = result;
          this.successMessage = `Quiz submitted. Score: ${result.score}`;
        },
        error: () => {
          this.errorMessage = 'Could not submit quiz.';
        }
      });
  }

  protected chooseAnswer(questionId: number, optionId: number): void {
    this.selectedAnswers[questionId] = optionId;
  }

  protected toggleMic(): void {
    this.micEnabled = !this.micEnabled;

    if (this.isTeacher && !this.localStream) {
      void this.ensureLocalStream();
      return;
    }

    this.localStream?.getAudioTracks().forEach((track) => {
      track.enabled = this.micEnabled;
    });
  }

  protected toggleCamera(): void {
    this.cameraEnabled = !this.cameraEnabled;

    if (this.isTeacher && !this.localStream) {
      void this.ensureLocalStream();
      return;
    }

    this.localStream?.getVideoTracks().forEach((track) => {
      track.enabled = this.cameraEnabled;
    });
  }

  protected sendReaction(emoji: string): void {
    const reaction: ReactionItem = {
      userName: this.userName,
      emoji,
      at: Date.now(),
      userId: this.userId
    };

    this.enqueueReactionBurst(reaction);

    this.socketService.send('reaction', {
      roomId: this.roomId,
      emoji,
      userName: this.userName,
      userId: this.userId,
      at: Date.now()
    });

    if (emoji === 'raised_hand') {
      this.markParticipantRaisedHand(this.userName, this.userId);
    }
  }

  protected startBroadcast(): void {
    if (!this.isTeacher) {
      return;
    }

    if (this.isLobby) {
      this.errorMessage = 'Start the session from lobby before starting broadcast.';
      return;
    }

    void this.startBroadcastFlow();
  }

  protected stopBroadcast(): void {
    if (!this.isTeacher) {
      return;
    }

    this.socketService.send('stop-broadcast', { roomId: this.roomId });
    this.broadcastStarted = false;
    this.closeAllPeerConnections();
    this.stopLocalStream();
  }

  protected endSession(): void {
    if (!this.isTeacher) {
      return;
    }

    this.isBusy = true;
    this.liveClassApi
      .end(this.liveClassId)
      .pipe(finalize(() => (this.isBusy = false)))
      .subscribe({
        next: () => {
          this.stopBroadcast();
          this.leaveRoom();
        },
        error: () => {
          this.errorMessage = 'Could not end session.';
        }
      });
  }

  protected leaveRoom(): void {
    this.isLeavingRoom = true;
    this.clearReconnectTimer();
    this.socketSubscription?.unsubscribe();
    this.stopLiveClock();
    this.cleanupMedia();
    const fallbackRoute = this.isTeacher ? '/instructor/live-sessions' : '/student/live-classes';
    this.router.navigate([fallbackRoute]);
  }

  protected pollVoteCount(poll: PollResponse, option: string): number {
    return poll.votes?.[option] || 0;
  }

  protected pollVotePercent(poll: PollResponse, option: string): number {
    const totalVotes = Object.values(poll.votes || {}).reduce((total, count) => total + count, 0);
    if (!totalVotes) {
      return 0;
    }

    return Math.round(((poll.votes?.[option] || 0) / totalVotes) * 100);
  }

  protected trackByPollId(_: number, poll: PollResponse): number {
    return poll.id;
  }

  protected trackByQuizId(_: number, quiz: QuizResponse): number {
    return quiz.quizId;
  }

  protected trackByQuestionId(_: number, question: QuestionResponse): number {
    return question.questionId;
  }

  private async startBroadcastFlow(): Promise<void> {
    this.isBusy = true;
    const ready = await this.ensureLocalStream();

    if (!ready) {
      this.isBusy = false;
      return;
    }

    this.socketService.send('start-broadcast', { roomId: this.roomId });
    this.broadcastStarted = true;
    this.successMessage = 'Broadcast started.';
    this.isBusy = false;
  }

  private async ensureLocalStream(): Promise<boolean> {
    if (this.localStream) {
      return true;
    }

    if (!navigator.mediaDevices || !navigator.mediaDevices.getUserMedia) {
      this.errorMessage = 'Browser does not support media streaming.';
      return false;
    }

    try {
      const stream = await navigator.mediaDevices.getUserMedia({
        video: true,
        audio: true
      });

      this.localStream = stream;
      this.localStream.getAudioTracks().forEach((track) => {
        track.enabled = this.micEnabled;
      });
      this.localStream.getVideoTracks().forEach((track) => {
        track.enabled = this.cameraEnabled;
      });

      this.attachStream(this.localVideoRef?.nativeElement, this.localStream);
      return true;
    } catch {
      this.errorMessage = 'Failed to access microphone/camera.';
      return false;
    }
  }

  private stopLocalStream(): void {
    if (!this.localStream) {
      return;
    }

    this.localStream.getTracks().forEach((track) => track.stop());
    this.localStream = null;
    this.attachStream(this.localVideoRef?.nativeElement, null);
  }

  private clearRemoteStream(): void {
    this.remoteStream.getTracks().forEach((track) => {
      this.remoteStream.removeTrack(track);
    });

    this.remoteStreamActive = false;
    this.attachStream(this.remoteVideoRef?.nativeElement, this.remoteStream);
  }

  private createPeerConnection(remoteSocketId: string): RTCPeerConnection {
    const existing = this.peerConnections.get(remoteSocketId);
    if (existing) {
      return existing;
    }

    const connection = new RTCPeerConnection({
      iceServers: [
        {
          urls: ['stun:stun.l.google.com:19302', 'stun:stun1.l.google.com:19302']
        }
      ]
    });

    connection.onicecandidate = (event) => {
      if (!event.candidate) {
        return;
      }

      const candidatePayload = typeof event.candidate.toJSON === 'function' ? event.candidate.toJSON() : event.candidate;

      this.socketService.send('ice-candidate', {
        toSocketId: remoteSocketId,
        candidate: candidatePayload
      });
    };

    connection.onconnectionstatechange = () => {
      if (connection.connectionState === 'failed' || connection.connectionState === 'disconnected' || connection.connectionState === 'closed') {
        this.closePeerConnection(remoteSocketId);
      }
    };

    if (this.isTeacher && this.localStream) {
      this.localStream.getTracks().forEach((track) => {
        connection.addTrack(track, this.localStream as MediaStream);
      });
    }

    if (this.isStudent) {
      connection.ontrack = (event) => {
        if (event.streams.length) {
          const [stream] = event.streams;
          this.attachStream(this.remoteVideoRef?.nativeElement, stream);
          this.remoteStreamActive = true;
          return;
        }

        const track = event.track;
        if (!track) {
          return;
        }

        this.remoteStream.addTrack(track);
        this.attachStream(this.remoteVideoRef?.nativeElement, this.remoteStream);
        this.remoteStreamActive = true;
      };
    }

    this.peerConnections.set(remoteSocketId, connection);
    return connection;
  }

  private closePeerConnection(socketId: string): void {
    const connection = this.peerConnections.get(socketId);
    if (!connection) {
      return;
    }

    connection.onicecandidate = null;
    connection.onconnectionstatechange = null;
    connection.ontrack = null;
    connection.close();
    this.peerConnections.delete(socketId);

    if (this.isStudent) {
      this.clearRemoteStream();
    }
  }

  private closeAllPeerConnections(): void {
    Array.from(this.peerConnections.keys()).forEach((socketId) => this.closePeerConnection(socketId));
    this.pendingCandidates.clear();

    if (this.isStudent) {
      this.clearRemoteStream();
    }
  }

  private async handleStudentJoined(socketId: string): Promise<void> {
    if (!this.isTeacher || !this.broadcastStarted || !socketId) {
      return;
    }

    const ready = await this.ensureLocalStream();
    if (!ready) {
      return;
    }

    const connection = this.createPeerConnection(socketId);

    if (this.localStream) {
      const senderTrackIds = connection.getSenders().map((sender) => sender.track?.id).filter((id): id is string => !!id);

      this.localStream.getTracks().forEach((track) => {
        if (!senderTrackIds.includes(track.id)) {
          connection.addTrack(track, this.localStream as MediaStream);
        }
      });
    }

    const offer = await connection.createOffer();
    await connection.setLocalDescription(offer);

    this.socketService.send('webrtc-offer', {
      toSocketId: socketId,
      sdp: connection.localDescription
    });
  }

  private async handleIncomingOffer(payload: WebrtcOfferPayload): Promise<void> {
    const fromSocketId = payload.fromSocketId?.trim();
    if (!fromSocketId || !payload.sdp || this.isTeacher) {
      return;
    }

    this.teacherSocketId = fromSocketId;
    const connection = this.createPeerConnection(fromSocketId);

    await connection.setRemoteDescription(new RTCSessionDescription(payload.sdp));
    await this.flushPendingCandidates(fromSocketId, connection);

    const answer = await connection.createAnswer();
    await connection.setLocalDescription(answer);

    this.socketService.send('webrtc-answer', {
      toSocketId: fromSocketId,
      sdp: connection.localDescription
    });
  }

  private async handleIncomingAnswer(payload: WebrtcAnswerPayload): Promise<void> {
    if (!this.isTeacher) {
      return;
    }

    const fromSocketId = payload.fromSocketId?.trim();
    if (!fromSocketId || !payload.sdp) {
      return;
    }

    const connection = this.peerConnections.get(fromSocketId);
    if (!connection) {
      return;
    }

    await connection.setRemoteDescription(new RTCSessionDescription(payload.sdp));
    await this.flushPendingCandidates(fromSocketId, connection);
  }

  private async handleIncomingIceCandidate(payload: IceCandidatePayload): Promise<void> {
    const fromSocketId = payload.fromSocketId?.trim();
    if (!fromSocketId || !payload.candidate) {
      return;
    }

    const connection = this.peerConnections.get(fromSocketId);
    if (!connection || !connection.remoteDescription) {
      this.queueCandidate(fromSocketId, payload.candidate);
      return;
    }

    await connection.addIceCandidate(new RTCIceCandidate(payload.candidate));
  }

  private queueCandidate(socketId: string, candidate: RTCIceCandidateInit): void {
    const queued = this.pendingCandidates.get(socketId) || [];
    queued.push(candidate);
    this.pendingCandidates.set(socketId, queued);
  }

  private async flushPendingCandidates(socketId: string, connection: RTCPeerConnection): Promise<void> {
    const queued = this.pendingCandidates.get(socketId);
    if (!queued?.length) {
      return;
    }

    for (const candidate of queued) {
      await connection.addIceCandidate(new RTCIceCandidate(candidate));
    }

    this.pendingCandidates.delete(socketId);
  }

  private requestTeacherOfferIfNeeded(): void {
    if (!this.isStudent || !this.broadcastStarted || !this.teacherSocketId) {
      return;
    }

    this.socketService.send('student-joined', {
      roomId: this.roomId,
      socketId: this.teacherSocketId
    });
  }

  private cleanupMedia(): void {
    this.closeAllPeerConnections();
    this.stopLocalStream();
    this.clearRemoteStream();
  }

  private attachStream(videoElement: HTMLVideoElement | undefined, stream: MediaStream | null): void {
    if (!videoElement) {
      return;
    }

    videoElement.srcObject = stream;
  }

  private loadInitialData(showLoading = true): void {
    this.errorMessage = '';
    if (showLoading) {
      this.isLoading = true;
    }

    const requests = {
      liveClass: this.liveClassApi.getById(this.liveClassId),
      details: this.liveClassApi.getSessionDetails(this.liveClassId).pipe(catchError(() => of(null))),
      polls: this.pollApi.getByLiveClass(this.liveClassId).pipe(catchError(() => of([] as PollResponse[])))
    };

    forkJoin(requests)
      .pipe(
        finalize(() => {
          if (showLoading) {
            this.isLoading = false;
          }
        })
      )
      .subscribe({
        next: ({ liveClass, details, polls }) => {
          this.liveClass = liveClass;
          this.details = details;
          this.polls = polls;
          this.fallbackPoll = null;
          this.ensureFallbackRoomData();
          this.startLiveClock();
          if (this.successMessage === 'Refreshing room...') {
            this.successMessage = 'Room refreshed.';
          }

          if (this.isStudent) {
            this.markStudentAttendance();
            this.loadStudentQuizzes();
          }
        },
        error: () => {
          // Keep room usable with fallback data even if API call fails.
          // Avoid showing blocking load errors in the live classroom UI.
          this.errorMessage = '';
          this.ensureFallbackRoomData();
          this.startLiveClock();
          if (this.successMessage === 'Refreshing room...') {
            this.successMessage = '';
          }
        }
      });
  }

  private connectSocket(): void {
    this.socketSubscription?.unsubscribe();
    this.socketSubscription = this.socketService
      .connect({
        roomId: this.roomId,
        userId: this.userId,
        userName: this.userName,
        role: this.role,
        teacherId: this.isTeacher ? this.userId : undefined
      })
      .subscribe((event) => this.handleSocketEvent(event));
  }

  private handleSocketEvent(event: SocketInbound): void {
    switch (event.event) {
      case 'room-joined':
        this.connectionState = 'Connected';
        this.clearReconnectTimer();
        break;

      case 'connection-closed':
        this.connectionState = 'Disconnected';
        this.scheduleReconnect();
        break;

      case 'connection-error':
        this.connectionState = 'Connection error';
        this.scheduleReconnect();
        break;

      case 'participants-update': {
        const payload = event.payload as ParticipantsUpdatePayload;
        const participants = Array.isArray(payload.participants) ? this.normalizeParticipants(payload.participants) : [];
        this.participants = participants;
        this.participantCount = participants.length;

        if (payload.teacherSocketId) {
          this.teacherSocketId = payload.teacherSocketId;
          this.requestTeacherOfferIfNeeded();
        }
        break;
      }

      case 'broadcast-status': {
        const payload = event.payload as BroadcastStatusPayload;
        this.broadcastStarted = !!payload.started;

        if (payload.teacherSocketId) {
          this.teacherSocketId = payload.teacherSocketId;
        }

        if (!this.broadcastStarted) {
          this.closeAllPeerConnections();
        }

        this.requestTeacherOfferIfNeeded();
        break;
      }

      case 'student-joined': {
        const payload = event.payload as StudentJoinedPayload;
        const socketId = payload.socketId?.trim();
        if (socketId) {
          void this.handleStudentJoined(socketId);
        }
        break;
      }

      case 'webrtc-offer':
        void this.handleIncomingOffer(event.payload as WebrtcOfferPayload);
        break;

      case 'webrtc-answer':
        void this.handleIncomingAnswer(event.payload as WebrtcAnswerPayload);
        break;

      case 'ice-candidate':
        void this.handleIncomingIceCandidate(event.payload as IceCandidatePayload);
        break;

      case 'peer-left': {
        const payload = event.payload as { socketId?: string };
        const socketId = payload.socketId?.trim();
        if (socketId) {
          this.closePeerConnection(socketId);
        }
        break;
      }

      case 'chat-message': {
        const payload = event.payload as Partial<ChatMessage> & { text?: string; userName?: string; at?: number; id?: string };
        if (!payload.text || !payload.userName) {
          break;
        }
        const message = this.createChatMessage(
          payload.userName,
          payload.text,
          typeof payload.at === 'number' ? payload.at : Date.now(),
          payload.id
        );
        this.appendChatMessage(message);
        break;
      }

      case 'poll-updated': {
        const payload = event.payload as { poll?: PollResponse };
        if (payload.poll) {
          this.upsertPoll(payload.poll);
        }
        break;
      }

      case 'reaction': {
        const payload = event.payload as ReactionItem;
        this.enqueueReactionBurst(payload);
        if (payload.emoji === 'raised_hand' && payload.userName) {
          const matchedParticipant = this.findParticipantByReactionName(payload.userName);
          this.markParticipantRaisedHand(
            matchedParticipant?.userName || payload.userName,
            payload.userId || matchedParticipant?.userId
          );
        }
        break;
      }

      case 'CLASS_STARTED':
      case 'LIVE_CLASS_STARTED':
      case 'CLASS_ENDED':
      case 'LIVE_CLASS_ENDED': {
        const payload = event.payload as { liveClassId?: number };
        if (payload.liveClassId === this.liveClassId) {
          this.loadInitialData(false);
        }
        break;
      }

      default:
        break;
    }
  }

  private markStudentAttendance(): void {
    this.attendanceApi
      .markAttendance({
        liveClassId: this.liveClassId,
        studentId: Number(this.userId),
        status: 'PRESENT'
      })
      .pipe(catchError(() => of(null)))
      .subscribe();
  }

  private loadStudentQuizzes(): void {
    this.studentQuizApi
      .getActiveByClass(this.liveClassId)
      .pipe(catchError(() => of([] as QuizResponse[])))
      .subscribe((quizzes) => {
        this.quizzes = quizzes;
      });
  }

  private upsertPoll(updatedPoll: PollResponse): void {
    const index = this.polls.findIndex((poll) => poll.id === updatedPoll.id);
    if (index === -1) {
      this.polls = [updatedPoll, ...this.polls];
      return;
    }

    const updated = [...this.polls];
    updated[index] = updatedPoll;
    this.polls = updated;
  }

  private normalizeParticipants(participants: unknown[]): RoomParticipant[] {
    return participants
      .map((participant) => {
        if (!participant || typeof participant !== 'object') {
          return null;
        }

        const record = participant as Record<string, unknown>;
        const socketId = String(record['socketId'] ?? '').trim();
        if (!socketId) {
          return null;
        }

        return {
          socketId,
          userId: String(record['userID'] ?? '').trim(),
          userName: String(record['userName'] ?? 'User').trim() || 'User',
          host: Boolean(record['host'])
        };
      })
      .filter((participant): participant is RoomParticipant => !!participant);
  }

  private isCurrentParticipant(participant: RoomParticipant): boolean {
    const currentUserId = this.userId.trim();
    const participantUserId = participant.userId.trim();

    if (currentUserId && participantUserId) {
      return currentUserId === participantUserId;
    }

    return participant.userName.trim().toLowerCase() === this.userName.trim().toLowerCase();
  }

  private markParticipantRaisedHand(userName: string, userId?: string): void {
    const normalizedUserId = userId?.trim() || '';
    const normalizedUserName = this.normalizeParticipantName(userName);
    const timerKey = normalizedUserId ? `id:${normalizedUserId}` : normalizedUserName ? `name:${normalizedUserName}` : '';
    if (!timerKey) {
      return;
    }

    if (normalizedUserId) {
      this.raisedHandUserIds.add(normalizedUserId);
    }
    if (normalizedUserName) {
      this.raisedHandUserNames.add(normalizedUserName);
    }

    const existingTimer = this.raisedHandTimers.get(timerKey);
    if (existingTimer) {
      clearTimeout(existingTimer);
    }

    const timer = setTimeout(() => {
      if (normalizedUserId) {
        this.raisedHandUserIds.delete(normalizedUserId);
      }
      if (normalizedUserName) {
        this.raisedHandUserNames.delete(normalizedUserName);
      }
      this.raisedHandTimers.delete(timerKey);
    }, this.raisedHandTimeoutMs);

    this.raisedHandTimers.set(timerKey, timer);
  }

  private clearRaisedHandTimers(): void {
    this.raisedHandTimers.forEach((timer) => clearTimeout(timer));
    this.raisedHandTimers.clear();
    this.raisedHandUserIds.clear();
    this.raisedHandUserNames.clear();
  }

  private normalizeParticipantName(name: string): string {
    const normalized = name
      .trim()
      .toLowerCase()
      .replace(/\(.*?\)/g, ' ')
      .replace(/[^a-z0-9\s]/g, ' ')
      .replace(/\b(dr|mr|mrs|ms|miss|prof|professor)\b/g, ' ')
      .replace(/\s+/g, ' ')
      .trim();

    return normalized;
  }

  private findParticipantByReactionName(reactionUserName: string): RoomParticipant | null {
    const reactionKey = this.normalizeParticipantName(reactionUserName);
    if (!reactionKey) {
      return null;
    }

    const exactMatch = this.participants.find(
      (participant) => this.normalizeParticipantName(participant.userName) === reactionKey
    );
    if (exactMatch) {
      return exactMatch;
    }

    const byContainment = this.participants.find((participant) => {
      const participantKey = this.normalizeParticipantName(participant.userName);
      return participantKey.includes(reactionKey) || reactionKey.includes(participantKey);
    });

    return byContainment || null;
  }

  private isCurrentUserHandRaisedActive(): boolean {
    const currentUserId = this.userId.trim();
    if (currentUserId && this.raisedHandUserIds.has(currentUserId)) {
      return true;
    }

    const currentUserName = this.normalizeParticipantName(this.userName);
    return !!currentUserName && this.raisedHandUserNames.has(currentUserName);
  }

  private enqueueReactionBurst(reaction: ReactionItem): void {
    const keySource = reaction.userId?.trim() || this.normalizeParticipantName(reaction.userName);
    const reactionKey = `${keySource}|${reaction.emoji}`;
    const now = Date.now();
    const previousAt = this.recentReactionKeys.get(reactionKey) || 0;

    if (now - previousAt < this.reactionDedupeMs) {
      return;
    }

    this.recentReactionKeys.set(reactionKey, now);
    setTimeout(() => {
      const trackedAt = this.recentReactionKeys.get(reactionKey);
      if (trackedAt === now) {
        this.recentReactionKeys.delete(reactionKey);
      }
    }, this.reactionDedupeMs + 600);

    this.reactions = [...this.reactions, reaction].slice(-6);
    setTimeout(() => {
      this.reactions = this.reactions.filter((item) => item !== reaction);
    }, 2200);
  }

  private ensureFallbackRoomData(): void {
    if (!this.liveClass) {
      this.liveClass = {
        id: this.liveClassId || 101,
        courseId: 1,
        subjectId: 1,
        teacherId: Number(this.userId) || 10,
        title: 'Advanced Mathematics: Calculus III',
        scheduledTime: new Date(Date.now() - 84 * 60000).toISOString(),
        durationMinutes: 90,
        meetingLink: '',
        allowRecording: true,
        status: 'ONGOING',
        isLive: true
      };
    }

    if (!this.polls.length && !this.fallbackPoll) {
      this.fallbackPoll = {
        id: -1,
        liveClassId: this.liveClass.id,
        question: "Difficulty level of today's topic?",
        options: ['Easy', 'Medium', 'Hard'],
        votes: {
          Easy: 8,
          Medium: 23,
          Hard: 31
        },
        active: true,
        createdAt: new Date().toISOString()
      };
    }

    if (!this.participants.length) {
      this.participants = [
        { socketId: 'teacher', userId: '10', userName: 'Dr. Sarah Jenkins', host: true },
        { socketId: 'student-1', userId: '25', userName: 'Emily Chen', host: false },
        { socketId: 'student-2', userId: '26', userName: 'Marcus Wright', host: false }
      ];
      this.participantCount = 142;
    }

    if (!this.chatMessages.length) {
      this.chatMessages = [];
    }
  }

  private createChatMessage(userName: string, text: string, at = Date.now(), id?: string): ChatMessage {
    return {
      id: id || `msg-${at}-${Math.random().toString(36).slice(2, 8)}`,
      userName,
      text,
      at
    };
  }

  private appendChatMessage(message: ChatMessage): void {
    if (this.isRaiseHandSystemChat(message.id, message.text)) {
      return;
    }

    if (this.chatMessages.some((item) => item.id === message.id)) {
      return;
    }

    this.chatMessages = [...this.chatMessages, message].slice(-180);
    this.persistChatHistory();
  }

  private setupChatSync(): void {
    if (typeof window === 'undefined') {
      return;
    }

    window.addEventListener('storage', this.handleStorageChatSync);

    if (typeof BroadcastChannel !== 'undefined') {
      this.chatBroadcastChannel = new BroadcastChannel(`liveclass-chat-${this.roomId}`);
      this.chatBroadcastChannel.onmessage = (event: MessageEvent<ChatBridgePayload>) => {
        this.handleIncomingChatBridgePayload(event.data);
      };
    }
  }

  private teardownChatSync(): void {
    if (typeof window !== 'undefined') {
      window.removeEventListener('storage', this.handleStorageChatSync);
    }

    this.chatBroadcastChannel?.close();
    this.chatBroadcastChannel = null;
  }

  private readonly handleStorageChatSync = (event: StorageEvent): void => {
    if (!event.key || !event.newValue) {
      return;
    }

    if (event.key !== `${this.chatStorageKeyPrefix}-${this.roomId}`) {
      return;
    }

    try {
      const payload = JSON.parse(event.newValue) as ChatBridgePayload;
      this.handleIncomingChatBridgePayload(payload);
    } catch {
      // Ignore malformed cross-tab payloads.
    }
  };

  private handleIncomingChatBridgePayload(payload: ChatBridgePayload): void {
    if (!payload || payload.roomId !== this.roomId || payload.senderId === this.chatBridgeSenderId) {
      return;
    }

    if (!payload.message?.text || !payload.message?.userName) {
      return;
    }

    this.appendChatMessage(payload.message);
  }

  private broadcastChatMessage(message: ChatMessage): void {
    const payload: ChatBridgePayload = {
      roomId: this.roomId,
      senderId: this.chatBridgeSenderId,
      message
    };

    this.chatBroadcastChannel?.postMessage(payload);

    try {
      localStorage.setItem(`${this.chatStorageKeyPrefix}-${this.roomId}`, JSON.stringify(payload));
    } catch {
      // Ignore localStorage sync errors.
    }
  }

  private scheduleReconnect(): void {
    if (this.isLeavingRoom || this.reconnectTimer) {
      return;
    }

    this.reconnectTimer = setTimeout(() => {
      this.reconnectTimer = null;
      if (this.isLeavingRoom) {
        return;
      }
      this.connectSocket();
    }, 1500);
  }

  private clearReconnectTimer(): void {
    if (!this.reconnectTimer) {
      return;
    }

    clearTimeout(this.reconnectTimer);
    this.reconnectTimer = null;
  }

  private persistChatHistory(): void {
    try {
      localStorage.setItem(`${this.chatHistoryStorageKeyPrefix}-${this.roomId}`, JSON.stringify(this.chatMessages.slice(-180)));
    } catch {
      // Ignore localStorage errors.
    }
  }

  private loadPersistedChatHistory(): void {
    try {
      const raw = localStorage.getItem(`${this.chatHistoryStorageKeyPrefix}-${this.roomId}`);
      if (!raw) {
        return;
      }

      const parsed = JSON.parse(raw) as ChatMessage[];
      if (!Array.isArray(parsed)) {
        return;
      }

      this.chatMessages = parsed
        .filter(
          (item) =>
            item &&
            typeof item.text === 'string' &&
            typeof item.userName === 'string' &&
            !this.isRaiseHandSystemChat(item.id, item.text)
        )
        .map((item) => this.createChatMessage(item.userName, item.text, Number(item.at) || Date.now(), item.id))
        .slice(-180);
      this.persistChatHistory();
    } catch {
      // Ignore corrupted chat history entries.
    }
  }

  private isRaiseHandSystemChat(id: string | undefined, text: string): boolean {
    const normalized = text.trim().toLowerCase();
    return (id?.startsWith('raise-hand-') ?? false) || normalized === 'raised hand.' || normalized === 'raised hand';
  }

  private clearRaiseHandBannerTimer(): void {
    if (!this.raiseHandBannerTimer) {
      return;
    }

    clearTimeout(this.raiseHandBannerTimer);
    this.raiseHandBannerTimer = null;
  }

  private applyLocalPollVote(poll: PollResponse, option: string): void {
    const votes = { ...(poll.votes || {}) };
    votes[option] = (votes[option] || 0) + 1;

    if (poll.id <= 0) {
      this.fallbackPoll = { ...poll, votes };
      return;
    }

    this.upsertPoll({ ...poll, votes });
  }

  private startLiveClock(): void {
    this.stopLiveClock();
    this.updateLiveClockLabel();
    this.liveClockTimer = setInterval(() => this.updateLiveClockLabel(), 1000);
  }

  private stopLiveClock(): void {
    if (!this.liveClockTimer) {
      return;
    }
    clearInterval(this.liveClockTimer);
    this.liveClockTimer = null;
  }

  private updateLiveClockLabel(): void {
    if (!this.liveClass?.scheduledTime || this.liveClass.status !== 'ONGOING') {
      this.liveClockLabel = '00:00:00';
      return;
    }

    const startTime = new Date(this.liveClass.scheduledTime).getTime();
    const elapsedMs = Math.max(0, Date.now() - startTime);
    const totalSeconds = Math.floor(elapsedMs / 1000);

    const hours = Math.floor(totalSeconds / 3600);
    const minutes = Math.floor((totalSeconds % 3600) / 60);
    const seconds = totalSeconds % 60;

    this.liveClockLabel = `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds
      .toString()
      .padStart(2, '0')}`;
  }

  private resolveRoleFromPath(): UserRole {
    return this.router.url.includes('/instructor/') || this.router.url.includes('/teacher/')
      ? 'teacher'
      : 'student';
  }
}

