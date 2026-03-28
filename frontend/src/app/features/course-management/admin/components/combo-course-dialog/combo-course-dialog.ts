import { Component, Input, Output, EventEmitter, OnInit } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ComboCourseService } from '../../services/combo-course';
import { Exam } from '../../models/exam.model';

@Component({
  selector: 'app-combo-course-dialog',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './combo-course-dialog.html'
})
export class ComboCourseDialogComponent implements OnInit {

  @Input() selectedCourses: number[] = [];
  @Input() examId: number | null = null;
  @Output() close = new EventEmitter<void>();

  exams: Exam[] = [];

  form = {
    title: '',
    description: '',
    thumbnailUrl: '',
    examId: this.examId || 0,
    price: 0,
    validityDays: 0
  };

  constructor(private service: ComboCourseService) {}

  ngOnInit(): void {
    this.service.getExams().subscribe(res => this.exams = res);
    if (this.examId) this.form.examId = this.examId;
  }

  create(): void {
    if (!this.form.title || !this.form.description || !this.form.examId ||
        !this.form.price || !this.form.validityDays || this.selectedCourses.length < 2) {
      alert('Please fill all required fields and select at least 2 courses');
      return;
    }

    // Prepare form data - send null for empty thumbnailUrl
    const formData = {
      ...this.form,
      thumbnailUrl: this.form.thumbnailUrl.trim() === '' ? null : this.form.thumbnailUrl
    };

    // Send form + selected courses directly, service handles courseTypeId, etc.
    this.service.createCombo(formData, this.selectedCourses).subscribe(() => {
      alert('Combo Created Successfully!');
      this.close.emit();
    });
  }
}