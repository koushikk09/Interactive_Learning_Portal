import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';
import { ThemeService } from '../dashboards/dashboard-student/theme.service';
import { NotesService, NoteResponse, NoteType } from './notes.service';
import { NotesPanelService } from '../dashboards/notes-panel.service';
import { Subscription } from 'rxjs';

export interface Note {
  id: number; title: string; content: string; type: NoteType;
  color: string; accent: string; isFavorite: boolean;
  videoId?: number; topicId?: number; videoTimestamp?: number; sessionId?: number;
  createdAt: Date; updatedAt: Date;
}

@Component({
  selector: 'app-notes',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './notes.component.html',
  styleUrls: ['./notes.component.css']
})
export class NotesComponent implements OnInit {

   private panelSub!: Subscription;
  constructor(
    private router: Router, public theme: ThemeService,
    private notesService: NotesService, private panelService: NotesPanelService,
    private cdr: ChangeDetectorRef
  ) {}

  searchQuery = ''; activeCategory = 'All';
  showDeleteConfirm = false; deleteTargetId: number | null = null;
  isLoading = false;

  categories = ['All', 'STUDY', 'VIDEO', 'LIVE_CLASS', 'PERSONAL'];
  categoryLabels: Record<string, string> = {
    'All':'All','STUDY':'Study','VIDEO':'Video','LIVE_CLASS':'Live Class','PERSONAL':'Personal'
  };
  typeColors: Record<NoteType, { color: string; accent: string }> = {
    'STUDY':      { color: '#eff6ff', accent: '#3b82f6' },
    'VIDEO':      { color: '#f0fdf4', accent: '#10b981' },
    'LIVE_CLASS': { color: '#faf5ff', accent: '#8b5cf6' },
    'PERSONAL':   { color: '#fff7ed', accent: '#f97316' }
  };
  notes: Note[] = [];

  ngOnInit() { 
    this.loadNotes();
    this.panelSub = this.panelService.notesSaved$.subscribe(() => {
    this.loadNotes();
    });
   }

   ngOnDestroy() {
    this.panelSub?.unsubscribe();
  }
  loadNotes() {
    this.isLoading = true; this.cdr.detectChanges();
    this.notesService.getNotes().subscribe({
      next: (res) => {
        try {
          this.notes = Array.isArray(res)
            ? res.filter(n => n?.id && n?.type && n?.createdAt && n?.updatedAt).map(n => this.map(n))
            : [];
        } catch { this.notes = []; }
        this.isLoading = false; this.cdr.detectChanges();
      },
      error: () => { this.isLoading = false; this.cdr.detectChanges(); }
    });
  }

  private map(n: NoteResponse): Note {
    const c = this.typeColors[n.type] || this.typeColors['STUDY'];
    return { id: n.id, title: n.title||'', content: n.content||'', type: n.type||'STUDY',
      color: c.color, accent: c.accent, isFavorite: n.isFavorite??false,
      videoId: n.videoId, topicId: n.topicId, videoTimestamp: n.videoTimestamp, sessionId: n.sessionId,
      createdAt: new Date(n.createdAt), updatedAt: new Date(n.updatedAt) };
  }

  get filteredNotes(): Note[] {
    const q = this.searchQuery.toLowerCase().trim();
    return this.notes
      .filter(n => this.activeCategory === 'All' || n.type === this.activeCategory)
      .filter(n => !q || n.title.toLowerCase().includes(q) || n.content.toLowerCase().includes(q))
      .sort((a, b) => a.isFavorite !== b.isFavorite ? (a.isFavorite ? -1 : 1) : b.updatedAt.getTime() - a.updatedAt.getTime());
  }

  get pinnedCount() { return this.notes.filter(n => n.isFavorite).length; }
  countFor(cat: string) { return cat === 'All' ? this.notes.length : this.notes.filter(n => n.type === cat).length; }
  getCategoryLabel(cat: string) { return this.categoryLabels[cat] || cat; }

  openAdd()        { this.panelService.openNew(); }
  openEdit(n: Note){ this.panelService.openEdit(n); }

  togglePin(note: Note, e: Event) {
    e.stopPropagation();
    this.notesService.toggleFavorite(note.id).subscribe({
      next: (res) => {
        const idx = this.notes.findIndex(n => n.id === note.id);
        if (idx > -1) { this.notes[idx] = res?.id ? this.map(res) : {...this.notes[idx], isFavorite: !this.notes[idx].isFavorite}; this.cdr.detectChanges(); }
      }
    });
  }

  confirmDelete(id: number, e: Event) { e.stopPropagation(); this.deleteTargetId = id; this.showDeleteConfirm = true; }

  doDelete() {
    if (!this.deleteTargetId) return;
    const id = this.deleteTargetId;
    this.notesService.deleteNote(id).subscribe({
      next: () => { this.notes = this.notes.filter(n => n.id !== id); this.showDeleteConfirm = false; this.deleteTargetId = null; this.cdr.detectChanges(); },
      error: () => { this.showDeleteConfirm = false; this.deleteTargetId = null; }
    });
  }

  cancelDelete() { this.showDeleteConfirm = false; this.deleteTargetId = null; }

  timeAgo(date: Date): string {
    const diff = Date.now() - date.getTime();
    const m = Math.floor(diff / 60000);
    if (m < 1) return 'Just now'; if (m < 60) return `${m}m ago`;
    const h = Math.floor(m / 60); if (h < 24) return `${h}h ago`;
    const d = Math.floor(h / 24); return d === 1 ? 'Yesterday' : `${d} days ago`;
  }
}
