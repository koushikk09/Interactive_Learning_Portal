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

class LocalParticipant {
  sid = `local-${Date.now()}`;
  identity = `user-${Date.now()}`;

  async publishData(_data: Uint8Array, _kind: DataPacket_Kind): Promise<void> {
    return;
  }

  async publishTrack(
    track: LocalAudioTrack | LocalVideoTrack,
    _options?: unknown,
  ): Promise<LocalTrackPublication> {
    return { track };
  }

  async unpublishTrack(_track: LocalAudioTrack | LocalVideoTrack, _stopOnUnpublish?: boolean): Promise<void> {
    return;
  }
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

export class Room {
  localParticipant = new LocalParticipant();
  remoteParticipants = new Map<string, RemoteParticipant>();
  private handlers = new Map<string, Handler[]>();

  constructor(_options?: { adaptiveStream?: boolean; dynacast?: boolean }) {}

  on(event: RoomEvent, handler: Handler): Room {
    const list = this.handlers.get(event) ?? [];
    list.push(handler);
    this.handlers.set(event, list);
    return this;
  }

  async connect(_url: string, _token: string): Promise<void> {
    this.emit(RoomEvent.Reconnected);
  }

  async startAudio(): Promise<void> {
    return;
  }

  disconnect(): void {
    this.emit(RoomEvent.Disconnected);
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
