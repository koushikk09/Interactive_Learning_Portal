import { Component, OnInit, OnDestroy, HostListener, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Router, RouterOutlet, RouterModule, NavigationEnd } from '@angular/router';
import { filter, Subscription } from 'rxjs';
import { ThemeService } from './theme.service';
import { NotesPanelService } from '../notes-panel.service';
import { NotesService, NoteType } from '../../notes/notes.service';
import { ProfileService } from '../profile/profile.service'; 
import { HttpClient } from '@angular/common/http';
import { NotificationDropdownComponent } from '../../notifications/components/notification-dropdown/notification-dropdown';
import { NotificationService } from '../../notifications/services/notification.service';
import { MockAuthService } from '../../notifications/services/mock-auth.service';

@Component({
  selector: 'app-student-layout',
  standalone: true,
  imports: [CommonModule, FormsModule, RouterOutlet, RouterModule, NotificationDropdownComponent],
  templateUrl: './student-layout.component.html',
  styleUrls: ['./student-layout.component.css']
})
export class StudentLayoutComponent implements OnInit, OnDestroy {

  dropdownOpen = false;
  notifDropdownOpen = false;
  private notifTimeout: any;

  private authService = inject(MockAuthService);
  public notificationService = inject(NotificationService);
  private routerSub!: Subscription;

  sidebarItems = [
    { label: 'Dashboard', route: '/student/dashboard', badge: null },
    { label: 'Buy Courses', route: '/student/buy-courses', badge: null },
    { label: 'My Courses', route: '/student/my-courses', badge: null },
    { label: 'Performance Analytics', route: '/student/analytics', badge: null },
    { label: 'Doubts & Chat', route: '/student/doubts', badge: null },
    { label: 'Notes', route: '/student/notes', badge: null },
    { label: 'Feedback', route: '/feedback', badge: null },
    { label: 'Tests', route:'/student/test-generator',badge:null}
  ];

  constructor(
    public theme: ThemeService, private router: Router,
    public panelService: NotesPanelService, private notesService: NotesService,
    public profileService: ProfileService,  
    private http: HttpClient  
  ) {}

  get showPanel() { return this.panelService.isOpen(); }
  get panelForm() { return this.panelService.form; }

  panelX = 0; panelY = 0; panelW = 0; panelH = 0;
  private readonly MIN_W = 360; private readonly MIN_H = 400;
  private isDragging = false; private dragStartX = 0; private dragStartY = 0; private dragStartPX = 0; private dragStartPY = 0;
  private isResizing = false; private resizeDir = ''; private resizeStartX = 0; private resizeStartY = 0;
  private resizeStartW = 0; private resizeStartH = 0; private resizeStartPX = 0; private resizeStartPY = 0;
  isSaving = false;

  noteColors = [
    { label: 'Blue',   value: '#eff6ff', accent: '#3b82f6' },
    { label: 'Green',  value: '#f0fdf4', accent: '#10b981' },
    { label: 'Purple', value: '#faf5ff', accent: '#8b5cf6' },
    { label: 'Orange', value: '#fff7ed', accent: '#f97316' },
    { label: 'Rose',   value: '#fff1f2', accent: '#f43f5e' },
    { label: 'Teal',   value: '#f0fdfa', accent: '#14b8a6' },
  ];

  typeColors: Record<NoteType, { color: string; accent: string }> = {
    'STUDY':{ color:'#eff6ff',accent:'#3b82f6' }, 'VIDEO':{ color:'#f0fdf4',accent:'#10b981' },
    'LIVE_CLASS':{ color:'#faf5ff',accent:'#8b5cf6' }, 'PERSONAL':{ color:'#fff7ed',accent:'#f97316' }
  };
  categoryLabels: Record<string, string> = { 'STUDY':'Study','VIDEO':'Video','LIVE_CLASS':'Live Class','PERSONAL':'Personal' };

  ngOnInit() {
    this.authService.setRole('STUDENT');
    this.routerSub = this.router.events.pipe(filter(e => e instanceof NavigationEnd)).subscribe(() => {});
    this.initPanelPosition();
    this.restoreProfile();
  }

  private restoreProfile() {
  if (!this.profileService.getProfile()) {
    const token = sessionStorage.getItem('token');
    if (token) {
      this.http.get<any>('http://localhost:8080/api/auth/me', {
        headers: { Authorization: `Bearer ${token}` }
      }).subscribe(profile => this.profileService.setProfile(profile));
    }
  }
}
  ngOnDestroy() { this.routerSub?.unsubscribe(); }

  private initPanelPosition() {
    const vw = window.innerWidth; const vh = window.innerHeight;
    this.panelW = Math.floor(vw * 0.5); this.panelH = Math.floor(vh * 0.85);
    this.panelX = Math.floor((vw - this.panelW) / 2); this.panelY = Math.floor((vh - this.panelH) / 2);
  }

