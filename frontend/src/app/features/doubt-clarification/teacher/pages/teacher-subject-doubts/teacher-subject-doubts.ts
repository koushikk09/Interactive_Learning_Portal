import { Component } from '@angular/core';
import { AsyncPipe, CommonModule } from '@angular/common';
import { ActivatedRoute } from '@angular/router';
import { Doubt } from '../../models/doubt';
import { Observable } from 'rxjs';
import { TeacherDoubt } from '../../services/teacher-doubt';
import { FormsModule } from '@angular/forms';
import { ResponseModel } from '../../models/response';

@Component({
  selector: 'app-teacher-subject-doubts',
  standalone: true,
  imports: [CommonModule, AsyncPipe, FormsModule],
  templateUrl: './teacher-subject-doubts.html',
  styleUrl: './teacher-subject-doubts.css',
})
export class TeacherSubjectDoubts {

  teacherId!: number;
  subjectId!: number;

  doubts$!: Observable<Doubt[]>;

  selectedDoubt: Doubt | null = null;
  responses$!: Observable<ResponseModel[]>;
  responseText = '';

  // ✅ FILTERS
  statuses: ('ALL' | 'OPEN' | 'RESPONDED' | 'RESOLVED')[] = [
    'ALL',
    'OPEN',
    'RESPONDED',
    'RESOLVED'
  ];

  selectedStatus: 'ALL' | 'OPEN' | 'RESPONDED' | 'RESOLVED' = 'ALL';

  constructor(
    private route: ActivatedRoute,
    private doubtService: TeacherDoubt
  ) {
    this.teacherId =
      Number(this.route.snapshot.paramMap.get('teacherId'));

    this.subjectId =
      Number(this.route.snapshot.paramMap.get('subjectId'));

    this.loadDoubts();
  }

  // =========================
  // LOAD DOUBTS WITH FILTER
  // =========================

  loadDoubts() {
    this.doubts$ =
      this.doubtService.getDoubtsBySubject(
        this.subjectId,
        this.selectedStatus
      );

    this.selectedDoubt = null; // reset detail panel
  }

  changeFilter(status: 'ALL' | 'OPEN' | 'RESPONDED' | 'RESOLVED') {
    this.selectedStatus = status;
    this.loadDoubts();
  }

  // =========================
  // DOUBT DETAILS
  // =========================

  selectDoubt(doubt: Doubt) {
    this.selectedDoubt = doubt;
    this.responses$ =
      this.doubtService.getResponsesByDoubt(doubt.id);
  }

  closeDoubt() {
    this.selectedDoubt = null;
  }

  // =========================
  // ADD RESPONSE
  // =========================

  submitResponse() {
    if (!this.responseText.trim() || !this.selectedDoubt) return;

    this.doubtService
      .createResponse(
        this.selectedDoubt.id,
        this.teacherId,
        this.responseText
      )
      .subscribe(() => {

        this.responseText = '';

        // Refresh responses
        this.responses$ =
          this.doubtService.getResponsesByDoubt(
            this.selectedDoubt!.id
          );

        // Refresh list (status may change to RESPONDED)
        this.loadDoubts();
      });
  }
}