import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ThemeService } from '../dashboards/dashboard-student/theme.service';
import { NotesService, NoteResponse, NoteRequest, NoteType } from './notes.service';

export interface Note {
  id: number;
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
  createdAt: Date;
  updatedAt: Date;
}

@Component({
  selector: 'app-notes',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './notes.component.html',
  styleUrls: ['./notes.component.css']
})
export class NotesComponent implements OnInit {

  constructor(
    private router: Router,
    public theme: ThemeService,
    private notesService: NotesService,
    private cdr: ChangeDetectorRef   // ✅ ADDED
  ) {}

  searchQuery = '';
  activeCategory = 'All';
  showModal = false;
  showDeleteConfirm = false;
  deleteTargetId: number | null = null;
  editingNote: Note | null = null;
  isLoading = false;
  isSaving = false;

  categories = ['All', 'STUDY', 'VIDEO', 'LIVE_CLASS', 'PERSONAL'];

  categoryLabels: Record<string, string> = {
    'All': 'All',
    'STUDY': 'Study',
    'VIDEO': 'Video',
    'LIVE_CLASS': 'Live Class',
    'PERSONAL': 'Personal'
  };

  noteColors = [
    { label: 'Blue',   value: '#eff6ff', accent: '#3b82f6', type: 'STUDY'      as NoteType },
    { label: 'Green',  value: '#f0fdf4', accent: '#10b981', type: 'VIDEO'      as NoteType },
    { label: 'Purple', value: '#faf5ff', accent: '#8b5cf6', type: 'LIVE_CLASS' as NoteType },
    { label: 'Orange', value: '#fff7ed', accent: '#f97316', type: 'PERSONAL'   as NoteType },
    { label: 'Rose',   value: '#fff1f2', accent: '#f43f5e', type: 'STUDY'      as NoteType },
    { label: 'Teal',   value: '#f0fdfa', accent: '#14b8a6', type: 'VIDEO'      as NoteType },
  ];

  typeColors: Record<NoteType, { color: string; accent: string }> = {
    'STUDY':      { color: '#eff6ff', accent: '#3b82f6' },
    'VIDEO':      { color: '#f0fdf4', accent: '#10b981' },
    'LIVE_CLASS': { color: '#faf5ff', accent: '#8b5cf6' },
    'PERSONAL':   { color: '#fff7ed', accent: '#f97316' }
  };

  form: {
    title: string;
    content: string;
    type: NoteType;
    color: string;
    accent: string;
    videoId?: number;
    topicId?: number;
    videoTimestamp?: number;
    sessionId?: number;
  } = {
    title: '',
    content: '',
    type: 'STUDY',
    color: '#eff6ff',
    accent: '#3b82f6'
  };

  notes: Note[] = [];

  ngOnInit() {
    this.loadNotes();
  }

  // ─── LOAD ────────────────────────────────────────────────────────────────────

  loadNotes() {
    this.isLoading = true;
    this.cdr.detectChanges(); // ✅ force spinner to show

    this.notesService.getNotes().subscribe({
      next: (response) => {
        try {
          if (Array.isArray(response)) {
            this.notes = response
              .filter(n => n && n.id && n.type && n.createdAt && n.updatedAt)
              .map(n => this.mapResponseToNote(n));
            console.log(`[Notes] Loaded ${this.notes.length} / ${response.length} notes`);
          } else {
            console.warn('[Notes] Unexpected response shape:', response);
            this.notes = [];
          }
        } catch (e) {
          console.error('[Notes] Error mapping notes:', e);
          this.notes = [];
        }

        this.isLoading = false;
        this.cdr.detectChanges(); // ✅ force UI to update after data loads
      },
      error: (err) => {
        console.error('[Notes] Failed to load notes:', err);
        this.isLoading = false;
        this.cdr.detectChanges(); // ✅ force UI to update on error too
      }
    });
  }

  // ─── MAP ─────────────────────────────────────────────────────────────────────

  private mapResponseToNote(n: NoteResponse): Note {
    const colors = this.typeColors[n.type] || this.typeColors['STUDY'];
    return {
      id: n.id,
      title: n.title || '',
      content: n.content || '',
      type: n.type || 'STUDY',
      color: colors.color,
      accent: colors.accent,
      isFavorite: n.isFavorite ?? false,
      videoId: n.videoId,
      topicId: n.topicId,
      videoTimestamp: n.videoTimestamp,
      sessionId: n.sessionId,
      createdAt: new Date(n.createdAt),
      updatedAt: new Date(n.updatedAt)
    };
  }

  // ─── FILTERS ─────────────────────────────────────────────────────────────────

  get filteredNotes(): Note[] {
    const q = this.searchQuery.toLowerCase().trim();
    return this.notes
      .filter(n => this.activeCategory === 'All' || n.type === this.activeCategory)
      .filter(n => !q || n.title.toLowerCase().includes(q) || n.content.toLowerCase().includes(q))
      .sort((a, b) => {
        if (a.isFavorite !== b.isFavorite) return a.isFavorite ? -1 : 1;
        return b.updatedAt.getTime() - a.updatedAt.getTime();
      });
  }

