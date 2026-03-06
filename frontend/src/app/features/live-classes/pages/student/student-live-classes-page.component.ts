// Purpose: Implements live classes UI, API integration, and realtime room features.
// Author: shivani
import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { Router } from '@angular/router';
import { forkJoin, of } from 'rxjs';
import { catchError, finalize } from 'rxjs/operators';
import {
  LiveClass,
  LiveClassDetailsResponse
} from '../../models/live-class.models';
import { LiveClassApiService } from '../../services/live-class-api.service';
import { LiveShellComponent } from '../../components/live-shell/live-shell.component';

@Component({
  selector: 'app-student-live-classes-page',
  standalone: true,
  imports: [CommonModule, FormsModule, LiveShellComponent],
  templateUrl: './student-live-classes-page.component.html',
  styleUrl: './student-live-classes-page.component.css'
})
export class StudentLiveClassesPageComponent implements OnInit {
  private readonly router = inject(Router);
  private readonly liveClassApi = inject(LiveClassApiService);

  protected ongoingClasses: LiveClass[] = [];
  protected upcomingClasses: LiveClass[] = [];
  protected completedClasses: LiveClass[] = [];

  protected isLoading = false;
  protected isDetailsLoading = false;
  protected loadingDetailsForClassId: number | null = null;

  protected errorMessage = '';
  protected successMessage = '';
  protected searchTerm = '';

  protected selectedCategory = 'All';
  protected readonly categories = ['All', 'Mathematics', 'Chemistry', 'Physics'];

  protected selectedSessionDetails: LiveClassDetailsResponse | null = null;
  protected joinedClassIds = new Set<number>();

  private readonly joinedStorageKey = 'student-joined-live-class-ids';

  ngOnInit(): void {
    this.loadJoinedClasses();
    this.refresh();
  }

  protected refresh(showToast = false): void {
    this.errorMessage = '';
    this.successMessage = showToast ? 'Refreshing live classes...' : '';
    this.isLoading = true;
    let hasPartialFailure = false;

    forkJoin({
      ongoing: this.liveClassApi.getOngoing().pipe(
        catchError(() => {
          hasPartialFailure = true;
          return of([] as LiveClass[]);
        })
      ),
      upcoming: this.liveClassApi.getUpcoming().pipe(
        catchError(() => {
          hasPartialFailure = true;
          return of([] as LiveClass[]);
        })
      ),
      completed: this.liveClassApi.getCompleted().pipe(
        catchError(() => {
          hasPartialFailure = true;
          return of([] as LiveClass[]);
        })
      )
    })
      .pipe(finalize(() => (this.isLoading = false)))
      .subscribe({
        next: (result) => {
          this.ongoingClasses = result.ongoing;
          this.upcomingClasses = result.upcoming;
          this.completedClasses = result.completed;
          if (!hasPartialFailure && showToast) {
            this.successMessage = 'Live classes refreshed.';
          }
          if (hasPartialFailure) {
            this.errorMessage = 'Some live class data failed to refresh. Showing available results.';
          }
          this.pruneJoinedClasses([...this.ongoingClasses, ...this.upcomingClasses].map((item) => item.id));
        },
        error: (error) => {
          this.errorMessage = this.extractErrorMessage(
            error,
            'Unable to load live classes. Please verify backend API is running.'
          );
        }
      });
  }

  protected setCategory(category: string): void {
    this.selectedCategory = category;
  }

  protected viewAllLiveClasses(): void {
    this.selectedCategory = 'All';
    this.searchTerm = '';
    this.scrollToSection('live-classes-list');
  }

  protected joinSession(liveClass: LiveClass): void {
    this.markClassJoined(liveClass.id);
    this.router.navigate(['/student/live-sessions', liveClass.id, 'room'], {
      queryParams: {
        studentId: 25,
        userName: 'Student User'
      }
    });
  }

  protected hasJoinedClass(classId: number): boolean {
    return this.joinedClassIds.has(classId);
  }

  protected viewSessionDetails(liveClass: LiveClass): void {
    this.errorMessage = '';
    this.isDetailsLoading = true;
    this.loadingDetailsForClassId = liveClass.id;

    this.liveClassApi
      .getSessionDetails(liveClass.id)
      .pipe(
        finalize(() => {
          this.isDetailsLoading = false;
          this.loadingDetailsForClassId = null;
        })
      )
      .subscribe({
        next: (details) => {
          this.selectedSessionDetails = details;
          this.scrollToSection('session-details');
        },
        error: (error) => {
          this.errorMessage = this.extractErrorMessage(error, 'Unable to fetch session details for this class.');
        }
      });
  }

  protected closeSessionDetails(): void {
    this.selectedSessionDetails = null;
  }

  protected trackByClassId(_: number, item: LiveClass): number {
    return item.id;
  }

  protected formatDate(value: string): string {
    return new Date(value).toLocaleString();
  }

  protected get liveNow(): LiveClass | null {
    return this.filteredOngoingClasses.length ? this.filteredOngoingClasses[0] : null;
  }

  protected get filteredOngoingClasses(): LiveClass[] {
    return this.ongoingClasses.filter((item) => this.matchesFilters(item));
  }

  protected get filteredUpcomingClasses(): LiveClass[] {
    return this.upcomingClasses.filter((item) => this.matchesFilters(item));
  }

  protected get filteredCompletedClasses(): LiveClass[] {
    return this.completedClasses.filter((item) => this.matchesFilters(item));
  }

  private matchesFilters(liveClass: LiveClass): boolean {
    if (this.selectedCategory !== 'All' && this.resolveCategory(liveClass.subjectId) !== this.selectedCategory) {
      return false;
    }

    const query = this.searchTerm.trim().toLowerCase();
    if (!query) {
      return true;
    }

    const searchable = [
      liveClass.title,
      this.resolveCategory(liveClass.subjectId),
      String(liveClass.courseId),
      String(liveClass.teacherId)
    ]
      .join(' ')
      .toLowerCase();

    return searchable.includes(query);
  }

  private resolveCategory(subjectId: number): string {
    switch (subjectId) {
      case 1:
        return 'Mathematics';
      case 2:
        return 'Chemistry';
      case 3:
        return 'Physics';
      default:
        return 'All';
    }
  }

  private scrollToSection(sectionId: string): void {
    const section = document.getElementById(sectionId);
    section?.scrollIntoView({ behavior: 'smooth', block: 'start' });
  }

  private markClassJoined(classId: number): void {
    this.joinedClassIds.add(classId);
    this.persistJoinedClasses();
  }

  private pruneJoinedClasses(validClassIds: number[]): void {
    const validSet = new Set(validClassIds);
    this.joinedClassIds = new Set(Array.from(this.joinedClassIds).filter((id) => validSet.has(id)));
    this.persistJoinedClasses();
  }

  private loadJoinedClasses(): void {
    const raw = localStorage.getItem(this.joinedStorageKey);
    if (!raw) {
      return;
    }

    try {
      const parsed = JSON.parse(raw);
      if (Array.isArray(parsed)) {
        this.joinedClassIds = new Set(parsed.filter((value): value is number => Number.isInteger(value)));
      }
    } catch {
      this.joinedClassIds = new Set<number>();
    }
  }

  private persistJoinedClasses(): void {
    localStorage.setItem(this.joinedStorageKey, JSON.stringify(Array.from(this.joinedClassIds)));
  }

  private extractErrorMessage(error: unknown, fallback: string): string {
    if (error instanceof HttpErrorResponse) {
      const serverMessage = typeof error.error === 'string'
        ? error.error
        : error.error?.message || error.message;
      return serverMessage || fallback;
    }

    return fallback;
  }
}

