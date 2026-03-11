import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router } from '@angular/router';

export interface Note {
   id: string;
  title: string;
  content: string;
  category: string;
  color: string;
  accent: string;   // ← ADD THIS LINE
  pinned: boolean;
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

  constructor(private router: Router) {}

  darkMode = false;
  searchQuery = '';
  activeCategory = 'All';
  showModal = false;
  showDeleteConfirm = false;
  deleteTargetId: string | null = null;
  editingNote: Note | null = null;

  categories = ['All', 'Study', 'Personal', 'Ideas', 'Reminders'];

  noteColors = [
    { label: 'Blue',   value: '#eff6ff', accent: '#3b82f6' },
    { label: 'Green',  value: '#f0fdf4', accent: '#10b981' },
    { label: 'Purple', value: '#faf5ff', accent: '#8b5cf6' },
    { label: 'Orange', value: '#fff7ed', accent: '#f97316' },
    { label: 'Rose',   value: '#fff1f2', accent: '#f43f5e' },
    { label: 'Teal',   value: '#f0fdfa', accent: '#14b8a6' },
  ];

  sidebarItems = [
    { label: 'Dashboard',             active: false, badge: null, route: '/student/dashboard' },
    { label: 'Buy Courses',           active: false, badge: null, route: '/buy-courses' },
    { label: 'My Courses',            active: false, badge: null, route: '/my-courses' },
    { label: 'Performance Analytics', active: false, badge: null, route: '/student/dashboard' },
    { label: 'Doubts & Chat',         active: false, badge: 3,    route: '/doubts' },
    { label: 'Notes',                 active: true,  badge: null, route: '/student/notes' },
    { label: 'Feedback',              active: false, badge: null, route: '/student/dashboard' },
  ];

  // Form model
  form: {
    title: string;
    content: string;
    category: string;
    color: string;
    accent: string;
  } = { title: '', content: '', category: 'Study', color: '#eff6ff', accent: '#3b82f6' };

  notes: Note[] = [];

  ngOnInit() {
    this.loadNotes();
    if (this.notes.length === 0) this.seedNotes();
  }

  /* ── Storage ── */
  loadNotes() {
    try {
      const raw = localStorage.getItem('egt_notes');
      if (raw) {
        const parsed = JSON.parse(raw);
        this.notes = parsed.map((n: any) => ({
          ...n,
          createdAt: new Date(n.createdAt),
          updatedAt: new Date(n.updatedAt),
        }));
      }
    } catch { this.notes = []; }
  }

  saveNotes() {
    localStorage.setItem('egt_notes', JSON.stringify(this.notes));
  }

  seedNotes() {
    const seed: Omit<Note, 'id'>[] = [
      {
        title: 'Integration Techniques',
        content: 'Review substitution method, integration by parts (∫u dv = uv − ∫v du), partial fractions for rational functions. Practice 10 problems from Chapter 7.',
        category: 'Study', color: '#eff6ff', accent: '#3b82f6',
        pinned: true,
        createdAt: new Date(Date.now() - 86400000 * 2),
        updatedAt: new Date(Date.now() - 86400000 * 2),
      },
      {
        title: 'Doctor Appointment',
        content: 'Friday at 10:30 AM. Bring medical records and insurance card. Ask about the allergy test results.',
        category: 'Reminders', color: '#fff7ed', accent: '#f97316',
        pinned: true,
        createdAt: new Date(Date.now() - 86400000),
        updatedAt: new Date(Date.now() - 86400000),
      },
      {
        title: 'Blog Post Ideas',
        content: 'Write about personal productivity while studying. Topics: Pomodoro technique, spaced repetition, digital note-taking tools, morning routines for students.',
        category: 'Ideas', color: '#faf5ff', accent: '#8b5cf6',
        pinned: false,
        createdAt: new Date(Date.now() - 3600000 * 5),
        updatedAt: new Date(Date.now() - 3600000 * 5),
      },
      {
        title: 'Organic Chemistry — Reactions',
        content: 'Key reactions to memorise:\n• SN1 vs SN2 mechanisms\n• Aldol condensation\n• Grignard reagent reactions\n• Oxidation of alcohols (primary → aldehyde → carboxylic acid)',
        category: 'Study', color: '#f0fdf4', accent: '#10b981',
        pinned: false,
        createdAt: new Date(Date.now() - 3600000 * 10),
        updatedAt: new Date(Date.now() - 3600000 * 10),
      },
      {
        title: 'Weekend Plans',
        content: 'Saturday: Go hiking at Nandi Hills. Meet friends for brunch at noon. Sunday: Study session 3–6 PM, then call home.',
        category: 'Personal', color: '#fff1f2', accent: '#f43f5e',
        pinned: false,
        createdAt: new Date(Date.now() - 3600000 * 20),
        updatedAt: new Date(Date.now() - 3600000 * 20),
      },
      {
        title: "Newton's Laws — Quick Notes",
        content: '1st: An object at rest stays at rest (inertia).\n2nd: F = ma\n3rd: Every action has an equal and opposite reaction.\nWorkshop tomorrow 9 AM — bring derivation notes.',
        category: 'Study', color: '#f0fdfa', accent: '#14b8a6',
        pinned: false,
        createdAt: new Date(Date.now() - 3600000 * 30),
        updatedAt: new Date(Date.now() - 3600000 * 30),
      },
    ];
    this.notes = seed.map(n => ({ ...n, id: this.genId() }));
    this.saveNotes();
  }