  get pinnedCount(): number {
    return this.notes.filter(n => n.isFavorite).length;
  }

  countFor(cat: string): number {
    if (cat === 'All') return this.notes.length;
    return this.notes.filter(n => n.type === cat).length;
  }

  getCategoryLabel(cat: string): string {
    return this.categoryLabels[cat] || cat;
  }

  // ─── MODAL ───────────────────────────────────────────────────────────────────

  openAdd() {
    this.editingNote = null;
    this.form = {
      title: '',
      content: '',
      type: 'STUDY',
      color: '#eff6ff',
      accent: '#3b82f6'
    };
    this.showModal = true;
  }

  openEdit(note: Note) {
    this.editingNote = note;
    this.form = {
      title: note.title,
      content: note.content,
      type: note.type,
      color: note.color,
      accent: note.accent,
      videoId: note.videoId,
      topicId: note.topicId,
      videoTimestamp: note.videoTimestamp,
      sessionId: note.sessionId
    };
    this.showModal = true;
  }

  closeModal() {
    this.showModal = false;
    this.editingNote = null;
    this.isSaving = false;
  }

  selectColor(c: { value: string; accent: string }) {
    this.form.color = c.value;
    this.form.accent = c.accent;
  }

  onTypeChange() {
    const colors = this.typeColors[this.form.type];
    if (colors) {
      this.form.color = colors.color;
      this.form.accent = colors.accent;
    }
  }

  // ─── SAVE ────────────────────────────────────────────────────────────────────

  saveNote() {
    if (!this.form.title.trim() || this.isSaving) return;

    this.isSaving = true;

    const noteRequest: NoteRequest = {
      title: this.form.title.trim(),
      content: this.form.content,
      type: this.form.type,
      videoId: this.form.videoId,
      topicId: this.form.topicId,
      videoTimestamp: this.form.videoTimestamp,
      sessionId: this.form.sessionId
    };

    if (this.editingNote) {
      this.notesService.updateNote(this.editingNote.id, noteRequest).subscribe({
        next: (response) => {
          if (response && response.id) {
            const idx = this.notes.findIndex(n => n.id === this.editingNote!.id);
            if (idx > -1) this.notes[idx] = this.mapResponseToNote(response);
          }
          this.closeModal();
          this.loadNotes(); // ✅ always reload to stay in sync
        },
        error: (err) => {
          console.error('[Notes] Failed to update note:', err);
          this.isSaving = false;
        }
      });

    } else {
      this.notesService.createNote(noteRequest).subscribe({
        next: (response) => {
          this.closeModal();
          this.loadNotes(); // ✅ always reload — works whether backend returns body or void
        },
        error: (err) => {
          console.error('[Notes] Failed to create note:', err);
          this.isSaving = false;
        }
      });
    }
  }

  // ─── PIN / FAVOURITE ─────────────────────────────────────────────────────────

  togglePin(note: Note, e: Event) {
    e.stopPropagation();
    this.notesService.toggleFavorite(note.id).subscribe({
      next: (response) => {
        const idx = this.notes.findIndex(n => n.id === note.id);
        if (idx > -1) {
          if (response && response.id) {
            this.notes[idx] = this.mapResponseToNote(response);
          } else {
            this.notes[idx] = { ...this.notes[idx], isFavorite: !this.notes[idx].isFavorite };
          }
          this.cdr.detectChanges(); // ✅ force star icon to update
        }
      },
      error: (err) => console.error('[Notes] Failed to toggle favourite:', err)
    });
  }

  // ─── DELETE ──────────────────────────────────────────────────────────────────

  confirmDelete(id: number, e: Event) {
    e.stopPropagation();
    this.deleteTargetId = id;
    this.showDeleteConfirm = true;
  }

  doDelete() {
    if (!this.deleteTargetId) return;
    const targetId = this.deleteTargetId;

    this.notesService.deleteNote(targetId).subscribe({
      next: () => {
        this.notes = this.notes.filter(n => n.id !== targetId);
        this.showDeleteConfirm = false;
        this.deleteTargetId = null;
        this.cdr.detectChanges(); // ✅ force grid to re-render
      },
      error: (err) => {
        console.error('[Notes] Failed to delete note:', err);
        this.showDeleteConfirm = false;
        this.deleteTargetId = null;
      }
    });
  }

  cancelDelete() {
    this.showDeleteConfirm = false;
    this.deleteTargetId = null;
  }

  // ─── UTILS ───────────────────────────────────────────────────────────────────

  timeAgo(date: Date): string {
    const diff = Date.now() - date.getTime();
    const m = Math.floor(diff / 60000);
    if (m < 1) return 'Just now';
    if (m < 60) return `${m}m ago`;
    const h = Math.floor(m / 60);
    if (h < 24) return `${h}h ago`;
    const d = Math.floor(h / 24);
    if (d === 1) return 'Yesterday';
    return `${d} days ago`;
  }
}