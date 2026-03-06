// Purpose: Centralizes backend REST and websocket base URLs for live classes.
// Author: shivani
import { InjectionToken } from '@angular/core';

const DEFAULT_API_BASE_URL = 'http://localhost:8080';

function sanitizeBaseUrl(baseUrl: string): string {
  if (!baseUrl) {
    return '';
  }

  return baseUrl.endsWith('/') ? baseUrl.slice(0, -1) : baseUrl;
}

function resolveApiBaseUrl(): string {
  const globalConfig = (globalThis as { __LIVECLASS_API_BASE_URL__?: string }).__LIVECLASS_API_BASE_URL__;
  return sanitizeBaseUrl(globalConfig?.trim() || DEFAULT_API_BASE_URL);
}

function resolveWebsocketUrl(): string {
  const baseUrl = resolveApiBaseUrl();
  if (baseUrl.startsWith('https://')) {
    return `${baseUrl.replace('https://', 'wss://')}/ws/live-classes`;
  }

  if (baseUrl.startsWith('http://')) {
    return `${baseUrl.replace('http://', 'ws://')}/ws/live-classes`;
  }

  if (typeof window !== 'undefined' && window.location?.host) {
    const wsProtocol = window.location.protocol === 'https:' ? 'wss:' : 'ws:';
    return `${wsProtocol}//${window.location.host}/ws/live-classes`;
  }

  return 'ws://localhost:8080/ws/live-classes';
}

export const API_BASE_URL = new InjectionToken<string>('API_BASE_URL', {
  providedIn: 'root',
  factory: resolveApiBaseUrl
});

export const LIVECLASS_WS_URL = new InjectionToken<string>('LIVECLASS_WS_URL', {
  providedIn: 'root',
  factory: resolveWebsocketUrl
});