  closePanel() { this.panelService.close(); this.isSaving = false; }
  getCategoryLabel(cat: string) { return this.categoryLabels[cat] || cat; }
  selectColor(c: { value: string; accent: string }) { this.panelForm.color = c.value; this.panelForm.accent = c.accent; }
  onTypeChange() { const c = this.typeColors[this.panelForm.type]; if (c) { this.panelForm.color = c.color; this.panelForm.accent = c.accent; } }

  saveNote() {
  if (!this.panelForm.title.trim() || this.isSaving) return;
  this.isSaving = true;
  const req = { 
    title: this.panelForm.title.trim(), content: this.panelForm.content, 
    type: this.panelForm.type, videoId: this.panelForm.videoId, 
    topicId: this.panelForm.topicId, videoTimestamp: this.panelForm.videoTimestamp, 
    sessionId: this.panelForm.sessionId 
  };
  if (this.panelForm.id) {
    this.notesService.updateNote(this.panelForm.id, req).subscribe({ 
      next: () => { 
        this.panelService.notesSaved$.next(); 
        this.closePanel(); 
      }, 
      error: () => { this.isSaving = false; } 
    });
  } else {
    this.notesService.createNote(req).subscribe({ 
      next: () => { 
        this.panelService.notesSaved$.next(); 
        this.closePanel(); 
      }, 
      error: () => { this.isSaving = false; } 
    });
  }
}

  startDrag(e: MouseEvent) {
    if ((e.target as HTMLElement).closest('select,button,input,textarea')) return;
    this.isDragging = true; this.dragStartX = e.clientX; this.dragStartY = e.clientY;
    this.dragStartPX = this.panelX; this.dragStartPY = this.panelY; e.preventDefault();
  }

  startResize(e: MouseEvent, dir: string) {
    this.isResizing = true; this.resizeDir = dir; this.resizeStartX = e.clientX; this.resizeStartY = e.clientY;
    this.resizeStartW = this.panelW; this.resizeStartH = this.panelH;
    this.resizeStartPX = this.panelX; this.resizeStartPY = this.panelY;
    e.preventDefault(); e.stopPropagation();
  }

  @HostListener('document:mousemove', ['$event'])
  onMouseMove(e: MouseEvent) {
    if (this.isDragging) {
      const dx = e.clientX - this.dragStartX; const dy = e.clientY - this.dragStartY;
      this.panelX = Math.max(0, Math.min(window.innerWidth - this.panelW, this.dragStartPX + dx));
      this.panelY = Math.max(0, Math.min(window.innerHeight - 60, this.dragStartPY + dy));
    }
    if (this.isResizing) {
      const dx = e.clientX - this.resizeStartX; const dy = e.clientY - this.resizeStartY; const dir = this.resizeDir;
      if (dir.includes('e')) { this.panelW = Math.max(this.MIN_W, this.resizeStartW + dx); }
      if (dir.includes('s')) { this.panelH = Math.max(this.MIN_H, this.resizeStartH + dy); }
      if (dir.includes('w')) { const nw = Math.max(this.MIN_W, this.resizeStartW - dx); this.panelX = this.resizeStartPX + (this.resizeStartW - nw); this.panelW = nw; }
      if (dir.includes('n')) { const nh = Math.max(this.MIN_H, this.resizeStartH - dy); this.panelY = this.resizeStartPY + (this.resizeStartH - nh); this.panelH = nh; }
    }
  }

  @HostListener('document:mouseup')
  onMouseUp() { this.isDragging = false; this.isResizing = false; }

  toggleDarkMode() { this.theme.toggle(); }
  toggleDropdown() { this.dropdownOpen = !this.dropdownOpen; }

  toggleNotifDropdown() {
    this.notifDropdownOpen = !this.notifDropdownOpen;
  }

  showNotifications() {
    if (this.notifTimeout) clearTimeout(this.notifTimeout);
    this.notifDropdownOpen = true;
  }

  hideNotifications() {
    this.notifTimeout = setTimeout(() => {
      this.notifDropdownOpen = false;
    }, 300);
  }

  goToNotifications() {
    this.router.navigate(['/student/notifications']);
  }

  goProfile() { this.dropdownOpen = false; this.router.navigate(['/student/profile']); }

  logout() {
    this.dropdownOpen = false;
    this.profileService.clearProfile(); 
    sessionStorage.removeItem('role');     
    this.router.navigate(['/login']); 
  }

  @HostListener('document:click', ['$event'])
  onDocClick(e: MouseEvent) {
    const t = e.target as HTMLElement;
    if (!t.closest('.user-pill-wrap')) this.dropdownOpen = false;
    if (!t.closest('.notif-dropdown-container')) this.notifDropdownOpen = false;
  }
}
