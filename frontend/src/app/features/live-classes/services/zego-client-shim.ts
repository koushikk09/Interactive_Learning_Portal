export const AudioPresets = {
  speech: {},
} as const;

export enum DataPacket_Kind {
  RELIABLE = 0,
}

export class Track {
  static Source = {
    Camera: 'camera',
  } as const;
}

export class LocalAudioTrack {
  constructor(public mediaStreamTrack: MediaStreamTrack) {}

  stop(): void {
    this.mediaStreamTrack.stop();
  }
}

export class LocalVideoTrack {
  constructor(public mediaStreamTrack: MediaStreamTrack) {}

  stop(): void {
    this.mediaStreamTrack.stop();
  }
}

export interface LocalTrackPublication {
  track?: LocalAudioTrack | LocalVideoTrack;
}

export class RemoteTrack {
  constructor(public mediaStreamTrack: MediaStreamTrack) {}
}

export interface RemoteTrackPublication {
  track?: RemoteTrack;
}

export class RemoteParticipant {
  sid = '';
  identity = '';
  name = '';
}

type Handler = (...args: any[]) => void;

export enum RoomEvent {
  ParticipantConnected = 'ParticipantConnected',
  ParticipantDisconnected = 'ParticipantDisconnected',
  TrackSubscribed = 'TrackSubscribed',
  TrackUnsubscribed = 'TrackUnsubscribed',
  DataReceived = 'DataReceived',
  MediaDevicesChanged = 'MediaDevicesChanged',
  Reconnecting = 'Reconnecting',
  Reconnected = 'Reconnected',
  Disconnected = 'Disconnected',
}

type ConnectOptions = {
  appId: number;
  roomId: string;
  userId: string;
  userName: string;
  role: 'teacher' | 'student';
  streamId: string;
  token: string;
  serverUrl: string;
};

class ZegoLocalParticipant {
  sid = `local-${Date.now()}`;
  identity = `user-${Date.now()}`;

  private room?: Room;
  private audioTrack?: LocalAudioTrack;
  private videoTrack?: LocalVideoTrack;

  constructor(room: Room) {
    this.room = room;
  }

  async publishData(_data: Uint8Array, _kind: DataPacket_Kind): Promise<void> {
    return;
  }

  async publishTrack(
    track: LocalAudioTrack | LocalVideoTrack,
    _options?: unknown,
  ): Promise<LocalTrackPublication> {
    if (track instanceof LocalAudioTrack) {
      this.audioTrack = track;
    } else {
      this.videoTrack = track;
    }
    await this.room?.publishCurrentMedia();
    return { track };
  }

  async unpublishTrack(_track: LocalAudioTrack | LocalVideoTrack, _stopOnUnpublish?: boolean): Promise<void> {
    await this.room?.publishCurrentMedia(true);
  }

  setIdentity(identity: string): void {
    this.identity = identity;
  }

  setTracks(audio?: LocalAudioTrack, video?: LocalVideoTrack): void {
    this.audioTrack = audio;
    this.videoTrack = video;
  }

  getStream(): MediaStream {
    const stream = new MediaStream();
    if (this.audioTrack?.mediaStreamTrack?.readyState === 'live') {
      stream.addTrack(this.audioTrack.mediaStreamTrack);
    }
    if (this.videoTrack?.mediaStreamTrack?.readyState === 'live') {
      stream.addTrack(this.videoTrack.mediaStreamTrack);
    }
    return stream;
  }
}

export class Room {
  localParticipant: ZegoLocalParticipant;
  remoteParticipants = new Map<string, RemoteParticipant>();
  private handlers = new Map<string, Handler[]>();
  private engine: any;
  private connectOptions?: ConnectOptions;
  private localStreamId = '';
  private publishedStreamId = '';
  private lastPublishedTrackKey = '';
  private remoteStreams = new Map<string, MediaStream>();
  constructor(_options?: { adaptiveStream?: boolean; dynacast?: boolean }) {
    this.localParticipant = new ZegoLocalParticipant(this);
  }

  on(event: RoomEvent, handler: Handler): Room {
    const list = this.handlers.get(event) ?? [];
    list.push(handler);
    this.handlers.set(event, list);
    return this;
  }

  async createLocalStream(constraints: MediaStreamConstraints): Promise<MediaStream> {
    const wantsVideo = !!constraints.video;
    const wantsAudio = !!constraints.audio;
    if (this.engine?.createStream) {
      try {
        const stream = await this.engine.createStream({
          camera: {
            video: wantsVideo,
            audio: wantsAudio,
          },
        });
        if (stream instanceof MediaStream) {
          return stream;
        }
      } catch {
        // Fall back to browser media capture.
      }
    }
    return navigator.mediaDevices.getUserMedia(constraints);
  }