  genId(): string {
    return Date.now().toString(36) + Math.random().toString(36).slice(2);
  }

  /* ── Filtering ── */
  get filteredNotes(): Note[] {
    const q = this.searchQuery.toLowerCase().trim();
    return this.notes
      .filter(n => this.activeCategory === 'All' || n.category === this.activeCategory)
      .filter(n => !q || n.title.toLowerCase().includes(q) || n.content.toLowerCase().includes(q))
      .sort((a, b) => {
        if (a.pinned !== b.pinned) return a.pinned ? -1 : 1;
        return b.updatedAt.getTime() - a.updatedAt.getTime();
      });
  }

  get pinnedCount(): number { return this.notes.filter(n => n.pinned).length; }

  /* ── Category counts ── */
  countFor(cat: string): number {
    if (cat === 'All') return this.notes.length;
    return this.notes.filter(n => n.category === cat).length;
  }

  /* ── Modal ── */
  openAdd() {
    this.editingNote = null;
    this.form = { title: '', content: '', category: 'Study', color: '#eff6ff', accent: '#3b82f6' };
    this.showModal = true;
  }

  openEdit(note: Note) {
    this.editingNote = note;
    this.form = { title: note.title, content: note.content, category: note.category, color: note.color, accent: note.accent };
    this.showModal = true;
  }

  closeModal() { this.showModal = false; this.editingNote = null; }

  selectColor(c: { value: string; accent: string }) {
    this.form.color = c.value;
    this.form.accent = c.accent;
  }

  saveNote() {
    if (!this.form.title.trim()) return;
    if (this.editingNote) {
      const idx = this.notes.findIndex(n => n.id === this.editingNote!.id);
      if (idx > -1) {
        this.notes[idx] = { ...this.notes[idx], ...this.form, updatedAt: new Date() };
      }
    } else {
      const now = new Date();
      this.notes.unshift({
        id: this.genId(),
        title: this.form.title,
        content: this.form.content,
        category: this.form.category,
        color: this.form.color,
        accent: this.form.accent,
        pinned: false,
        createdAt: now,
        updatedAt: now,
      });
    }
    this.saveNotes();
    this.closeModal();
  }

  /* ── Pin ── */
  togglePin(note: Note, e: Event) {
    e.stopPropagation();
    note.pinned = !note.pinned;
    note.updatedAt = new Date();
    this.saveNotes();
  }

  /* ── Delete ── */
  confirmDelete(id: string, e: Event) {
    e.stopPropagation();
    this.deleteTargetId = id;
    this.showDeleteConfirm = true;
  }

  doDelete() {
    if (this.deleteTargetId) {
      this.notes = this.notes.filter(n => n.id !== this.deleteTargetId);
      this.saveNotes();
    }
    this.showDeleteConfirm = false;
    this.deleteTargetId = null;
  }

  cancelDelete() { this.showDeleteConfirm = false; this.deleteTargetId = null; }

  /* ── Time formatting ── */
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

  /* ── Sidebar / Nav ── */
  navigate(item: any) {
    this.sidebarItems.forEach(s => s.active = s.label === item.label);
    this.router.navigate([item.route]);
  }

  toggleDarkMode() { this.darkMode = !this.darkMode; }
  logout() { this.router.navigate(['/login']); }
}
