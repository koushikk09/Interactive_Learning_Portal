import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import {
  FormBuilder,
  ReactiveFormsModule,
  Validators,
  FormGroup
} from '@angular/forms';
import { ChangeDetectorRef } from '@angular/core';
import { Doubt, DoubtStatus } from '../../models/doubt';
import { DoubtService } from '../../services/doubt-api';

@Component({
  selector: 'app-subject-doubts',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule],
  templateUrl: './student-subject-doubts.html',
  styleUrl: './student-subject-doubts.css',
})
export class SubjectDoubts {

  studentId!: number;
  subjectId!: number;

  doubts: Doubt[] = [];
  filteredDoubts: Doubt[] = [];   // ✅ Real filtered array

  selectedDoubt: Doubt | null = null;
  showModal = false;
  isLoading = false;

  filters: (DoubtStatus | 'ALL')[] = [
    'ALL',
    'OPEN',
    'RESPONDED',
    'RESOLVED'
  ];

  selectedFilter: DoubtStatus | 'ALL' = 'ALL';

  doubtForm!: FormGroup;
  selectedFile: File | null = null;

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private doubtService: DoubtService,
    private cdr: ChangeDetectorRef 
  ) {}

  ngOnInit(): void {

    this.doubtForm = this.fb.group({
      title: ['', [Validators.required, Validators.minLength(5)]],
      questionText: ['', [Validators.required, Validators.minLength(10)]]
    });

    this.route.paramMap.subscribe(params => {
  this.studentId = Number(params.get('studentId'));
  this.subjectId = Number(params.get('subjectId'));
  this.loadDoubts();
});
  }

  // =============================
  // LOAD DOUBTS
  // =============================

  loadDoubts() {

    this.isLoading = true;
    this.selectedDoubt = null;

    this.doubtService
      .getStudentSubjectDoubts(this.studentId, this.subjectId)
      .subscribe({
        next: (data: Doubt[]) => {
          this.doubts = data ?? [];
          this.applyFilter();  // ✅ Apply immediately
          this.isLoading = false;
            this.cdr.detectChanges();
        },
        error: (err) => {
          console.error('Error loading doubts', err);
          this.isLoading = false;
            this.cdr.detectChanges();
        }
      });
  }

  // =============================
  // APPLY FILTER (Stable Version)
  // =============================

  applyFilter() {

    let list = this.selectedFilter === 'ALL'
      ? this.doubts
      : this.doubts.filter(
          d => d.status?.toUpperCase() === this.selectedFilter
        );

    // Sort newest first
    this.filteredDoubts = [...list].sort((a, b) =>
      new Date(b.createdAt).getTime() -
      new Date(a.createdAt).getTime()
    );
  }

  onFilterChange(filter: DoubtStatus | 'ALL') {
    this.selectedFilter = filter;
    this.applyFilter();  // ✅ Re-filter immediately
  }

  // =============================
  // SELECT DOUBT
  // =============================

  selectDoubt(doubt: Doubt) {

    this.showModal = false;
    this.selectedDoubt = doubt;

    this.doubtService
      .getDoubtById(doubt.id)
      .subscribe(full => {
        if (this.selectedDoubt?.id === full.id) {
          this.selectedDoubt = full;
        }
      });
  }

  // =============================
  // MODAL
  // =============================

  openModal() {
    this.selectedDoubt = null;
    this.showModal = true;
  }

  closeModal() {
    this.showModal = false;
    this.selectedDoubt = null;
    this.doubtForm.reset();
    this.selectedFile = null;
  }

  // =============================
  // FILE SELECT
  // =============================

  onFileSelect(event: any) {
    this.selectedFile = event.target.files[0];
  }

  // =============================
  // CREATE DOUBT
  // =============================

  submitDoubt() {

    if (this.doubtForm.invalid) return;

    const payload = {
      studentId: this.studentId,
      subjectId: this.subjectId,
      title: this.doubtForm.value.title,
      questionText: this.doubtForm.value.questionText
    };

    this.doubtService
      .createDoubt(payload)
      .subscribe({
        next: (newDoubt: Doubt) => {

          if (this.selectedFile) {
            this.doubtService
              .uploadAttachment(this.selectedFile, newDoubt.id)
              .subscribe();
          }

          // Add instantly
          this.doubts = [newDoubt, ...this.doubts];
          this.applyFilter();   // ✅ Important

          this.closeModal();
        },
        error: (err) => {
          console.error('Error creating doubt', err);
        }
      });
  }

  // =============================
  // MARK AS RESOLVED
  // =============================

  markResolved(doubtId: number, event?: Event) {

    if (event) event.stopPropagation();

    // Optimistic update
    this.updateResolvedState(doubtId);
    this.applyFilter();  // ✅ Immediately re-filter

    this.doubtService
      .markResolved(doubtId)
      .subscribe({
        error: err => {
          console.error('Error resolving doubt', err);
          this.loadDoubts(); // fallback
        }
      });
  }

  private updateResolvedState(doubtId: number) {

    this.doubts = this.doubts.map(d =>
      d.id === doubtId
        ? { ...d, status: 'RESOLVED' }
        : d
    );

    if (this.selectedDoubt?.id === doubtId) {
      this.selectedDoubt = {
        ...this.selectedDoubt,
        status: 'RESOLVED'
      };
    }
  }
}