  async connect(_url: string, _token: string, options?: ConnectOptions): Promise<void> {
    this.connectOptions = options;
    if (!options) {
      throw new Error('Missing Zego room context');
    }

    let ZegoExpressEngine: any;
    let engineModule: any = undefined;
    try {
      engineModule = await import('zego-express-engine-webrtc');
      ZegoExpressEngine =
        (engineModule as any).ZegoExpressEngine ??
        (engineModule as any).default?.ZegoExpressEngine ??
        (engineModule as any).default;
    } catch {
      const globalAny = globalThis as any;
      ZegoExpressEngine =
        globalAny?.ZegoExpressEngine ??
        globalAny?.ZegoExpressEngineWebRTC ??
        globalAny?.ZegoExpressEngineWeb;
    }
    if (!ZegoExpressEngine) {
      throw new Error('ZegoExpressEngine is unavailable');
    }

    this.engine = new ZegoExpressEngine(options.appId, options.serverUrl);
    this.localStreamId = options.streamId;
    this.localParticipant.setIdentity(options.role === 'teacher' ? `teacher-${options.userId}` : `student-${options.userId}`);

    this.registerEngineEvents();

    let loginResult: any;
    try {
      const role = this.resolveRoomRole(options, engineModule);
      loginResult = await this.engine.loginRoom(
        options.roomId,
        _token,
        { userID: options.userId, userName: options.userName },
        {
          userUpdate: true,
          token: _token,
          isUserStatusNotify: true,
          maxMemberCount: 500,
          ...(role !== undefined ? { role } : {}),
        },
      );
    } catch {
      const role = this.resolveRoomRole(options, engineModule);
      loginResult = await this.engine.loginRoom(
        options.roomId,
        { userID: options.userId, userName: options.userName },
        {
          userUpdate: true,
          token: _token,
          isUserStatusNotify: true,
          maxMemberCount: 500,
          ...(role !== undefined ? { role } : {}),
        },
      );
    }
    if (loginResult !== true && loginResult?.errorCode && loginResult.errorCode !== 0) {
      throw new Error(`Zego loginRoom failed: ${loginResult.errorCode}`);
    }

    this.emit(RoomEvent.Reconnected);
    this.emit(RoomEvent.ParticipantConnected);
  }

  async startAudio(): Promise<void> {
    return;
  }

  disconnect(): void {
    this.cleanupStreams().finally(() => {
      try {
        if (this.connectOptions?.roomId && this.engine?.logoutRoom) {
          void this.engine.logoutRoom(this.connectOptions.roomId);
        }
      } catch {
        // Ignore shutdown errors.
      }
      try {
        this.engine?.destroyEngine?.();
      } catch {
        // Ignore shutdown errors.
      }
      this.emit(RoomEvent.Disconnected);
    });
  }

  async publishCurrentMedia(forceStop = false): Promise<void> {
    if (!this.engine || !this.connectOptions) {
      return;
    }

    const mediaStream = this.localParticipant.getStream();
    if (forceStop) {
      if (this.publishedStreamId && this.engine.stopPublishingStream) {
        await this.engine.stopPublishingStream(this.publishedStreamId);
      }
      this.publishedStreamId = '';
      return;
    }

    if (!mediaStream.getTracks().length) {
      return;
    }

    if (!this.publishedStreamId) {
      this.publishedStreamId = this.localStreamId || `stream-${Date.now()}`;
    }

    const trackKey = mediaStream.getTracks().map((track) => track.id).join('|');
    const shouldRestart = this.lastPublishedTrackKey !== trackKey;
    this.lastPublishedTrackKey = trackKey;

    if (this.engine.startPublishingStream) {
      if (shouldRestart && this.engine.stopPublishingStream) {
        try {
          await this.engine.stopPublishingStream(this.publishedStreamId);
        } catch {
          // Ignore stop errors; we'll retry publish anyway.
        }
      }
      await this.engine.startPublishingStream(this.publishedStreamId, mediaStream);
    }
  }

  private resolveRoomRole(options: ConnectOptions, module: any): any {
    const engineAny = this.engine as any;
    const scenario = (module as any)?.ZegoScenario ?? (globalThis as any)?.ZegoScenario;
    if (scenario && typeof engineAny?.setRoomScenario === 'function') {
      const mode =
        scenario.LiveBroadcasting ??
        scenario.Live ??
        scenario.BROADCAST ??
        scenario.Broadcast ??
        scenario.General;
      if (mode !== undefined) {
        try {
          engineAny.setRoomScenario(mode);
        } catch {
          // Ignore scenario setup failures.
        }
      }
    }

    const roomRole = (module as any)?.ZegoRoomRole ?? (globalThis as any)?.ZegoRoomRole;
    if (!roomRole) {
      return undefined;
    }
    if (options.role === 'teacher') {
      return roomRole.Host ?? roomRole.HOST ?? roomRole.host ?? 1;
    }
    return roomRole.Audience ?? roomRole.AUDIENCE ?? roomRole.audience ?? 0;
  }

