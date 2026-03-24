/**
 * Author: Renikunta Shivani
 * Description: Provides a lightweight LiveKit client shim so the live room feature can run in fallback mode.
 */
// Audio preset placeholder used by the live room microphone publish options.
export const AudioPresets = {
  speech: {},
} as const;

// Packet kinds supported by the shimmed data publish flow.
export enum DataPacket_Kind {
  RELIABLE = 0,
}

// Track source constants used while publishing camera video.
export class Track {
  static Source = {
    Camera: 'camera',
  } as const;
}

// Wrapper for a published local audio track.
export class LocalAudioTrack {
  constructor(public mediaStreamTrack: MediaStreamTrack) {}

  /**
   * Purpose: Stops the underlying browser audio track.
   * Inputs: None.
   * Output: Does not return a value.
   */
  stop(): void {
    this.mediaStreamTrack.stop();
  }
}

// Wrapper for a published local video track.
export class LocalVideoTrack {
  constructor(public mediaStreamTrack: MediaStreamTrack) {}

  /**
   * Purpose: Stops the underlying browser video track.
   * Inputs: None.
   * Output: Does not return a value.
   */
  stop(): void {
    this.mediaStreamTrack.stop();
  }
}

// Publication details returned after a local track is published.
export interface LocalTrackPublication {
  track?: LocalAudioTrack | LocalVideoTrack;
}

// Wrapper for a remote media track received from the room.
export class RemoteTrack {
  constructor(public mediaStreamTrack: MediaStreamTrack) {}
}

// Publication details returned for remote participant tracks.
export interface RemoteTrackPublication {
  track?: RemoteTrack;
}

// Minimal participant model used by the shimmed room implementation.
export class RemoteParticipant {
  sid = '';
  identity = '';
  name = '';
}

class LocalParticipant {
  sid = `local-${Date.now()}`;
  identity = `user-${Date.now()}`;

  /**
   * Purpose: Mimics publishing a data packet in shim mode.
   * Inputs: _data - Packet payload, _kind - Delivery type.
   * Output: Returns a resolved promise.
   */
  async publishData(_data: Uint8Array, _kind: DataPacket_Kind): Promise<void> {
    return;
  }

  /**
   * Purpose: Mimics publishing a local track to the room in shim mode.
   * Inputs: track - Audio or video track, _options - Optional publish settings.
   * Output: Returns a local publication object that contains the track.
   */
  async publishTrack(
    track: LocalAudioTrack | LocalVideoTrack,
    _options?: unknown,
  ): Promise<LocalTrackPublication> {
    return { track };
  }

  /**
   * Purpose: Mimics unpublishing a local track in shim mode.
   * Inputs: _track - Track to remove, _stopOnUnpublish - Optional stop flag.
   * Output: Returns a resolved promise.
   */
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

  /**
   * Purpose: Creates a shimmed room instance for the live classes feature.
   * Inputs: _options - Optional room configuration.
   * Output: Does not return a value.
   */
  constructor(_options?: { adaptiveStream?: boolean; dynacast?: boolean }) {}

  /**
   * Purpose: Registers an event handler for room events in shim mode.
   * Inputs: event - Room event name, handler - Callback to run when the event fires.
   * Output: Returns the room instance for chaining.
   */
  on(event: RoomEvent, handler: Handler): Room {
    const list = this.handlers.get(event) ?? [];
    list.push(handler);
    this.handlers.set(event, list);
    return this;
  }

  /**
   * Purpose: Simulates connecting to the media room.
   * Inputs: _url - Server url, _token - Access token.
   * Output: Returns a resolved promise.
   */
  async connect(_url: string, _token: string): Promise<void> {
    this.emit(RoomEvent.Reconnected);
  }

  /**
   * Purpose: Simulates starting remote audio for a participant.
   * Inputs: None.
   * Output: Returns a resolved promise.
   */
  async startAudio(): Promise<void> {
    return;
  }

  /**
   * Purpose: Simulates disconnecting from the room.
   * Inputs: None.
   * Output: Does not return a value.
   */
  disconnect(): void {
    this.emit(RoomEvent.Disconnected);
  }

  /**
   * Purpose: Notifies all registered handlers for a room event.
   * Inputs: event - Event name, args - Optional event payload values.
   * Output: Does not return a value.
   */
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
