// Purpose: Implements live classes UI, API integration, and realtime room features.
// Author: shivani
import { inject, Injectable, OnDestroy } from '@angular/core';
import { Observable, Subject } from 'rxjs';
import { LIVECLASS_WS_URL } from './liveclass.tokens';
import { SocketInbound, SocketOutbound } from '../models/live-class.models';

interface JoinRoomPayload {
  roomId: string;
  userId: string;
  userName: string;
  role: 'teacher' | 'student';
  teacherId?: string;
}

@Injectable({ providedIn: 'root' })
export class LiveRoomSocketService implements OnDestroy {
  private readonly socketUrl = inject(LIVECLASS_WS_URL);
  private readonly inbound$ = new Subject<SocketInbound>();

  private socket: WebSocket | null = null;

  connect(joinPayload: JoinRoomPayload): Observable<SocketInbound> {
    if (this.socket && this.socket.readyState === WebSocket.OPEN) {
      this.send('join-room', joinPayload);
      return this.inbound$.asObservable();
    }

    this.socket = new WebSocket(this.socketUrl);

    this.socket.onopen = () => {
      this.send('join-room', joinPayload);
    };

    this.socket.onmessage = (event: MessageEvent<string>) => {
      try {
        const parsed = JSON.parse(event.data);

        if (parsed?.event) {
          this.inbound$.next(parsed as SocketInbound);
          return;
        }

        if (parsed?.type) {
          this.inbound$.next({
            event: parsed.type,
            payload: parsed
          });
        }
      } catch {
        // Silently ignore malformed websocket payloads.
      }
    };

    this.socket.onclose = () => {
      this.inbound$.next({ event: 'connection-closed', payload: {} });
    };

    this.socket.onerror = () => {
      this.inbound$.next({ event: 'connection-error', payload: {} });
    };

    return this.inbound$.asObservable();
  }

  send<TPayload = unknown>(event: string, payload: TPayload): void {
    if (!this.socket || this.socket.readyState !== WebSocket.OPEN) {
      return;
    }

    const message: SocketOutbound<TPayload> = { event, payload };
    this.socket.send(JSON.stringify(message));
  }

  disconnect(): void {
    if (!this.socket) {
      return;
    }

    this.socket.close();
    this.socket = null;
  }

  ngOnDestroy(): void {
    this.disconnect();
    this.inbound$.complete();
  }
}

