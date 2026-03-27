import { Injectable } from '@angular/core';
import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Observable, throwError } from 'rxjs';
import { catchError, map, tap } from 'rxjs/operators';

export interface NoteRequest {
  title: string;
  content: string;
  type: NoteType;
  videoId?: number;
  topicId?: number;
  videoTimestamp?: number;
  sessionId?: number;
}

export interface NoteResponse {
  id: number;
  title: string;
  content: string;
  type: NoteType;
  videoId?: number;
  topicId?: number;
  videoTimestamp?: number;
  sessionId?: number;
  isFavorite: boolean;
  createdAt: string;
  updatedAt: string;
}

export type NoteType = 'STUDY' | 'VIDEO' | 'LIVE_CLASS' | 'PERSONAL';

@Injectable({
  providedIn: 'root'
})
export class NotesService {
  private baseUrl = 'http://localhost:8080/api/notes';

  constructor(private http: HttpClient) {}

  // ── Helper: attach Bearer token ────────────────────────────────────────────
  private getHeaders(): HttpHeaders {
    const token =
      sessionStorage.getItem('token') ||
      sessionStorage.getItem('authToken') ||
      sessionStorage.getItem('access_token') ||
      sessionStorage.getItem('jwt') ||
      sessionStorage.getItem('token') ||
      sessionStorage.getItem('authToken');

    return new HttpHeaders({
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {})
    });
  }

  // ── GET all notes ──────────────────────────────────────────────────────────
  getNotes(): Observable<NoteResponse[]> {
    return this.http
      .get<any>(this.baseUrl, { headers: this.getHeaders() })
      .pipe(
        tap(res => console.log('[NotesService] Raw GET response:', res)),
        map(res => {
          if (Array.isArray(res))          return res;
          if (Array.isArray(res?.content)) return res.content; // Spring Page
          if (Array.isArray(res?.data))    return res.data;
          if (Array.isArray(res?.notes))   return res.notes;
          console.warn('[NotesService] Unrecognised GET shape:', res);
          return [];
        }),
        catchError(err => {
          console.error('[NotesService] GET failed:', err.status, err.message);
          return throwError(() => err);
        })
      );
  }

  // ── CREATE note ────────────────────────────────────────────────────────────
  createNote(note: NoteRequest): Observable<NoteResponse> {
    return this.http
      .post<NoteResponse>(this.baseUrl, note, { headers: this.getHeaders() })
      .pipe(
        tap(res => console.log('[NotesService] POST response:', res)),
        catchError(err => {
          console.error('[NotesService] POST failed:', err.status, err.error);
          return throwError(() => err);
        })
      );
  }

  // ── UPDATE note ────────────────────────────────────────────────────────────
  updateNote(noteId: number, note: NoteRequest): Observable<NoteResponse> {
    return this.http
      .put<NoteResponse>(`${this.baseUrl}/${noteId}`, note, { headers: this.getHeaders() })
      .pipe(
        tap(res => console.log('[NotesService] PUT response:', res)),
        catchError(err => {
          console.error('[NotesService] PUT failed:', err.status, err.error);
          return throwError(() => err);
        })
      );
  }

  // ── DELETE note ────────────────────────────────────────────────────────────
  deleteNote(noteId: number): Observable<void> {
    return this.http
      .delete<void>(`${this.baseUrl}/${noteId}`, { headers: this.getHeaders() })
      .pipe(
        tap(() => console.log('[NotesService] DELETE success, id:', noteId)),
        catchError(err => {
          console.error('[NotesService] DELETE failed:', err.status, err.error);
          return throwError(() => err);
        })
      );
  }

  // ── TOGGLE favourite ───────────────────────────────────────────────────────
  toggleFavorite(noteId: number): Observable<NoteResponse> {
    return this.http
      .patch<NoteResponse>(`${this.baseUrl}/${noteId}/favorite`, {}, { headers: this.getHeaders() })
      .pipe(
        tap(res => console.log('[NotesService] PATCH response:', res)),
        catchError(err => {
          console.error('[NotesService] PATCH failed:', err.status, err.error);
          return throwError(() => err);
        })
      );
  }

  // ── AUTO-SAVE ──────────────────────────────────────────────────────────────
  autoSave(noteId: number, content: string): Observable<NoteResponse> {
    return this.http
      .put<NoteResponse>(`${this.baseUrl}/${noteId}/autosave`, content, { headers: this.getHeaders() })
      .pipe(
        catchError(err => {
          console.error('[NotesService] Auto-save failed:', err.status, err.error);
          return throwError(() => err);
        })
      );
  }
}