  private registerEngineEvents(): void {
    if (!this.engine?.on) return;

    this.engine.on('roomStateUpdate', (roomID: string, state: string) => {
      if (state === 'CONNECTED') {
        this.emit(RoomEvent.Reconnected);
      }
      if (state === 'DISCONNECTED') {
        this.emit(RoomEvent.Disconnected);
      }
    });

    this.engine.on('roomUserUpdate', (_roomID: string, updateType: string, userList: Array<any>) => {
      const participants = Array.isArray(userList) ? userList : [];
      const firstParticipant = participants[0];
      this.remoteParticipants.clear();
      for (const user of participants) {
        const identity = String(user?.userID || user?.userId || '');
        if (!identity) continue;
        this.remoteParticipants.set(identity, {
          sid: String(user?.userID || identity),
          identity,
          name: String(user?.userName || user?.name || identity),
        });
      }
      if (updateType === 'ADD') {
        this.emit(RoomEvent.ParticipantConnected, firstParticipant);
      } else if (updateType === 'DELETE') {
        this.emit(RoomEvent.ParticipantDisconnected, firstParticipant);
      }
    });

    this.engine.on('roomStreamUpdate', async (_roomID: string, updateType: string, streamList: Array<any>) => {
      const streams = Array.isArray(streamList) ? streamList : [];
      const handleAdd = async (stream: any) => {
        const streamID = String(stream?.streamID || stream?.streamId || '');
        if (!streamID || streamID === this.publishedStreamId) {
          return;
        }
        try {
          const remoteMediaStream = await this.engine.startPlayingStream(streamID);
          if (remoteMediaStream instanceof MediaStream) {
            this.remoteStreams.set(streamID, remoteMediaStream);
            const audioTrack = remoteMediaStream.getAudioTracks()[0];
            const videoTrack = remoteMediaStream.getVideoTracks()[0];
            const identitySource = streamID.startsWith('teacher-') || streamID.startsWith('student-')
              ? streamID
              : String(stream?.userID || stream?.userId || streamID);
            const participant = {
              identity: identitySource,
              sid: streamID,
              name: String(stream?.userName || streamID),
            };

            if (videoTrack) {
              this.emit(
                RoomEvent.TrackSubscribed,
                new RemoteTrack(videoTrack),
                { track: new RemoteTrack(videoTrack) },
                participant,
              );
            }
            if (audioTrack) {
              this.emit(
                RoomEvent.TrackSubscribed,
                new RemoteTrack(audioTrack),
                { track: new RemoteTrack(audioTrack) },
                participant,
              );
            }
          }
        } catch {
          // Ignore play failures here; the component will surface a room error if needed.
        }
      };

      const handleDelete = async (stream: any) => {
        const streamID = String(stream?.streamID || stream?.streamId || '');
        if (!streamID) return;
        let remoteMediaStream = this.remoteStreams.get(streamID);
        try {
          await this.engine.stopPlayingStream(streamID);
        } catch {
          // Ignore stop failures.
        }
        this.remoteStreams.delete(streamID);
        const tracks = [
          ...(remoteMediaStream?.getVideoTracks?.() ?? []),
          ...(remoteMediaStream?.getAudioTracks?.() ?? []),
        ];
        for (const track of tracks) {
          this.emit(
            RoomEvent.TrackUnsubscribed,
            new RemoteTrack(track),
            { track: new RemoteTrack(track) },
            { identity: streamID, sid: streamID, name: streamID },
          );
        }
      };

      if (updateType === 'ADD') {
        for (const stream of streams) {
          await handleAdd(stream);
        }
      } else if (updateType === 'DELETE') {
        for (const stream of streams) {
          await handleDelete(stream);
        }
      } else if (updateType === 'UPDATE') {
        for (const stream of streams) {
          await handleDelete(stream);
          await handleAdd(stream);
        }
      }
    });

    this.engine.on('roomStateChanged', (roomID: string, state: string) => {
      if (state === 'CONNECTED') this.emit(RoomEvent.Reconnected);
      if (state === 'DISCONNECTED') this.emit(RoomEvent.Disconnected);
    });
  }

  private async cleanupStreams(): Promise<void> {
    for (const [streamId] of this.remoteStreams) {
      try {
        await this.engine?.stopPlayingStream?.(streamId);
      } catch {
        // Ignore stop failures.
      }
    }
    this.remoteStreams.clear();
    if (this.publishedStreamId) {
      try {
        await this.engine?.stopPublishingStream?.(this.publishedStreamId);
      } catch {
        // Ignore stop failures.
      }
    }
    this.publishedStreamId = '';
  }

  private emit(event: RoomEvent, ...args: any[]): void {
    const list = this.handlers.get(event) ?? [];
    for (const handler of list) {
      try {
        handler(...args);
      } catch {
        // Ignore handler exceptions in shim mode.
      }
    }
  }
}
