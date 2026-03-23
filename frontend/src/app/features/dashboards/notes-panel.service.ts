import { Injectable, signal } from '@angular/core';
import { Subject } from 'rxjs';
import { NoteType } from '../notes/notes.service';

export interface PanelForm {
  id: number | null;
  title: string;
  content: string;
  type: NoteType;
  color: string;
  accent: string;
  isFavorite: boolean;
  videoId?: number;
  topicId?: number;
  videoTimestamp?: number;
  sessionId?: number;
}

@Injectable({ providedIn: 'root' })
export class NotesPanelService {

  isOpen = signal(false);
  notesSaved$ = new Subject<void>(); 

  form: PanelForm = {
    id: null, title: '', content: '',
    type: 'STUDY', color: '#eff6ff', accent: '#3b82f6', isFavorite: false
  };

  openNew() {
    this.form = {
      id: null, title: '', content: '',
      type: 'STUDY', color: '#eff6ff', accent: '#3b82f6', isFavorite: false
    };
    this.isOpen.set(true);
  }

  openEdit(note: {
    id: number; title: string; content: string; type: NoteType;
    color: string; accent: string; isFavorite: boolean;
    videoId?: number; topicId?: number; videoTimestamp?: number; sessionId?: number;
  }) {
    this.form = {
      id: note.id, title: note.title, content: note.content,
      type: note.type, color: note.color, accent: note.accent,
      isFavorite: note.isFavorite, videoId: note.videoId,
      topicId: note.topicId, videoTimestamp: note.videoTimestamp,
      sessionId: note.sessionId
    };
    this.isOpen.set(true);
  }

  close() { this.isOpen.set(false); }
}
