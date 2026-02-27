import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import {
  FormBuilder,
  ReactiveFormsModule,
  Validators,
  FormGroup
} from '@angular/forms';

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
  selectedDoubt: Doubt | null = null;
  showModal = false;

  // =========================
  // FILTER STATE
  // =========================
  filters: (DoubtStatus | 'ALL')[] = [
    'ALL',
    'OPEN',
    'RESPONDED',
    'RESOLVED'
  ];

  selectedFilter: DoubtStatus | 'ALL' = 'ALL';

  // =========================
  // FORM STATE
  // =========================
  doubtForm!: FormGroup;
  selectedFile: File | null = null;

  constructor(
    private fb: FormBuilder,
    private route: ActivatedRoute,
    private doubtService: DoubtService
  ) {}

  ngOnInit(): void {
     
    this.doubtForm = this.fb.group({
      title: ['', [Validators.required, Validators.minLength(5)]],
      questionText: ['', [Validators.required, Validators.minLength(10)]]
    });

    this.route.params.subscribe(params => {
      this.studentId = +params['studentId'];
      this.subjectId = +params['subjectId']; 
      this.loadDoubts();
    });
  }

  // =========================
  // DATA LOADING
  // =========================
 loadDoubts() {

  this.selectedFilter = 'ALL';
  this.selectedDoubt = null;

  this.doubtService
    .getStudentSubjectDoubts(this.studentId, this.subjectId)
    .subscribe({
      next: (data: Doubt[]) => {
        this.doubts = data ?? [];
      },
      error: (err) => {
        console.error('Error loading doubts', err);
      }
    });
}

  // =========================
  // FILTER (CLEAN GETTER)
  // =========================
  get filteredDoubts(): Doubt[] {
    return this.selectedFilter === 'ALL'
      ? this.doubts
      : this.doubts.filter(
          d => d.status === this.selectedFilter
        );
  }

onFilterChange(filter: DoubtStatus | 'ALL') {
  this.selectedFilter = filter;
}

  // =========================
  // DOUBT SELECTION
  // =========================
  selectDoubt(doubt: Doubt) {

    this.showModal = false;

    // Immediate UI update
    this.selectedDoubt = doubt;

    // Fetch full details safely
    this.doubtService
      .getDoubtById(doubt.id)
      .subscribe(full => {
        if (this.selectedDoubt?.id === full.id) {
          this.selectedDoubt = full;
        }
      });
  }

  // =========================
  // MODAL
  // =========================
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

  // =========================
  // FILE HANDLING
  // =========================
  onFileSelect(event: any) {
    this.selectedFile = event.target.files[0];
  }

  // =========================
  // CREATE DOUBT
  // =========================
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

          this.closeModal();
          this.loadDoubts();
        },
        error: (err) => {
          console.error('Error creating doubt', err);
        }
      });
  }

  // =========================
  // MARK RESOLVED
  // =========================
  markResolved(doubtId: number) {
    this.doubtService
      .markResolved(doubtId)
      .subscribe(() => {
        this.loadDoubts();
        this.selectedDoubt = null;
      });
  }

}